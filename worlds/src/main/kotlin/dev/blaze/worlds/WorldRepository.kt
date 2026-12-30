package dev.blaze.worlds
import java.io.File
data class WorldSave(val folder:File,val displayName:String,val modifiedAt:Long)
class WorldRepository(private val gameDirectory:File) {
 fun list():List<WorldSave>{val saves=File(gameDirectory,"saves");return saves.listFiles()?.filter{it.isDirectory&&File(it,"level.dat").isFile}?.map{d->val n=File(d,"levelname.txt").takeIf{it.isFile}?.readText()?.trim()?.takeIf{it.isNotEmpty()}?:d.name;WorldSave(d,n,d.lastModified())}?.sortedByDescending{it.modifiedAt}.orEmpty()}
 fun rename(world:WorldSave,newFolderName:String){require(newFolderName.isNotBlank()&&newFolderName.none{it=='/'||it=='\\'}){"Invalid folder name"};val target=File(world.folder.parentFile,newFolderName);require(!target.exists()){"Target already exists"};check(world.folder.renameTo(target)){"Rename failed"}}
}
