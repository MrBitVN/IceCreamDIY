package com.icecream.diy.domain.engine

import com.icecream.diy.data.model.Flavor
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class ExtrudedVertex(
    val x: Float,
    val y: Float,
    val z: Float,
    val nx: Float,
    val ny: Float,
    val nz: Float,
    val r: Float,
    val g: Float,
    val b: Float,
    val a: Float
)

class MeshExtruder(
    val ringSegments: Int = 20,
    val maxRings: Int = 260,
    val lobes: Int = 8
) {
    val totalFloatsPerVertex = 10 // pos(3), norm(3), color(4)
    val maxVertices = maxRings * ringSegments
    val maxIndices = (maxRings - 1) * ringSegments * 6

    // Preallocated CPU arrays: source of truth for GL context recovery & zero-allocation streaming
    val vertexBufferData = FloatArray(maxVertices * totalFloatsPerVertex)
    val indexBufferData = ShortArray(maxIndices)

    var currentRingCount = 0
        private set

    init {
        // Pre-build indexed mesh triangle topology
        var idx = 0
        for (ring in 0 until (maxRings - 1)) {
            val ringStart = ring * ringSegments
            val nextRingStart = (ring + 1) * ringSegments

            for (seg in 0 until ringSegments) {
                val nextSeg = (seg + 1) % ringSegments

                val p1 = (ringStart + seg).toShort()
                val p2 = (ringStart + nextSeg).toShort()
                val p3 = (nextRingStart + seg).toShort()
                val p4 = (nextRingStart + nextSeg).toShort()

                indexBufferData[idx++] = p1
                indexBufferData[idx++] = p3
                indexBufferData[idx++] = p2

                indexBufferData[idx++] = p2
                indexBufferData[idx++] = p3
                indexBufferData[idx++] = p4
            }
        }
    }

    fun reset() {
        currentRingCount = 0
    }

    companion object {
        const val TOTAL_TURNS = 6.5f
        const val MAX_HEIGHT = 1.48f
        const val BASE_HELIX_RADIUS = 0.37f
        const val BASE_TUBE_RADIUS = 0.155f

        fun helixHeightAt(t: Float): Float {
            val clamped = t.coerceIn(0f, 1f)
            return MAX_HEIGHT * (1.0f - (1.0f - clamped).pow(1.18f))
        }

        fun helixRadiusAt(t: Float): Float {
            val clamped = t.coerceIn(0f, 1f)
            // Taper smoothly to 0 at tip so the top swirl forms a closed curved peak
            return BASE_HELIX_RADIUS * (1.0f - clamped).pow(0.85f)
        }

        fun tubeRadiusAt(t: Float): Float {
            val clamped = t.coerceIn(0f, 1f)
            if (clamped >= 0.995f) return 0.004f
            return BASE_TUBE_RADIUS * (1.0f - 0.84f * clamped)
        }
    }

    /**
     * Appends a single ring along the conical helix into the preallocated CPU vertex buffer.
     * Step height between turns (~0.227) is ~1.46x base tube radius (within 1.2-1.5x target)
     * so adjacent coils stack tightly without gaps.
     */
    fun appendRing(
        t: Float,
        activeFlavors: List<Flavor>
    ): Int {
        if (currentRingCount >= maxRings) return -1

        val ringIndex = currentRingCount
        val clampedT = t.coerceIn(0f, 1f)
        val angle = clampedT * TOTAL_TURNS * 2.0f * Math.PI.toFloat()

        val helixRadius = helixRadiusAt(clampedT)
        val cx = helixRadius * cos(angle)
        val cz = helixRadius * sin(angle)
        val cy = helixHeightAt(clampedT)

        // Tangent approximation along helix
        val nextT = (clampedT + 0.006f).coerceAtMost(1.006f)
        val nextAngle = nextT * TOTAL_TURNS * 2.0f * Math.PI.toFloat()
        val nextRadius = helixRadiusAt(nextT)
        val ncx = nextRadius * cos(nextAngle)
        val ncz = nextRadius * sin(nextAngle)
        val ncy = helixHeightAt(nextT)

        val tx = ncx - cx
        val ty = ncy - cy
        val tz = ncz - cz
        val tLen = sqrt(tx * tx + ty * ty + tz * tz).coerceAtLeast(0.0001f)
        val normTx = tx / tLen
        val normTy = ty / tLen
        val normTz = tz / tLen

        // Up vector reference
        val upX = 0.0f
        val upY = 1.0f
        val upZ = 0.0f

        // Normal = Tangent x Up
        var nx = normTy * upZ - normTz * upY
        var ny = normTz * upX - normTx * upZ
        var nz = normTx * upY - normTy * upX
        val nLen = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(0.0001f)
        nx /= nLen
        ny /= nLen
        nz /= nLen

        // Binormal = Normal x Tangent
        val bx = ny * normTz - nz * normTy
        val by = nz * normTx - nx * normTz
        val bz = nx * normTy - ny * normTx

        val tubeRadius = tubeRadiusAt(clampedT)
        val fluteAmp = if (clampedT > 0.90f) 0.03f else 0.08f

        val flavorsToUse = if (activeFlavors.isEmpty()) listOf(Flavor.VANILLA) else activeFlavors
        val numFlavors = flavorsToUse.size

        var offset = ringIndex * ringSegments * totalFloatsPerVertex

        for (seg in 0 until ringSegments) {
            val phi = (seg.toFloat() / ringSegments.toFloat()) * 2.0f * Math.PI.toFloat()

            // Soft nozzle fluting modulation (8 lobes)
            val flute = 1.0f + fluteAmp * cos(lobes * phi)
            val rCurrent = tubeRadius * flute

            val cosPhi = cos(phi)
            val sinPhi = sin(phi)

            // Radial direction vector
            val rx = cosPhi * nx + sinPhi * bx
            val ry = cosPhi * ny + sinPhi * by
            val rz = cosPhi * nz + sinPhi * bz

            val px = cx + rCurrent * rx
            val py = cy + rCurrent * ry
            val pz = cz + rCurrent * rz

            // Smooth outward normal
            val normLen = sqrt(rx * rx + ry * ry + rz * rz).coerceAtLeast(0.0001f)
            val vnx = rx / normLen
            val vny = ry / normLen
            val vnz = rz / normLen

            // Multi-flavor ribbon coloring around cross-section
            val flavorIndex = ((phi / (2.0f * Math.PI.toFloat())) * numFlavors).toInt().coerceIn(0, numFlavors - 1)
            val rgb = flavorsToUse[flavorIndex].rgbFloat

            vertexBufferData[offset++] = px
            vertexBufferData[offset++] = py
            vertexBufferData[offset++] = pz
            vertexBufferData[offset++] = vnx
            vertexBufferData[offset++] = vny
            vertexBufferData[offset++] = vnz
            vertexBufferData[offset++] = rgb[0]
            vertexBufferData[offset++] = rgb[1]
            vertexBufferData[offset++] = rgb[2]
            vertexBufferData[offset++] = 1.0f
        }

        currentRingCount++
        return ringIndex
    }

    fun getIndicesCount(): Int {
        if (currentRingCount < 2) return 0
        return (currentRingCount - 1) * ringSegments * 6
    }
}
