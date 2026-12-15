package dev.ridill.oar.core.data.util

import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.error_no_internet_connection
import dev.ridill.oar.shared.resources.error_request_timeout
import dev.ridill.oar.shared.resources.error_server_error
import dev.ridill.oar.shared.resources.error_unknown
import dev.ridill.oar.core.domain.model.DataError
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.util.rethrowIfCoroutineCancellation
import dev.ridill.oar.core.domain.util.logE
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okio.IOException
import io.ktor.client.plugins.ResponseException
import java.net.SocketTimeoutException

internal suspend inline fun <T, E : DataError> tryNetworkCall(
    crossinline call: suspend () -> Result<T, E>
): Result<T, DataError> = withContext(Dispatchers.IO) {
    try {
        call()
    } catch (e: IOException) {
        logE(e, "tryNetworkCall")
        Result.Error(
            DataError.Network.NO_INTERNET,
            UiText.StringResource(Res.string.error_no_internet_connection)
        )
    } catch (e: SocketTimeoutException) {
        logE(e, "tryNetworkCall")
        Result.Error(
            DataError.Network.REQUEST_TIMEOUT,
            UiText.StringResource(Res.string.error_request_timeout)
        )
    } catch (e: ResponseException) {
        logE(e, "tryNetworkCall")
        when (e.response.status.value) {
            in (500..599) -> Result.Error(
                DataError.Network.SERVER_ERROR,
                UiText.StringResource(Res.string.error_server_error)
            )

            else -> Result.Error(
                DataError.Network.UNKNOWN,
                UiText.StringResource(Res.string.error_unknown)
            )
        }
    } catch (t: Throwable) {
        t.rethrowIfCoroutineCancellation()
        logE(t, "tryNetworkCall")
        val message = t.message?.let {
            UiText.DynamicString(it)
        } ?: UiText.StringResource(Res.string.error_unknown)

        Result.Error(DataError.Network.UNKNOWN, message)
    }
}
