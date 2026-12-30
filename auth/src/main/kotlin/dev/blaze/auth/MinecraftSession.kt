package dev.blaze.auth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

data class MinecraftSession(val accessToken:String,val username:String,val uuid:String,val expiresAtEpochMs:Long)
data class XboxIdentity(val userHash:String,val xstsToken:String)

/**
 * Completes the Microsoft -> Xbox Live -> XSTS -> Minecraft Services exchange.
 * Microsoft OAuth must be requested with XboxLive.signin and offline_access scopes.
 */
class MinecraftAuthenticator(private val http:OkHttpClient=OkHttpClient()) {
    private val jsonType="application/json; charset=utf-8".toMediaType()
    suspend fun authenticate(microsoftAccessToken:String):MinecraftSession=withContext(Dispatchers.IO) {
        require(microsoftAccessToken.isNotBlank())
        val xbox=post("https://user.auth.xboxlive.com/user/authenticate",JSONObject()
            .put("Properties",JSONObject().put("AuthMethod","RPS").put("SiteName","user.auth.xboxlive.com").put("RpsTicket","d=$microsoftAccessToken"))
            .put("RelyingParty","http://auth.xboxlive.com").put("TokenType","JWT"))
        val userHash=xbox.getJSONObject("DisplayClaims").getJSONArray("xui").getJSONObject(0).getString("uhs")
        val xsts=post("https://xsts.auth.xboxlive.com/xsts/authorize",JSONObject()
            .put("Properties",JSONObject().put("SandboxId","RETAIL").put("UserTokens",org.json.JSONArray().put(xbox.getString("Token"))))
            .put("RelyingParty","rp://api.minecraftservices.com/").put("TokenType","JWT"))
        val xui=xsts.getJSONObject("DisplayClaims").getJSONArray("xui").getJSONObject(0)
        val identity= xui.optString("uhs",userHash)
        val mc=post("https://api.minecraftservices.com/authentication/login_with_xbox",JSONObject()
            .put("identityToken","XBL3.0 x$identity:${xsts.getString("Token")}"))
        val access=mc.getString("access_token")
        val profile=Request.Builder().url("https://api.minecraftservices.com/minecraft/profile")
            .header("Authorization","Bearer $access").get().build()
        http.newCall(profile).execute().use { r ->
            val raw=r.body?.string().orEmpty()
            check(r.isSuccessful) { "Minecraft profile request failed (HTTP ${r.code}): $raw" }
            val p=JSONObject(raw)
            MinecraftSession(access,p.getString("name"),p.getString("id"),System.currentTimeMillis()+mc.optLong("expires_in",0)*1000)
        }
    }
    private fun post(url:String,payload:JSONObject):JSONObject {
        val req=Request.Builder().url(url).post(payload.toString().toRequestBody(jsonType)).build()
        http.newCall(req).execute().use { r ->
            val raw=r.body?.string().orEmpty()
            check(r.isSuccessful) { "Authentication request failed (HTTP ${r.code}): $raw" }
            return JSONObject(raw)
        }
    }
}
