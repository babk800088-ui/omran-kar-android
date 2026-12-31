package ir.omrankar.app

import ir.omrankar.app.calculation.ConcreteCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ConcreteCalculatorTest {
    @Test fun calculatesRectangularVolume() {
        val result = ConcreteCalculator.rectangularVolume(5.0, 2.0, 0.2)
        assertEquals(2.0, result.volumeCubicMeters, 0.000001)
        assertEquals("طول × عرض × ارتفاع", result.formula)
    }

    @Test fun rejectsZeroDimension() {
        assertThrows(IllegalArgumentException::class.java) {
            ConcreteCalculator.rectangularVolume(5.0, 2.0, 0.0)
        }
    }

    @Test fun rejectsNegativeDimension() {
        assertThrows(IllegalArgumentException::class.java) {
            ConcreteCalculator.rectangularVolume(-1.0, 2.0, 1.0)
        }
    }
}
