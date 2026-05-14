package com.example.nammamistri.util

import kotlin.math.ceil

/**
 * Civil engineering material calculations using standard Indian construction values.
 *
 * Standard brick size: 9" × 4.5" × 3" (Indian standard modular brick)
 * Mortar thickness: 10mm (~0.4")
 * Brick with mortar: 9.4" × 4.9" × 3.4"
 * Mortar ratio: 1:6 (cement:sand)
 * 1 cement bag (50 kg) = 1.226 cubic feet
 */
object MaterialCalculations {

    // Standard Indian brick dimensions (inches)
    private const val BRICK_LENGTH = 9.0
    private const val BRICK_WIDTH = 4.5
    private const val BRICK_HEIGHT = 3.0
    private const val MORTAR_THICKNESS = 0.4 // ~10mm

    // Brick with mortar
    private const val BRICK_WITH_MORTAR_L = BRICK_LENGTH + MORTAR_THICKNESS
    private const val BRICK_WITH_MORTAR_W = BRICK_WIDTH + MORTAR_THICKNESS
    private const val BRICK_WITH_MORTAR_H = BRICK_HEIGHT + MORTAR_THICKNESS

    // Brick volume with mortar (cubic inches)
    private val BRICK_VOLUME_WITH_MORTAR =
        BRICK_WITH_MORTAR_L * BRICK_WITH_MORTAR_W * BRICK_WITH_MORTAR_H

    // 1 cubic foot = 1728 cubic inches
    private const val CUBIC_INCHES_PER_CFT = 1728.0

    // Bricks per cubic foot (theoretical)
    val BRICKS_PER_CFT = CUBIC_INCHES_PER_CFT / BRICK_VOLUME_WITH_MORTAR // ≈ 13.5

    // Mortar as fraction of wall volume (approx 30%)
    private const val MORTAR_FRACTION = 0.30

    // Dry volume factor (wet mortar → dry, 33% increase)
    private const val DRY_VOLUME_FACTOR = 1.33

    // Cement:Sand ratio (1:6 → cement is 1/7th of total)
    private const val CEMENT_RATIO = 1.0 / 7.0

    // 1 bag of cement (50kg) = 1.226 cft
    private const val CFT_PER_CEMENT_BAG = 1.226

    data class CalculationResult(
        val wallAreaSqFt: Double,
        val wallVolumeCft: Double,
        val brickCount: Int,
        val cementBags: Double,
        val sandCft: Double
    )

    /**
     * Calculate material requirements for a brick wall.
     *
     * @param lengthFt Wall length in feet
     * @param heightFt Wall height in feet
     * @param thicknessInches Wall thickness in inches (4.5 for half-brick, 9 for full, 13.5 for 1.5-brick)
     * @return CalculationResult with all computed values
     */
    fun calculate(
        lengthFt: Double,
        heightFt: Double,
        thicknessInches: Double
    ): CalculationResult {
        val wallAreaSqFt = lengthFt * heightFt
        val thicknessFt = thicknessInches / 12.0
        val wallVolumeCft = wallAreaSqFt * thicknessFt

        // Number of bricks
        val brickCount = ceil(wallVolumeCft * BRICKS_PER_CFT).toInt()

        // Mortar volume
        val wetMortarVolume = wallVolumeCft * MORTAR_FRACTION
        val dryMortarVolume = wetMortarVolume * DRY_VOLUME_FACTOR

        // Cement
        val cementVolume = dryMortarVolume * CEMENT_RATIO
        val cementBags = cementVolume / CFT_PER_CEMENT_BAG

        // Sand
        val sandCft = dryMortarVolume * (1 - CEMENT_RATIO)

        return CalculationResult(
            wallAreaSqFt = Math.round(wallAreaSqFt * 100.0) / 100.0,
            wallVolumeCft = Math.round(wallVolumeCft * 100.0) / 100.0,
            brickCount = brickCount,
            cementBags = Math.round(cementBags * 10.0) / 10.0,
            sandCft = Math.round(sandCft * 100.0) / 100.0
        )
    }
}
