package com.muazdev26.androidaiseries

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout

sealed class AiError(final override val message: String, cause: Throwable? = null) : Exception(message, cause) {
    class Temporary(message: String, cause: Throwable? = null) : AiError(message, cause)
    class Permanent(message: String, cause: Throwable? = null) : AiError(message, cause)
}

sealed interface AiRequestState {
    data class Error(val message: String) : AiRequestState
}

const val OFFLINE_MESSAGE = "You're offline. Check your internet connection and try again."

private const val MODEL_TIMEOUT_MILLIS = 30_000L
private const val MAX_ATTEMPTS = 3

fun Throwable.toAiError(): AiError = when (this) {
    is AiError -> this
    is CancellationException -> throw this
    is IllegalArgumentException, is SecurityException -> AiError.Permanent(
        localizedMessage ?: "This request couldn't be completed. Try changing your prompt.",
        this
    )
    else -> AiError.Temporary(
        localizedMessage?.takeIf(String::isNotBlank) ?: "The AI request failed. Please try again.",
        this
    )
}

suspend fun <T> withRetry(
    maxAttempts: Int = MAX_ATTEMPTS,
    shouldRetry: (Throwable) -> Boolean = { it.toAiError() is AiError.Temporary },
    request: suspend () -> T
): T {
    require(maxAttempts > 0) { "maxAttempts must be positive" }
    var attempt = 0
    while (true) {
        try {
            return request()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            attempt++
            if (attempt >= maxAttempts || !shouldRetry(exception)) throw exception
            delay(250L * attempt)
        }
    }
}

suspend fun <T> safeModel(
    isOnline: () -> Boolean = NetworkStatus::isOnline,
    request: suspend () -> T
): T {
    if (!isOnline()) throw AiError.Permanent(OFFLINE_MESSAGE)
    return try {
        withTimeout(MODEL_TIMEOUT_MILLIS) { request() }
    } catch (exception: TimeoutCancellationException) {
        throw AiError.Temporary("The AI request timed out. Please try again.", exception)
    }
}

internal object NetworkStatus {
    @Volatile
    private var applicationContext: Context? = null

    fun initialize(context: Context) {
        applicationContext = context.applicationContext
    }

    fun isOnline(): Boolean {
        val context = applicationContext ?: return false
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}