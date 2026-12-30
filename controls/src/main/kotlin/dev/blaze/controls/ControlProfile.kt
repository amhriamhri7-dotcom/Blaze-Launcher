package dev.blaze.controls

data class ControlProfile(
    val name: String,
    val buttons: List<TouchButton>,
    val sensitivity: Float = 1f
) {
    init {
        require(name.isNotBlank())
        require(sensitivity in 0.1f..5f)
        require(buttons.map { it.id }.distinct().size == buttons.size)
        require(buttons.all {
            it.x in 0f..1f && it.y in 0f..1f &&
                it.width > 0f && it.height > 0f &&
                it.x + it.width <= 1f && it.y + it.height <= 1f
        })
    }

    companion object {
        fun default() = ControlProfile(
            name = "Default",
            buttons = listOf(
                TouchButton("forward", "↑", 0.82f, 0.62f, 0.12f, 0.12f, GameAction.FORWARD),
                TouchButton("back", "↓", 0.82f, 0.86f, 0.12f, 0.12f, GameAction.BACK),
                TouchButton("left", "←", 0.70f, 0.74f, 0.12f, 0.12f, GameAction.LEFT),
                TouchButton("right", "→", 0.90f, 0.74f, 0.08f, 0.12f, GameAction.RIGHT),
                TouchButton("jump", "JUMP", 0.86f, 0.40f, 0.12f, 0.12f, GameAction.JUMP)
            )
        )
    }
}
