package dev.blaze.controls
enum class GameAction{FORWARD,BACK,LEFT,RIGHT,JUMP,SNEAK,SPRINT,ATTACK,USE,INVENTORY,CHAT}
data class TouchButton(val id:String,val label:String,val x:Float,val y:Float,val width:Float,val height:Float,val action:GameAction)
data class ControlLayout(val buttons:List<TouchButton>) {
 init{require(buttons.map{it.id}.distinct().size==buttons.size);require(buttons.all{it.x in 0f..1f&&it.y in 0f..1f&&it.width>0&&it.height>0})}
 companion object { fun default()=ControlLayout(listOf(TouchButton("forward","↑",.12f,.68f,.12f,.12f,GameAction.FORWARD),TouchButton("back","↓",.12f,.88f,.12f,.12f,GameAction.BACK),TouchButton("left","←",.01f,.78f,.12f,.12f,GameAction.LEFT),TouchButton("right","→",.23f,.78f,.12f,.12f,GameAction.RIGHT),TouchButton("jump","Jump",.86f,.78f,.12f,.12f,GameAction.JUMP),TouchButton("attack","Hit",.72f,.78f,.12f,.12f,GameAction.ATTACK))) }
}
