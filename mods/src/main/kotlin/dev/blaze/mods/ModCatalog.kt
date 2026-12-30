package dev.blaze.mods

import java.io.File

enum class CatalogContentKind(val folder: String) {
    MOD("mods"), RESOURCE_PACK("resourcepacks"), SHADER("shaderpacks")
}

data class CatalogContentEntry(
    val file: File,
    val kind: CatalogContentKind,
    val enabled: Boolean
)

class ModCatalog(private val gameDirectory: File) {
    fun list(kind: CatalogContentKind): List<CatalogContentEntry> {
        val dir = File(gameDirectory, kind.folder)
        if (!dir.exists()) dir.mkdirs()
        return dir.listFiles()
            ?.filter { it.isFile && it.extension.lowercase() in setOf("jar", "zip") }
            ?.sortedBy { it.name.lowercase() }
            ?.map { CatalogContentEntry(it, kind, !it.name.endsWith(".disabled")) }
            .orEmpty()
    }

    fun setEnabled(entry: CatalogContentEntry, enabled: Boolean): CatalogContentEntry {
        require(entry.file.canonicalFile.parentFile == File(gameDirectory, entry.kind.folder).canonicalFile) {
            "Content file is outside its managed directory"
        }
        val target = File(
            entry.file.parentFile,
            entry.file.name.removeSuffix(".disabled") + if (enabled) "" else ".disabled"
        )
        if (entry.file != target) check(entry.file.renameTo(target)) {
            "Could not rename ${entry.file.name}"
        }
        return entry.copy(file = target, enabled = enabled)
    }

    fun remove(entry: CatalogContentEntry) {
        require(entry.file.canonicalFile.parentFile == File(gameDirectory, entry.kind.folder).canonicalFile)
        check(entry.file.delete()) { "Could not delete ${entry.file.name}" }
    }
}
