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
@Composable fun CreateRoutineScreen(vm:AuthViewModel){
 var name by rememberSaveable{mutableStateOf("")};var description by rememberSaveable{mutableStateOf("")};var time by rememberSaveable{mutableStateOf("08:00")};var duration by rememberSaveable{mutableStateOf("30")};var days by rememberSaveable{mutableStateOf(arrayListOf<Int>())}
 val validTime=Regex("([01][0-9]|2[0-3]):[0-5][0-9]").matches(time);val minutes=duration.toIntOrNull();val validDuration=minutes!=null&&minutes in 1..720
 Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
  Text("Nueva rutina",style=MaterialTheme.typography.headlineMedium,color=Primary)
  Text("Prepara tu actividad. El análisis de IA se habilitará en fase 03.",color=Muted)
  Field(name,{name=it.take(80);vm.clearPreview()},"Nombre",vm.busy)
  OutlinedTextField(description,{description=it.take(500);vm.clearPreview()},label={Text("Descripción")},enabled=!vm.busy,modifier=Modifier.fillMaxWidth(),minLines=2)
  Text("Días de repetición")
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){listOf("L","M","X","J","V","S","D").forEachIndexed{i,d->FilterChip(selected=i+1 in days,onClick={days=ArrayList(if(i+1 in days)days.filter{it!=i+1}else days+ (i+1));vm.clearPreview()},label={Text(d)},enabled=!vm.busy)}}
  Field(time,{time=it.take(5);vm.clearPreview()},"Hora de inicio (HH:mm)",vm.busy)
  Field(duration,{duration=it.filter(Char::isDigit).take(3);vm.clearPreview()},"Duración en minutos",vm.busy,KeyboardType.Number)
  if(validTime&&validDuration){val end=time.take(2).toInt()*60+time.takeLast(2).toInt()+minutes!!;Text("Finaliza a las %02d:%02d%s".format(end/60%24,end%60,if(end>=1440)" (día siguiente)" else ""),color=Primary)}
  Button(onClick={if(name.isBlank()||description.isBlank()||days.isEmpty()||!validTime||!validDuration)vm.notice("Completa todos los campos con valores válidos.")else vm.previewRoutine(RoutineDraft(name,description,days.sorted(),time,minutes!!))},enabled=!vm.busy,modifier=Modifier.fillMaxWidth()){Text("Validar horario")}
  if(vm.busy)LinearProgressIndicator(Modifier.fillMaxWidth())
  if(vm.message.isNotBlank())Text(vm.message,color=Deep)
  vm.preview?.let{r->Card(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp)){Text("Horario validado por el servidor",color=Primary);Text("${r.startTime} – ${r.endTime}${if(r.nextDay)" (día siguiente)" else ""}");Text("Vista previa: no se ha guardado la rutina.");Text("Categoría, puntos y método pendientes de IA.")}}}
 }
}
