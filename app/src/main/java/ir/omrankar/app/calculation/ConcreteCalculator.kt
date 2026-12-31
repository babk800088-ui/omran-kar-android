package ir.omrankar.app.calculation

data class CalculationResult(
    val volumeCubicMeters: Double,
    val formula: String
)

data class AreaResult(
    val areaSquareMeters: Double,
    val formula: String
)

data class QuantityResult(
    val quantity: Double,
    val unit: String,
    val formula: String
)

object ConcreteCalculator {
    /** All dimensions are in meters. */
    fun rectangularVolume(lengthM: Double, widthM: Double, heightM: Double): CalculationResult {
        positiveFinite(lengthM, "طول")
        positiveFinite(widthM, "عرض")
        positiveFinite(heightM, "ارتفاع")
        val volume = lengthM * widthM * heightM
        require(volume.isFinite()) { "حاصل محاسبه خارج از محدوده معتبر است." }
        return CalculationResult(volume, "طول × عرض × ارتفاع")
    }

    /** Excavation with a rectangular plan and uniform depth; dimensions in meters. */
    fun excavationVolume(lengthM: Double, widthM: Double, depthM: Double): CalculationResult {
        val result = rectangularVolume(lengthM, widthM, depthM)
        return result.copy(formula = "طول گود × عرض گود × عمق")
    }

    /** Net wall area after subtracting door/window openings. All dimensions in meters. */
    fun netWallArea(lengthM: Double, heightM: Double, openingsAreaM2: Double = 0.0): AreaResult {
        positiveFinite(lengthM, "طول دیوار")
        positiveFinite(heightM, "ارتفاع دیوار")
        nonNegativeFinite(openingsAreaM2, "مساحت بازشوها")
        val gross = lengthM * heightM
        require(gross.isFinite()) { "حاصل محاسبه خارج از محدوده معتبر است." }
        require(openingsAreaM2 <= gross) { "مساحت بازشوها نمی‌تواند از مساحت کل دیوار بیشتر باشد." }
        return AreaResult(gross - openingsAreaM2, "طول × ارتفاع − مجموع مساحت در و پنجره")
    }

    /** Tile/ceramic order quantity with a user-selected waste percentage. */
    fun tileOrderArea(areaM2: Double, wastePercent: Double = 0.0): QuantityResult {
        positiveFinite(areaM2, "مساحت")
        nonNegativeFinite(wastePercent, "درصد پرت")
        require(wastePercent <= 100.0) { "درصد پرت نباید بیشتر از ۱۰۰ باشد." }
        val total = areaM2 * (1.0 + wastePercent / 100.0)
        require(total.isFinite()) { "حاصل محاسبه خارج از محدوده معتبر است." }
        return QuantityResult(total, "مترمربع", "مساحت خالص × (۱ + درصد پرت ÷ ۱۰۰)")
    }

    /** Approximate reinforcing steel mass using the common d²/162 kg/m rule; diameter in mm. */
    fun rebarWeight(diameterMm: Double, lengthM: Double, pieces: Double): QuantityResult {
        positiveFinite(diameterMm, "قطر میلگرد")
        positiveFinite(lengthM, "طول هر شاخه")
        positiveFinite(pieces, "تعداد")
        require(diameterMm <= 100.0) { "قطر میلگرد خارج از محدوده معمول محاسبه است." }
        require(pieces <= 1000000.0) { "تعداد واردشده بیش از حد مجاز است." }
        val kgPerMeter = diameterMm * diameterMm / 162.0
        val total = kgPerMeter * lengthM * pieces
        require(total.isFinite()) { "حاصل محاسبه خارج از محدوده معتبر است." }
        return QuantityResult(total, "کیلوگرم", "(قطر × قطر ÷ ۱۶۲) × طول هر شاخه × تعداد")
    }

    /** Paint quantity in liters based on net area, coats and product coverage (m²/L/coat). */
    fun paintLiters(areaM2: Double, coats: Double, coverageM2PerLiter: Double): QuantityResult {
        positiveFinite(areaM2, "مساحت")
        positiveFinite(coats, "تعداد دست")
        positiveFinite(coverageM2PerLiter, "پوشش هر لیتر")
        val liters = areaM2 * coats / coverageM2PerLiter
        require(liters.isFinite()) { "حاصل محاسبه خارج از محدوده معتبر است." }
        return QuantityResult(liters, "لیتر", "مساحت × تعداد دست ÷ پوشش هر لیتر")
    }

    private fun positiveFinite(value: Double, label: String) {
        require(value.isFinite() && value > 0.0) { "$label باید عددی معتبر و بزرگ‌تر از صفر باشد." }
    }

    private fun nonNegativeFinite(value: Double, label: String) {
        require(value.isFinite() && value >= 0.0) { "$label باید عددی معتبر و صفر یا مثبت باشد." }
    }
}
