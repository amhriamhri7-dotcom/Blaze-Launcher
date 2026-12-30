package dev.blaze.launcher
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{BlazeApp()}}}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun BlazeApp(){
 var page by remember{mutableStateOf("Home")}
 MaterialTheme { Scaffold(topBar={TopAppBar(title={Text("Blaze Launcher")})}){pad->
  Row(Modifier.fillMaxSize().padding(pad)){
   NavigationRail{listOf("Home","Versions","Accounts","Mods","Worlds","Controls","Settings").forEach{p->NavigationRailItem(selected=page==p,onClick={page=p},icon={},label={Text(p)},alwaysShowLabel=true)}}
   LazyColumn(Modifier.fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
    item{Text(page,style=MaterialTheme.typography.headlineMedium)}
    item{Text("Minecraft: Java Edition on Android")}
    item{Card{Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text("Blaze Launcher foundation",style=MaterialTheme.typography.titleLarge);Text("Version metadata and verified download primitives are available. Configure Microsoft OAuth and install an Android-compatible Java runtime to proceed.")}}}
    item{Button(onClick={page="Versions"}){Text("Browse versions")}}
   }
  }
 }}
}
