package dev.blaze.download

import org.json.JSONObject

data class LibraryArtifact(val name:String,val url:String,val sha1:String?,val size:Long?,val relativePath:String)
class LibraryResolver {
    fun artifacts(libraries:List<JSONObject>,osName:String,osArch:String):List<LibraryArtifact> =
        libraries.mapNotNull { lib ->
            val rules=lib.optJSONArray("rules")
            if(rules!=null && !allowed(rules,osName,osArch)) return@mapNotNull null
            val downloads=lib.optJSONObject("downloads") ?: return@mapNotNull null
            val artifact=downloads.optJSONObject("artifact") ?: return@mapNotNull null
            val path=artifact.optString("path").takeIf(String::isNotBlank) ?: return@mapNotNull null
            LibraryArtifact(lib.getString("name"),artifact.getString("url"),artifact.optString("sha1").takeIf(String::isNotBlank),
                if(artifact.has("size"))artifact.getLong("size") else null,path)
        }
    private fun allowed(rules:org.json.JSONArray,os:String,arch:String):Boolean {
        var result=false
        for(i in 0 until rules.length()) {
            val rule=rules.getJSONObject(i); val action=rule.optString("action")
            val osRule=rule.optJSONObject("os")
            val matches=osRule==null || (osRule.optString("name").let { it.isBlank() || it==os } &&
                osRule.optString("arch").let { it.isBlank() || it==arch })
            if(matches) result=action=="allow"
        }
        return result
    }
}
