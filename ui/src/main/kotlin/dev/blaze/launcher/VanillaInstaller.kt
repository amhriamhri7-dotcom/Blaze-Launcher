package dev.blaze.launcher

import dev.blaze.download.AssetIndexRepository
import dev.blaze.download.LibraryResolver
import dev.blaze.download.VerifiedDownloader
import dev.blaze.versions.GameVersion
import dev.blaze.versions.VersionDetailsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File

/**
 * Installs the official Mojang client, common library artifacts and indexed assets.
 * This is an installation stage only; Android native/runtime/renderer adaptation is separate.
 */
class VanillaInstaller(
    private val http: OkHttpClient = OkHttpClient(),
    private val downloader: VerifiedDownloader = VerifiedDownloader(http)
) {
    suspend fun install(version: GameVersion, gameDir: File, progress: (String) -> Unit = {}) {
        withContext(Dispatchers.IO) {
            val versionsDir = File(gameDir, "versions/${version.id}").apply { mkdirs() }
            val librariesDir = File(gameDir, "libraries")
            val assetsDir = File(gameDir, "assets")
            val details = VersionDetailsRepository(http).resolve(version)

            progress("Downloading version metadata…")
            val metadataText = http.newCall(Request.Builder().url(version.url).build()).execute().use { response ->
                check(response.isSuccessful) { "Version metadata HTTP ${response.code}" }
                response.body?.string() ?: error("Empty version metadata")
            }
            File(versionsDir, "${version.id}.json").writeText(metadataText)

            val client = details.client ?: error("This version has no downloadable client JAR")
            progress("Downloading Minecraft client…")
            downloader.download(client.url, File(versionsDir, "${version.id}.jar"), client.sha1)

            progress("Resolving libraries…")
            val artifacts = LibraryResolver().artifacts(details.libraries, "linux", "aarch64")
            coroutineScope {
                val gate = Semaphore(6)
                artifacts.map { artifact ->
                    async(Dispatchers.IO) {
                        gate.withPermit {
                            val target = File(librariesDir, artifact.relativePath)
                            if (!target.isFile || artifact.sha1?.let { expected -> !sha1Matches(target, expected) } == true) {
                                downloader.download(artifact.url, target, artifact.sha1)
                            }
                        }
                    }
                }.awaitAll()
            }

            val assetInfo = details.assetIndex ?: error("Version metadata has no asset index")
            progress("Downloading asset index…")
            val indexFile = File(assetsDir, "indexes/${version.id}.json")
            downloader.download(assetInfo.url, indexFile, assetInfo.sha1)
            val assetIndex = AssetIndexRepository(http).fetch(assetInfo.url)
            progress("Downloading ${assetIndex.objects.size} game assets…")
            coroutineScope {
                val gate = Semaphore(10)
                assetIndex.objects.values.map { asset ->
                    async(Dispatchers.IO) {
                        gate.withPermit {
                            val target = File(assetsDir, "objects/${asset.relativePath}")
                            if (!target.isFile || target.length() != asset.size) {
                                downloader.download(asset.url, target, asset.hash)
                            }
                        }
                    }
                }.awaitAll()
            }
            // Store the version-specific asset index under Mojang's conventional assets/indexes layout.
            val indexJson = JSONObject(indexFile.readText())
            val assetIndexId = JSONObject(metadataText).optJSONObject("assetIndex")?.optString("id")
                ?.takeIf { it.isNotBlank() } ?: version.id
            val conventionalIndex = File(assetsDir, "indexes/$assetIndexId.json")
            if (conventionalIndex.absolutePath != indexFile.absolutePath) {
                conventionalIndex.parentFile?.mkdirs()
                indexFile.copyTo(conventionalIndex, overwrite = true)
            }
            check(indexJson.has("objects")) { "Downloaded asset index is invalid" }
            progress("Installation files downloaded and verified.")
        }
    }

    private fun sha1Matches(file: File, expected: String): Boolean {
        val digest = java.security.MessageDigest.getInstance("SHA-1")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(32 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }.equals(expected, true)
    }
}
