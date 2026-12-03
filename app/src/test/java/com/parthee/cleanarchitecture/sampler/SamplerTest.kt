package com.parthee.cleanarchitecture.sampler

import org.junit.Assert.assertEquals
import org.junit.Test

class SamplerTest {

    @Test
    fun testProbabilitiesSumToOne() {
        val scores = Sampler.defaultScores
        val probs = Sampler.probabilities(scores, temperature = 1.0)
        val sum = probs.values.sum()
        assertEquals(1.0, sum, 1e-5)
    }

    @Test
    fun testTopKOneAlwaysPicksFlexible() {
        val scores = Sampler.defaultScores // "flexible" has highest score (5.0)
        val probs = Sampler.probabilities(scores, temperature = 1.0)
        val shortlist = Sampler.shortlist(probs, topK = 1, topP = 1.0)

        // Only "flexible" should be kept (true), others false
        assertEquals(true, shortlist["flexible"])
        assertEquals(false, shortlist["open"])
        assertEquals(false, shortlist["powerful"])

        // Filtered probabilities for picking
        val keptProbs = probs.filter { shortlist[it.key] == true }
        val sum = keptProbs.values.sum()
        val normalized = keptProbs.mapValues { it.value / sum }

        // Pick multiple times and verify it always picks "flexible"
        repeat(50) {
            val picked = Sampler.pick(normalized)
            assertEquals("flexible", picked)
        }
    }
}
