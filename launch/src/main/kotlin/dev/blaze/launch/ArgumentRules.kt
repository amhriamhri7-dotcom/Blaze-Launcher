package dev.blaze.launch

/** Resolves the common Minecraft argument placeholders without shell-string concatenation. */
class ArgumentRules(private val values:Map<String,String>) {
    fun resolve(argument:String):String {
        var result=argument
        values.forEach { (key,value) -> result=result.replace("${'$'}{$key}",value) }
        return result
    }
    fun resolveAll(arguments:List<String>)=arguments.map(::resolve)
    companion object {
        fun legacyArguments(raw:String):List<String> = splitLegacy(raw)
        private fun splitLegacy(raw:String):List<String> {
            val out=mutableListOf<String>(); val token=StringBuilder(); var quoted=false
            raw.forEach { c -> when(c) { '"' -> quoted=!quoted; ' ' , '\t' -> if(quoted) token.append(c) else if(token.isNotEmpty()){out+=token.toString();token.clear()}; else -> token.append(c) } }
            if(token.isNotEmpty()) out+=token.toString()
            require(!quoted) { "Unclosed quote in legacy game arguments" }
            return out
        }
    }
}
