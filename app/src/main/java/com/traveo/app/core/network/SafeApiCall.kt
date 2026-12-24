package com.traveo.app.core.network

import com.traveo.app.core.common.result.AppResult
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

@Serializable
data class ApiErrorDto(
    val message: String? = null,
    val error: String? = null
)

/**
 * Executes a Retrofit suspend call and maps HTTP, I/O, and serialization failures into [AppResult.Error].
 */
suspend inline fun <T> safeApiCall(
    json: Json,
    crossinline apiCall: suspend () -> T
): AppResult<T> {
    return try {
        AppResult.Success(apiCall())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val rawBody = e.response()?.errorBody()?.string()
        val parsedMessage = rawBody?.let { body ->
            runCatching { json.decodeFromString<ApiErrorDto>(body) }
                .getOrNull()
                ?.let { it.message ?: it.error }
        }
        AppResult.Error(
            message = parsedMessage ?: "Request failed (${e.code()})",
            code = e.code(),
            cause = e
        )
    } catch (e: IOException) {
        AppResult.Error(
            message = "Network error. Please check your connection.",
            cause = e
        )
    } catch (e: SerializationException) {
        AppResult.Error(
            message = "Failed to parse server response.",
            cause = e
        )
    } catch (e: Exception) {
        AppResult.Error(
            message = e.message ?: "Unexpected error occurred.",
            cause = e
        )
    }
}
