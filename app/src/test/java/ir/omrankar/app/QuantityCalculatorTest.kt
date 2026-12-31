package ir.omrankar.app

import ir.omrankar.app.calculation.ConcreteCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuantityCalculatorTest {
    @Test fun rectangularConcreteVolume() {
        assertEquals(2.0, ConcreteCalculator.rectangularVolume(5.0, 2.0, 0.2).volumeCubicMeters, 0.000001)
    }

    @Test fun excavationVolume() {
        assertEquals(30.0, ConcreteCalculator.excavationVolume(5.0, 3.0, 2.0).volumeCubicMeters, 0.000001)
    }

    @Test fun netWallAreaSubtractsOpenings() {
        assertEquals(10.0, ConcreteCalculator.netWallArea(5.0, 3.0, 5.0).areaSquareMeters, 0.000001)
    }

    @Test fun rejectsOpeningsLargerThanWall() {
        assertThrows(IllegalArgumentException::class.java) {
            ConcreteCalculator.netWallArea(2.0, 2.0, 4.1)
        }
    }

    @Test fun tileWasteIsAdded() {
        assertEquals(11.0, ConcreteCalculator.tileOrderArea(10.0, 10.0).quantity, 0.000001)
    }

    @Test fun rebarWeightUsesDiameterRule() {
        assertEquals(53.3333333, ConcreteCalculator.rebarWeight(12.0, 6.0, 10.0).quantity, 0.000001)
    }

    @Test fun rejectsZeroRebarDiameter() {
        assertThrows(IllegalArgumentException::class.java) {
            ConcreteCalculator.rebarWeight(0.0, 6.0, 10.0)
        }
    }

    @Test fun paintLitersUseCoatsAndCoverage() {
        assertEquals(6.0, ConcreteCalculator.paintLiters(60.0, 2.0, 20.0).quantity, 0.000001)
    }

    @Test fun blockCountRoundsUp() {
        assertEquals(63.0, ConcreteCalculator.blockCount(5.0, 3.0, 0.0, 0.4, 0.2).quantity, 0.000001)
    }

    @Test fun plasterVolumeConvertsMillimeters() {
        assertEquals(0.3, ConcreteCalculator.plasterVolume(20.0, 15.0).quantity, 0.000001)
    }

    @Test fun rejectsNegativeDimensions() {
        assertThrows(IllegalArgumentException::class.java) {
            ConcreteCalculator.excavationVolume(1.0, -2.0, 3.0)
        }
    }
}
