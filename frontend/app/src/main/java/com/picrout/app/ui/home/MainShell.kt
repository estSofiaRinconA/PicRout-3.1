package com.picrout.app.ui.home
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import com.picrout.app.data.repositories.AuthViewModel
import com.picrout.app.ui.profile.ProfileScreen
import com.picrout.app.ui.gamification.*
import com.picrout.app.ui.routines.*
import com.picrout.app.core.network.Routine
import com.picrout.app.ui.theme.*
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import android.os.SystemClock
import kotlinx.coroutines.delay

@Composable fun MainShell(vm:AuthViewModel){
 var tab by rememberSaveable { mutableStateOf(0) }
 LaunchedEffect(Unit){ if(!vm.busy)vm.loadRoutines() else { while(vm.busy)delay(100);vm.loadRoutines() } }
 LaunchedEffect(tab,vm.verification?.id){if(vm.verification==null&&(tab==0||tab==3||tab==4)){while(vm.busy)delay(100);vm.loadProgress()}}
 BackHandler((vm.verification!=null||tab!=0)&&!vm.busy){if(vm.verification!=null){vm.closeVerification();vm.loadRoutines()}else tab=0}
 Scaffold(containerColor=Background,bottomBar={NavigationBar(containerColor=androidx.compose.ui.graphics.Color.White){
  listOf("Inicio","Rutinas","Añadir","Tienda","Perfil").forEachIndexed { i,label ->
   NavigationBarItem(selected=tab==i,onClick={if(!vm.busy){vm.closeVerification();tab=i;if(i==2)vm.clearPreview();if(i==0||i==1)vm.loadRoutines()}},enabled=!vm.busy,icon={if(i==2)Surface(color=Primary,shape=MaterialTheme.shapes.large){Text("+",Modifier.padding(horizontal=14.dp,vertical=4.dp),style=MaterialTheme.typography.titleLarge,color=androidx.compose.ui.graphics.Color.White)}else Text(listOf("⌂","☷","+","☆","○")[i],style=MaterialTheme.typography.titleLarge)},label={Text(label)})
  }
 }}){padding->Box(Modifier.fillMaxSize().padding(padding)){
  if(vm.verification!=null)VerificationScreen(vm){vm.closeVerification();vm.loadRoutines()} else when(tab){4->ProfileScreen(vm);2->CreateRoutineScreen(vm){tab=0};3->RewardScreen(vm);else->RoutineDashboard(vm,tab==0){tab=2;vm.clearPreview()}}
 }}
}
@Composable private fun RoutineDashboard(vm:AuthViewModel,home:Boolean,create:()->Unit){
 var editing by remember { mutableStateOf<Routine?>(null) }
 var deleting by remember { mutableStateOf<Routine?>(null) }
 editing?.let{r->EditScheduleDialog(vm,r){editing=null}}
 deleting?.let{r->AlertDialog(onDismissRequest={if(!vm.busy)deleting=null},title={Text("¿Eliminar rutina?")},text={Column{Text("Se cancelarán las actividades futuras de ${r.name}. Tu historial y puntos se conservan.");if(vm.message.isNotBlank())Text(vm.message,color=Error)}},confirmButton={TextButton(onClick={vm.deleteRoutine(r.id){deleting=null}},enabled=!vm.busy){Text("Eliminar",color=Error)}},dismissButton={TextButton(onClick={deleting=null},enabled=!vm.busy){Text("Cancelar")}})}
 val snapshot=vm.today
 var now by remember(snapshot){mutableStateOf(snapshot?.let{Instant.parse(it.serverNow).toEpochMilli()}?:0L)}
 LaunchedEffect(snapshot){if(snapshot!=null){val base=Instant.parse(snapshot.serverNow).toEpochMilli();val tick=SystemClock.elapsedRealtime();while(true){now=base+SystemClock.elapsedRealtime()-tick;delay(1000)}}}
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
  Text(if(home)"PicRout" else "Mis rutinas",style=MaterialTheme.typography.headlineMedium,color=Primary,fontWeight=FontWeight.Bold)
  if(home){Text("¡Hola, ${vm.profile?.name.orEmpty()}!",style=MaterialTheme.typography.titleLarge);Text("Convierte tu día a día en tu mejor racha",color=Muted);ProgressPanel(vm)}
  Row(verticalAlignment=Alignment.CenterVertically){Text(if(home)"Rutinas de hoy" else "Actividades programadas",Modifier.weight(1f),style=MaterialTheme.typography.titleMedium);TextButton(onClick={vm.loadRoutines()},enabled=!vm.busy){Text("Actualizar")}}
  if(vm.busy)LinearProgressIndicator(Modifier.fillMaxWidth())
  if(vm.routineError){Text(vm.message.ifBlank{"No fue posible consultar las rutinas."},color=Error);Button(onClick={vm.loadRoutines()},enabled=!vm.busy){Text("Reintentar")}}
  else if(snapshot==null){if(!vm.busy)Text("Consulta pendiente.")}
  else if(home){
   if(snapshot.occurrences.isEmpty())Text("No tienes actividades programadas para hoy.",color=Muted)
   snapshot.occurrences.forEach{r->
    val start=Instant.parse(r.start).toEpochMilli();val end=Instant.parse(r.end).toEpochMilli();val deadline=Instant.parse(r.deadline).toEpochMilli()
    val state=when {r.status in listOf("completed","verifying","technical_error","missed")->r.status;now>=deadline->"missed";r.status=="rejected"->r.status;now>=end->"awaiting_evidence";now>=start->"in_progress";else->"scheduled"}
    val target=when(state){"scheduled"->start;"in_progress"->end;"awaiting_evidence","rejected"->deadline;else->0L}
    val seconds=((target-now).coerceAtLeast(0)+999)/1000
    Card(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){Text(r.name,fontWeight=FontWeight.Bold);Text("${localTime(r.start)} – ${localTime(r.end)}");Text(statusLabel(state),color=Primary);if(target>0)Text("Restante: %02d:%02d:%02d".format(seconds/3600,seconds%3600/60,seconds%60));TextButton(onClick={vm.openVerification(r.id)},enabled=!vm.busy&&state!="scheduled"&&state!="missed"){Text(when(state){"completed"->"Ver resultado";"verifying"->"Ver estado";"technical_error"->"Consultar verificación";"rejected"->"Reintentar verificación";"awaiting_evidence"->"Enviar evidencia";"missed"->"Actividad vencida";else->"Iniciar verificación"})};if(state=="scheduled")Text("Disponible a las ${localTime(r.start)}",color=Muted)}}
   }
  }else{
   if(vm.routines.isEmpty())Text("Aún no tienes rutinas guardadas.",color=Muted)
   vm.routines.forEach{r->Card(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){Text(r.name,fontWeight=FontWeight.Bold);Text(r.description);Text("Categoría: ${r.category?:"Pendiente de análisis"}");Text("Método: ${r.method?.let{methodLabel(it)}?:"Pendiente de análisis"}");r.points?.let{Text(if(r.category in listOf("Estudio","Organización","Creatividad","Hogar"))"$it puntos previstos" else "Actividad sin puntos canjeables")};r.schedules.forEach{s->Text("${listOf("Lun","Mar","Mié","Jue","Vie","Sáb","Dom")[s.weekday-1]} · ${displayTime(s.startTime)} · ${s.duration} min")};r.schedules.mapNotNull{s->nextStart(listOf(s.weekday),s.startTime,Instant.ofEpochMilli(now))}.minByOrNull{it.toInstant()}?.let{Text("Próxima prevista: ${it.format(DateTimeFormatter.ofPattern("dd/MM h:mm a",java.util.Locale.US))}",color=Muted)};Row{TextButton(onClick={vm.notice("");editing=r},enabled=!vm.busy){Text("Editar horario")};TextButton(onClick={vm.notice("");deleting=r},enabled=!vm.busy){Text("Eliminar",color=Error)}}}}}
  }
  Button(onClick=create,enabled=!vm.busy,modifier=Modifier.fillMaxWidth()){Text("Añadir rutina")}
  if(vm.message.isNotBlank()&&!vm.routineError)Text(vm.message,color=Muted)
 }
}
private fun localTime(value:String)=Instant.parse(value).atZone(ZoneId.of("America/Bogota")).format(DateTimeFormatter.ofPattern("dd/MM h:mm a",java.util.Locale.US))
private fun statusLabel(s:String)=when(s){"scheduled"->"Programada";"in_progress"->"En progreso";"awaiting_evidence"->"Pendiente de evidencia";"verifying"->"Analizando";"rejected"->"Evidencia no aceptada";"completed"->"Completada";"missed"->"No completada";"technical_error"->"Error técnico";else->s}
private fun methodLabel(s:String)=when(s){"single_photo"->"Foto única";"before_after"->"Antes y después";"quiz"->"Cuestionario";else->"Pendiente"}
