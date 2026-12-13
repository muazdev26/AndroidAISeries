package com.muazdev26.androidaiseries

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeTest {
    @Test
    fun offlineRequestFailsBeforeCallingModel() = runBlocking {
        var onlineChecks = 0
        var modelCalls = 0
        val failure = runCatching {
            withRetry {
                safeModel(
                    isOnline = {
                        onlineChecks++
                        false
                    }
                ) {
                    modelCalls++
                }
            }
        }.exceptionOrNull()

        assertTrue(failure is AiError.Permanent)
        assertEquals(OFFLINE_MESSAGE, failure?.message)
        assertEquals(1, onlineChecks)
        assertEquals(0, modelCalls)
    }

    @Test
    fun temporaryFailureIsRetriedUntilRequestSucceeds() = runBlocking {
        var attempts = 0

        val result = withRetry {
            attempts++
            if (attempts < 3) throw AiError.Temporary("Try again")
            "response"
        }

        assertEquals("response", result)
        assertEquals(3, attempts)
    }

    @Test
    fun streamFailureAfterTextDoesNotRetry() = runBlocking {
        var receivedText = false
        var attempts = 0
        val failure = runCatching {
            withRetry(
                shouldRetry = { exception ->
                    !receivedText && exception.toAiError() is AiError.Temporary
                }
            ) {
                attempts++
                receivedText = true
                throw AiError.Temporary("Stream interrupted")
            }
        }.exceptionOrNull()

        assertTrue(failure is AiError.Temporary)
        assertEquals(1, attempts)
    }
}