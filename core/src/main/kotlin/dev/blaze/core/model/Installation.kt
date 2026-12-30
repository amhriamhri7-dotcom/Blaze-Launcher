package dev.blaze.core.model

/** A configured Minecraft installation. */
data class Installation(
    val id: String,
    val displayName: String,
    val minecraftVersion: String,
    val loader: Loader = Loader.VANILLA,
    val gameDirectory: String,
    val javaMajorVersion: Int
) {
    init {
        require(id.isNotBlank())
        require(minecraftVersion.isNotBlank())
        require(javaMajorVersion >= 8)
    }
}

enum class Loader { VANILLA, FABRIC, QUILT, FORGE, NEOFORGE, OPTIFINE, LITELOADER }
