package com.example.model

import androidx.compose.ui.graphics.Color
import kotlin.math.cos
import kotlin.math.sin

data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(other: Vec3) = Vec3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vec3) = Vec3(x - other.x, y - other.y, z - other.z)
    operator fun times(scale: Float) = Vec3(x * scale, y * scale, z * scale)
}

data class Camera3D(
    var x: Float = 0f,
    var y: Float = 1.6f, // Player eye height
    var z: Float = 0f,
    var yawDeg: Float = 0f,   // Horizontal angle in degrees (0 = looking North along +Z)
    var pitchDeg: Float = 0f  // Vertical angle (-45° looking down to +45° looking up)
) {
    // Project world coordinates (wx, wy, wz) into camera space, then screen coordinates
    fun project(
        wx: Float,
        wy: Float,
        wz: Float,
        screenWidth: Float,
        screenHeight: Float,
        fovDeg: Float = 75f
    ): ProjectedPoint? {
        // Translate relative to camera
        val dx = wx - x
        val dy = wy - y
        val dz = wz - z

        // Rotate by yaw (horizontal)
        val yawRad = Math.toRadians(yawDeg.toDouble()).toFloat()
        val cosY = cos(yawRad)
        val sinY = sin(yawRad)

        // Camera forward is along +Z rotated by yaw
        val camX = dx * cosY - dz * sinY
        val camZ = dx * sinY + dz * cosY

        // Must be in front of camera
        if (camZ <= 0.3f) return null

        // Rotate by pitch (vertical)
        val pitchRad = Math.toRadians(pitchDeg.toDouble()).toFloat()
        val cosP = cos(pitchRad)
        val sinP = sin(pitchRad)

        val camY = dy * cosP - camZ * sinP
        val depthZ = dy * sinP + camZ * cosP

        if (depthZ <= 0.3f) return null

        // Perspective division
        val fovRad = Math.toRadians(fovDeg.toDouble()).toFloat()
        val f = 1f / kotlin.math.tan(fovRad / 2f)

        val projX = (camX / depthZ) * f * (screenHeight / screenWidth)
        val projY = (camY / depthZ) * f

        // Screen mapping
        val sx = (projX + 1f) * 0.5f * screenWidth
        val sy = (1f - projY) * 0.5f * screenHeight
        val scale = (f / depthZ) * (screenHeight / 700f)

        return ProjectedPoint(sx, sy, scale, depthZ)
    }
}

data class ProjectedPoint(
    val screenX: Float,
    val screenY: Float,
    val scale: Float,
    val depth: Float
)

enum class StructureType {
    PAGODA_SHRINE,
    TORII_GATE,
    SAKURA_TREE,
    METROPOLIS_SKYSCRAPER,
    AETHER_SPIRE,
    SECRET_DUNGEON_PORTAL,
    ANCIENT_MONOLITH,
    WAYPOINT_CRYSTAL,
    TRAINING_DUMMY,
    TREASURE_CHEST
}

data class WorldStructure(
    val id: String,
    val type: StructureType,
    val name: String,
    val x: Float,
    val y: Float = 0f,
    val z: Float,
    val scale: Float = 1.0f,
    val color: Color = Color.White,
    val interactPrompt: String? = null
)

data class FloatingDamageNumber(
    val id: Long,
    val text: String,
    val x: Float,
    val y: Float,
    val z: Float,
    val color: Color,
    val isCritical: Boolean = false,
    var ageSec: Float = 0f,
    val maxAgeSec: Float = 1.2f
)

data class Particle3D(
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    val color: Color,
    val size: Float,
    var life: Float = 1.0f,
    val decayRate: Float = 0.5f
)
