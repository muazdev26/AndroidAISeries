package com.muazdev26.androidaiseries

import org.junit.Assert.assertEquals
import org.junit.Test

class SamplerTest {
    @Test
    fun probabilitiesAddUpToOne() {
        val probabilities = Sampler.probabilities(Sampler.scores, temperature = 0.7)

        assertEquals(1.0, probabilities.values.sum(), 1e-9)
    }

    @Test
    fun topKOneAlwaysPicksFlexible() {
        val probabilities = Sampler.probabilities(Sampler.scores, temperature = 1.0)
        val shortlist = Sampler.shortlist(probabilities, topK = 1, topP = 1.0)

        repeat(20) {
            assertEquals("flexible", Sampler.pick(shortlist))
        }
    }
}