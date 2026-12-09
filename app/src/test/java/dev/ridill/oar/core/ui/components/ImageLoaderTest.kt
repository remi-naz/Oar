package dev.ridill.oar.core.ui.components

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import coil3.SingletonImageLoader
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Coil 3 discovers its network fetcher at runtime. Without it, remote images such as the account
 * photo fail to load with no build error, so check the default loader can fetch URLs.
 */
@RunWith(RobolectricTestRunner::class)
class ImageLoaderTest {

    @Test
    fun defaultImageLoader_canFetchNetworkUrls() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val fetchers = SingletonImageLoader.get(context).components.fetcherFactories
            .map { (factory, _) -> factory::class.java.name }

        assertWithMessage("Fetcher factories: $fetchers")
            .that(fetchers.any { it.startsWith("coil3.network.") })
            .isTrue()
    }
}
