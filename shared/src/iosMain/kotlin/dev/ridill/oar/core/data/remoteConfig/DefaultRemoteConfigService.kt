package dev.ridill.oar.core.data.remoteConfig

import dev.ridill.oar.core.domain.model.DataError
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.remoteConfig.RemoteConfig
import dev.ridill.oar.core.domain.remoteConfig.RemoteConfigService

/**
 * [RemoteConfigService] used when the host app gives no Firebase, such as in a build without
 * `GoogleService-Info.plist`. It returns what Firebase returns before the first fetch (empty
 * strings and false), so the help screen hides its links and account deletion stays off.
 */
internal class DefaultRemoteConfigService : RemoteConfigService {
    override fun init() = Unit

    override suspend fun fetch(interval: Long): Result<Unit, DataError> = Result.Success(Unit)

    override suspend fun activate(): Result<Boolean, DataError> = Result.Success(false)

    override fun getConfig(): RemoteConfig = RemoteConfig(
        websiteUrl = "",
        privacyPolicyUrl = "",
        deleteAccountFeatureEnabled = false
    )
}
