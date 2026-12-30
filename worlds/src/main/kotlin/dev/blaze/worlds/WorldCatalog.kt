package dev.blaze.worlds

import java.io.File

data class WorldEntry(val directory:File,val levelName:String,val lastPlayed:Long,val versionName:String)
class WorldCatalog(private val savesDirectory:File) {
    fun list():List<WorldEntry> {
        if(!savesDirectory.exists()) savesDirectory.mkdirs()
        return savesDirectory.listFiles()?.filter { it.isDirectory && File(it,"level.dat").isFile }
            ?.map { dir -> read(dir) }?.sortedByDescending { it.lastPlayed }.orEmpty()
    }
    private fun read(dir:File):WorldEntry {
        // NBT is binary; until an NBT reader is integrated, expose safe filesystem metadata.
        val level=File(dir,"level.dat")
        return WorldEntry(dir,dir.name,level.lastModified(),"Unknown")
    }
    fun backup(world:WorldEntry,destination:File) {
        require(world.directory.canonicalFile.parentFile==savesDirectory.canonicalFile)
        require(!destination.exists())
        destination.parentFile?.mkdirs()
        world.directory.copyRecursively(destination,overwrite=false)
    }
}
