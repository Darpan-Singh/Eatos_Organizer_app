package com.thrillathon.tenant.api

import android.graphics.Bitmap
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * API service for file upload operations
 */
class UploadApiService(private val token: String) {

    private val baseUrl = ApiConstants.BASE_URL
    private val TAG = "UploadApiService"

    /**
     * Upload an image to the server
     */
    suspend fun uploadImage(bitmap: Bitmap): JSONObject? = withContext(Dispatchers.IO) {
        try {
            val urlString = "$baseUrl/api/upload"
            Log.d(TAG, "Upload Request URL: $urlString")
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            
            val boundary = UUID.randomUUID().toString()
            connection.requestMethod = "POST"
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
            connection.doOutput = true
            connection.connectTimeout = 30000
            connection.readTimeout = 30000

            Log.d(TAG, "Connecting to upload image... Token: ${token.take(10)}...")
            
            val outputStream = DataOutputStream(connection.outputStream)
            
            // Add image part
            outputStream.writeBytes("--$boundary\r\n")
            outputStream.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"upload.jpg\"\r\n")
            outputStream.writeBytes("Content-Type: image/jpeg\r\n\r\n")
            
            val bos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, bos)
            outputStream.write(bos.toByteArray())
            
            outputStream.writeBytes("\r\n")
            outputStream.writeBytes("--$boundary--\r\n")
            outputStream.flush()
            outputStream.close()
            
            val responseCode = connection.responseCode
            Log.d(TAG, "Upload Response Code: $responseCode")
            
            return@withContext if (responseCode == HttpURLConnection.HTTP_OK || responseCode == 201) {
                val response = readResponse(connection)
                Log.d(TAG, "Upload Full Response: $response")
                JSONObject(response)
            } else {
                val errorResponse = readErrorResponse(connection)
                Log.e(TAG, "Upload Error Response ($responseCode): $errorResponse")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Upload Exception: ${e.message}", e)
            null
        }
    }

    private fun readResponse(connection: HttpURLConnection): String {
        return BufferedReader(InputStreamReader(connection.inputStream)).use { reader ->
            reader.readText()
        }
    }

    private fun readErrorResponse(connection: HttpURLConnection): String {
        return try {
            BufferedReader(InputStreamReader(connection.errorStream)).use { reader ->
                reader.readText()
            }
        } catch (e: Exception) {
            "Unknown error"
        }
    }
}
