package dev.ridill.oar.settings.data.remote

import dev.ridill.oar.account.domain.service.AuthorizationResponse
import dev.ridill.oar.account.domain.service.AuthorizationService
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.url
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import dev.ridill.oar.util.assertThat
import io.ktor.utils.io.readRemaining
import kotlinx.coroutines.test.runTest
import kotlinx.io.readByteArray
import kotlinx.serialization.json.Json
import okio.FileSystem
import okio.IOException
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertFailsWith

class GDriveApiTest {

    private val requests = mutableListOf<HttpRequestData>()

    private val jsonHeaders = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())

    private fun api(
        token: suspend () -> String = { "tok" },
        handler: suspend io.ktor.client.engine.mock.MockRequestHandleScope.(HttpRequestData) -> io.ktor.client.request.HttpResponseData
    ): GDriveApi {
        val authService = object : AuthorizationService {
            override suspend fun requestAuthorization() = throw UnsupportedOperationException()
            override fun verifyAuthorizationResponse(response: AuthorizationResponse) = Unit
            override suspend fun getAccessToken(): String = token()
        }
        val client = HttpClient(MockEngine { request ->
            requests += request
            handler(request)
        }) {
            expectSuccess = true
            defaultRequest { url("https://www.googleapis.com/") }
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            install(GoogleAccessTokenPlugin) { this.authorizationService = authService }
        }
        return GDriveApi(client, FileSystem.SYSTEM)
    }

    @Test
    fun getFilesList_sendsQueryAndBearerToken_andParsesResponse() = runTest {
        val api = api {
            respond(
                """{"files":[{"id":"f1","name":"n","parents":["p"],"appProperties":{"k":"v"}}]}""",
                headers = jsonHeaders
            )
        }

        val files = api.getFilesList("trashed=false").files

        assertThat(files.single().id).isEqualTo("f1")
        assertThat(files.single().appProperties).isEqualTo(mapOf("k" to "v"))
        val request = requests.single()
        assertThat(request.headers[HttpHeaders.Authorization]).isEqualTo("Bearer tok")
        assertThat(request.url.encodedPath).isEqualTo("/drive/v3/files")
        assertThat(request.url.parameters["q"]).isEqualTo("trashed=false")
        assertThat(request.url.parameters["spaces"]).isEqualTo("appDataFolder")
        assertThat(request.url.parameters["orderBy"]).isEqualTo("createdTime desc")
        assertThat(request.url.parameters["fields"]).isEqualTo("files(id,name,parents,appProperties)")
    }

    @Test
    fun tokenFailure_throwsGoogleAuthorizationRequired_andSendsNoRequest() = runTest {
        val api = api(token = { throw IllegalStateException("revoked") }) { respond("{}") }

        val e = assertFailsWith<GoogleAuthorizationRequiredException> { api.getFilesList("x") }

        assertThat(e).isInstanceOf(IOException::class)
        assertThat(requests).isEmpty()
    }

    @Test
    fun errorResponse_throwsResponseExceptionWithCodeAndBody() = runTest {
        val api = api { respondError(HttpStatusCode.Unauthorized, """{"error":"x"}""", jsonHeaders) }

        val e = try {
            api.getFilesList("x"); null
        } catch (e: ResponseException) {
            e
        }

        assertThat(e).isNotNull()
        assertThat(e!!.response.status.value).isEqualTo(401)
        assertThat(e.response.bodyAsText()).isEqualTo("""{"error":"x"}""")
    }

    @Test
    fun uploadFile_sendsMultipartWithMetadataAndMedia() = runTest {
        val file = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "backup-${Random.nextLong().toULong()}.bak"
        FileSystem.SYSTEM.write(file) { writeUtf8("PAYLOAD") }
        val api = api {
            respond(
                """{"id":"new","name":"n","parents":["p"]}""",
                headers = jsonHeaders
            )
        }

        val result = api.uploadFile("""{"name":"n"}""", file, "application/octet-stream")

        assertThat(result.id).isEqualTo("new")
        val request = requests.single()
        assertThat(request.method).isEqualTo(HttpMethod.Post)
        assertThat(request.url.encodedPath).isEqualTo("/upload/drive/v3/files")
        assertThat(request.url.parameters["uploadType"]).isEqualTo("multipart")
        val body = request.body.toByteArray().decodeToString()
        val boundary = request.body.contentType!!.parameter("boundary")!!
        assertThat(request.body.contentType.toString()).startsWith("multipart/related")
        assertThat(body).isEqualTo(
            "--$boundary\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n" +
                    """{"name":"n"}""" + "\r\n--$boundary\r\n" +
                    "Content-Type: application/octet-stream\r\n\r\nPAYLOAD\r\n--$boundary--\r\n"
        )
        assertThat(body).doesNotContain("form-data")
        FileSystem.SYSTEM.delete(file)
    }

    @Test
    fun createFolder_postsMetadataOnly() = runTest {
        val api = api { respond("""{"id":"d","name":"n","parents":["appDataFolder"]}""", headers = jsonHeaders) }

        assertThat(api.createFolder("""{"name":"n"}""").id).isEqualTo("d")

        val request = requests.single()
        assertThat(request.url.parameters["fields"]).isEqualTo("id,name,parents")
        assertThat(request.url.encodedPath).isEqualTo("/drive/v3/files")
        assertThat(request.body.toByteArray().decodeToString()).isEqualTo("""{"name":"n"}""")
    }

    @Test
    fun downloadFile_streamsContent() = runTest {
        val api = api { respond("hello-bytes", headers = headersOf(HttpHeaders.ContentType, "application/octet-stream")) }

        val text = api.downloadFile("abc") { it.readRemaining().readByteArray().decodeToString() }

        assertThat(text).isEqualTo("hello-bytes")
        val request = requests.single()
        assertThat(request.url.encodedPath).isEqualTo("/drive/v3/files/abc")
        assertThat(request.url.parameters["alt"]).isEqualTo("media")
        assertThat(request.url.parameters["acknowledgeAbuse"]).isEqualTo("true")
    }

    @Test
    fun deleteFile_sendsDelete_andToleratesEmptyBody() = runTest {
        val api = api { respond("", HttpStatusCode.NoContent) }

        api.deleteFile("abc")

        assertThat(requests.single().method).isEqualTo(HttpMethod.Delete)
        assertThat(requests.single().url.encodedPath).isEqualTo("/drive/v3/files/abc")
    }
}
