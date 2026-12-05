package com.example.service

import com.example.data.model.Currency
import com.example.data.model.GoldPurity
import com.example.data.model.PurityPriceRow
import com.example.data.model.SilverPurity
import com.example.data.model.UnitPriceBreakdown
import com.example.data.model.WeightUnit
import com.example.data.model.WorldCountry
import com.example.data.model.WorldCountryDirectory
import com.example.data.model.WorldCountryPrice

object PriceCalculationService {

    const val TROY_OUNCE_IN_GRAMS = 31.1034768
    const val TOLA_IN_GRAMS = 11.6638038

    fun calculateGoldPurityRows(
        goldPricePerOunce: Double,
        currency: Currency,
        currencyRateToUsd: Double,
        change24hPercent: Double
    ): List<PurityPriceRow> {
        val multiplier = if (currency == Currency.USD) 1.0 else currencyRateToUsd
        val baseGramPrice = (goldPricePerOunce * multiplier) / TROY_OUNCE_IN_GRAMS

        return GoldPurity.values().map { purity ->
            val gramPrice = baseGramPrice * purity.fineness
            PurityPriceRow(
                label = purity.karat,
                fineness = purity.fineness,
                pricePerGram = gramPrice,
                pricePerTola = gramPrice * WeightUnit.TOLA.gramsMultiplier,
                pricePerOunce = gramPrice * WeightUnit.OUNCE.gramsMultiplier,
                pricePerKg = gramPrice * WeightUnit.KILOGRAM.gramsMultiplier,
                change24hPercent = change24hPercent
            )
        }
    }

    fun calculateSilverPurityRows(
        silverPricePerOunce: Double,
        currency: Currency,
        currencyRateToUsd: Double,
        change24hPercent: Double
    ): List<PurityPriceRow> {
        val multiplier = if (currency == Currency.USD) 1.0 else currencyRateToUsd
        val baseGramPrice = (silverPricePerOunce * multiplier) / TROY_OUNCE_IN_GRAMS

        return SilverPurity.values().map { purity ->
            val gramPrice = baseGramPrice * purity.fineness
            PurityPriceRow(
                label = purity.grade,
                fineness = purity.fineness,
                pricePerGram = gramPrice,
                pricePerTola = gramPrice * WeightUnit.TOLA.gramsMultiplier,
                pricePerOunce = gramPrice * WeightUnit.OUNCE.gramsMultiplier,
                pricePerKg = gramPrice * WeightUnit.KILOGRAM.gramsMultiplier,
                change24hPercent = change24hPercent
            )
        }
    }

    fun calculateGoldUnitBreakdowns(
        goldPricePerOunce: Double,
        currency: Currency,
        currencyRateToUsd: Double
    ): List<UnitPriceBreakdown> {
        val multiplier = if (currency == Currency.USD) 1.0 else currencyRateToUsd
        val baseGramPrice = (goldPricePerOunce * multiplier) / TROY_OUNCE_IN_GRAMS

        return WeightUnit.values().map { unit ->
            val grams = unit.gramsMultiplier
            UnitPriceBreakdown(
                unit = unit,
                weightGrams = grams,
                pure24kPrice = baseGramPrice * 0.999 * grams,
                pure22kPrice = baseGramPrice * 0.916 * grams,
                pure21kPrice = baseGramPrice * 0.875 * grams,
                pure18kPrice = baseGramPrice * 0.750 * grams
            )
        }
    }

    fun calculateCountryPrice(
        country: WorldCountry,
        goldPricePerOunce: Double,
        silverPricePerOunce: Double,
        fxRate: Double,
        change24hPercent: Double
    ): WorldCountryPrice {
        val effectiveRate = if (fxRate > 0.0) fxRate else country.defaultRate
        val goldGram24k = ((goldPricePerOunce * effectiveRate) / TROY_OUNCE_IN_GRAMS) * 0.999
        val goldGram22k = ((goldPricePerOunce * effectiveRate) / TROY_OUNCE_IN_GRAMS) * 0.916
        val goldGram21k = ((goldPricePerOunce * effectiveRate) / TROY_OUNCE_IN_GRAMS) * 0.875
        val goldGram18k = ((goldPricePerOunce * effectiveRate) / TROY_OUNCE_IN_GRAMS) * 0.750

        val silverGram999 = ((silverPricePerOunce * effectiveRate) / TROY_OUNCE_IN_GRAMS) * 0.999

        return WorldCountryPrice(
            country = country,
            effectiveRateToUsd = effectiveRate,
            goldGram24k = goldGram24k,
            goldGram22k = goldGram22k,
            goldGram21k = goldGram21k,
            goldGram18k = goldGram18k,
            goldTola24k = goldGram24k * TOLA_IN_GRAMS,
            goldOunce24k = goldPricePerOunce * effectiveRate,
            goldKg24k = goldGram24k * 1000.0,
            silverGram999 = silverGram999,
            silverTola999 = silverGram999 * TOLA_IN_GRAMS,
            silverOunce999 = silverPricePerOunce * effectiveRate,
            silverKg999 = silverGram999 * 1000.0,
            change24hPercent = change24hPercent
        )
    }

    fun calculateAllCountryPrices(
        countries: List<WorldCountry>,
        goldPricePerOunce: Double,
        silverPricePerOunce: Double,
        fxRatesMap: Map<String, Double>,
        change24hPercent: Double
    ): List<WorldCountryPrice> {
        return countries.map { country ->
            val rate = fxRatesMap[country.currencyCode] ?: country.defaultRate
            calculateCountryPrice(country, goldPricePerOunce, silverPricePerOunce, rate, change24hPercent)
        }
    }
}
