package com.example.engine

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.model.Camera3D
import com.example.model.ClassType
import com.example.model.FloatingDamageNumber
import com.example.model.MobInstance
import com.example.model.MobState
import com.example.model.MobType
import com.example.model.Particle3D
import com.example.data.local.entity.PetEntity
import com.example.model.PetSpecies
import com.example.model.ProjectedPoint
import com.example.model.StructureType
import com.example.model.WorldStructure
import com.example.model.ZoneType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun World3DViewport(
    camera: Camera3D,
    zone: ZoneType,
    structures: List<WorldStructure>,
    mobs: List<MobInstance>,
    floatingDamages: List<FloatingDamageNumber>,
    particles: List<Particle3D>,
    playerClass: ClassType,
    attackAnimationProgress: Float,
    isDashing: Boolean,
    activePet: PetEntity?,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val cloudAnim = remember { Animatable(0f) }
    val idleBobAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        cloudAnim.animateTo(
            targetValue = 1000f,
            animationSpec = infiniteRepeatable(
                animation = tween(60000, easing = LinearEasing)
            )
        )
    }

    LaunchedEffect(Unit) {
        idleBobAnim.animateTo(
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2400, easing = LinearEasing)
            )
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // 1. Calculate Dynamic Horizon based on Camera Pitch
        val pitchOffset = (camera.pitchDeg / 45f) * (h * 0.35f)
        val horizonY = (h * 0.5f) + pitchOffset

        // 2. Draw Cel-Shaded Skybox
        drawSkybox(w, h, horizonY, zone, camera, cloudAnim.value)

        // 3. Draw 3D Ground with Perspective Terrain Lines
        drawGround(w, h, horizonY, zone, camera)

        // 4. Collect all 3D scene elements to Depth Sort (Painter's Algorithm)
        val renderItems = mutableListOf<RenderItem>()

        // Structures
        for (struct in structures) {
            val proj = camera.project(struct.x, struct.y, struct.z, w, h)
            if (proj != null && proj.depth > 0.5f && proj.depth < 80f) {
                renderItems.add(RenderItem.StructureItem(struct, proj))
            }
        }

        // Mobs
        for (mob in mobs) {
            if (mob.state == MobState.DEAD) continue
            val proj = camera.project(mob.x, mob.y, mob.z, w, h)
            if (proj != null && proj.depth > 0.5f && proj.depth < 80f) {
                renderItems.add(RenderItem.MobItem(mob, proj))
            }
        }

        // 3D Particles
        for (part in particles) {
            val proj = camera.project(part.x, part.y, part.z, w, h)
            if (proj != null && proj.depth > 0.3f && proj.depth < 50f) {
                renderItems.add(RenderItem.ParticleItem(part, proj))
            }
        }

        // Sort far to near (depth descending)
        renderItems.sortByDescending { it.depth }

        // Render each item
        for (item in renderItems) {
            when (item) {
                is RenderItem.StructureItem -> {
                    drawStructure(item.structure, item.proj, horizonY)
                }
                is RenderItem.MobItem -> {
                    drawMob(item.mob, item.proj, textMeasurer, horizonY)
                }
                is RenderItem.ParticleItem -> {
                    drawCircle(
                        color = item.particle.color.copy(alpha = (item.particle.life).coerceIn(0f, 1f)),
                        radius = (item.particle.size * item.proj.scale).coerceIn(2f, 20f),
                        center = Offset(item.proj.screenX, item.proj.screenY)
                    )
                }
            }
        }

        // 5. Floating Damage Numbers (Screen Space / 3D projected)
        for (dmg in floatingDamages) {
            val proj = camera.project(dmg.x, dmg.y + (dmg.ageSec * 1.5f), dmg.z, w, h)
            if (proj != null && proj.depth > 0.3f) {
                val alpha = (1f - (dmg.ageSec / dmg.maxAgeSec)).coerceIn(0f, 1f)
                val fontSize = if (dmg.isCritical) 24.sp else 16.sp
                val textLayout = textMeasurer.measure(
                    text = dmg.text,
                    style = TextStyle(
                        color = dmg.color.copy(alpha = alpha),
                        fontSize = fontSize,
                        fontWeight = if (dmg.isCritical) FontWeight.ExtraBold else FontWeight.Bold
                    )
                )
                // Draw shadow
                drawText(
                    textLayoutResult = textMeasurer.measure(
                        text = dmg.text,
                        style = TextStyle(
                            color = Color.Black.copy(alpha = alpha * 0.7f),
                            fontSize = fontSize,
                            fontWeight = FontWeight.Black
                        )
                    ),
                    topLeft = Offset(proj.screenX - textLayout.size.width / 2f + 2f, proj.screenY + 2f)
                )
                drawText(
                    textLayoutResult = textLayout,
                    topLeft = Offset(proj.screenX - textLayout.size.width / 2f, proj.screenY)
                )
            }
        }

        // 6. First-Person View Companion Pet (Hovering on side in FPS view)
        if (activePet != null) {
            drawFirstPersonPet(w, h, activePet, idleBobAnim.value)
        }

        // 7. First-Person Weapons & Combat Hands Overlay (True FPS anime view)
        drawFirstPersonWeapon(w, h, playerClass, attackAnimationProgress, idleBobAnim.value)

        // 8. Anime Dash / Sonic Speed Lines
        if (isDashing) {
            drawDashSpeedLines(w, h)
        }
    }
}

private sealed class RenderItem(val depth: Float) {
    class StructureItem(val structure: WorldStructure, val proj: ProjectedPoint) : RenderItem(proj.depth)
    class MobItem(val mob: MobInstance, val proj: ProjectedPoint) : RenderItem(proj.depth)
    class ParticleItem(val particle: Particle3D, val proj: ProjectedPoint) : RenderItem(proj.depth)
}

// ---------------- Skybox Rendering ----------------
private fun DrawScope.drawSkybox(
    w: Float,
    h: Float,
    horizonY: Float,
    zone: ZoneType,
    camera: Camera3D,
    cloudOffset: Float
) {
    val skyHeight = horizonY.coerceAtLeast(0f)
    if (skyHeight <= 0f) return

    // Cel-shaded Sky gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(zone.skyColorTop, zone.skyColorBottom),
            startY = 0f,
            endY = skyHeight
        ),
        topLeft = Offset(0f, 0f),
        size = Size(w, skyHeight)
    )

    // Sun / Moon / Celestial Orb
    val sunAngle = (camera.yawDeg - 45f) % 360f
    val sunNormX = (sunAngle / 90f).coerceIn(-1.5f, 2.5f)
    val sunX = (sunNormX * w * 0.5f) + (w * 0.5f)
    val sunY = horizonY * 0.35f

    if (sunX in -100f..(w + 100f) && sunY > 0f) {
        // Sun Halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF9C4).copy(alpha = 0.85f), Color(0xFFFFD54F).copy(alpha = 0.2f), Color.Transparent),
                center = Offset(sunX, sunY),
                radius = 120f
            ),
            radius = 120f,
            center = Offset(sunX, sunY)
        )
        // Solid Sun Core
        drawCircle(
            color = Color(0xFFFFFDE7),
            radius = 35f,
            center = Offset(sunX, sunY)
        )
    }

    // Drifting Fluffy Anime Clouds
    val cloudColor = Color.White.copy(alpha = 0.55f)
    for (i in 0..4) {
        val cx = ((cloudOffset * 15f + (i * 260f) + (camera.yawDeg * 2f)) % (w + 400f)) - 200f
        val cy = (horizonY * 0.25f) + (i * 22f)
        val cw = 160f + (i * 25f)
        val ch = 45f + (i * 10f)

        drawRoundRect(
            color = cloudColor,
            topLeft = Offset(cx, cy),
            size = Size(cw, ch),
            cornerRadius = CornerRadius(25f, 25f)
        )
        drawCircle(
            color = cloudColor,
            radius = ch * 0.9f,
            center = Offset(cx + cw * 0.35f, cy + ch * 0.2f)
        )
        drawCircle(
            color = cloudColor,
            radius = ch * 0.75f,
            center = Offset(cx + cw * 0.65f, cy + ch * 0.3f)
        )
    }

    // Distant Mountain / Metropolis Silhouettes along horizon
    drawDistantHorizonPeaks(w, horizonY, zone, camera)
}

private fun DrawScope.drawDistantHorizonPeaks(
    w: Float,
    horizonY: Float,
    zone: ZoneType,
    camera: Camera3D
) {
    val peakColor = zone.skyColorBottom.copy(alpha = 0.7f)
    val path = Path().apply {
        moveTo(0f, horizonY)
        var px = 0f
        val step = 60f
        var i = 0
        while (px <= w) {
            val hMod = sin((px + camera.yawDeg * 3f) * 0.015).toFloat() * 35f
            lineTo(px, horizonY - 40f - hMod)
            px += step
            i++
        }
        lineTo(w, horizonY)
        close()
    }
    drawPath(path, color = peakColor)
}

// ---------------- Ground Rendering ----------------
private fun DrawScope.drawGround(
    w: Float,
    h: Float,
    horizonY: Float,
    zone: ZoneType,
    camera: Camera3D
) {
    val groundTop = horizonY.coerceAtLeast(0f)
    val groundHeight = h - groundTop
    if (groundHeight <= 0f) return

    // Cel-shaded ground gradient with distance fog
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                zone.skyColorBottom.copy(alpha = 0.45f), // Horizon fog blend
                zone.groundColor,
                zone.groundColor.copy(alpha = 0.9f)
            ),
            startY = groundTop,
            endY = h
        ),
        topLeft = Offset(0f, groundTop),
        size = Size(w, groundHeight)
    )

    // Perspective depth terrain lines (giving true 3D spatial velocity)
    val gridColor = Color.Black.copy(alpha = 0.08f)
    val horizonCenter = Offset(w * 0.5f + (camera.yawDeg * 2.5f % (w * 0.25f)), groundTop)

    for (step in 1..12) {
        val y = groundTop + (groundHeight * (step.toFloat() / 12f) * (step.toFloat() / 12f))
        drawLine(
            color = gridColor,
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1.5f + (step * 0.3f)
        )
    }

    // Converging radial ground rays toward horizon center
    for (ray in -6..6) {
        val bottomX = (w * 0.5f) + (ray * (w * 0.12f))
        drawLine(
            color = gridColor,
            start = Offset(bottomX, h),
            end = horizonCenter,
            strokeWidth = 1.8f
        )
    }
}

// ---------------- 3D Structures Rendering ----------------
private fun DrawScope.drawStructure(
    struct: WorldStructure,
    proj: ProjectedPoint,
    horizonY: Float
) {
    val sx = proj.screenX
    val sy = proj.screenY
    val scale = (proj.scale * struct.scale).coerceIn(0.2f, 15f)

    when (struct.type) {
        StructureType.SAKURA_TREE -> {
            // Trunk
            val trunkW = 18f * scale
            val trunkH = 85f * scale
            drawRoundRect(
                color = Color(0xFF5D4037),
                topLeft = Offset(sx - trunkW / 2f, sy - trunkH),
                size = Size(trunkW, trunkH),
                cornerRadius = CornerRadius(4f, 4f)
            )
            // Lush Pink Sakura Blossoms (Multi-tiered fluffy blobs)
            val blossomPink = Color(0xFFFF80AB)
            val blossomLight = Color(0xFFFF80AB).copy(alpha = 0.9f)
            drawCircle(color = blossomPink, radius = 55f * scale, center = Offset(sx, sy - trunkH - 30f * scale))
            drawCircle(color = blossomLight, radius = 45f * scale, center = Offset(sx - 35f * scale, sy - trunkH - 20f * scale))
            drawCircle(color = blossomLight, radius = 45f * scale, center = Offset(sx + 35f * scale, sy - trunkH - 20f * scale))
            drawCircle(color = Color(0xFFFF4081), radius = 30f * scale, center = Offset(sx, sy - trunkH - 55f * scale))
        }

        StructureType.PAGODA_SHRINE -> {
            // Multi-tiered anime pagoda roof
            val baseW = 120f * scale
            val baseH = 140f * scale
            // Foundation
            drawRect(color = Color(0xFFB71C1C), topLeft = Offset(sx - baseW * 0.4f, sy - baseH * 0.7f), size = Size(baseW * 0.8f, baseH * 0.7f))
            // Tier 1 Curved Roof
            drawCurvedRoof(sx, sy - baseH * 0.65f, baseW * 1.1f, 25f * scale, Color(0xFF212121), Color(0xFFFFD54F))
            // Tier 2 Pillars
            drawRect(color = Color(0xFFC62828), topLeft = Offset(sx - baseW * 0.25f, sy - baseH * 1.1f), size = Size(baseW * 0.5f, baseH * 0.45f))
            // Tier 2 Roof
            drawCurvedRoof(sx, sy - baseH * 1.05f, baseW * 0.85f, 20f * scale, Color(0xFF212121), Color(0xFFFFD54F))
            // Golden Spire Pinnacle
            drawCircle(color = Color(0xFFFFD54F), radius = 12f * scale, center = Offset(sx, sy - baseH * 1.25f))
        }

        StructureType.TORII_GATE -> {
            val gateW = 90f * scale
            val gateH = 110f * scale
            val poleW = 14f * scale
            val vermillion = Color(0xFFD32F2F)
            // Left & Right Pillars
            drawRect(color = vermillion, topLeft = Offset(sx - gateW / 2f, sy - gateH), size = Size(poleW, gateH))
            drawRect(color = vermillion, topLeft = Offset(sx + gateW / 2f - poleW, sy - gateH), size = Size(poleW, gateH))
            // Top lintel
            drawRoundRect(color = vermillion, topLeft = Offset(sx - gateW * 0.65f, sy - gateH - 15f * scale), size = Size(gateW * 1.3f, 18f * scale), cornerRadius = CornerRadius(6f, 6f))
            drawRect(color = Color(0xFF212121), topLeft = Offset(sx - gateW * 0.55f, sy - gateH + 15f * scale), size = Size(gateW * 1.1f, 10f * scale))
        }

        StructureType.METROPOLIS_SKYSCRAPER -> {
            val bldgW = 100f * scale
            val bldgH = 260f * scale
            // Neon glass body
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF00E5FF), Color(0xFF1A237E), Color(0xFF0D47A1))
                ),
                topLeft = Offset(sx - bldgW / 2f, sy - bldgH),
                size = Size(bldgW, bldgH)
            )
            // Neon Aether Lines
            val neonColor = Color(0xFF76FF03)
            drawLine(color = neonColor, start = Offset(sx - bldgW * 0.4f, sy - bldgH), end = Offset(sx - bldgW * 0.4f, sy), strokeWidth = 3f * scale)
            drawLine(color = Color(0xFF00E5FF), start = Offset(sx + bldgW * 0.4f, sy - bldgH), end = Offset(sx + bldgW * 0.4f, sy), strokeWidth = 3f * scale)
            // Roof Antenna
            drawLine(color = Color(0xFF00E5FF), start = Offset(sx, sy - bldgH), end = Offset(sx, sy - bldgH - 45f * scale), strokeWidth = 4f * scale)
            drawCircle(color = Color(0xFF00E5FF), radius = 10f * scale, center = Offset(sx, sy - bldgH - 45f * scale))
        }

        StructureType.SECRET_DUNGEON_PORTAL -> {
            val archW = 110f * scale
            val archH = 150f * scale
            // Dark Stone Archway
            drawRoundRect(
                color = Color(0xFF212121),
                topLeft = Offset(sx - archW / 2f, sy - archH),
                size = Size(archW, archH),
                cornerRadius = CornerRadius(25f, 25f),
                style = Stroke(width = 18f * scale)
            )
            // Swirling Void / Cosmic Portal Vortex
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFE040FB), Color(0xFF651FFF), Color(0xFF000000).copy(alpha = 0.9f))
                ),
                radius = 45f * scale,
                center = Offset(sx, sy - archH * 0.5f)
            )
            // Glowing Portal Core
            drawCircle(
                color = Color(0xFFFFFFFF),
                radius = 16f * scale,
                center = Offset(sx, sy - archH * 0.5f)
            )
        }

        StructureType.WAYPOINT_CRYSTAL -> {
            val crysW = 35f * scale
            val crysH = 75f * scale
            // Pedestal
            drawRect(color = Color(0xFF455A64), topLeft = Offset(sx - 20f * scale, sy - 30f * scale), size = Size(40f * scale, 30f * scale))
            // Floating Spinning Diamond
            val diamondPath = Path().apply {
                moveTo(sx, sy - 50f * scale - crysH)
                lineTo(sx + crysW / 2f, sy - 50f * scale - crysH / 2f)
                lineTo(sx, sy - 50f * scale)
                lineTo(sx - crysW / 2f, sy - 50f * scale - crysH / 2f)
                close()
            }
            drawPath(
                diamondPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF80D8FF), Color(0xFF00B0FF), Color(0xFF0091EA))
                )
            )
            // Starlight glow halo
            drawCircle(
                color = Color(0xFF80D8FF).copy(alpha = 0.3f),
                radius = 40f * scale,
                center = Offset(sx, sy - 50f * scale - crysH / 2f)
            )
        }

        else -> {
            // Default generic monolith/chest
            val mW = 40f * scale
            val mH = 65f * scale
            drawRoundRect(
                color = struct.color,
                topLeft = Offset(sx - mW / 2f, sy - mH),
                size = Size(mW, mH),
                cornerRadius = CornerRadius(8f, 8f)
            )
        }
    }
}

private fun DrawScope.drawCurvedRoof(
    cx: Float,
    cy: Float,
    width: Float,
    height: Float,
    color: Color,
    trimColor: Color
) {
    val path = Path().apply {
        moveTo(cx - width / 2f, cy + height)
        cubicTo(cx - width * 0.3f, cy, cx, cy - height * 0.3f, cx, cy - height * 0.3f)
        cubicTo(cx, cy - height * 0.3f, cx + width * 0.3f, cy, cx + width / 2f, cy + height)
        lineTo(cx, cy + height * 0.4f)
        close()
    }
    drawPath(path, color = color)
    drawPath(path, color = trimColor, style = Stroke(width = 3f))
}

// ---------------- 3D Anime Mobs Rendering ----------------
private fun DrawScope.drawMob(
    mob: MobInstance,
    proj: ProjectedPoint,
    textMeasurer: TextMeasurer,
    horizonY: Float
) {
    val sx = proj.screenX
    val sy = proj.screenY
    val scale = (proj.scale * mob.type.baseScale).coerceIn(0.3f, 10f)

    // Red AoE Danger Ring on Ground (Telegraph mechanic)
    if (mob.state == MobState.TELEGRAPH_AOE && mob.dangerRingRadius > 0f) {
        val ringW = mob.dangerRingRadius * proj.scale * 30f
        val ringH = ringW * 0.35f // Perspective foreshortened ellipse
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.Red.copy(alpha = 0.5f), Color.Red.copy(alpha = 0.15f), Color.Transparent)
            ),
            topLeft = Offset(sx - ringW / 2f, sy - ringH / 2f),
            size = Size(ringW, ringH)
        )
        drawOval(
            color = Color.Red,
            topLeft = Offset(sx - ringW / 2f, sy - ringH / 2f),
            size = Size(ringW, ringH),
            style = Stroke(width = 3f)
        )
    }

    // Draw Mob Visuals by Type
    when (mob.type) {
        MobType.SLIME_ROYAL -> {
            val sW = 60f * scale
            val sH = 45f * scale
            // Squishy Slime Dome
            val slimePath = Path().apply {
                moveTo(sx - sW / 2f, sy)
                cubicTo(sx - sW / 2f, sy - sH * 1.3f, sx + sW / 2f, sy - sH * 1.3f, sx + sW / 2f, sy)
                close()
            }
            drawPath(
                slimePath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF80D8FF), Color(0xFF00B0FF), Color(0xFF0091EA))
                )
            )
            // Cute Anime Eyes (◕ ‿ ◕)
            val eyeR = 4.5f * scale
            drawCircle(color = Color.Black, radius = eyeR, center = Offset(sx - 12f * scale, sy - sH * 0.45f))
            drawCircle(color = Color.White, radius = eyeR * 0.4f, center = Offset(sx - 13f * scale, sy - sH * 0.5f))
            drawCircle(color = Color.Black, radius = eyeR, center = Offset(sx + 12f * scale, sy - sH * 0.45f))
            drawCircle(color = Color.White, radius = eyeR * 0.4f, center = Offset(sx + 11f * scale, sy - sH * 0.5f))
            // Golden Mini Crown
            val crownW = 20f * scale
            drawRoundRect(color = Color(0xFFFFD54F), topLeft = Offset(sx - crownW / 2f, sy - sH * 1.25f), size = Size(crownW, 12f * scale), cornerRadius = CornerRadius(3f, 3f))
        }

        MobType.CHOCOBIT -> {
            val bW = 50f * scale
            val bH = 65f * scale
            // Yellow Plump Anime Bird Body
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF59D), Color(0xFFFFEE58), Color(0xFFFDD835))
                ),
                topLeft = Offset(sx - bW / 2f, sy - bH),
                size = Size(bW, bH)
            )
            // Orange Horn / Crest
            drawCircle(color = Color(0xFFFF7043), radius = 10f * scale, center = Offset(sx, sy - bH - 6f * scale))
            // Big Beak
            val beakPath = Path().apply {
                moveTo(sx - 10f * scale, sy - bH * 0.5f)
                lineTo(sx + 10f * scale, sy - bH * 0.5f)
                lineTo(sx, sy - bH * 0.3f)
                close()
            }
            drawPath(beakPath, color = Color(0xFFFF9800))
            // Alert Anime Eyes
            drawCircle(color = Color.Black, radius = 5f * scale, center = Offset(sx - 12f * scale, sy - bH * 0.65f))
            drawCircle(color = Color.White, radius = 2f * scale, center = Offset(sx - 13f * scale, sy - bH * 0.68f))
            drawCircle(color = Color.Black, radius = 5f * scale, center = Offset(sx + 12f * scale, sy - bH * 0.65f))
            drawCircle(color = Color.White, radius = 2f * scale, center = Offset(sx + 11f * scale, sy - bH * 0.68f))
        }

        MobType.ASTRAL_WOLF -> {
            val wW = 75f * scale
            val wH = 55f * scale
            // Ethereal Wolf Torso
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF512DA8), Color(0xFF7E57C2), Color(0xFFB388FF))
                ),
                topLeft = Offset(sx - wW / 2f, sy - wH),
                size = Size(wW, wH),
                cornerRadius = CornerRadius(16f, 16f)
            )
            // Glowing Runes on fur
            drawLine(color = Color(0xFFEA80FC), start = Offset(sx - 15f * scale, sy - wH * 0.7f), end = Offset(sx + 15f * scale, sy - wH * 0.3f), strokeWidth = 3f * scale)
            // Wolf Ears
            drawCircle(color = Color(0xFF311B92), radius = 10f * scale, center = Offset(sx - 18f * scale, sy - wH - 8f * scale))
            drawCircle(color = Color(0xFF311B92), radius = 10f * scale, center = Offset(sx + 18f * scale, sy - wH - 8f * scale))
            // Glowing neon eyes
            drawCircle(color = Color(0xFF00E5FF), radius = 4f * scale, center = Offset(sx - 10f * scale, sy - wH * 0.6f))
            drawCircle(color = Color(0xFF00E5FF), radius = 4f * scale, center = Offset(sx + 10f * scale, sy - wH * 0.6f))
        }

        MobType.EMBER_DRAKELING -> {
            val dW = 65f * scale
            val dH = 75f * scale
            // Horned Dragon Body
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFF8A65), Color(0xFFFF5722), Color(0xFFD84315))
                ),
                topLeft = Offset(sx - dW / 2f, sy - dH),
                size = Size(dW, dH)
            )
            // Dragon Wings
            val leftWing = Path().apply {
                moveTo(sx - dW * 0.4f, sy - dH * 0.6f)
                lineTo(sx - dW * 1.2f, sy - dH * 0.9f)
                lineTo(sx - dW * 0.8f, sy - dH * 0.3f)
                close()
            }
            drawPath(leftWing, color = Color(0xFFFF7043))
            val rightWing = Path().apply {
                moveTo(sx + dW * 0.4f, sy - dH * 0.6f)
                lineTo(sx + dW * 1.2f, sy - dH * 0.9f)
                lineTo(sx + dW * 0.8f, sy - dH * 0.3f)
                close()
            }
            drawPath(rightWing, color = Color(0xFFFF7043))
            // Horns
            drawCircle(color = Color(0xFFFFD54F), radius = 8f * scale, center = Offset(sx - 15f * scale, sy - dH - 6f * scale))
            drawCircle(color = Color(0xFFFFD54F), radius = 8f * scale, center = Offset(sx + 15f * scale, sy - dH - 6f * scale))
        }

        MobType.BOSS_GRAVE_TITAN, MobType.BOSS_VOID_HARBINGER, MobType.BOSS_CHRONO_AEON -> {
            // Colossal Boss Rendering
            val bW = 120f * scale
            val bH = 160f * scale
            // Massive Body Silhouette
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(mob.type.accentColor, mob.type.primaryColor, Color.Black)
                ),
                topLeft = Offset(sx - bW / 2f, sy - bH),
                size = Size(bW, bH),
                cornerRadius = CornerRadius(20f, 20f)
            )
            // Pulsing Boss Core / Eye
            drawCircle(
                color = mob.type.accentColor,
                radius = 24f * scale,
                center = Offset(sx, sy - bH * 0.6f)
            )
            drawCircle(
                color = Color.White,
                radius = 12f * scale,
                center = Offset(sx, sy - bH * 0.6f)
            )
            // Floating Titan Shoulder Pauldrons
            drawCircle(color = mob.type.primaryColor, radius = 35f * scale, center = Offset(sx - bW * 0.7f, sy - bH * 0.8f))
            drawCircle(color = mob.type.primaryColor, radius = 35f * scale, center = Offset(sx + bW * 0.7f, sy - bH * 0.8f))
        }

        else -> {
            // Default humanoid mob
            val mSize = 50f * scale
            drawCircle(color = mob.type.primaryColor, radius = mSize / 2f, center = Offset(sx, sy - mSize))
        }
    }

    // Overhead 3D Health Bar & Name Plate
    val barW = (65f * scale).coerceIn(50f, 220f)
    val barH = 7f * scale.coerceIn(1f, 2.5f)
    val barY = sy - (90f * scale)

    // Background bar
    drawRoundRect(
        color = Color(0xCC000000),
        topLeft = Offset(sx - barW / 2f - 2f, barY - 2f),
        size = Size(barW + 4f, barH + 4f),
        cornerRadius = CornerRadius(3f, 3f)
    )
    // HP fill
    val hpRatio = (mob.currentHp / mob.maxHp).coerceIn(0f, 1f)
    val hpColor = if (mob.type.isBoss) Color(0xFFFF1744) else if (hpRatio > 0.4f) Color(0xFF00E676) else Color(0xFFFF5252)
    drawRoundRect(
        color = hpColor,
        topLeft = Offset(sx - barW / 2f, barY),
        size = Size(barW * hpRatio, barH),
        cornerRadius = CornerRadius(2f, 2f)
    )

    // Name text
    val nameText = if (mob.type.isBoss) "★ BOSS: ${mob.name} ★" else "Lv.${mob.level} ${mob.name}"
    val nameLayout = textMeasurer.measure(
        text = nameText,
        style = TextStyle(
            color = if (mob.type.isBoss) Color(0xFFFFD54F) else Color.White,
            fontSize = (10f * scale.coerceIn(0.8f, 1.6f)).sp,
            fontWeight = FontWeight.Bold
        )
    )
    drawText(
        textLayoutResult = nameLayout,
        topLeft = Offset(sx - nameLayout.size.width / 2f, barY - nameLayout.size.height - 3f)
    )
}

// ---------------- First-Person View Companion Pet ----------------
private fun DrawScope.drawFirstPersonPet(
    w: Float,
    h: Float,
    pet: PetEntity,
    bobProgress: Float
) {
    val species = PetSpecies.fromId(pet.speciesId)
    val bobY = sin(bobProgress * 2f * PI).toFloat() * 12f

    // Position pet hovering on upper left or lower left of viewport
    val petX = w * 0.16f
    val petY = h * 0.42f + bobY
    val petScale = 1.0f + (pet.evolutionStage * 0.18f)

    // Glowing Aura ring around Pet
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(species.themeColor.copy(alpha = 0.75f), species.themeColor.copy(alpha = 0.2f), Color.Transparent),
            center = Offset(petX, petY),
            radius = 65f * petScale
        ),
        radius = 65f * petScale,
        center = Offset(petX, petY)
    )

    // Cute Pet Silhouette / Face
    drawCircle(
        brush = Brush.verticalGradient(
            colors = listOf(Color.White, species.themeColor)
        ),
        radius = 28f * petScale,
        center = Offset(petX, petY)
    )

    // Anime Ears & Horns
    drawCircle(color = species.themeColor, radius = 10f * petScale, center = Offset(petX - 18f * petScale, petY - 24f * petScale))
    drawCircle(color = species.themeColor, radius = 10f * petScale, center = Offset(petX + 18f * petScale, petY - 24f * petScale))

    // Cute Anime Face (◕ ‿ ◕)
    drawCircle(color = Color(0xFF212121), radius = 4f * petScale, center = Offset(petX - 8f * petScale, petY - 2f))
    drawCircle(color = Color(0xFF212121), radius = 4f * petScale, center = Offset(petX + 8f * petScale, petY - 2f))
    drawCircle(color = Color(0xFFFF4081), radius = 5f * petScale, center = Offset(petX - 15f * petScale, petY + 6f))
    drawCircle(color = Color(0xFFFF4081), radius = 5f * petScale, center = Offset(petX + 15f * petScale, petY + 6f))

    // Flapping Wings / Starlight Tails
    val wingSway = cos(bobProgress * 4f * PI).toFloat() * 15f
    val wingPath = Path().apply {
        moveTo(petX - 25f * petScale, petY)
        lineTo(petX - 55f * petScale, petY - 20f * petScale + wingSway)
        lineTo(petX - 35f * petScale, petY + 20f * petScale)
        close()
    }
    drawPath(wingPath, color = species.themeColor.copy(alpha = 0.8f))
}

// ---------------- First-Person Weapons & Combat Overlay ----------------
private fun DrawScope.drawFirstPersonWeapon(
    w: Float,
    h: Float,
    playerClass: ClassType,
    attackProgress: Float,
    bobProgress: Float
) {
    val idleBob = sin(bobProgress * 2f * PI).toFloat() * 6f

    // If attack is active (progress > 0), play weapon swing animation
    val isAttacking = attackProgress > 0f

    when (playerClass) {
        ClassType.VANGUARD -> {
            // Astral Katana in First-Person
            val baseX = w * 0.72f
            val baseY = h * 0.88f + idleBob

            if (isAttacking) {
                // High-speed slash cutting across screen!
                val slashAngle = (1f - attackProgress) * 160f - 80f
                val arcTrailPath = Path().apply {
                    moveTo(w * 0.2f, h * 0.35f)
                    cubicTo(w * 0.5f, h * 0.2f, w * 0.85f, h * 0.6f, w * 0.9f, h * 0.75f)
                }
                // Glowing Blue Starlight Slash Arc
                drawPath(
                    arcTrailPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color(0xFF00E5FF), Color(0xFFFFFFFF), Color(0xFF2979FF))
                    ),
                    style = Stroke(width = 22f * (1f - attackProgress), cap = StrokeCap.Round)
                )
            }

            // Katana Hilt and Blade in right hand
            val hiltX = baseX + (if (isAttacking) -attackProgress * 80f else 0f)
            val hiltY = baseY + (if (isAttacking) -attackProgress * 60f else 0f)
            val tipX = hiltX - (w * 0.38f)
            val tipY = hiltY - (h * 0.48f)

            // Gleaming Katana Blade
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFE1F5FE), Color(0xFF80D8FF), Color(0xFF00E5FF))
                ),
                start = Offset(hiltX, hiltY),
                end = Offset(tipX, tipY),
                strokeWidth = 14f,
                cap = StrokeCap.Round
            )
            // Golden Tsuba / Guard
            drawCircle(color = Color(0xFFFFD54F), radius = 18f, center = Offset(hiltX, hiltY))
            // Black/Gold Wrapped Hilt
            drawLine(color = Color(0xFF212121), start = Offset(hiltX, hiltY), end = Offset(hiltX + 65f, hiltY + 75f), strokeWidth = 16f, cap = StrokeCap.Round)
        }

        ClassType.MAGE -> {
            // Arcane Weaver: Floating Grimoire & Glowing Transmutation Circles
            val handX = w * 0.76f
            val handY = h * 0.82f + idleBob

            // Floating Arcane Book
            drawRoundRect(
                color = Color(0xFF311B92),
                topLeft = Offset(w * 0.2f, h * 0.75f + idleBob),
                size = Size(85f, 65f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = Color(0xFFFFD54F),
                topLeft = Offset(w * 0.2f, h * 0.75f + idleBob),
                size = Size(85f, 65f),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 3f)
            )

            // Right Hand Magic Transmutation Circle
            val circleR = if (isAttacking) 85f else 60f
            drawCircle(
                color = Color(0xFFFF5722).copy(alpha = 0.75f),
                radius = circleR,
                center = Offset(handX, handY),
                style = Stroke(width = 4f)
            )
            drawCircle(
                color = Color(0xFFFFD54F).copy(alpha = 0.9f),
                radius = circleR * 0.65f,
                center = Offset(handX, handY),
                style = Stroke(width = 2.5f)
            )
            // Glowing Fire / Celestial Orb in palm
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, Color(0xFFFFAB00), Color(0xFFFF3D00))
                ),
                radius = 32f,
                center = Offset(handX, handY)
            )

            if (isAttacking) {
                // Fireball / Laser Bolt firing toward crosshair!
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFFF5722), Color(0xFFFFEB3B), Color.White)
                    ),
                    start = Offset(handX, handY),
                    end = Offset(w * 0.5f, h * 0.5f),
                    strokeWidth = 26f * (1f - attackProgress),
                    cap = StrokeCap.Round
                )
            }
        }

        ClassType.WARRIOR -> {
            // Colossal Iron Greatsword
            val hiltX = w * 0.78f
            val hiltY = h * 0.92f + idleBob
            val tipX = hiltX - (w * 0.45f)
            val tipY = hiltY - (h * 0.55f)

            if (isAttacking) {
                // Earth slam shockwave arc
                drawLine(
                    color = Color(0xFFFFC107).copy(alpha = 1f - attackProgress),
                    start = Offset(w * 0.15f, h * 0.8f),
                    end = Offset(w * 0.85f, h * 0.8f),
                    strokeWidth = 28f * (1f - attackProgress),
                    cap = StrokeCap.Round
                )
            }

            // Massive Broad Blade
            val bladePath = Path().apply {
                moveTo(hiltX, hiltY)
                lineTo(tipX, tipY)
                lineTo(tipX + 35f, tipY - 20f)
                lineTo(hiltX + 45f, hiltY - 10f)
                close()
            }
            drawPath(
                bladePath,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF78909C), Color(0xFFCFD8DC), Color(0xFFECEFF1))
                )
            )
            drawPath(bladePath, color = Color(0xFF37474F), style = Stroke(width = 3f))
        }

        ClassType.ASSASSIN -> {
            // Dual Shadow Eclipse Daggers
            // Left Dagger
            val leftHiltX = w * 0.28f
            val leftHiltY = h * 0.85f + idleBob
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFEA80FC), Color(0xFF7C4DFF), Color(0xFF1A237E))
                ),
                start = Offset(leftHiltX, leftHiltY),
                end = Offset(leftHiltX + 110f, leftHiltY - 120f),
                strokeWidth = 9f,
                cap = StrokeCap.Round
            )
            // Right Dagger
            val rightHiltX = w * 0.72f
            val rightHiltY = h * 0.85f - idleBob
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFEA80FC), Color(0xFF7C4DFF), Color(0xFF1A237E))
                ),
                start = Offset(rightHiltX, rightHiltY),
                end = Offset(rightHiltX - 110f, rightHiltY - 120f),
                strokeWidth = 9f,
                cap = StrokeCap.Round
            )

            if (isAttacking) {
                // Dual X slash in center of screen
                drawLine(
                    color = Color(0xFFEA80FC).copy(alpha = 1f - attackProgress),
                    start = Offset(w * 0.3f, h * 0.35f),
                    end = Offset(w * 0.7f, h * 0.65f),
                    strokeWidth = 14f * (1f - attackProgress)
                )
                drawLine(
                    color = Color(0xFF00E5FF).copy(alpha = 1f - attackProgress),
                    start = Offset(w * 0.7f, h * 0.35f),
                    end = Offset(w * 0.3f, h * 0.65f),
                    strokeWidth = 14f * (1f - attackProgress)
                )
            }
        }
    }
}

// ---------------- Dash Sonic Speed Lines ----------------
private fun DrawScope.drawDashSpeedLines(w: Float, h: Float) {
    val cx = w * 0.5f
    val cy = h * 0.5f
    val speedLineColor = Color.White.copy(alpha = 0.45f)

    for (angle in 0 until 360 step 15) {
        val rad = Math.toRadians(angle.toDouble()).toFloat()
        val cosA = cos(rad)
        val sinA = sin(rad)
        val innerR = w * 0.28f
        val outerR = w * 0.65f

        drawLine(
            color = speedLineColor,
            start = Offset(cx + cosA * innerR, cy + sinA * innerR),
            end = Offset(cx + cosA * outerR, cy + sinA * outerR),
            strokeWidth = 3.5f,
            cap = StrokeCap.Round
        )
    }
}
