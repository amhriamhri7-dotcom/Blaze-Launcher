package dev.blaze.download

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

data class AssetObject(val hash:String,val size:Long) {
    val relativePath:String get()="${hash.substring(0,2)}/$hash"
    val url:String get()="https://resources.download.minecraft.net/$relativePath"
}
data class AssetIndex(val objects:Map<String,AssetObject>)
class AssetIndexRepository(private val http:OkHttpClient=OkHttpClient()) {
    suspend fun fetch(url:String):AssetIndex=withContext(Dispatchers.IO) {
        http.newCall(Request.Builder().url(url).build()).execute().use { r ->
            check(r.isSuccessful) { "Asset index HTTP ${r.code}" }
            val objects=JSONObject(r.body!!.string()).getJSONObject("objects")
            val map=buildMap { val keys=objects.keys(); while(keys.hasNext()) { val k=keys.next(); val o=objects.getJSONObject(k); put(k,AssetObject(o.getString("hash"),o.getLong("size"))) } }
            AssetIndex(map)
        }
    }
}
