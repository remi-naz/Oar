package dev.ridill.oar.settings.data.remote

import dev.ridill.oar.settings.data.remote.dto.GDriveFileDto
import dev.ridill.oar.settings.data.remote.dto.GDriveFilesListResponse
import dev.ridill.oar.settings.data.repository.APP_DATA_SPACE
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.forms.InputProvider
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.streams.asInput
import java.io.File

/**
 * Google Drive REST calls used for backups.
 * Any non-2xx response throws a Ktor `ResponseException` (the client is configured with `expectSuccess`).
 */
class GDriveApi(
    private val client: HttpClient
) {

    companion object {
        const val APP_PROPERTIES_KEY_HASH_SALT = "hashSalt"
        const val APP_PROPERTIES_KEY_BACKUP_TIMESTAMP = "backupTimestamp"
        const val APP_PROPERTIES_KEY_ENCRYPTION_SCHEME = "encryptionScheme"
    }

    /** @param metadataJson JSON body describing the folder to create */
    suspend fun createFolder(metadataJson: String): GDriveFileDto = client.submitFormWithBinaryData(
        url = "upload/drive/v3/files",
        formData = formData {
            append(METADATA_PART_KEY, metadataJson, jsonPartHeaders())
        }
    ) {
        parameter("spaces", APP_DATA_SPACE)
        parameter("fields", QUERY_PARAM_FIELDS_FOLDER)
    }.body()

    /** @param metadataJson JSON body describing the file (name, parents, appProperties) */
    suspend fun uploadFile(
        metadataJson: String,
        file: File,
        mimeType: String
    ): GDriveFileDto = client.submitFormWithBinaryData(
        url = "upload/drive/v3/files",
        formData = formData {
            append(METADATA_PART_KEY, metadataJson, jsonPartHeaders())
            append(
                MEDIA_PART_KEY,
                InputProvider(file.length()) { file.inputStream().asInput() },
                Headers.build {
                    append(HttpHeaders.ContentType, mimeType)
                    append(
                        HttpHeaders.ContentDisposition,
                        "form-data; name=\"$MEDIA_PART_KEY\"; filename=\"${file.name}\""
                    )
                }
            )
        }
    ) {
        parameter("uploadType", "multipart")
        parameter("spaces", APP_DATA_SPACE)
        parameter("fields", QUERY_PARAM_FIELDS_FILE)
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

    private fun jsonPartHeaders() = Headers.build {
        append(HttpHeaders.ContentType, ContentType.Application.Json.toString())
    }
}

private const val ORDER_BY_NEWEST_FIRST = "createdTime desc"
private const val QUERY_PARAM_FILE_FIELDS = "files(id,name,parents,appProperties)"
private const val QUERY_PARAM_FIELDS_FOLDER = "id,name,parents"
private const val QUERY_PARAM_FIELDS_FILE = "id,name,parents,appProperties"
const val METADATA_PART_KEY = "Metadata"
const val MEDIA_PART_KEY = "Media"
