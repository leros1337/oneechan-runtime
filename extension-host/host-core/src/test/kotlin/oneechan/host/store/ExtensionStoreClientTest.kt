package oneechan.host.store

import eu.kanade.tachiyomi.network.HttpException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okhttp3.OkHttpClient
import okio.Buffer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ExtensionStoreClientTest {
    private val server = MockWebServer()
    private val requests = CopyOnWriteArrayList<String>()
    private lateinit var client: ExtensionStoreClient

    private fun fixture(name: String): ByteArray = javaClass.getResourceAsStream("/repos/$name")!!.readBytes()

    @BeforeEach
    fun setUp() {
        server.dispatcher =
            object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse {
                    requests += request.url.encodedPath
                    if (request.url.encodedPath.startsWith("/broken/")) return MockResponse.Builder().code(500).build()
                    val body: ByteArray =
                        when (request.url.encodedPath) {
                            // The real files: a gzipped protobuf index announced by repo.json's index_v2.
                            "/store/repo.json", "/moved/repo.json" ->
                                fixture("suwayomi-v2-repo.json")
                                    .decodeToString()
                                    .replace("https://github.com/suwayomi/tachiyomi-extension/raw/repo/index.pb", server.url("/store/index.pb").toString())
                                    .encodeToByteArray()
                            "/store/index.pb", "/only-pb/index.pb" -> fixture("suwayomi-v2-index.pb")
                            "/kavita/index.min.json" -> fixture("kavita-index.min.json")
                            "/kavita/repo.json" -> fixture("kavita-repo.json")
                            "/suwayomi/index.min.json" -> fixture("suwayomi-index.min.json")
                            "/suwayomi/repo.json" -> fixture("suwayomi-repo.json")
                            else -> return MockResponse.Builder().code(404).build()
                        }
                    return MockResponse.Builder().body(Buffer().write(body)).build()
                }
            }
        server.start()
        client = ExtensionStoreClient({ OkHttpClient() }, Json { ignoreUnknownKeys = true; explicitNulls = false })
    }

    @AfterEach
    fun tearDown() = server.close()

    @Test
    fun `repo json resolves to the protobuf index v2 store`() =
        runTest {
            val store = client.fetchStore(server.url("/store/repo.json").toString())
            assertEquals("Suwayomi", store.name)
            assertFalse(store.isLegacy)
            assertEquals(server.url("/store/index.pb").toString(), store.indexUrl)
            assertEquals("263228f0827ca0b66e8aad8eba50d71c0f13927fe6912520f8a05f19667283bc", store.signingKey)

            val extension = client.fetchExtensions(store).single()
            assertEquals("eu.kanade.tachiyomi.extension.all.tachidesk", extension.pkgName)
            assertEquals("all", extension.lang)
            assertTrue(extension.apkUrl.endsWith(".apk"))
            assertEquals(3100117499901280806L, extension.sources.single().id)
        }

    @Test
    fun `protobuf index url can be added directly`() =
        runTest {
            val store = client.fetchStore(server.url("/store/index.pb").toString())
            assertEquals("Suwayomi", store.name)
            assertFalse(store.isLegacy)
        }

    // Repos drop the legacy index; users and old backups still have its address.

    @Test
    fun `a removed index min json falls back to the sibling repo json`() =
        runTest {
            val store = client.fetchStore(server.url("/moved/index.min.json").toString())
            assertEquals(server.url("/store/index.pb").toString(), store.indexUrl)
            assertEquals(1, client.fetchExtensions(store).size)
        }

    @Test
    fun `a removed index min json and repo json fall back to the protobuf index`() =
        runTest {
            for (old in listOf("index.min.json", "repo.json")) {
                val store = client.fetchStore(server.url("/only-pb/$old").toString())
                assertEquals(server.url("/only-pb/index.pb").toString(), store.indexUrl, old)
                assertFalse(store.isLegacy)
            }
        }

    @Test
    fun `a repo that is gone reports the address the user gave`() =
        runTest {
            val error = assertFailsWith<HttpException> { client.fetchStore(server.url("/gone/index.min.json").toString()) }
            assertEquals(404, error.code)
            assertEquals(listOf("/gone/index.min.json", "/gone/repo.json", "/gone/index.pb"), requests.toList())
        }

    @Test
    fun `other addresses and other failures do not fall back`() =
        runTest {
            assertFailsWith<HttpException> { client.fetchStore(server.url("/gone/custom.json").toString()) }
            assertFailsWith<HttpException> { client.fetchStore(server.url("/broken/index.min.json").toString()) }
            assertEquals(listOf("/gone/custom.json", "/broken/index.min.json"), requests.toList())
        }

    @Test
    fun `legacy index min json uses the sibling repo json for metadata`() =
        runTest {
            val store = client.fetchStore(server.url("/kavita/index.min.json").toString())
            assertTrue(store.isLegacy)
            assertEquals("Kavita Extension Repo", store.name)
            assertEquals("Kavita", store.badgeLabel)
            assertEquals(server.url("/kavita/repo.json").toString(), store.indexUrl)
            assertNull(store.extensionListUrl)

            val extensions = client.fetchExtensions(store)
            val kavita = extensions.single()
            assertEquals("Kavita", kavita.name)
            assertEquals("eu.kanade.tachiyomi.extension.all.kavita", kavita.pkgName)
            assertEquals(server.url("/kavita/apk/tachiyomi-all.kavita-v1.4.26.apk").toString(), kavita.apkUrl)
            assertEquals(server.url("/kavita/icon/eu.kanade.tachiyomi.extension.all.kavita.png").toString(), kavita.iconUrl)
            assertEquals("1.4", kavita.extensionLib)
            assertEquals(7266875667263635239L, kavita.sources.first().id)
        }

    @Test
    fun `legacy suwayomi repo parses source ids above 2^53`() =
        runTest {
            val store = client.fetchStore(server.url("/suwayomi/index.min.json").toString())
            val ext = client.fetchExtensions(store).single()
            assertEquals("eu.kanade.tachiyomi.extension.all.tachidesk", ext.pkgName)
            assertEquals(3100117499901280806L, ext.sources.single().id)
            assertEquals(29L, ext.versionCode)
        }

    @Test
    fun `jsdelivr mirror rewrites github raw urls`() {
        assertEquals(
            "https://cdn.jsdelivr.net/gh/example/extensions@repo/index.pb",
            JsDelivr.mirror("https://github.com/example/extensions/raw/repo/index.pb"),
        )
        assertEquals(
            "https://cdn.jsdelivr.net/gh/Kareadita/tach-extension@repo/apk/a.apk",
            JsDelivr.mirror("https://raw.githubusercontent.com/Kareadita/tach-extension/repo/apk/a.apk"),
        )
        assertNull(JsDelivr.mirror("https://example.com/index.min.json"))
    }
}
