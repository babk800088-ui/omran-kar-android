package ir.omrankar.app.calculation

data class CalculationResult(
    val volumeCubicMeters: Double,
    val formula: String
)

object ConcreteCalculator {
    /**
     * Calculates rectangular concrete volume.
     * All dimensions must be positive and expressed in meters.
     */
    fun rectangularVolume(lengthM: Double, widthM: Double, heightM: Double): CalculationResult {
        require(lengthM.isFinite() && widthM.isFinite() && heightM.isFinite()) {
            "ابعاد باید عدد معتبر باشند."
        }
        require(lengthM > 0.0 && widthM > 0.0 && heightM > 0.0) {
            "تمام ابعاد باید بزرگ‌تر از صفر باشند."
        }
        val volume = lengthM * widthM * heightM
        require(volume.isFinite()) { "حاصل محاسبه خارج از محدوده معتبر است." }
        return CalculationResult(volume, "طول × عرض × ارتفاع")
    }
}
