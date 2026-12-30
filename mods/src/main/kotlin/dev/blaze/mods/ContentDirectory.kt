package dev.blaze.mods

import java.io.File

enum class ManagedContent { MODS, RESOURCE_PACKS, SHADERS }
data class ContentEntry(val file:File,val enabled:Boolean,val extension:String)
class ContentDirectory(private val gameDir:File) {
    fun list(type:ManagedContent):List<ContentEntry> {
        val dir=directory(type); if(!dir.exists()) return emptyList()
        return dir.listFiles()?.filter { it.isFile }?.sortedBy { it.name.lowercase() }?.map { ContentEntry(it,!it.name.endsWith(".disabled"),it.extension.lowercase()) }.orEmpty()
    }
    fun setEnabled(file:File,enabled:Boolean):File {
        require(file.parentFile?.canonicalFile==directoryForExisting(file).canonicalFile) { "File is outside managed content folders" }
        val target=File(file.parentFile,file.name.removeSuffix(".disabled") + if(enabled) "" else ".disabled")
        if(file!=target) check(file.renameTo(target)) { "Could not rename content file" }
        return target
    }
    private fun directory(type:ManagedContent)=File(gameDir,when(type){ManagedContent.MODS->"mods";ManagedContent.RESOURCE_PACKS->"resourcepacks";ManagedContent.SHADERS->"shaderpacks"}).apply { mkdirs() }
    private fun directoryForExisting(file:File)=file.parentFile ?: error("Invalid file")
}
