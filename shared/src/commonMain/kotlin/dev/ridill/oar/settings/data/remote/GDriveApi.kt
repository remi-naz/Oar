package dev.ridill.oar.settings.data.remote

import dev.ridill.oar.settings.data.remote.dto.GDriveFileDto
import dev.ridill.oar.settings.data.remote.dto.GDriveFilesListResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.content.OutgoingContent
import io.ktor.http.content.TextContent
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.ByteWriteChannel
import io.ktor.utils.io.writeFully
import okio.FileSystem
import okio.Path
import okio.buffer
import okio.use
import kotlin.uuid.Uuid

/**
 * Google Drive REST calls used for backups.
 * Any non-2xx response throws a Ktor `ResponseException` (the client is configured with `expectSuccess`).
 */
class GDriveApi(
    private val client: HttpClient,
    private val fileSystem: FileSystem
) {

    companion object {
        const val APP_PROPERTIES_KEY_HASH_SALT = "hashSalt"
        const val APP_PROPERTIES_KEY_BACKUP_TIMESTAMP = "backupTimestamp"
        const val APP_PROPERTIES_KEY_ENCRYPTION_SCHEME = "encryptionScheme"
    }

    /** @param metadataJson JSON body describing the folder to create */
    suspend fun createFolder(metadataJson: String): GDriveFileDto = client.post("drive/v3/files") {
        parameter("fields", QUERY_PARAM_FIELDS_FOLDER)
        setBody(TextContent(metadataJson, ContentType.Application.Json))
    }.body()

    /**
     * Drive's multipart upload requires `multipart/related` (metadata part, then media part),
     * which Ktor's form-data helpers cannot produce.
     * @param metadataJson JSON body describing the file (name, parents, appProperties)
     */
    suspend fun uploadFile(
        metadataJson: String,
        file: Path,
        mimeType: String
    ): GDriveFileDto = client.post("upload/drive/v3/files") {
        parameter("uploadType", "multipart")
        parameter("spaces", APP_DATA_SPACE)
        parameter("fields", QUERY_PARAM_FIELDS_FILE)
        setBody(MultipartRelatedContent(metadataJson, fileSystem, file, mimeType))
    }.body()

    suspend fun getFilesList(q: String): GDriveFilesListResponse = client.get("drive/v3/files") {
        parameter("spaces", APP_DATA_SPACE)
        parameter("fields", QUERY_PARAM_FILE_FIELDS)
        parameter("q", q)
        parameter("orderBy", ORDER_BY_NEWEST_FIRST)
    }.body()

    /**
     * Streams the file content into [consume]. The connection stays open only for the duration of [consume].
     */
    suspend fun <T> downloadFile(
        fileId: String,
        consume: suspend (ByteReadChannel) -> T
    ): T = client.prepareGet("drive/v3/files/$fileId") {
        parameter("alt", "media")
        parameter("acknowledgeAbuse", true)
    }.execute { response -> consume(response.bodyAsChannel()) }

    suspend fun deleteFile(fileId: String) {
        client.delete("drive/v3/files/$fileId")
    }

}

internal class MultipartRelatedContent(
    private val metadataJson: String,
    private val fileSystem: FileSystem,
    private val file: Path,
    private val mimeType: String,
    boundary: String = "oar_${Uuid.random().toHexString()}"
) : OutgoingContent.WriteChannelContent() {
    private val head = (
            "--$boundary\r\n" +
                    "Content-Type: application/json; charset=UTF-8\r\n\r\n" +
                    "$metadataJson\r\n" +
                    "--$boundary\r\n" +
                    "Content-Type: $mimeType\r\n\r\n"
            ).encodeToByteArray()
    private val tail = "\r\n--$boundary--\r\n".encodeToByteArray()

    override val contentType: ContentType = ContentType("multipart", "related")
        .withParameter("boundary", boundary)

    override val contentLength: Long =
        head.size + (fileSystem.metadata(file).size ?: 0L) + tail.size

    override suspend fun writeTo(channel: ByteWriteChannel) {
        channel.writeFully(head)
        fileSystem.source(file).buffer().use { input ->
            val buffer = ByteArray(8 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                channel.writeFully(buffer, 0, read)
            }
        }
        channel.writeFully(tail)
    }
}

/** The hidden, app-only Drive space that holds backups (scope `drive.appdata`) */
const val APP_DATA_SPACE = "appDataFolder"
const val G_DRIVE_FOLDER_MIME_TYPE = "application/vnd.google-apps.folder"

private const val ORDER_BY_NEWEST_FIRST = "createdTime desc"
private const val QUERY_PARAM_FILE_FIELDS = "files(id,name,parents,appProperties)"
private const val QUERY_PARAM_FIELDS_FOLDER = "id,name,parents"
private const val QUERY_PARAM_FIELDS_FILE = "id,name,parents,appProperties"
