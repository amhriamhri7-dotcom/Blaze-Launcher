package dev.blaze.controls

data class TouchButton(val id:String,val label:String,val x:Float,val y:Float,val width:Float,val height:Float,val action:String)
data class ControlProfile(val name:String,val buttons:List<TouchButton>,val sensitivity:Float=1f) {
    init {
        require(sensitivity in 0.1f..5f)
        require(buttons.map { it.id }.distinct().size==buttons.size)
        buttons.forEach { require(it.x in 0f..1f && it.y in 0f..1f && it.width>0f && it.height>0f) }
    }
    companion object {
        fun default()=ControlProfile("Default",listOf(
            TouchButton("forward","↑",0.82f,0.62f,0.12f,0.12f,"forward"),
            TouchButton("back","↓",0.82f,0.86f,0.12f,0.12f,"back"),
            TouchButton("left","←",0.70f,0.74f,0.12f,0.12f,"left"),
            TouchButton("right","→",0.94f,0.74f,0.06f,0.12f,"right"),
            TouchButton("jump","JUMP",0.86f,0.40f,0.12f,0.12f,"jump")
        ))
    }
}
