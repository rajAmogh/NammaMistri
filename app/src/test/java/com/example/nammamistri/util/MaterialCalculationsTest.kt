package com.example.nammamistri.util

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for MaterialCalculations.
 * Validates formula outputs against manual civil engineering benchmarks.
 *
 * Key constants used in the formulas:
 * - Brick with mortar: 9.4" × 4.9" × 3.4" = 156.604 cubic inches
 * - Bricks per cubic foot: 1728 / 156.604 ≈ 11.03
 * - Mortar fraction: 30% of wall volume
 * - Dry volume factor: 1.33
 * - Cement:Sand ratio: 1:6
 * - 1 cement bag (50kg) = 1.226 cft
 */
class MaterialCalculationsTest {

    @Test
    fun `calculate with 9 inch wall returns correct values`() {
        // 10ft × 10ft wall, 9" thick
        // Volume = 10 × 10 × 0.75 = 75 cft
        val result = MaterialCalculations.calculate(
            lengthFt = 10.0,
            heightFt = 10.0,
            thicknessInches = 9.0
        )

        assertEquals(100.0, result.wallAreaSqFt, 0.01)
        assertEquals(75.0, result.wallVolumeCft, 0.01)
        // Bricks: 75 * ~11.03 ≈ 828
        assertTrue("Brick count should be around 828, was ${result.brickCount}",
            result.brickCount in 800..900)
        // Cement bags should be positive and reasonable
        assertTrue("Cement bags should be around 3.5, was ${result.cementBags}",
            result.cementBags in 2.0..5.0)
        // Sand should be positive and reasonable
        assertTrue("Sand should be around 25.6 cft, was ${result.sandCft}",
            result.sandCft in 20.0..35.0)
    }

    @Test
    fun `calculate with half brick wall (4_5 inch)`() {
        // 10ft × 10ft wall, 4.5" thick
        // Volume = 10 × 10 × 0.375 = 37.5 cft
        val result = MaterialCalculations.calculate(
            lengthFt = 10.0,
            heightFt = 10.0,
            thicknessInches = 4.5
        )

        assertEquals(100.0, result.wallAreaSqFt, 0.01)
        assertEquals(37.5, result.wallVolumeCft, 0.01)
        assertTrue("Brick count should be around 414, was ${result.brickCount}",
            result.brickCount in 380..480)
    }

    @Test
    fun `calculate with 13_5 inch wall`() {
        // 10ft × 10ft wall, 13.5" thick
        // Volume = 10 × 10 × 1.125 = 112.5 cft
        val result = MaterialCalculations.calculate(
            lengthFt = 10.0,
            heightFt = 10.0,
            thicknessInches = 13.5
        )

        assertEquals(100.0, result.wallAreaSqFt, 0.01)
        assertEquals(112.5, result.wallVolumeCft, 0.01)
        assertTrue("Brick count should be around 1241, was ${result.brickCount}",
            result.brickCount in 1200..1350)
    }

    @Test
    fun `calculate with small wall`() {
        // 3ft × 3ft wall, 9" thick
        val result = MaterialCalculations.calculate(
            lengthFt = 3.0,
            heightFt = 3.0,
            thicknessInches = 9.0
        )

        assertEquals(9.0, result.wallAreaSqFt, 0.01)
        assertEquals(6.75, result.wallVolumeCft, 0.01)
        assertTrue("Brick count should be positive", result.brickCount > 0)
        assertTrue("Cement bags should be positive", result.cementBags > 0)
        assertTrue("Sand should be positive", result.sandCft > 0)
    }

    @Test
    fun `thicker wall requires proportionally more materials`() {
        val result45 = MaterialCalculations.calculate(10.0, 10.0, 4.5)
        val result9 = MaterialCalculations.calculate(10.0, 10.0, 9.0)
        val result135 = MaterialCalculations.calculate(10.0, 10.0, 13.5)

        // 9" wall should use ~2x materials of 4.5" wall
        assertTrue(result9.brickCount > result45.brickCount)
        assertTrue(result9.cementBags > result45.cementBags)
        assertTrue(result9.sandCft > result45.sandCft)

        // 13.5" wall should use ~3x materials of 4.5" wall
        assertTrue(result135.brickCount > result9.brickCount)
        assertTrue(result135.cementBags > result9.cementBags)
        assertTrue(result135.sandCft > result9.sandCft)

        // Verify proportionality (within reasonable tolerance)
        val brickRatio = result9.brickCount.toDouble() / result45.brickCount
        assertTrue("Brick ratio 9/4.5 should be ~2, was $brickRatio",
            brickRatio in 1.8..2.2)
    }

    @Test
    fun `zero dimensions return zero results`() {
        val result = MaterialCalculations.calculate(0.0, 10.0, 9.0)
        assertEquals(0.0, result.wallAreaSqFt, 0.01)
        assertEquals(0.0, result.wallVolumeCft, 0.01)
        assertEquals(0, result.brickCount)
    }
}
