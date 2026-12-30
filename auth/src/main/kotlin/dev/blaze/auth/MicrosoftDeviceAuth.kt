package dev.blaze.auth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

data class DeviceCode(val userCode: String, val verificationUri: String, val deviceCode: String, val intervalSeconds: Long, val expiresInSeconds: Long)
data class OAuthToken(val accessToken: String, val refreshToken: String?, val expiresInSeconds: Long)

/** Microsoft OAuth device-code flow. Supply an application client ID from your Azure app registration. */
class MicrosoftDeviceAuth(private val clientId: String, private val http: OkHttpClient = OkHttpClient()) {
    init { require(clientId.isNotBlank()) { "Microsoft OAuth client ID is required" } }
    suspend fun requestDeviceCode(): DeviceCode = withContext(Dispatchers.IO) {
        val body = FormBody.Builder().add("client_id", clientId).add("scope", "XboxLive.signin offline_access").build()
        val req = Request.Builder().url("https://login.microsoftonline.com/consumers/oauth2/v2.0/devicecode").post(body).build()
        http.newCall(req).execute().use { r -> check(r.isSuccessful) { "Device-code request failed: HTTP ${r.code}" }; val j=JSONObject(r.body!!.string()); DeviceCode(j.getString("user_code"),j.getString("verification_uri"),j.getString("device_code"),j.optLong("interval",5),j.getLong("expires_in")) }
    }
    suspend fun pollToken(code: DeviceCode): OAuthToken = withContext(Dispatchers.IO) {
        val until = System.currentTimeMillis() + code.expiresInSeconds * 1000
        var pollInterval = code.intervalSeconds.coerceAtLeast(5)
        while (System.currentTimeMillis() < until) {
            val body=FormBody.Builder().add("grant_type","urn:ietf:params:oauth:grant-type:device_code").add("client_id",clientId).add("device_code",code.deviceCode).build()
            val req=Request.Builder().url("https://login.microsoftonline.com/consumers/oauth2/v2.0/token").post(body).build()
            http.newCall(req).execute().use { r ->
                val raw=r.body?.string().orEmpty(); val j=JSONObject(raw)
                if (r.isSuccessful) return@withContext OAuthToken(j.getString("access_token"),j.optString("refresh_token").takeIf { it.isNotBlank() },j.optLong("expires_in"))
                when(j.optString("error")) { "authorization_pending" -> Unit; "slow_down" -> pollInterval = (pollInterval + 5).coerceAtMost(60); else -> error("Microsoft sign-in failed: ${j.optString("error_description",j.optString("error"))}") }
            }
            delay(pollInterval * 1000)
        }
        error("Microsoft device code expired")
    }
}
