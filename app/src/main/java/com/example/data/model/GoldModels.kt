package com.example.data.model

enum class MetalType(val symbol: String, val displayName: String) {
    GOLD("XAU", "Gold"),
    SILVER("XAG", "Silver")
}

enum class Currency(val code: String, val symbol: String, val displayName: String, val flag: String = "") {
    QAR("QAR", "QR", "Qatari Riyal", "🇶🇦"),
    USD("USD", "$", "US Dollar", "🇺🇸"),
    INR("INR", "₹", "Indian Rupee", "🇮🇳"),
    NPR("NPR", "रू", "Nepalese Rupee", "🇳🇵"),
    AED("AED", "AED", "UAE Dirham", "🇦🇪"),
    SAR("SAR", "SR", "Saudi Riyal", "🇸🇦"),
    KWD("KWD", "KD", "Kuwaiti Dinar", "🇰🇼"),
    BHD("BHD", "BD", "Bahraini Dinar", "🇧🇭"),
    OMR("OMR", "OMR", "Omani Rial", "🇴🇲"),
    GBP("GBP", "£", "British Pound", "🇬🇧"),
    EUR("EUR", "€", "Euro", "🇪🇺"),
    CAD("CAD", "CA$", "Canadian Dollar", "🇨🇦"),
    AUD("AUD", "AU$", "Australian Dollar", "🇦🇺"),
    PHP("PHP", "₱", "Philippine Peso", "🇵🇭"),
    PKR("PKR", "Rs", "Pakistani Rupee", "🇵🇰"),
    BDT("BDT", "৳", "Bangladeshi Taka", "🇧🇩"),
    EGP("EGP", "E£", "Egyptian Pound", "🇪🇬"),
    JPY("JPY", "¥", "Japanese Yen", "🇯🇵"),
    SGD("SGD", "S$", "Singapore Dollar", "🇸🇬"),
    MYR("MYR", "RM", "Malaysian Ringgit", "🇲🇾"),
    TRY("TRY", "₺", "Turkish Lira", "🇹🇷"),
    CHF("CHF", "CHF", "Swiss Franc", "🇨🇭"),
    ZAR("ZAR", "R", "South African Rand", "🇿🇦")
}

enum class WeightUnit(val id: String, val displayName: String, val gramsMultiplier: Double) {
    GRAM("gram", "Gram (g)", 1.0),
    TOLA("tola", "Tola (11.66g)", 11.6638038),
    OUNCE("ounce", "Troy Ounce (31.10g)", 31.1034768),
    KILOGRAM("kg", "Kilogram (kg)", 1000.0),
    SOVEREIGN("sovereign", "Sovereign / Pavan (8g)", 8.0)
}

enum class GoldPurity(val karat: String, val fineness: Double, val displayName: String) {
    K24("24K", 0.999, "24 Karat (99.9% Pure)"),
    K22("22K", 0.916, "22 Karat (91.6% Jewellery)"),
    K21("21K", 0.875, "21 Karat (87.5% Gulf Standard)"),
    K18("18K", 0.750, "18 Karat (75.0% Fine)")
}

enum class SilverPurity(val grade: String, val fineness: Double, val displayName: String) {
    FINE_999("999", 0.999, "Fine Silver (.999 Bullion)"),
    STERLING_925("925", 0.925, "Sterling Silver (.925 Jewellery)"),
    COIN_900("900", 0.900, "Coin Silver (.900 Vintage)"),
    JEWELRY_800("800", 0.800, "European Silver (.800)")
}

data class SpotQuote(
    val metal: MetalType,
    val priceUsdPerOunce: Double,
    val changeUsd: Double,
    val changePercent: Double,
    val highUsd: Double,
    val lowUsd: Double,
    val openUsd: Double,
    val timestampSeconds: Long,
    val isFallback: Boolean = false,
    val sourceName: String = "Live Market"
)

data class PurityPriceRow(
    val label: String,
    val fineness: Double,
    val pricePerGram: Double,
    val pricePerTola: Double,
    val pricePerOunce: Double,
    val pricePerKg: Double,
    val change24hPercent: Double
)

data class UnitPriceBreakdown(
    val unit: WeightUnit,
    val weightGrams: Double,
    val pure24kPrice: Double,
    val pure22kPrice: Double,
    val pure21kPrice: Double,
    val pure18kPrice: Double
)

data class MarketStatusInfo(
    val isOpen: Boolean,
    val currentSessionName: String,
    val qatarTimeFormatted: String,
    val marketNotes: String,
    val weekendNotice: Boolean
)

data class HistoricalPoint(
    val timestampSeconds: Long,
    val label: String,
    val priceUsd: Double,
    val priceQar: Double
)
