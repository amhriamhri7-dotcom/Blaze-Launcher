package dev.blaze.download

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.security.MessageDigest

class VerifiedDownloader(private val http:OkHttpClient=OkHttpClient()) {
    suspend fun download(url:String,destination:File,expectedSha1:String?=null):File = withContext(Dispatchers.IO) {
        destination.parentFile?.mkdirs()
        val temp=File(destination.parentFile,destination.name+".part")
        val request=Request.Builder().url(url).build()
        try {
            http.newCall(request).execute().use { response ->
                check(response.isSuccessful) { "Download failed: HTTP ${response.code} ($url)" }
                val body=response.body ?: error("Empty response body")
                body.byteStream().use { input -> temp.outputStream().use { output -> input.copyTo(output) } }
            }
            if(expectedSha1!=null) {
                val sha1 = MessageDigest.getInstance("SHA-1")
                temp.inputStream().buffered().use { input ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        sha1.update(buffer, 0, count)
                    }
                }
                val digest = sha1.digest().joinToString("") { "%02x".format(it) }
                check(digest.equals(expectedSha1,ignoreCase=true)) { "SHA-1 mismatch for $url" }
            }
            check(temp.renameTo(destination)) { "Could not move verified download into place" }
            destination
        } catch(t:Throwable) { temp.delete(); throw t }
    }
}
