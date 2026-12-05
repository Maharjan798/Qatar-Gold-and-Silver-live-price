package com.example.data.model

data class WorldCountry(
    val id: String,
    val name: String,
    val flag: String,
    val currencyCode: String,
    val currencySymbol: String,
    val currencyName: String,
    val region: String,
    val defaultRate: Double, // Fallback rate per 1 USD
    val popularUnit: String = "Gram"
)

data class WorldCountryPrice(
    val country: WorldCountry,
    val effectiveRateToUsd: Double,
    val goldGram24k: Double,
    val goldGram22k: Double,
    val goldGram21k: Double,
    val goldGram18k: Double,
    val goldTola24k: Double,
    val goldOunce24k: Double,
    val goldKg24k: Double,
    val silverGram999: Double,
    val silverTola999: Double,
    val silverOunce999: Double,
    val silverKg999: Double,
    val change24hPercent: Double
)

object WorldCountryDirectory {

    const val REGION_ALL = "All Worldwide"
    const val REGION_GCC_MIDDLE_EAST = "GCC & Middle East"
    const val REGION_SOUTH_ASIA = "South Asia"
    const val REGION_ASIA_PACIFIC = "Southeast & East Asia"
    const val REGION_EUROPE = "Europe"
    const val REGION_AMERICAS = "Americas"
    const val REGION_AFRICA_OCEANIA = "Africa & Oceania"

    val regions = listOf(
        REGION_ALL,
        REGION_GCC_MIDDLE_EAST,
        REGION_SOUTH_ASIA,
        REGION_ASIA_PACIFIC,
        REGION_EUROPE,
        REGION_AMERICAS,
        REGION_AFRICA_OCEANIA
    )

    val countries: List<WorldCountry> = listOf(
        // GCC & Middle East
        WorldCountry("QA", "Qatar", "🇶🇦", "QAR", "QR", "Qatari Riyal", REGION_GCC_MIDDLE_EAST, 3.64, "Gram"),
        WorldCountry("AE", "United Arab Emirates", "🇦🇪", "AED", "AED", "UAE Dirham", REGION_GCC_MIDDLE_EAST, 3.6725, "Gram / Tola"),
        WorldCountry("SA", "Saudi Arabia", "🇸🇦", "SAR", "SR", "Saudi Riyal", REGION_GCC_MIDDLE_EAST, 3.75, "Gram"),
        WorldCountry("KW", "Kuwait", "🇰🇼", "KWD", "KD", "Kuwaiti Dinar", REGION_GCC_MIDDLE_EAST, 0.307, "Gram / Tola"),
        WorldCountry("BH", "Bahrain", "🇧🇭", "BHD", "BD", "Bahraini Dinar", REGION_GCC_MIDDLE_EAST, 0.376, "Gram"),
        WorldCountry("OM", "Oman", "🇴🇲", "OMR", "OMR", "Omani Rial", REGION_GCC_MIDDLE_EAST, 0.3845, "Gram"),
        WorldCountry("EG", "Egypt", "🇪🇬", "EGP", "E£", "Egyptian Pound", REGION_GCC_MIDDLE_EAST, 48.90, "Gram"),
        WorldCountry("TR", "Turkey", "🇹🇷", "TRY", "₺", "Turkish Lira", REGION_GCC_MIDDLE_EAST, 34.30, "Gram"),
        WorldCountry("JO", "Jordan", "🇯🇴", "JOD", "JD", "Jordanian Dinar", REGION_GCC_MIDDLE_EAST, 0.709, "Gram"),
        WorldCountry("IQ", "Iraq", "🇮🇶", "IQD", "IQD", "Iraqi Dinar", REGION_GCC_MIDDLE_EAST, 1310.0, "Mithqal"),
        WorldCountry("LB", "Lebanon", "🇱🇧", "LBP", "L£", "Lebanese Pound", REGION_GCC_MIDDLE_EAST, 89500.0, "Ounce"),
        WorldCountry("MA", "Morocco", "🇲🇦", "MAD", "DH", "Moroccan Dirham", REGION_GCC_MIDDLE_EAST, 9.85, "Gram"),
        WorldCountry("DZ", "Algeria", "🇩🇿", "DZD", "DA", "Algerian Dinar", REGION_GCC_MIDDLE_EAST, 133.5, "Gram"),
        WorldCountry("TN", "Tunisia", "🇹🇳", "TND", "DT", "Tunisian Dinar", REGION_GCC_MIDDLE_EAST, 3.12, "Gram"),

        // South Asia
        WorldCountry("IN", "India", "🇮🇳", "INR", "₹", "Indian Rupee", REGION_SOUTH_ASIA, 86.82, "Tola / 10g"),
        WorldCountry("NP", "Nepal", "🇳🇵", "NPR", "रू", "Nepalese Rupee", REGION_SOUTH_ASIA, 138.91, "Tola"),
        WorldCountry("PK", "Pakistan", "🇵🇰", "PKR", "Rs", "Pakistani Rupee", REGION_SOUTH_ASIA, 278.45, "Tola"),
        WorldCountry("BD", "Bangladesh", "🇧🇩", "BDT", "৳", "Bangladeshi Taka", REGION_SOUTH_ASIA, 120.50, "Bhori / Vori"),
        WorldCountry("LK", "Sri Lanka", "🇱🇰", "LKR", "Rs", "Sri Lankan Rupee", REGION_SOUTH_ASIA, 293.0, "Pound / Sovereign"),

        // Southeast & East Asia
        WorldCountry("SG", "Singapore", "🇸🇬", "SGD", "S$", "Singapore Dollar", REGION_ASIA_PACIFIC, 1.325, "Gram"),
        WorldCountry("MY", "Malaysia", "🇲🇾", "MYR", "RM", "Malaysian Ringgit", REGION_ASIA_PACIFIC, 4.36, "Gram"),
        WorldCountry("PH", "Philippines", "🇵🇭", "PHP", "₱", "Philippine Peso", REGION_ASIA_PACIFIC, 58.20, "Gram"),
        WorldCountry("TH", "Thailand", "🇹🇭", "THB", "฿", "Thai Baht", REGION_ASIA_PACIFIC, 33.75, "Baht (15.24g)"),
        WorldCountry("ID", "Indonesia", "🇮🇩", "IDR", "Rp", "Indonesian Rupiah", REGION_ASIA_PACIFIC, 15650.0, "Gram"),
        WorldCountry("VN", "Vietnam", "🇻🇳", "VND", "₫", "Vietnamese Dong", REGION_ASIA_PACIFIC, 25350.0, "Tael / Luong"),
        WorldCountry("JP", "Japan", "🇯🇵", "JPY", "¥", "Japanese Yen", REGION_ASIA_PACIFIC, 153.8, "Gram"),
        WorldCountry("CN", "China", "🇨🇳", "CNY", "¥", "Chinese Yuan", REGION_ASIA_PACIFIC, 7.15, "Gram"),
        WorldCountry("HK", "Hong Kong", "🇭🇰", "HKD", "HK$", "Hong Kong Dollar", REGION_ASIA_PACIFIC, 7.77, "Tael"),
        WorldCountry("TW", "Taiwan", "🇹🇼", "TWD", "NT$", "New Taiwan Dollar", REGION_ASIA_PACIFIC, 32.10, "Qian"),
        WorldCountry("KR", "South Korea", "🇰🇷", "KRW", "₩", "South Korean Won", REGION_ASIA_PACIFIC, 1385.0, "Don (3.75g)"),

        // Europe
        WorldCountry("EU", "Eurozone", "🇪🇺", "EUR", "€", "Euro", REGION_EUROPE, 0.925, "Gram / Ounce"),
        WorldCountry("GB", "United Kingdom", "🇬🇧", "GBP", "£", "British Pound", REGION_EUROPE, 0.772, "Troy Ounce"),
        WorldCountry("CH", "Switzerland", "🇨🇭", "CHF", "CHF", "Swiss Franc", REGION_EUROPE, 0.868, "Kilogram / Bar"),
        WorldCountry("DE", "Germany", "🇩🇪", "EUR", "€", "Euro (Germany)", REGION_EUROPE, 0.925, "Gram"),
        WorldCountry("FR", "France", "🇫🇷", "EUR", "€", "Euro (France)", REGION_EUROPE, 0.925, "Gram"),
        WorldCountry("IT", "Italy", "🇮🇹", "EUR", "€", "Euro (Italy)", REGION_EUROPE, 0.925, "Gram"),
        WorldCountry("ES", "Spain", "🇪🇸", "EUR", "€", "Euro (Spain)", REGION_EUROPE, 0.925, "Gram"),
        WorldCountry("NL", "Netherlands", "🇳🇱", "EUR", "€", "Euro (Netherlands)", REGION_EUROPE, 0.925, "Gram"),
        WorldCountry("BE", "Belgium", "🇧🇪", "EUR", "€", "Euro (Belgium)", REGION_EUROPE, 0.925, "Gram"),
        WorldCountry("AT", "Austria", "🇦🇹", "EUR", "€", "Euro (Austria)", REGION_EUROPE, 0.925, "Philharmonic"),
        WorldCountry("SE", "Sweden", "🇸🇪", "SEK", "kr", "Swedish Krona", REGION_EUROPE, 10.65, "Gram"),
        WorldCountry("NO", "Norway", "🇳🇴", "NOK", "kr", "Norwegian Krone", REGION_EUROPE, 11.02, "Gram"),
        WorldCountry("DK", "Denmark", "🇩🇰", "DKK", "kr", "Danish Krone", REGION_EUROPE, 6.90, "Gram"),
        WorldCountry("PL", "Poland", "🇵🇱", "PLN", "zł", "Polish Zloty", REGION_EUROPE, 4.02, "Gram"),
        WorldCountry("CZ", "Czech Republic", "🇨🇿", "CZK", "Kč", "Czech Koruna", REGION_EUROPE, 23.40, "Gram"),
        WorldCountry("HU", "Hungary", "🇭🇺", "HUF", "Ft", "Hungarian Forint", REGION_EUROPE, 375.0, "Gram"),
        WorldCountry("RO", "Romania", "🇷🇴", "RON", "lei", "Romanian Leu", REGION_EUROPE, 4.60, "Gram"),
        WorldCountry("IE", "Ireland", "🇮🇪", "EUR", "€", "Euro (Ireland)", REGION_EUROPE, 0.925, "Gram"),
        WorldCountry("PT", "Portugal", "🇵🇹", "EUR", "€", "Euro (Portugal)", REGION_EUROPE, 0.925, "Gram"),
        WorldCountry("GR", "Greece", "🇬🇷", "EUR", "€", "Euro (Greece)", REGION_EUROPE, 0.925, "Gram"),

        // Americas
        WorldCountry("US", "United States", "🇺🇸", "USD", "$", "US Dollar", REGION_AMERICAS, 1.0, "Troy Ounce"),
        WorldCountry("CA", "Canada", "🇨🇦", "CAD", "CA$", "Canadian Dollar", REGION_AMERICAS, 1.392, "Maple Leaf"),
        WorldCountry("MX", "Mexico", "🇲🇽", "MXN", "Mex$", "Mexican Peso", REGION_AMERICAS, 19.85, "Centenario"),
        WorldCountry("BR", "Brazil", "🇧🇷", "BRL", "R$", "Brazilian Real", REGION_AMERICAS, 5.75, "Gram"),
        WorldCountry("AR", "Argentina", "🇦🇷", "ARS", "$", "Argentine Peso", REGION_AMERICAS, 988.0, "Gram"),
        WorldCountry("CL", "Chile", "🇨🇱", "CLP", "$", "Chilean Peso", REGION_AMERICAS, 955.0, "Gram"),
        WorldCountry("CO", "Colombia", "🇨🇴", "COP", "$", "Colombian Peso", REGION_AMERICAS, 4350.0, "Castellano"),
        WorldCountry("PE", "Peru", "🇵🇪", "PEN", "S/", "Peruvian Sol", REGION_AMERICAS, 3.77, "Gram"),

        // Africa & Oceania
        WorldCountry("AU", "Australia", "🇦🇺", "AUD", "AU$", "Australian Dollar", REGION_AFRICA_OCEANIA, 1.524, "Kangaroo / Oz"),
        WorldCountry("NZ", "New Zealand", "🇳🇿", "NZD", "NZ$", "New Zealand Dollar", REGION_AFRICA_OCEANIA, 1.675, "Troy Ounce"),
        WorldCountry("ZA", "South Africa", "🇿🇦", "ZAR", "R", "South African Rand", REGION_AFRICA_OCEANIA, 17.65, "Krugerrand"),
        WorldCountry("NG", "Nigeria", "🇳🇬", "NGN", "₦", "Nigerian Naira", REGION_AFRICA_OCEANIA, 1660.0, "Gram"),
        WorldCountry("KE", "Kenya", "🇰🇪", "KES", "KSh", "Kenyan Shilling", REGION_AFRICA_OCEANIA, 129.2, "Gram"),
        WorldCountry("GH", "Ghana", "🇬🇭", "GHS", "GH₵", "Ghanaian Cedi", REGION_AFRICA_OCEANIA, 16.30, "Gram"),
        WorldCountry("ET", "Ethiopia", "🇪🇹", "ETB", "Br", "Ethiopian Birr", REGION_AFRICA_OCEANIA, 122.0, "Gram"),
        WorldCountry("TZ", "Tanzania", "🇹🇿", "TZS", "TSh", "Tanzanian Shilling", REGION_AFRICA_OCEANIA, 2680.0, "Gram"),
        WorldCountry("UG", "Uganda", "🇺🇬", "UGX", "USh", "Ugandan Shilling", REGION_AFRICA_OCEANIA, 3680.0, "Gram")
    )
}
