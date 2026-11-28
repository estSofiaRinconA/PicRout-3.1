package com.picrout.app.ui.routines
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import com.picrout.app.core.network.RoutineDraft
import com.picrout.app.data.repositories.AuthViewModel
import com.picrout.app.ui.components.Field
import com.picrout.app.ui.theme.*
@Composable fun CreateRoutineScreen(vm:AuthViewModel,onCreated:()->Unit){
 var name by rememberSaveable{mutableStateOf("")};var description by rememberSaveable{mutableStateOf("")};var time by rememberSaveable{mutableStateOf("8:00")};var period by rememberSaveable{mutableStateOf("AM")};var duration by rememberSaveable{mutableStateOf("30")};var days by rememberSaveable{mutableStateOf(arrayListOf<Int>())}
 var clock by remember{mutableStateOf(java.time.Instant.now())}
 LaunchedEffect(Unit){while(true){clock=java.time.Instant.now();kotlinx.coroutines.delay(1000)}}
 val internalTime=time24(time,period);val validTime=internalTime!=null;val minutes=duration.toIntOrNull();val validDuration=minutes!=null&&minutes in 1..720
 Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
  Text("Nueva rutina",style=MaterialTheme.typography.headlineMedium,color=Primary)
  Text("Prepara una actividad segura. La IA asignará el método de verificación. No incluyas datos personales.",color=Muted)
  Field(name,{name=it.take(80);vm.clearPreview()},"Nombre",vm.busy)
  OutlinedTextField(description,{description=it.take(500);vm.clearPreview()},label={Text("Descripción")},enabled=!vm.busy,modifier=Modifier.fillMaxWidth(),minLines=2)
  Text("Días de repetición")
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){listOf("L","M","X","J","V","S","D").forEachIndexed{i,d->FilterChip(selected=i+1 in days,onClick={days=ArrayList(if(i+1 in days)days.filter{it!=i+1}else days+ (i+1));vm.clearPreview()},label={Text(d)},enabled=!vm.busy)}}
  TimeField(time,period,{time=it;vm.clearPreview()},{period=it;vm.clearPreview()},vm.busy)
  Field(duration,{duration=it.filter(Char::isDigit).take(3);vm.clearPreview()},"Duración en minutos",vm.busy,KeyboardType.Number)
  if(internalTime!=null&&validDuration){
   val start=java.time.LocalTime.parse(internalTime);val end=start.plusMinutes(minutes!!.toLong());Text("Finaliza a las ${displayTime(end.toString())}${if(end<start)" (día siguiente)" else ""}",color=Primary)
   val now=clock;val next=nextStart(days,internalTime,now)
   if(next!=null){Text("Primera actividad prevista: ${nextLabel(days,internalTime,now)}",color=Primary);if(next.toLocalDate()>now.atZone(java.time.ZoneId.of("America/Bogota")).toLocalDate())Text("No se programará una actividad para hoy con estos días y hora.",color=Muted)}
  }
  Button(onClick={if(name.isBlank()||description.isBlank()||days.isEmpty()||!validTime||!validDuration)vm.notice("Completa todos los campos con valores válidos.")else vm.analyzeRoutine(RoutineDraft(name,description,days.sorted(),internalTime!!,minutes!!))},enabled=!vm.busy,modifier=Modifier.fillMaxWidth()){Text("Analizar con IA")}
  if(vm.busy)LinearProgressIndicator(Modifier.fillMaxWidth())
  if(vm.message.isNotBlank())Text(vm.message,color=Deep)
  vm.analysis?.let{r->Card(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
   Text("Resultado del análisis",color=Primary);Text("Categoría: ${r.category}");Text(if(r.category in listOf("Estudio","Organización","Creatividad","Hogar"))"Puntos: ${r.points}" else "Puntos: 0 (actividad sin recompensa canjeable)");Text("Método: ${when(r.method){"single_photo"->"Foto única";"before_after"->"Antes y después";"quiz"->"Cuestionario";else->"No disponible"}}")
   Button(onClick={vm.createAnalyzedRoutine(onCreated)},enabled=!vm.busy,modifier=Modifier.fillMaxWidth()){Text("Confirmar creación")}
  }}}
 }
}
