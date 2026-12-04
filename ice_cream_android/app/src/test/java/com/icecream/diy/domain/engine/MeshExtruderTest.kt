package com.icecream.diy.domain.engine

import com.icecream.diy.data.model.Flavor
import org.junit.Assert.*
import org.junit.Test

class MeshExtruderTest {

    @Test
    fun `helix pitch is between 1_2 and 1_5 times tube radius`() {
        val pitchPerTurn = MeshExtruder.MAX_HEIGHT / MeshExtruder.TOTAL_TURNS
        val ratio = pitchPerTurn / MeshExtruder.BASE_TUBE_RADIUS
        assertTrue("Expected pitch/radius in [1.2, 1.5] but got $ratio", ratio in 1.2f..1.5f)
    }

    @Test
    fun `cross section segments in 16-24 and total triangles under 50k`() {
        val extruder = MeshExtruder()
        assertTrue(extruder.ringSegments in 16..24)

        var t = 0f
        while (t + 0.004f <= 1.0f && extruder.currentRingCount < extruder.maxRings) {
            t += 0.004f
            extruder.appendRing(t, listOf(Flavor.VANILLA, Flavor.STRAWBERRY))
        }

        val triangles = extruder.getIndicesCount() / 3
        assertTrue("Expected > 200 rings, got ${extruder.currentRingCount}", extruder.currentRingCount >= 240)
        assertTrue("Expected swirl triangles < 20,000, got $triangles", triangles < 20_000)
    }

    @Test
    fun `cpu vertex buffer preserves poured state and closes tip cleanly`() {
        val extruder = MeshExtruder()
        var t = 0f
        while (t + 0.004f <= 0.50f) {
            t += 0.004f
            extruder.appendRing(t, listOf(Flavor.CHOCOLATE))
        }

        val halfRings = extruder.currentRingCount
        assertTrue(halfRings in 120..130)
        assertTrue(extruder.getIndicesCount() > 0)

        // Verify CPU buffer holds finite coordinates for GL context recovery
        val floatsUsed = halfRings * extruder.ringSegments * extruder.totalFloatsPerVertex
        for (i in 0 until floatsUsed) {
            assertFalse(extruder.vertexBufferData[i].isNaN())
            assertFalse(extruder.vertexBufferData[i].isInfinite())
        }

        // Complete to 1.0f and check tip tube radius shrinks cleanly
        assertTrue(MeshExtruder.tubeRadiusAt(1.0f) <= 0.005f)
        assertTrue(MeshExtruder.helixRadiusAt(1.0f) <= 0.001f)
    }

    @Test
    fun `benchmark per-tick ring extrusion latency`() {
        val extruder = MeshExtruder()
        val startNs = System.nanoTime()
        for (i in 1..250) {
            extruder.appendRing(i / 250f, listOf(Flavor.VANILLA))
        }
        val elapsedUs = (System.nanoTime() - startNs) / 1_000.0
        val perRingUs = elapsedUs / 250.0
        println("MeshExtruder benchmark: 250 rings in ${elapsedUs}us (${perRingUs}us/ring)")
        assertTrue("Per-ring extrusion should be < 500us, got $perRingUs", perRingUs < 500.0)
    }
}
