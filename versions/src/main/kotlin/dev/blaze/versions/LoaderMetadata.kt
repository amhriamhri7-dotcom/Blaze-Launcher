package dev.blaze.versions

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray

enum class LoaderKind { FABRIC, QUILT, FORGE, OPTIFINE }
data class LoaderRelease(val kind:LoaderKind,val version:String,val minecraftVersion:String,val stable:Boolean)
class LoaderMetadataRepository(private val http:OkHttpClient=OkHttpClient()) {
    suspend fun fabric(gameVersion:String):List<LoaderRelease> = fetchArray("https://meta.fabricmc.net/v2/versions/loader/$gameVersion")
        .let { a -> (0 until a.length()).map { val l=a.getJSONObject(it).getJSONObject("loader"); LoaderRelease(LoaderKind.FABRIC,l.getString("version"),gameVersion,l.optBoolean("stable")) } }
    suspend fun quilt(gameVersion:String):List<LoaderRelease> = fetchArray("https://meta.quiltmc.org/v3/versions/loader/$gameVersion")
        .let { a -> (0 until a.length()).map { val l=a.getJSONObject(it).getJSONObject("loader"); LoaderRelease(LoaderKind.QUILT,l.getString("version"),gameVersion,l.optBoolean("stable")) } }
    private suspend fun fetchArray(url:String):JSONArray=withContext(Dispatchers.IO) {
        http.newCall(Request.Builder().url(url).build()).execute().use { r -> check(r.isSuccessful) { "Loader metadata HTTP ${r.code}" }; JSONArray(r.body!!.string()) }
    }
    // Forge and OptiFine installation require installer-specific patching; metadata discovery alone is not installation.
}
