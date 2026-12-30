package dev.blaze.launch

data class LaunchSpec(val javaExecutable:String,val workingDirectory:String,val jvmArguments:List<String>,val gameArguments:List<String>,val environment:Map<String,String> = emptyMap()) {
    fun command(classPath:String,mainClass:String):List<String> = buildList {
        add(javaExecutable); addAll(jvmArguments); add("-cp"); add(classPath); add(mainClass); addAll(gameArguments)
    }
}
data class LaunchResult(val processId:Long,val exitCode:Int?)

/** Process adapter for a verified Android-compatible Java runtime supplied by the runtime manager. */
class RuntimeProcessLauncher {
    fun start(spec:LaunchSpec,classPath:String,mainClass:String):Process {
        val process=ProcessBuilder(spec.command(classPath,mainClass))
            .directory(java.io.File(spec.workingDirectory))
            .redirectErrorStream(true)
        process.environment().putAll(spec.environment)
        return process.start()
    }
}
