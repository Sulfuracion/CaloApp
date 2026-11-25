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
                "product",
                p.kcal100g,
                p.protein100g,
                p.carbs100g,
                p.fat100g,
                p.fiber100g,
                p.sugars100g,
                p.satFat100g,
                p.salt100g,
                p.unitG,
                p.servingG,
                p.minG,
                p.maxG,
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
