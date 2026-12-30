package dev.blaze.versions

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

data class DownloadInfo(val url:String,val sha1:String?,val size:Long?)
data class VersionDetails(
    val id:String,val mainClass:String,val minecraftArguments:String?,
    val arguments:JSONObject?,val assetIndex:DownloadInfo?,val client:DownloadInfo?,
    val libraries:List<JSONObject>,val javaMajorVersion:Int
)
class VersionDetailsRepository(private val http:OkHttpClient=OkHttpClient()) {
    suspend fun resolve(version:GameVersion):VersionDetails=withContext(Dispatchers.IO) {
        val req=Request.Builder().url(version.url).build()
        http.newCall(req).execute().use { r ->
            check(r.isSuccessful) { "Version metadata HTTP ${r.code}" }
            val j=JSONObject(r.body!!.string())
            fun info(o:JSONObject?):DownloadInfo?=o?.let { DownloadInfo(it.getString("url"),it.optString("sha1").takeIf(String::isNotBlank),if(it.has("size"))it.getLong("size") else null) }
            val asset=j.optJSONObject("assetIndex")
            val java=j.optJSONObject("javaVersion")
            VersionDetails(j.getString("id"),j.optString("mainClass"),j.optString("minecraftArguments").takeIf(String::isNotBlank),
                j.optJSONObject("arguments"),info(asset),info(j.optJSONObject("downloads")?.optJSONObject("client")),
                (0 until j.optJSONArray("libraries").length()).map { j.getJSONArray("libraries").getJSONObject(it) },
                java?.optInt("majorVersion",8) ?: 8)
        }
    }
}
