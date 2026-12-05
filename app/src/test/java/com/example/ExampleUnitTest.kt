package com.example

import com.example.data.model.Currency
import com.example.data.model.GoldPurity
import com.example.data.model.WeightUnit
import com.example.data.model.WorldCountryDirectory
import com.example.service.PriceCalculationService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testTroyOunceConversionFactor() {
        assertEquals(31.1034768, PriceCalculationService.TROY_OUNCE_IN_GRAMS, 0.0001)
        assertEquals(11.6638038, PriceCalculationService.TOLA_IN_GRAMS, 0.0001)
    }

    @Test
    fun testGoldPurityRowsCalculation() {
        val spotPricePerOunce = 3110.34768
        val rows = PriceCalculationService.calculateGoldPurityRows(
            goldPricePerOunce = spotPricePerOunce,
            currency = Currency.USD,
            currencyRateToUsd = 1.0,
            change24hPercent = 1.5
        )

        assertEquals(4, rows.size)

        val row24k = rows.first { it.label == "24K" }
        // 3110.34768 / 31.1034768 * 0.999 = 99.9 USD/gram
        assertEquals(99.9, row24k.pricePerGram, 0.01)
        assertEquals(99.9 * 11.6638038, row24k.pricePerTola, 0.1)

        val row22k = rows.first { it.label == "22K" }
        assertEquals(91.6, row22k.pricePerGram, 0.01)
    }

    @Test
    fun testWorldwideCountryPrices() {
        val qatar = WorldCountryDirectory.countries.first { it.id == "QA" }
        val price = PriceCalculationService.calculateCountryPrice(
            country = qatar,
            goldPricePerOunce = 2738.50,
            silverPricePerOunce = 31.75,
            fxRate = 3.64,
            change24hPercent = 0.5
        )

        assertTrue(price.goldGram24k > 300.0)
        assertTrue(price.goldTola24k > 3000.0)
        assertEquals("QAR", price.country.currencyCode)
        assertEquals("QR", price.country.currencySymbol)
    }

    @Test
    fun testWorldCountryDirectoryCoverage() {
        assertTrue(WorldCountryDirectory.countries.size >= 60)
        assertTrue(WorldCountryDirectory.regions.contains(WorldCountryDirectory.REGION_GCC_MIDDLE_EAST))
        assertTrue(WorldCountryDirectory.regions.contains(WorldCountryDirectory.REGION_SOUTH_ASIA))
    }
}
