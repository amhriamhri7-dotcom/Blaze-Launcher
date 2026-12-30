package dev.blaze.versions

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

data class GameVersion(val id:String,val type:String,val url:String,val sha1:String?,val releaseTime:String)
class VersionManifest(private val http:OkHttpClient=OkHttpClient()) {
    suspend fun fetch():List<GameVersion> = withContext(Dispatchers.IO) {
        val req=Request.Builder().url("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json").build()
        http.newCall(req).execute().use { r -> check(r.isSuccessful) { "Version manifest HTTP ${r.code}" }; val root=JSONObject(r.body!!.string()); val a=root.getJSONArray("versions"); (0 until a.length()).map { val v=a.getJSONObject(it); GameVersion(v.getString("id"),v.getString("type"),v.getString("url"),v.optString("sha1").takeIf(String::isNotBlank),v.getString("releaseTime")) } }
    }
}
