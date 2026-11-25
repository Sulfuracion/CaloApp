# Auditoría técnica — CaloApp (ControlCal)

Fecha: 2026-11-25 · Commit auditado: `4ee790e` · Tipo: revisión estática, solo lectura.

## Alcance y límites

- No se ha ejecutado Gradle: ningún comando de la norma 11 se ha corrido para esta auditoría. El código propuesto aquí **no está compilado ni probado**; cada arreglo debe aplicarse como tarea independiente (norma 9) con sus cuatro verificaciones.
- Leído a fondo: manifiesto, configuración de red, cifrado/Keystore, backup (`:app` y `:core`), `OffClient`/`OffMapper`, receivers, arranque, `MealEntryRepositoryImpl`, build y ProGuard.
- No revisado línea a línea: las pantallas Compose (más de 20 000 líneas), la mayoría de ViewModels, los DAOs, `Migrations.kt` y los algoritmos de `:core` (solo su estructura y la presencia de tests).
- No hay `.env`, `local.properties`, keystores ni `.github/` versionados. No existe configuración de firma de release.
- `docs/revision-seguridad.md` y `docs/revision-general.md` ya documentan problemas anteriores (`allowBackup`, config de red, R8…) que el código actual tiene corregidos; no se repiten. Tampoco el email provisional de Open Food Facts ni el aviso `OldTargetApi`, que constan en `docs/ESTADO.md` como decisiones del humano.
- Los hallazgos 1 y 4 tocan cifrado y `AndroidManifest.xml`: **REVISION HUMANA** (norma 8).

## Correcciones respecto a la primera versión (chat)

Tras revisar la auditoría contra el código se corrigieron estos puntos:

1. **Validador de backup:** `supplements.times` es una lista JSON (`["08:00","20:00"]`), no texto separado por comas. La versión inicial habría rechazado cualquier backup válido con suplementos. Se elimina esa comprobación: `SupplementEntity.toDomain()` ya tolera un `times` inválido.
2. **Test del validador:** `:core` solo tiene JUnit 4 como dependencia de test; la versión inicial usaba `kotlin.test` y no habría compilado. Reescrito con JUnit.
3. **Cadena de fallo del restore:** el crash no llega por los extras de los receivers (se generan desde objetos `LocalDate`), sino por `SupplementEntity.toDomain()` y `SupplementIntakeEntity.toDomain()`, que hacen `LocalDate.parse`/`LocalTime.parse` sin protección sobre texto persistido.
4. **Búsqueda LIKE:** `ProductDao.search` no tiene llamadores en producción (la búsqueda de productos usa `ProductSearchEngine` en memoria). El hallazgo aplica a `SavedMealDao.searchByName` y `ProductDao.searchByName`.
5. **`DatabaseFilesTest`:** el fallo de precedencia citado en la revisión previa ya está corregido; se retira la mención.

---

## 1. Diagnóstico Ejecutivo

- Proyecto local-first maduro para ser personal: `:core` puro con 46 ficheros de test, esquemas Room versionados (1 a 6), SQLCipher con clave envuelta en Keystore y red HTTPS-only con `trust-anchors` vacío por defecto. Sin secretos en el repo y sin ninguna llamada a `Log.*`.
- Mayor fortaleza: disciplina de seguridad. Backup con AES-256-GCM, PBKDF2 de 600 000 iteraciones y cabecera autenticada como AAD; `PendingIntent` inmutables; receivers de alarma no exportados.
- Mayor riesgo: **pérdida silenciosa de todos los datos**. Cualquier fallo de Keystore, incluso transitorio, se interpreta como «clave perdida» y se borra la base de datos.
- Segundo riesgo: el **restore** inserta el payload sin validación semántica; una fecha corrupta en suplementos provoca un crash recurrente.
- Deuda principal: ficheros enormes (`DailyPanelScreen` 1779 líneas, `SettingsScreen` 1603), navegación manual por enum en `MainActivity` y claves de DataStore duplicadas.

---

## 2. Hallazgos Priorizados por Severidad

### [ALTO] Un fallo transitorio de Keystore borra la base de datos (REVISION HUMANA)

- **Ubicación:** `app/src/main/java/com/controlcal/app/data/security/KeyCipher.kt`, `KeystoreKeyCipher.decrypt` y `key()`. Se consume en `DatabaseKeyResolver.resolve()`.
- **Problema:**
  - `decrypt` captura `Exception` entera y la convierte en `KeyWrapException`. El resolver responde con `onKeyLost()`, que ejecuta `DatabaseFiles.deleteAll()`.
  - Un `ProviderException`, un Keystore ocupado tras el arranque o un fallo del TEE son transitorios, pero acaban borrando `controlcal.db` y sus ficheros auxiliares sin aviso.
  - `key()` **genera una clave nueva** si el alias no existe. En `decrypt` eso garantiza un fallo de tag GCM y, con él, el borrado.
- **Impacto:** pérdida total e irreversible de comidas y peso por una causa recuperable. El backup cifrado es la única red de seguridad y no hay recordatorio de hacerlo.
- **Solución:** distinguir pérdida permanente (alias ausente, clave invalidada, tag GCM incorrecto) de indisponibilidad transitoria. La transitoria se propaga y no borra nada: la app falla ese arranque y reintenta en el siguiente. `DatabaseKeyResolver` no cambia, porque solo captura `KeyWrapException`. `KeyCipher.kt` completo:

```kotlin
package com.controlcal.app.data.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.ProviderException
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject

/**
 * Wraps and unwraps the database key. Kept behind an interface so the pure
 * key-management logic can be unit tested with an in-memory fake.
 */
interface KeyCipher {
    /** Encrypts [plain] and returns `IV || ciphertext` (GCM tag appended). */
    fun encrypt(plain: ByteArray): ByteArray

    /** Decrypts the `IV || ciphertext` blob produced by [encrypt]. */
    fun decrypt(data: ByteArray): ByteArray
}

/** The wrapped key can never be decrypted again (keystore key gone/invalidated or blob corrupt). */
class KeyWrapException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * The Keystore failed in a way that may be temporary. The wrapped key may still be valid,
 * so callers must NOT treat this as key loss and must NOT delete any data.
 */
class KeyUnavailableException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * AES-256-GCM wrapper backed by a non-exportable key held in the Android
 * Keystore. The key never leaves the Keystore and never requires user
 * authentication, so the database can be opened right at app start.
 */
class KeystoreKeyCipher @Inject constructor() : KeyCipher {

    override fun encrypt(plain: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        return iv + cipher.doFinal(plain)
    }

    override fun decrypt(data: ByteArray): ByteArray {
        if (data.size <= IV_LENGTH_BYTES) {
            throw KeyWrapException("Wrapped key blob too short")
        }
        val key = try {
            loadKey()
        } catch (e: GeneralSecurityException) {
            throw KeyUnavailableException("Keystore could not be read", e)
        } catch (e: ProviderException) {
            throw KeyUnavailableException("Keystore provider failure", e)
        } ?: throw KeyWrapException("Keystore key not found")

        return try {
            val iv = data.copyOfRange(0, IV_LENGTH_BYTES)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_LENGTH_BITS, iv))
            cipher.doFinal(data, IV_LENGTH_BYTES, data.size - IV_LENGTH_BYTES)
        } catch (e: KeyPermanentlyInvalidatedException) {
            throw KeyWrapException("Keystore key permanently invalidated", e)
        } catch (e: AEADBadTagException) {
            throw KeyWrapException("Wrapped key does not authenticate", e)
        } catch (e: GeneralSecurityException) {
            throw KeyUnavailableException("Keystore cipher failure", e)
        } catch (e: ProviderException) {
            throw KeyUnavailableException("Keystore provider failure", e)
        }
    }

    /** Returns the existing keystore key, or null if the alias does not exist. Never creates one. */
    private fun loadKey(): SecretKey? {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        return keyStore.getKey(KEY_ALIAS, null) as? SecretKey
    }

    /** Gets the keystore key, generating it on first use (encryption only). */
    private fun getOrCreateKey(): SecretKey {
        loadKey()?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(KEY_SIZE_BITS)
                .build(),
        )
        return generator.generateKey()
    }

    companion object {
        const val KEY_ALIAS = "controlcal_db_wrap_key"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val KEY_SIZE_BITS = 256
        private const val TAG_LENGTH_BITS = 128

        /** GCM default IV length: 12 bytes. */
        private const val IV_LENGTH_BYTES = 12
    }
}
```

- **Tests a añadir:** en `DatabaseKeyResolverTest`, un `KeyCipher` falso que lance `KeyUnavailableException` no debe invocar `onKeyLost` ni `keyStore.delete()`. El comportamiento real del Keystore solo se puede comprobar con un test instrumentado.
- **Relacionado:** `DataStoreWrappedKeyStore.read` hace `Base64.decode` sin proteger. Un valor corrupto lanza `IllegalArgumentException` en cada arranque. Conviene tratarlo como blob corrupto (equivalente a `KeyWrapException`).

---

### [MEDIO] Restore sin validación del contenido, lectura sin límite y DoS por iteraciones PBKDF2

- **Ubicación:**
  - `app/src/main/java/com/controlcal/app/data/backup/BackupManager.kt`, `inspectBackup` y `restoreBackup`.
  - `core/src/main/kotlin/com/controlcal/core/backup/BackupCodec.kt`, `decrypt`.
- **Problema:**
  1. El payload descifrado se inserta tal cual tras borrar todas las tablas. No se comprueba que las fechas sean parseables, que los `Double` sean finitos ni que las referencias (`productId`, `recipeId`, `savedMealId`, `supplementId`) existan. Las referencias rotas las frena la transacción si hay clave foránea; el resto no.
  2. Los datos persisten. `SupplementEntity.toDomain()` (`LocalDate.parse(startDate)`) y `SupplementIntakeEntity.toDomain()` parsean sin `try/catch`. Una fecha inválida restaurada lanza en `SupplementAlarmReceiver` y en cualquier pantalla que cargue suplementos: crash recurrente. No se han revisado uno a uno los demás consumidores de fechas persistidas.
  3. `inputStream.readBytes()` lee sin límite: un fichero enorme da OOM.
  4. `decrypt` solo exige `iterations >= 100_000`, sin tope. Un fichero con `iterations = 2_000_000_000` bloquea la CPU durante minutos, porque la cabecera se autentica después de derivar la clave.
  5. `restoreBackup` borra todo sin copia previa del estado actual.
- **Vector realista:** no es un atacante remoto (el fichero exige la contraseña del usuario), sino un backup dañado, editado o generado por una versión con un bug.
- **Solución:**

Nuevo `core/src/main/kotlin/com/controlcal/core/backup/BackupPayloadValidator.kt` (puro, norma 2):

```kotlin
package com.controlcal.core.backup

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeParseException
import kotlin.math.abs

/** Thrown when a decrypted backup parses as JSON but its content is not safe to restore. */
class InvalidBackupContentException(message: String) : BackupException(message)

/**
 * Semantic validation of a decrypted [BackupPayload]. Runs before anything touches the database,
 * so a corrupt backup can never poison persisted data.
 */
object BackupPayloadValidator {

    const val MAX_ROWS_PER_TABLE = 500_000
    const val MAX_TEXT_LENGTH = 2_000
    private const val MAX_ABS_VALUE = 1_000_000.0

    fun validate(payload: BackupPayload) {
        checkSize("products", payload.products.size)
        checkSize("dailyLogs", payload.dailyLogs.size)
        checkSize("mealEntries", payload.mealEntries.size)
        checkSize("weightEntries", payload.weightEntries.size)
        checkSize("goalProfiles", payload.goalProfiles.size)
        checkSize("savedMeals", payload.savedMeals.size)
        checkSize("savedMealItems", payload.savedMealItems.size)
        checkSize("supplements", payload.supplements.size)
        checkSize("supplementIntakes", payload.supplementIntakes.size)
        checkSize("recipes", payload.recipes.size)
        checkSize("recipeIngredients", payload.recipeIngredients.size)

        val productIds = uniqueIds("products", payload.products.map { it.id })
        val savedMealIds = uniqueIds("savedMeals", payload.savedMeals.map { it.id })
        val supplementIds = uniqueIds("supplements", payload.supplements.map { it.id })
        val recipeIds = uniqueIds("recipes", payload.recipes.map { it.id })
        uniqueIds("mealEntries", payload.mealEntries.map { it.id })
        uniqueIds("goalProfiles", payload.goalProfiles.map { it.id })

        for (p in payload.products) {
            text("product.name", p.name)
            text("product.brand", p.brand)
            text("product.barcode", p.barcode)
            finite(
                "product", p.kcal100g, p.protein100g, p.carbs100g, p.fat100g,
                p.fiber100g, p.sugars100g, p.satFat100g, p.salt100g,
                p.unitG, p.servingG, p.minG, p.maxG,
            )
        }
        for (d in payload.dailyLogs) {
            date("dailyLog.date", d.date)
            text("dailyLog.notes", d.notes)
            ensure(d.waterMl >= 0 && d.steps >= 0) { "dailyLog con valores negativos" }
        }
        for (e in payload.mealEntries) {
            date("mealEntry.date", e.date)
            text("mealEntry.meal", e.meal)
            text("mealEntry.productName", e.productName)
            finite("mealEntry", e.grams, e.kcal, e.protein, e.carbs, e.fat)
            e.productId?.let { ensure(it in productIds) { "mealEntry referencia un producto inexistente" } }
        }
        for (w in payload.weightEntries) {
            date("weightEntry.date", w.date)
            finite("weightEntry", w.weightKg)
            ensure(w.weightKg > 0.0) { "peso no positivo" }
        }
        for (g in payload.goalProfiles) {
            date("goalProfile.validFrom", g.validFrom)
            finite("goalProfile", g.kcal, g.proteinG, g.carbsG, g.fatG)
        }
        for (m in payload.savedMeals) {
            text("savedMeal.name", m.name)
        }
        for (i in payload.savedMealItems) {
            text("savedMealItem.productName", i.productName)
            finite("savedMealItem", i.grams, i.kcal, i.protein, i.carbs, i.fat)
            ensure(i.savedMealId in savedMealIds) { "savedMealItem referencia una comida inexistente" }
            i.productId?.let { ensure(it in productIds) { "savedMealItem referencia un producto inexistente" } }
        }
        for (s in payload.supplements) {
            text("supplement.name", s.name)
            text("supplement.doseUnit", s.doseUnit)
            text("supplement.notes", s.notes)
            text("supplement.times", s.times)
            date("supplement.startDate", s.startDate)
            finite("supplement", s.doseAmount)
        }
        for (i in payload.supplementIntakes) {
            date("intake.scheduledDate", i.scheduledDate)
            time("intake.scheduledTime", i.scheduledTime)
            ensure(i.supplementId in supplementIds) { "intake referencia un suplemento inexistente" }
        }
        for (r in payload.recipes) {
            text("recipe.name", r.name)
            text("recipe.notes", r.notes)
            finite("recipe", r.cookedWeightG, r.servings)
            ensure(r.productId in productIds) { "receta referencia un producto inexistente" }
        }
        for (i in payload.recipeIngredients) {
            finite("recipeIngredient", i.grams)
            ensure(i.recipeId in recipeIds) { "ingrediente referencia una receta inexistente" }
            ensure(i.productId in productIds) { "ingrediente referencia un producto inexistente" }
        }
        payload.preferences.birthDate?.let { date("preferences.birthDate", it) }
        payload.preferences.lastTdeeProposalReviewedDate?.let { date("preferences.lastTdeeProposalReviewedDate", it) }
        finite(
            "preferences",
            payload.preferences.minKcalLimit,
            payload.preferences.heightCm,
            payload.preferences.workoutKcalPerSession,
        )
    }

    private inline fun ensure(condition: Boolean, message: () -> String) {
        if (!condition) throw InvalidBackupContentException(message())
    }

    private fun checkSize(table: String, size: Int) =
        ensure(size <= MAX_ROWS_PER_TABLE) { "Demasiadas filas en $table: $size" }

    private fun uniqueIds(table: String, ids: List<Long>): Set<Long> {
        val set = ids.toHashSet()
        ensure(set.size == ids.size) { "Identificadores duplicados en $table" }
        return set
    }

    private fun text(field: String, value: String?) =
        ensure(value == null || value.length <= MAX_TEXT_LENGTH) { "Texto demasiado largo en $field" }

    private fun finite(context: String, vararg values: Double?) {
        for (v in values) {
            ensure(v == null || (v.isFinite() && abs(v) <= MAX_ABS_VALUE)) {
                "Valor numérico no válido en $context"
            }
        }
    }

    private fun date(field: String, value: String) {
        try {
            LocalDate.parse(value)
        } catch (_: DateTimeParseException) {
            throw InvalidBackupContentException("Fecha no válida en $field")
        }
    }

    private fun time(field: String, value: String) {
        try {
            LocalTime.parse(value)
        } catch (_: DateTimeParseException) {
            throw InvalidBackupContentException("Hora no válida en $field")
        }
    }
}
```

Notas sobre el validador:

- `configuredMealsJson` no se limita por longitud a propósito: es un JSON que crece con el número de comidas.
- `supplement.times` solo se limita por longitud; su contenido ya se parsea de forma tolerante en `SupplementEntity.toDomain()`.
- Antes de aplicarlo, comprobar contra un backup real que ningún texto legítimo supera `MAX_TEXT_LENGTH` (por ejemplo, notas largas).

Test en `core/src/test/kotlin/com/controlcal/core/backup/BackupPayloadValidatorTest.kt` (JUnit 4, la única dependencia de test de `:core`):

```kotlin
package com.controlcal.core.backup

import org.junit.Test

class BackupPayloadValidatorTest {

    private fun payload(
        products: List<BackupProductDto> = emptyList(),
        weights: List<BackupWeightEntryDto> = emptyList(),
        entries: List<BackupMealEntryDto> = emptyList(),
        supplements: List<BackupSupplementDto> = emptyList(),
    ) = BackupPayload(
        schemaVersion = 6,
        createdAt = 0L,
        appVersion = "1.0",
        products = products,
        weightEntries = weights,
        mealEntries = entries,
        supplements = supplements,
    )

    private fun product(id: Long, kcal: Double = 100.0) = BackupProductDto(
        id = id,
        name = "Arroz",
        kcal100g = kcal,
        protein100g = 7.0,
        carbs100g = 80.0,
        fat100g = 1.0,
        source = "MANUAL",
        createdAt = 0L,
        updatedAt = 0L,
    )

    private fun supplement(startDate: String) = BackupSupplementDto(
        id = 1,
        name = "Vitamina D",
        doseAmount = 1.0,
        doseUnit = "cápsula",
        scheduleType = "DAILY",
        startDate = startDate,
        times = "[\"08:00\",\"20:00\"]",
        createdAt = 0L,
        updatedAt = 0L,
    )

    @Test
    fun validPayloadPasses() {
        BackupPayloadValidator.validate(
            payload(
                products = listOf(product(1)),
                weights = listOf(BackupWeightEntryDto("2026-11-01", 70.5)),
                supplements = listOf(supplement("2026-11-01")),
            ),
        )
    }

    @Test(expected = InvalidBackupContentException::class)
    fun invalidWeightDateIsRejected() {
        BackupPayloadValidator.validate(payload(weights = listOf(BackupWeightEntryDto("no-es-fecha", 70.0))))
    }

    @Test(expected = InvalidBackupContentException::class)
    fun invalidSupplementStartDateIsRejected() {
        BackupPayloadValidator.validate(payload(supplements = listOf(supplement("2026-13-45"))))
    }

    @Test(expected = InvalidBackupContentException::class)
    fun nanMacroIsRejected() {
        BackupPayloadValidator.validate(payload(products = listOf(product(1, kcal = Double.NaN))))
    }

    @Test(expected = InvalidBackupContentException::class)
    fun entryPointingToMissingProductIsRejected() {
        val entry = BackupMealEntryDto(
            id = 1,
            date = "2026-11-01",
            meal = "LUNCH",
            productId = 99,
            productName = "x",
            grams = 100.0,
            kcal = 1.0,
            protein = 1.0,
            carbs = 1.0,
            fat = 1.0,
            loggedAt = 0L,
        )
        BackupPayloadValidator.validate(payload(entries = listOf(entry)))
    }

    @Test(expected = InvalidBackupContentException::class)
    fun duplicateProductIdsAreRejected() {
        BackupPayloadValidator.validate(payload(products = listOf(product(1), product(1))))
    }
}
```

El valor `"DAILY"` de `scheduleType` es un marcador: el validador no lo inspecciona, pero conviene sustituirlo por un valor real de `ScheduleType`.

En `BackupCodec.kt`, nueva constante y comprobación de rango en `decrypt`:

```kotlin
const val MAX_PBKDF2_ITERATIONS = 5_000_000
```

```kotlin
val iterations = headerBuffer.getInt()
if (iterations < 100_000 || iterations > MAX_PBKDF2_ITERATIONS) {
    throw InvalidBackupFormatException("Número de iteraciones fuera de rango: $iterations")
}
```

En `BackupManager.kt`, `inspectBackup` con lectura acotada y validación (añadir los imports `com.controlcal.core.backup.BackupPayloadValidator`, `com.controlcal.core.backup.InvalidBackupFormatException` y `java.io.ByteArrayOutputStream`, y `const val MAX_BACKUP_BYTES = 64 * 1024 * 1024` en el `companion object`):

```kotlin
suspend fun inspectBackup(password: CharArray, inputStream: InputStream): Pair<BackupSummary, BackupPayload> {
    return withContext(Dispatchers.IO) {
        val encryptedBytes = inputStream.use { readBounded(it, MAX_BACKUP_BYTES) }
        val payload = BackupCodec.decrypt(encryptedBytes, password)

        if (payload.schemaVersion > CURRENT_ROOM_SCHEMA_VERSION) {
            throw NewerSchemaVersionException(payload.schemaVersion, CURRENT_ROOM_SCHEMA_VERSION)
        }
        BackupPayloadValidator.validate(payload)

        val summary = BackupCodec.extractSummary(payload)
        Pair(summary, payload)
    }
}

private fun readBounded(input: InputStream, maxBytes: Int): ByteArray {
    val out = ByteArrayOutputStream()
    val buffer = ByteArray(8 * 1024)
    var total = 0
    while (true) {
        val read = input.read(buffer)
        if (read == -1) break
        total += read
        if (total > maxBytes) {
            throw InvalidBackupFormatException("El archivo supera el tamaño máximo permitido")
        }
        out.write(buffer, 0, read)
    }
    return out.toByteArray()
}
```

`restoreBackup` debe llamar también a `BackupPayloadValidator.validate(payload)` al principio, por si se invoca sin pasar por `inspectBackup`.

Recomendación de producto: antes de confirmar un restore, ofrecer exportar una copia del estado actual.

---

### [MEDIO] `OffClient`: URL por concatenación, cuerpo sin límite y cancelación tragada

- **Ubicación:** `app/src/main/java/com/controlcal/app/data/off/OffClient.kt`, `getProductByBarcode` (`val url = "$baseUrl/$trimmedBarcode.json?fields=$FIELDS"`) y el `catch (e: Exception)` final de ambos métodos.
- **Problema:**
  1. El barcode se interpola sin codificar ni validar. Hoy llega del escáner (solo EAN/UPC, dígitos), así que no es explotable. Pero `OffClient` es la frontera de red (norma 3), y un `/`, `?` o `#` cambiaría el path o la query. Es inconsistente con `searchProductsByName`, que sí codifica.
  2. `response.body?.string()` carga el cuerpo completo en memoria. El `callTimeout` de 5 s limita el tiempo, no el tamaño.
  3. `catch (e: Exception)` captura `CancellationException` dentro de una función `suspend`: una cancelación se convierte en `OffSearchResult.Error`.
  4. Textos de error en español hardcodeados en la capa de datos (norma 7), y `"...${e.message}"` pasa texto técnico a la UI.
- **Solución:** sustituir `getProductByBarcode` (imports nuevos: `okhttp3.HttpUrl.Companion.toHttpUrl` y `kotlin.coroutines.cancellation.CancellationException`):

```kotlin
override suspend fun getProductByBarcode(barcode: String): OffSearchResult = withContext(Dispatchers.IO) {
    val trimmedBarcode = barcode.trim()
    if (!BARCODE_REGEX.matches(trimmedBarcode)) {
        return@withContext OffSearchResult.NotFound
    }

    val url = baseUrl.toHttpUrl().newBuilder()
        .addPathSegment("$trimmedBarcode.json")
        .addQueryParameter("fields", FIELDS)
        .build()
    val request = Request.Builder()
        .url(url)
        .header("User-Agent", userAgent)
        .get()
        .build()

    try {
        okHttpClient.newCall(request).execute().use { response ->
            when (response.code) {
                200 -> {
                    val bytes = response.peekBody(MAX_BODY_BYTES + 1).bytes()
                    when {
                        bytes.isEmpty() -> OffSearchResult.NotFound
                        bytes.size > MAX_BODY_BYTES -> OffSearchResult.Error("Respuesta demasiado grande")
                        else -> mapper.parseResponse(trimmedBarcode, bytes.toString(Charsets.UTF_8))
                    }
                }
                404 -> OffSearchResult.NotFound
                else -> OffSearchResult.Error("Error HTTP ${response.code}")
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: UnknownHostException) {
        OffSearchResult.Offline
    } catch (e: ConnectException) {
        OffSearchResult.Offline
    } catch (e: NoRouteToHostException) {
        OffSearchResult.Offline
    } catch (e: SocketTimeoutException) {
        OffSearchResult.Error("Tiempo de espera agotado (5 s)", e)
    } catch (e: IOException) {
        OffSearchResult.Error("Error de comunicación con Open Food Facts", e)
    } catch (e: Exception) {
        OffSearchResult.Error("Error inesperado", e)
    }
}
```

En el `companion object`:

```kotlin
private val BARCODE_REGEX = Regex("^[0-9]{8,14}$")
private const val MAX_BODY_BYTES = 1_000_000L
```

- Aplicar lo mismo a `searchProductsByName`: `peekBody`, `catch (e: CancellationException) { throw e }` y URL con `HttpUrl.Builder` y `addQueryParameter` en lugar de `URLEncoder`.
- Comprobar antes los tests existentes que dependan del formato exacto de la URL o de los mensajes de error.
- `execute()` es bloqueante y no se cancela con la corrutina. Con `callTimeout` de 5 s es aceptable; para cancelación real, envolver `newCall` en `suspendCancellableCoroutine` con `call.cancel()`.
- La búsqueda por barcode no pasa por `OffRateLimiter` (solo la búsqueda por nombre). El PLAN solo exige el límite para la búsqueda por nombre; queda a decisión del humano.

---

### [MEDIO] Receiver de arranque exportado y receivers sin protección ante excepciones (REVISION HUMANA)

- **Ubicación:**
  - `app/src/main/AndroidManifest.xml`, `<receiver android:name=".reminder.SupplementBootReceiver" android:exported="true">`.
  - `reminder/SupplementBootReceiver.kt`, `SupplementAlarmReceiver.kt` y `SupplementActionReceiver.kt`, `onReceive`.
- **Problema:**
  - Con `exported="true"`, cualquier app instalada puede enviar un intent explícito con una de las acciones aceptadas y forzar `rescheduleAll()` repetidamente (trabajo, alarmas, batería). Impacto bajo, pero la exposición es innecesaria: los broadcasts del sistema llegan también a receivers no exportados.
  - Los `launch` en `CoroutineScope(Dispatchers.IO)` solo tienen `try/finally`. Cualquier excepción (por ejemplo, `toDomain()` con una fecha persistida inválida, o la base sin abrir) tumba el proceso en el momento de la alarma.
  - `LocalDate.parse`/`LocalTime.parse` sobre los extras no están protegidos. Hoy los extras son siempre válidos (los genera la propia app), así que esto es solo defensa en profundidad.
- **Solución:** en el manifiesto, `android:exported="false"` en `SupplementBootReceiver`. Verificar en dispositivo que los recordatorios se reprograman tras reiniciar. `SupplementBootReceiver.kt` completo:

```kotlin
package com.controlcal.app.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SupplementBootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var reminderScheduler: SupplementReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    runCatching { reminderScheduler.rescheduleAll() }
                } finally {
                    pendingResult?.finish()
                }
            }
        }
    }
}
```

En `SupplementActionReceiver.onReceive` y `SupplementAlarmReceiver.onReceive`, sustituir el parseo directo por:

```kotlin
val scheduledDate = runCatching { LocalDate.parse(scheduledDateStr) }.getOrNull() ?: return
val scheduledTime = runCatching { LocalTime.parse(scheduledTimeStr) }.getOrNull() ?: return
```

Y envolver el cuerpo de cada `launch` de forma que una excepción no llegue al manejador por defecto, manteniendo el `finally { pendingResult?.finish() }`. No registrar datos del usuario (norma 4).

---

### [BAJO] Búsqueda LIKE sin escapar comodines

- **Ubicación:** `data/db/dao/SavedMealDao.kt`, `searchByName` (llamado desde `SavedMealRepositoryImpl`), y `data/db/dao/ProductDao.kt`, `searchByName` y `search`.
- **Problema:** `%` y `_` escritos por el usuario actúan como comodines: buscar `_` o `100%` devuelve todo. No hay inyección SQL (las queries están parametrizadas); es un fallo funcional.
- **Nota:** `ProductDao.search` y `ProductRepository.search` no tienen llamadores en `src/main` (la búsqueda de productos usa `ProductSearchEngine` en memoria). Parecen código muerto en producción; confirmar antes de borrar.
- **Solución:** escapar en el repositorio y usar `ESCAPE` en el DAO. Para `SavedMealDao`:

```kotlin
@Transaction
@Query("SELECT * FROM saved_meals WHERE name LIKE '%' || :query || '%' ESCAPE '\\' COLLATE NOCASE")
suspend fun searchByName(query: String): List<SavedMealWithItemsEntity>
```

Y en `SavedMealRepositoryImpl`, antes de llamar al DAO:

```kotlin
private fun escapeLike(raw: String): String =
    raw.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
```

Aplicar lo mismo a `ProductDao.searchByName`. Añadir casos con `%` y `_` en `SavedMealDaoTest` y `ProductDaoTest`.

---

### [BAJO] Cancelación tragada en Health Connect

- **Ubicación:** `app/src/main/java/com/controlcal/app/data/health/HealthConnectManager.kt`, `hasStepsPermission` y `readStepsForDate` (`catch (_: Exception)` en funciones `suspend`).
- **Problema:** una cancelación (salir de la pantalla durante la lectura) se convierte en `null`/`false`, y el llamador la trata como «sin permiso» o «sin datos».
- **Solución:**

```kotlin
override suspend fun hasStepsPermission(): Boolean {
    return try {
        val client = getClient() ?: return false
        val granted = client.permissionController.getGrantedPermissions()
        granted.contains(HealthPermission.getReadPermission(StepsRecord::class))
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
    } catch (_: Exception) {
        false
    }
}

override suspend fun readStepsForDate(date: LocalDate): Long? {
    return try {
        val client = getClient() ?: return null
        if (!hasStepsPermission()) return null

        val zoneId = clock.zone
        val startOfDay = date.atStartOfDay(zoneId).toInstant()
        val endOfDay = date.plusDays(1).atStartOfDay(zoneId).toInstant()

        val request = AggregateRequest(
            metrics = setOf(StepsRecord.COUNT_TOTAL),
            timeRangeFilter = TimeRangeFilter.between(startOfDay, endOfDay),
        )
        val response = client.aggregate(request)
        response[StepsRecord.COUNT_TOTAL] ?: 0L
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }
}
```

---

### [BAJO] Higiene de release, CI y documentación

- **Ubicación:** `app/proguard-rules.pro`, `app/build.gradle.kts`, `README.md`; ausencia de `.github/`.
- **Problema:**
  - `-keep class com.google.mlkit.** { *; }` y `-keep class net.zetetic.** { *; }` desactivan el shrinking de esas librerías y engordan el APK.
  - `isShrinkResources` no está activado.
  - No hay `signingConfig` de release ni CI: la norma 11 depende de ejecutar los cuatro comandos a mano.
  - No hay verificación de integridad de dependencias (`gradle/verification-metadata.xml`).
  - El README afirma «military-grade encryption» y sincronización de nutrición e hidratación con Health Connect; el manifiesto solo declara `READ_STEPS`.
- **Solución:**
  - Probar a retirar los `keep` amplios y activar `isShrinkResources = true`. **No verificado:** exige probar el APK release en un dispositivo, sobre todo SQLCipher (JNI) y ML Kit.
  - Generar `verification-metadata.xml` con `./gradlew --write-verification-metadata sha256`.
  - Añadir un workflow de CI con `:core:test`, `testDebugUnitTest`, `lintDebug` y `assembleDebug`. No se fijan aquí versiones de acciones de memoria (norma 1).
  - Corregir el README.

---

## 3. Deuda Técnica y Mejoras de Arquitectura

- **Navegación.** `MainActivity` (647 líneas) usa un enum `MainDestination` y 14 ViewModels. Los handlers de «atrás» llaman imperativamente a `dailyPanelViewModel.loadDay(...)`, `pantryViewModel.loadProducts()`, etc. Eso contradice el flujo unidireccional del PLAN: las pantallas deberían observar `Flow` de los repositorios.
  - Propuesta sin dependencias nuevas: extraer un `AppNavigator` con una `sealed interface Route` que lleve sus argumentos.
  - Navigation Compose sería una dependencia nueva: pedirla antes (norma 1).
- **Ficheros enormes.** `DailyPanelScreen` (1779), `SettingsScreen` (1603), `DailyPanelViewModel` (1029), `MealDetailViewModel` (974), `SettingsViewModel` (892). Partir por secciones, en tareas separadas de los arreglos (norma 9).
- **DRY: claves de DataStore.** Nueve claves (`default_weekly_pattern`, `min_kcal_limit`, `user_sex`…) están definidas dos veces, en `BackupManager` y `UserSettingsRepositoryImpl`. Un cambio de nombre en una sola rompe el backup en silencio. Unificarlas en un objeto compartido o hacer que `BackupManager` pase por `UserSettingsRepository`.
- **Código de test en producción.** `MealEntryRepositoryImpl` declara por defecto un `UserSettingsRepository` anónimo con valores falsos. Con Hilt sobra. Eliminar el valor por defecto y pasarlo desde los tests.
- **Strings y capas.** Hay mensajes en español en `OffClient`, `OffMapper` y `BackupExceptions.kt` (este último en `:core`). Mejor devolver tipos de error y traducirlos a `UiText.StringResource` en el ViewModel.
- **Arranque.** `ControlCalApplication` abre la base en un hilo propio, pero `provideDatabase` también llama a `open()`. Si la primera inyección ocurre en el hilo principal antes de que termine ese hilo, el principal espera la derivación de clave de SQLCipher y las migraciones. **No medido.** Mitigación: exponer un estado «base lista» y mantener el splash con `setKeepOnScreenCondition`.
- **Backup.** `exportBackup` escribe directamente al `OutputStream` de SAF: un fallo a medias deja un fichero corrupto. `BackupCodec.encrypt` crea un `String` con la contraseña (`concatToString()`), lo que anula el borrado del `CharArray`. `importPasswordText` vive como `String` en el estado de UI.
- **`MealEntryRepositoryImpl.update`.** `ensureDailyLogExists` y el `update` van fuera de transacción, a diferencia de `save`.
- **Tests.**
  - `KeystoreKeyCipher` solo se prueba con fakes. Falta un test instrumentado con el Keystore real; `androidTest` solo tiene `ExampleInstrumentedTest`.
  - No hay test de red contra `OffClient` (solo de mapeo y del limitador). Como exige HTTPS, haría falta un servidor TLS de test: dependencia nueva, pedirla antes.
- **Dependencias.** No se han verificado versiones contra los repositorios; `docs/ESTADO.md` las da por comprobadas. OkHttp 4.12.0 es la última 4.x: valorar con el humano si se migra a 5.x (norma 1).

---

## 4. Hoja de Ruta (Plan de Acción)

**Fase 1 (Quick Wins, menos de 2 horas)**

- `android:exported="false"` en `SupplementBootReceiver` (REVISION HUMANA).
- Protección ante excepciones en los tres receivers.
- Tope de iteraciones PBKDF2 en `BackupCodec.decrypt`.
- `catch (e: CancellationException) { throw e }` en `OffClient` y `HealthConnectManager`.
- Barcode validado y URL con `HttpUrl.Builder`.
- Corregir las afirmaciones del README.

**Fase 2 (Estabilización y Seguridad)**

- Separar `KeyUnavailableException` de `KeyWrapException`, con test (REVISION HUMANA). Es el cambio más importante de esta auditoría.
- `BackupPayloadValidator` con tests y lectura acotada. Ofrecer copia previa antes de restaurar.
- Cuerpo máximo en `OffClient`.
- Escape de `LIKE`, con tests.
- Recordatorio de backup si hay datos y no hay copia reciente.
- CI con las cuatro verificaciones y `verification-metadata.xml`.
- Test instrumentado de Keystore.

**Fase 3 (Evolución)**

- Extraer `AppNavigator` y partir las pantallas y ViewModels grandes.
- Unificar las claves de DataStore y el contrato de backup.
- Gating de arranque hasta que la base esté lista (medir antes).
- Errores tipados sin textos en la capa de datos.
- Escritura atómica del backup exportado.
- Revisar los `keep` de R8 y `isShrinkResources` con pruebas en dispositivo.

**Módulos que merecen revisión aparte**

- `DailyPanelViewModel` (1029 líneas, concurrencia de `loadDay`).
- `Migrations.kt` con `ControlCalDatabaseMigrationTest`.
- `NutritionLabelParser`, el módulo más sensible a casos borde.
