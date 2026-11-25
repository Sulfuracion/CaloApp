package com.controlcal.core.backup

import com.controlcal.core.supplement.ScheduleType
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
        scheduleType = ScheduleType.DAILY.name,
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
