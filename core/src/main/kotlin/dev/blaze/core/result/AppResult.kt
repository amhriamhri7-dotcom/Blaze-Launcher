package dev.blaze.core.result

/** Explicit result type for expected success, failure, and loading states. */
sealed interface AppResult<out T> {
    data class Success<T>(val value: T) : AppResult<T>
    data class Failure(val cause: Throwable, val message: String = cause.message ?: "Unexpected error") : AppResult<Nothing>
    data object Loading : AppResult<Nothing>
}
