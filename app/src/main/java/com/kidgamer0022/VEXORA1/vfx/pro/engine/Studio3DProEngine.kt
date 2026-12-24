package com.kidgamer0022.VEXORA1.vfx.pro.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import com.kidgamer0022.VEXORA1.vfx.pro.model.Bone3DNode
import com.kidgamer0022.VEXORA1.vfx.pro.model.CameraDof3DConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.EnvironmentMap3DConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.Face3D
import com.kidgamer0022.VEXORA1.vfx.pro.model.Keyframe3DEntry
import com.kidgamer0022.VEXORA1.vfx.pro.model.LodSystem3DConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.Mesh3DData
import com.kidgamer0022.VEXORA1.vfx.pro.model.Model3DConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.Vec3
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

// ────────────────────────── PROCEDURAL 3D MODELING ──────────────────────────

enum class ProceduralModelType(val label: String) {
    PARAMETRIC_GEAR("Gear"),
    SPIRAL_HELIX("Spiral Helix"),
    WAVE_TERRAIN("Wave Terrain"),
    CRYSTAL_CLUSTER("Crystal Cluster"),
    TWISTED_COLUMN("Twisted Column"),
    ORGANIC_BLOB("Organic Blob")
}

object ProceduralModeler3D {
    fun buildMesh(
        type: ProceduralModelType,
        complexity: Float = 0.5f, // 0..1
        twistOrWave: Float = 0.5f, // 0..1
        extrusion: Float = 0.45f
    ): Mesh3DData {
        val raw = when (type) {
            ProceduralModelType.PARAMETRIC_GEAR -> {
                val teeth = (6 + (complexity * 12).toInt()).coerceIn(6, 20)
                val innerR = 0.35f + (1f - twistOrWave) * 0.2f
                val outerR = 0.78f
                val tipR = outerR + 0.18f
                val hz = (0.12f + extrusion * 0.32f).coerceIn(0.08f, 0.55f)
                val verts = ArrayList<Vec3>()
                val faces = ArrayList<Face3D>()
                val steps = teeth * 4
                for (i in 0 until steps) {
                    val a = (i.toFloat() / steps) * (2f * PI.toFloat())
                    val r = if (i % 4 in 1..2) tipR else outerR
                    verts.add(Vec3(cos(a) * r, sin(a) * r, -hz))
                    verts.add(Vec3(cos(a) * r, sin(a) * r, hz))
                    verts.add(Vec3(cos(a) * innerR, sin(a) * innerR, -hz))
                    verts.add(Vec3(cos(a) * innerR, sin(a) * innerR, hz))
                }
                for (i in 0 until steps) {
                    val n = (i + 1) % steps
                    val b0 = i * 4
                    val b1 = n * 4
                    // Outer wall
                    faces.add(Face3D(b0, b1, b1 + 1))
                    faces.add(Face3D(b0, b1 + 1, b0 + 1))
                    // Front face
                    faces.add(Face3D(b0, b0 + 2, b1 + 2))
                    faces.add(Face3D(b0, b1 + 2, b1))
                    // Back face
                    faces.add(Face3D(b0 + 1, b1 + 1, b1 + 3))
                    faces.add(Face3D(b0 + 1, b1 + 3, b0 + 3))
                    // Inner hole wall
                    faces.add(Face3D(b0 + 2, b0 + 3, b1 + 3))
                    faces.add(Face3D(b0 + 2, b1 + 3, b1 + 2))
                }
                Mesh3DData(verts, faces, "Proc Gear ($teeth T)")
            }

            ProceduralModelType.SPIRAL_HELIX -> {
                val turns = 1.5f + twistOrWave * 2.5f
                val segs = (28 + (complexity * 44).toInt()).coerceIn(28, 72)
                val sides = 6
                val rMaj = 0.55f
                val rMin = 0.12f + extrusion * 0.12f
                val verts = ArrayList<Vec3>()
                val faces = ArrayList<Face3D>()
                for (i in 0..segs) {
                    val u = i.toFloat() / segs
                    val theta = u * turns * 2f * PI.toFloat()
                    val cx = cos(theta) * rMaj
                    val cy = (u - 0.5f) * 1.45f
                    val cz = sin(theta) * rMaj
                    for (j in 0 until sides) {
                        val phi = (j.toFloat() / sides) * 2f * PI.toFloat()
                        val nx = cos(theta) * cos(phi)
                        val ny = sin(phi)
                        val nz = sin(theta) * cos(phi)
                        verts.add(Vec3(cx + nx * rMin, cy + ny * rMin, cz + nz * rMin))
                    }
                }
                for (i in 0 until segs) {
                    for (j in 0 until sides) {
                        val jn = (j + 1) % sides
                        val a = i * sides + j
                        val b = (i + 1) * sides + j
                        val c = (i + 1) * sides + jn
                        val d = i * sides + jn
                        faces.add(Face3D(a, b, c))
                        faces.add(Face3D(a, c, d))
                    }
                }
                Mesh3DData(verts, faces, "Proc Helix")
            }

            ProceduralModelType.WAVE_TERRAIN -> {
                val grid = (8 + (complexity * 10).toInt()).coerceIn(8, 18)
                val freq = 2.0f + twistOrWave * 5.0f
                val amp = 0.16f + extrusion * 0.40f
                val verts = ArrayList<Vec3>()
                val faces = ArrayList<Face3D>()
                for (iz in 0..grid) {
                    val vz = (iz.toFloat() / grid - 0.5f) * 1.6f
                    for (ix in 0..grid) {
                        val vx = (ix.toFloat() / grid - 0.5f) * 1.6f
                        val h = (sin(vx * freq) * cos(vz * freq) + 0.35f * sin((vx + vz) * freq * 1.6f)) * amp
                        verts.add(Vec3(vx, h, vz))
                    }
                }
                val stride = grid + 1
                for (iz in 0 until grid) {
                    for (ix in 0 until grid) {
                        val a = iz * stride + ix
                        val b = a + 1
                        val c = a + stride + 1
                        val d = a + stride
                        faces.add(Face3D(a, b, c))
                        faces.add(Face3D(a, c, d))
                    }
                }
                Mesh3DData(verts, faces, "Proc Terrain")
            }

            ProceduralModelType.CRYSTAL_CLUSTER -> {
                val spires = (4 + (complexity * 6).toInt()).coerceIn(4, 10)
                val verts = ArrayList<Vec3>()
                val faces = ArrayList<Face3D>()
                for (s in 0 until spires) {
                    val ang = (s.toFloat() / spires) * 2f * PI.toFloat()
                    val dist = if (s == 0) 0f else 0.25f + (s % 3) * 0.14f
                    val tilt = if (s == 0) 0f else 0.25f + twistOrWave * 0.4f
                    val height = (if (s == 0) 1.05f else 0.55f + (s % 3) * 0.22f) * (0.7f + extrusion * 0.6f)
                    val radius = if (s == 0) 0.24f else 0.14f + (s % 2) * 0.05f
                    val base = verts.size
                    val ox = cos(ang) * dist
                    val oz = sin(ang) * dist
                    val tx = ox + cos(ang) * sin(tilt) * height
                    val ty = -height * cos(tilt)
                    val tz = oz + sin(ang) * sin(tilt) * height
                    verts.add(Vec3(tx, ty, tz))
                    val sides = 6
                    for (j in 0 until sides) {
                        val phi = (j.toFloat() / sides) * 2f * PI.toFloat()
                        verts.add(Vec3(ox + cos(phi) * radius, 0.35f, oz + sin(phi) * radius))
                    }
                    verts.add(Vec3(ox, 0.35f, oz))
                    val centerIdx = base + 1 + sides
                    for (j in 0 until sides) {
                        val jn = (j + 1) % sides
                        faces.add(Face3D(base, base + 1 + j, base + 1 + jn))
                        faces.add(Face3D(centerIdx, base + 1 + jn, base + 1 + j))
                    }
                }
                Mesh3DData(verts, faces, "Proc Crystals")
            }

            ProceduralModelType.TWISTED_COLUMN -> {
                val rings = (10 + (complexity * 14).toInt()).coerceIn(10, 24)
                val sides = 6
                val twistTotal = twistOrWave * 2f * PI.toFloat()
                val verts = ArrayList<Vec3>()
                val faces = ArrayList<Face3D>()
                for (r in 0..rings) {
                    val u = r.toFloat() / rings
                    val y = (u - 0.5f) * 1.5f
                    val scale = 0.48f + 0.16f * sin(u * PI.toFloat()) * extrusion
                    val twist = u * twistTotal
                    for (j in 0 until sides) {
                        val a = twist + (j.toFloat() / sides) * 2f * PI.toFloat()
                        verts.add(Vec3(cos(a) * scale, y, sin(a) * scale))
                    }
                }
                for (r in 0 until rings) {
                    for (j in 0 until sides) {
                        val jn = (j + 1) % sides
                        val a = r * sides + j
                        val b = a + 1 - if (j == sides - 1) sides else 0
                        val c = (r + 1) * sides + jn
                        val d = (r + 1) * sides + j
                        faces.add(Face3D(a, b, c))
                        faces.add(Face3D(a, c, d))
                    }
                }
                Mesh3DData(verts, faces, "Proc Column")
            }

            ProceduralModelType.ORGANIC_BLOB -> {
                val stacks = (8 + (complexity * 8).toInt()).coerceIn(8, 16)
                val slices = (12 + (complexity * 12).toInt()).coerceIn(12, 24)
                val freq = 2f + twistOrWave * 4f
                val bump = 0.10f + extrusion * 0.25f
                val verts = ArrayList<Vec3>()
                val faces = ArrayList<Face3D>()
                for (i in 0..stacks) {
                    val v = i.toFloat() / stacks
                    val phi = v * PI.toFloat()
                    for (j in 0 until slices) {
                        val u = j.toFloat() / slices
                        val theta = u * 2f * PI.toFloat()
                        val disp = 1f + bump * sin(phi * freq) * cos(theta * freq)
                        val r = 0.7f * disp
                        verts.add(Vec3(r * sin(phi) * cos(theta), r * cos(phi), r * sin(phi) * sin(theta)))
                    }
                }
                for (i in 0 until stacks) {
                    for (j in 0 until slices) {
                        val jn = (j + 1) % slices
                        val a = i * slices + j
                        val b = (i + 1) * slices + j
                        val c = (i + 1) * slices + jn
                        val d = i * slices + jn
                        faces.add(Face3D(a, b, c))
                        faces.add(Face3D(a, c, d))
                    }
                }
                Mesh3DData(verts, faces, "Proc Blob")
            }
        }
        return Mesh3DParser.normalizeMesh(raw)
    }
}

// ────────────────────────── 3D PARTICLE EDITOR & SIMULATION ──────────────────────────

enum class ParticlePreset3D(val label: String, val colorHex: Long, val gravity: Float, val speed: Float) {
    NONE("Off", 0x00000000L, 0f, 0f),
    FIRE("Fire", 0xFFFF6D00L, -1.2f, 1.1f),
    SMOKE("Smoke", 0xFFB0BEC5L, -0.45f, 0.55f),
    SPARKS("Sparks", 0xFFFFEA00L, 1.8f, 1.6f),
    STARS("Stars", 0xFF7BE8FFL, -0.15f, 0.65f),
    SNOW("Snow", 0xFFE3F2FDL, 0.65f, 0.35f),
    MAGIC_DUST("Magic Dust", 0xFFD500F9L, -0.35f, 0.85f)
}

data class ParticleConfig3D(
    val preset: ParticlePreset3D = ParticlePreset3D.NONE,
    val count: Int = 42,
    val spread: Float = 0.85f,
    val sizePx: Float = 6f,
    val speedMultiplier: Float = 1.0f,
    val colorHex: Long = 0xFFFF6D00L
)

data class SimulatedParticle3D(
    val x: Float,
    val y: Float,
    val alpha: Float,
    val radius: Float
)

object ParticleSimulator3D {
    fun sample(config: ParticleConfig3D, timeSec: Float): List<SimulatedParticle3D> {
        if (config.preset == ParticlePreset3D.NONE || config.count <= 0) return emptyList()
        val n = config.count.coerceIn(6, 120)
        val out = ArrayList<SimulatedParticle3D>(n)
        for (i in 0 until n) {
            val seed = (i * 2654435761L and 0xFFFF).toFloat() / 65535f
            val seed2 = ((i * 1597334677L + 1337L) and 0xFFFF).toFloat() / 65535f
            val life = 1.2f + seed * 1.4f
            val age = ((timeSec * config.speedMultiplier.coerceIn(0.2f, 3f) + seed2 * life) % life) / life
            val angle = (seed * 2f * PI.toFloat())
            val vx = cos(angle) * config.preset.speed * config.spread * (0.4f + seed2 * 0.8f)
            val vy0 = if (config.preset == ParticlePreset3D.SNOW) 0.15f else -0.4f - seed * 0.7f
            val x = vx * age
            val y = vy0 * age + 0.5f * config.preset.gravity * age * age
            val alpha = ((1f - age) * (if (age < 0.12f) age / 0.12f else 1f)).coerceIn(0f, 1f)
            val radius = (config.sizePx * (1f - age * 0.55f)).coerceAtLeast(1.5f)
            out.add(SimulatedParticle3D(x = x, y = y, alpha = alpha, radius = radius))
        }
        return out
    }
}

// ────────────────────────── 3D PHYSICS SIMULATION ──────────────────────────

data class PhysicsConfig3D(
    val gravity: Float = 9.8f,
    val bounceRestitution: Float = 0.62f,
    val floorY: Float = 0.9f,
    val initialVelocityY: Float = -2.2f,
    val horizontalDriftX: Float = 0.35f,
    val spinVelocityDeg: Float = 110f,
    val durationMs: Long = 3500L
)

object PhysicsSimulator3D {
    fun bakeBounceKeyframes(
        base: Model3DConfig,
        physics: PhysicsConfig3D,
        steps: Int = 24
    ): List<Keyframe3DEntry> {
        val dt = (physics.durationMs.coerceAtLeast(600L) / 1000f) / steps.coerceAtLeast(6)
        var x = base.posX
        var y = base.posY
        var vy = physics.initialVelocityY
        var yaw = base.rotationY
        val result = ArrayList<Keyframe3DEntry>(steps + 1)

        for (i in 0..steps) {
            val timeMs = ((i.toFloat() / steps) * physics.durationMs).toLong()
            result.add(
                Keyframe3DEntry(
                    timeMs = timeMs,
                    posX = x.coerceIn(-2.5f, 2.5f),
                    posY = y.coerceIn(-2.5f, 2.5f),
                    depthZ = base.depthZ,
                    rotationX = base.rotationX,
                    rotationY = yaw,
                    rotationZ = base.rotationZ,
                    modelScale = base.modelScale,
                    scaleX = base.scaleX,
                    scaleY = base.scaleY,
                    scaleZ = base.scaleZ,
                    easingLabel = "Linear"
                )
            )
            vy += physics.gravity * dt
            y += vy * dt
            x += physics.horizontalDriftX * dt
            yaw += physics.spinVelocityDeg * dt
            if (y > physics.floorY) {
                y = physics.floorY
                vy = -abs(vy) * physics.bounceRestitution.coerceIn(0f, 0.95f)
            }
        }
        return result
    }
}

// ────────────────────────── 3D SKELETAL RIGGING & 2-BONE IK ──────────────────────────

enum class RigPreset3D(val label: String) {
    NONE("No Rig"),
    BIPED_ARM("Biped Arm (IK)"),
    MECH_LIMB("Mech Limb (IK)"),
    SPINE_TAIL("Spine / Tail")
}

data class TwoBoneIkSolution(
    val shoulderAngleRad: Float,
    val elbowAngleRad: Float,
    val elbowX: Float,
    val elbowY: Float,
    val endX: Float,
    val endY: Float
)

object SkeletalIkSolver3D {
    /**
     * Exact Law-of-Cosines analytic 2-bone inverse kinematics solver.
     */
    fun solveTwoBoneIk(
        targetX: Float,
        targetY: Float,
        bone1Len: Float = 0.55f,
        bone2Len: Float = 0.50f,
        bendDir: Float = 1f
    ): TwoBoneIkSolution {
        val l1 = bone1Len.coerceAtLeast(0.05f)
        val l2 = bone2Len.coerceAtLeast(0.05f)
        val maxReach = (l1 + l2) * 0.995f
        val minReach = abs(l1 - l2) + 0.01f
        val distRaw = sqrt(targetX * targetX + targetY * targetY).coerceAtLeast(1e-4f)
        val dist = distRaw.coerceIn(minReach, maxReach)

        val cosElbow = ((l1 * l1 + l2 * l2 - dist * dist) / (2f * l1 * l2)).coerceIn(-1f, 1f)
        val elbowInterior = acos(cosElbow)
        val cosShoulder = ((dist * dist + l1 * l1 - l2 * l2) / (2f * dist * l1)).coerceIn(-1f, 1f)
        val baseAngle = atan2(targetY, targetX)
        val shoulderAngle = baseAngle + bendDir * acos(cosShoulder)

        val elbowX = cos(shoulderAngle) * l1
        val elbowY = sin(shoulderAngle) * l1
        val elbowWorldAngle = shoulderAngle - bendDir * (PI.toFloat() - elbowInterior)
        val endX = elbowX + cos(elbowWorldAngle) * l2
        val endY = elbowY + sin(elbowWorldAngle) * l2

        return TwoBoneIkSolution(
            shoulderAngleRad = shoulderAngle,
            elbowAngleRad = elbowWorldAngle,
            elbowX = elbowX,
            elbowY = elbowY,
            endX = endX,
            endY = endY
        )
    }
}

// ────────────────────────── ENVIRONMENT, VOLUMETRICS, DECALS, PASSES & CONSTRAINTS ──────────────────────────

enum class EnvironmentPreset3D(val label: String, val topHex: Long, val bottomHex: Long) {
    STUDIO_DARK("Studio Dark", 0xFF141822L, 0xFF07090DL),
    CYBER_HORIZON("Cyber Horizon", 0xFF1B1040L, 0xFF082D42L),
    SUNSET_DUSK("Sunset Dusk", 0xFF3E1C3CL, 0xFFFF8F5AL),
    CLEAN_WHITE("Cyclorama White", 0xFFF4F6FAL, 0xFFD9DEE8L),
    VOID_BLACK("Void Black", 0xFF000000L, 0xFF000000L)
}

enum class RenderPass3D(val label: String) {
    BEAUTY("Beauty"),
    DEPTH("Depth Pass"),
    NORMAL("Normal Pass"),
    LIGHTING("Lighting Pass"),
    MASK("Alpha Mask")
}

enum class ConstraintType3D(val label: String) {
    NONE("None"),
    FOLLOW_PARENT("Follow Parent"),
    LOOK_AT("Look At Target"),
    KEEP_DISTANCE("Orbit Distance"),
    MIRROR_X("Mirror Across X")
}

data class Studio3DProSettings(
    val environment: EnvironmentPreset3D = EnvironmentPreset3D.STUDIO_DARK,
    val showGridFloor: Boolean = true,
    val fogDensity: Float = 0.2f,
    val volumetricLightIntensity: Float = 0.35f,
    val volumetricLightColorHex: Long = 0xFF7BE8FFL,
    val volumetricBeamAngleDeg: Float = 28f,
    val decalText: String = "",
    val decalColorHex: Long = 0xFFFFEA00L,
    val decalScale: Float = 0.9f,
    val decalOffsetY: Float = 0f,
    val renderPass: RenderPass3D = RenderPass3D.BEAUTY,
    val particles: ParticleConfig3D = ParticleConfig3D(),
    val rigPreset: RigPreset3D = RigPreset3D.NONE,
    val ikTargetX: Float = 0.65f,
    val ikTargetY: Float = -0.2f,
    val constraintType: ConstraintType3D = ConstraintType3D.NONE,
    val constraintTargetId: String? = null,
    val envMap: EnvironmentMap3DConfig = EnvironmentMap3DConfig(),
    val cameraDof: CameraDof3DConfig = CameraDof3DConfig(),
    val lodSystem: LodSystem3DConfig = LodSystem3DConfig(),
    val showSkeletonOverlay: Boolean = true
)

object ConstraintEvaluator3D {
    fun applyConstraint(
        active: Model3DConfig,
        target: Model3DConfig?,
        type: ConstraintType3D
    ): Model3DConfig {
        if (target == null || type == ConstraintType3D.NONE) return active
        return when (type) {
            ConstraintType3D.NONE -> active
            ConstraintType3D.FOLLOW_PARENT -> active.copy(
                posX = target.posX + 0.85f,
                posY = target.posY,
                depthZ = target.depthZ
            )
            ConstraintType3D.LOOK_AT -> {
                val dx = target.posX - active.posX
                val dy = target.posY - active.posY
                val yaw = (atan2(dx, 1.0f) * (180f / PI.toFloat())).coerceIn(-180f, 180f)
                val pitch = (-atan2(dy, 1.0f) * (180f / PI.toFloat())).coerceIn(-85f, 85f)
                active.copy(rotationX = pitch, rotationY = yaw)
            }
            ConstraintType3D.KEEP_DISTANCE -> {
                val dx = active.posX - target.posX
                val dy = active.posY - target.posY
                val dist = sqrt(dx * dx + dy * dy).coerceAtLeast(0.01f)
                val desired = 1.1f
                active.copy(
                    posX = target.posX + (dx / dist) * desired,
                    posY = target.posY + (dy / dist) * desired
                )
            }
            ConstraintType3D.MIRROR_X -> active.copy(
                posX = -target.posX,
                posY = target.posY,
                rotationY = -target.rotationY
            )
        }
    }
}

object RenderPassExporter3D {
    fun exportPassPng(
        context: Context,
        pass: RenderPass3D,
        mesh: Mesh3DData,
        env: EnvironmentPreset3D,
        width: Int = 720,
        height: Int = 720
    ): Result<File> = runCatching {
        val dir = File(context.applicationContext.filesDir, "3d_render_passes").apply { mkdirs() }
        val outFile = File(dir, "pass_${pass.name.lowercase()}_${System.currentTimeMillis()}.png")
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        when (pass) {
            RenderPass3D.BEAUTY -> {
                paint.shader = LinearGradient(
                    0f, 0f, 0f, height.toFloat(),
                    env.topHex.toInt(), env.bottomHex.toInt(), Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
                paint.shader = null
            }
            RenderPass3D.DEPTH -> canvas.drawColor(Color.BLACK)
            RenderPass3D.NORMAL -> canvas.drawColor(Color.rgb(128, 128, 255))
            RenderPass3D.LIGHTING -> canvas.drawColor(Color.rgb(24, 24, 30))
            RenderPass3D.MASK -> canvas.drawColor(Color.BLACK)
        }
        val cx = width / 2f
        val cy = height / 2f
        val scale = min(width, height) * 0.36f
        val sortedFaces = mesh.faces.sortedBy { f ->
            (mesh.vertices[f.i0].z + mesh.vertices[f.i1].z + mesh.vertices[f.i2].z) / 3f
        }
        for (f in sortedFaces) {
            val v0 = mesh.vertices[f.i0]
            val v1 = mesh.vertices[f.i1]
            val v2 = mesh.vertices[f.i2]
            val avgZ = (v0.z + v1.z + v2.z) / 3f
            val path = android.graphics.Path().apply {
                moveTo(cx + v0.x * scale, cy + v0.y * scale)
                lineTo(cx + v1.x * scale, cy + v1.y * scale)
                lineTo(cx + v2.x * scale, cy + v2.y * scale)
                close()
            }
            paint.color = when (pass) {
                RenderPass3D.BEAUTY -> {
                    val lit = ((avgZ + 1f) * 0.45f + 0.35f).coerceIn(0.2f, 1f)
                    Color.rgb((60 * lit).toInt(), (215 * lit).toInt(), (255 * lit).toInt())
                }
                RenderPass3D.DEPTH -> {
                    val d = (((avgZ + 1f) * 0.5f) * 255f).toInt().coerceIn(0, 255)
                    Color.rgb(d, d, d)
                }
                RenderPass3D.NORMAL -> {
                    val ux = v1.x - v0.x; val uy = v1.y - v0.y; val uz = v1.z - v0.z
                    val vx = v2.x - v0.x; val vy = v2.y - v0.y; val vz = v2.z - v0.z
                    val nx = uy * vz - uz * vy
                    val ny = uz * vx - ux * vz
                    val nz = ux * vy - uy * vx
                    val len = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-4f)
                    Color.rgb(
                        (((nx / len) * 0.5f + 0.5f) * 255f).toInt().coerceIn(0, 255),
                        (((ny / len) * 0.5f + 0.5f) * 255f).toInt().coerceIn(0, 255),
                        (((nz / len) * 0.5f + 0.5f) * 255f).toInt().coerceIn(0, 255)
                    )
                }
                RenderPass3D.LIGHTING -> {
                    val lit = (((avgZ + 1f) * 0.5f) * 255f).toInt().coerceIn(30, 255)
                    Color.rgb(lit, lit, lit)
                }
                RenderPass3D.MASK -> Color.WHITE
            }
            canvas.drawPath(path, paint)
        }
        FileOutputStream(outFile).use { fos ->
            bmp.compress(Bitmap.CompressFormat.PNG, 95, fos)
        }
        bmp.recycle()
        outFile
    }
}

// ────────────────────────── LOD DECIMATION SYSTEM ──────────────────────────

data class LodResult(
    val mesh: Mesh3DData,
    val tier: Int, // 0 = Full, 1 = Mid, 2 = Low/Far
    val originalFaces: Int,
    val activeFaces: Int
)

object LodMeshDecimator {
    fun decimateForDistance(
        mesh: Mesh3DData,
        cameraDistance: Float,
        config: LodSystem3DConfig?
    ): LodResult {
        val origFaces = mesh.faces.size
        if (config == null || !config.enabled || origFaces < 12) {
            return LodResult(mesh = mesh, tier = 0, originalFaces = origFaces, activeFaces = origFaces)
        }
        val tier = config.forcedTier?.coerceIn(0, 2) ?: when {
            cameraDistance <= config.nearDistance -> 0
            cameraDistance <= config.midDistance -> 1
            else -> 2
        }
        if (tier == 0) {
            return LodResult(mesh = mesh, tier = 0, originalFaces = origFaces, activeFaces = origFaces)
        }
        val keepRatio = if (tier == 1) {
            ((1f + config.farDecimationRatio.coerceIn(0.15f, 0.9f)) * 0.5f).coerceIn(0.35f, 0.85f)
        } else {
            config.farDecimationRatio.coerceIn(0.15f, 0.85f)
        }
        val targetFaces = max(8, (origFaces * keepRatio).toInt())
        if (targetFaces >= origFaces) {
            return LodResult(mesh = mesh, tier = tier, originalFaces = origFaces, activeFaces = origFaces)
        }
        // Uniform stride subsampling of triangle mesh preserving silhouette distribution
        val step = origFaces.toFloat() / targetFaces.toFloat()
        val kept = ArrayList<Face3D>(targetFaces)
        var acc = 0f
        while (kept.size < targetFaces && acc.toInt() < origFaces) {
            kept.add(mesh.faces[acc.toInt()])
            acc += step
        }
        val decimated = Mesh3DData(
            vertices = mesh.vertices,
            faces = kept,
            name = "${mesh.name}_LOD$tier"
        )
        return LodResult(
            mesh = decimated,
            tier = tier,
            originalFaces = origFaces,
            activeFaces = kept.size
        )
    }
}

// ────────────────────────── 3D SKELETON PRESETS & FK EVALUATOR ──────────────────────────

data class BoneSegment3D(
    val boneId: String,
    val boneName: String,
    val start: Vec3,
    val end: Vec3
)

object Skeleton3DPresets {
    fun humanoid(): List<Bone3DNode> = listOf(
        Bone3DNode(id = "root", name = "Pelvis", parentId = null, length = 0.25f, rotZ = 0f),
        Bone3DNode(id = "spine", name = "Spine", parentId = "root", length = 0.42f, rotX = 0f),
        Bone3DNode(id = "chest", name = "Chest", parentId = "spine", length = 0.36f, rotX = 0f),
        Bone3DNode(id = "head", name = "Head", parentId = "chest", length = 0.28f, rotX = 0f),
        Bone3DNode(id = "l_arm", name = "Left Arm", parentId = "chest", length = 0.38f, rotZ = -115f),
        Bone3DNode(id = "l_forearm", name = "Left Forearm", parentId = "l_arm", length = 0.32f, rotZ = -18f),
        Bone3DNode(id = "r_arm", name = "Right Arm", parentId = "chest", length = 0.38f, rotZ = 115f),
        Bone3DNode(id = "r_forearm", name = "Right Forearm", parentId = "r_arm", length = 0.32f, rotZ = 18f),
        Bone3DNode(id = "l_leg", name = "Left Thigh", parentId = "root", length = 0.46f, rotZ = -165f),
        Bone3DNode(id = "l_shin", name = "Left Shin", parentId = "l_leg", length = 0.42f, rotZ = -8f),
        Bone3DNode(id = "r_leg", name = "Right Thigh", parentId = "root", length = 0.46f, rotZ = 165f),
        Bone3DNode(id = "r_shin", name = "Right Shin", parentId = "r_leg", length = 0.42f, rotZ = 8f)
    )

    fun quadruped(): List<Bone3DNode> = listOf(
        Bone3DNode(id = "hip", name = "Hip", parentId = null, length = 0.35f, rotZ = 90f),
        Bone3DNode(id = "spine", name = "Spine", parentId = "hip", length = 0.45f, rotZ = 0f),
        Bone3DNode(id = "shoulder", name = "Shoulder", parentId = "spine", length = 0.30f, rotZ = -20f),
        Bone3DNode(id = "neck", name = "Neck", parentId = "shoulder", length = 0.28f, rotZ = -45f),
        Bone3DNode(id = "tail", name = "Tail", parentId = "hip", length = 0.36f, rotZ = 140f),
        Bone3DNode(id = "fl_leg", name = "Front Left Leg", parentId = "shoulder", length = 0.44f, rotZ = 160f),
        Bone3DNode(id = "fr_leg", name = "Front Right Leg", parentId = "shoulder", length = 0.44f, rotZ = 175f),
        Bone3DNode(id = "bl_leg", name = "Back Left Leg", parentId = "hip", length = 0.44f, rotZ = 150f),
        Bone3DNode(id = "br_leg", name = "Back Right Leg", parentId = "hip", length = 0.44f, rotZ = 165f)
    )

    fun evaluateWorldSegments(bones: List<Bone3DNode>): List<BoneSegment3D> {
        if (bones.isEmpty()) return emptyList()
        val endMap = mutableMapOf<String, Vec3>()
        val rotMap = mutableMapOf<String, Vec3>()
        val byId = bones.associateBy { it.id }
        val result = ArrayList<BoneSegment3D>(bones.size)

        fun resolve(node: Bone3DNode, depth: Int = 0): Pair<Vec3, Vec3> {
            if (depth > 20) return Vec3(0f, 0f, 0f) to Vec3(0f, 0f, 0f)
            val cachedEnd = endMap[node.id]
            val cachedRot = rotMap[node.id]
            if (cachedEnd != null && cachedRot != null) return cachedEnd to cachedRot

            val parent = node.parentId?.let { byId[it] }
            val (start, parentRot) = if (parent != null) resolve(parent, depth + 1) else Vec3(0f, 0.3f, 0f) to Vec3(0f, 0f, 0f)
            val totalRotX = parentRot.x + node.rotX
            val totalRotY = parentRot.y + node.rotY
            val totalRotZ = parentRot.z + node.rotZ

            // Base vector points UP (-Y in screen/canvas space)
            var dx = 0f
            var dy = -node.length.coerceIn(0.05f, 3.0f)
            var dz = 0f

            val rz = Math.toRadians(totalRotZ.toDouble()).toFloat()
            val rx = Math.toRadians(totalRotX.toDouble()).toFloat()
            val ry = Math.toRadians(totalRotY.toDouble()).toFloat()

            // Apply Z, X, Y rotations
            val x1 = dx * cos(rz) - dy * sin(rz)
            val y1 = dx * sin(rz) + dy * cos(rz)
            dx = x1; dy = y1

            val y2 = dy * cos(rx) - dz * sin(rx)
            val z2 = dy * sin(rx) + dz * cos(rx)
            dy = y2; dz = z2

            val x3 = dx * cos(ry) + dz * sin(ry)
            val z3 = -dx * sin(ry) + dz * cos(ry)
            dx = x3; dz = z3

            val end = Vec3(start.x + dx, start.y + dy, start.z + dz)
            val totalRot = Vec3(totalRotX, totalRotY, totalRotZ)
            endMap[node.id] = end
            rotMap[node.id] = totalRot
            result.add(BoneSegment3D(node.id, node.name, start, end))
            return end to totalRot
        }

        for (bone in bones) {
            resolve(bone)
        }
        return result
    }
}
