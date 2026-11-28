package com.picrout.app.ui.routines

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import com.picrout.app.core.network.Routine
import com.picrout.app.core.network.ScheduleUpdate
import com.picrout.app.data.repositories.AuthViewModel
import com.picrout.app.ui.components.Field
import java.time.Instant

@Composable fun EditScheduleDialog(vm:AuthViewModel,routine:Routine,onClose:()->Unit){
 val first=routine.schedules.firstOrNull()
 val original=displayTime(first?.startTime?:"08:00").split(" ")
 var time by remember(routine.id){mutableStateOf(original[0])}
 var period by remember(routine.id){mutableStateOf(original[1])}
 var duration by remember(routine.id){mutableStateOf((first?.duration?:30).toString())}
 var days by remember(routine.id){mutableStateOf(routine.schedules.map{it.weekday}.toSet())}
 val internal=time24(time,period);val minutes=duration.toIntOrNull()
 AlertDialog(onDismissRequest={if(!vm.busy)onClose()},title={Text("Editar horario")},text={
  Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
   Text(routine.name,style=MaterialTheme.typography.titleMedium);Text(routine.description);Text("Nombre y descripción no editables.")
   Text("Días de repetición")
   listOf(listOf(1,2,3,4),listOf(5,6,7)).forEach{group->Row(horizontalArrangement=Arrangement.spacedBy(4.dp)){group.forEach{d->FilterChip(selected=d in days,onClick={days=if(d in days)days-d else days+d},label={Text(listOf("L","M","X","J","V","S","D")[d-1])},enabled=!vm.busy)}}}
   TimeField(time,period,{time=it},{period=it},vm.busy)
   Field(duration,{duration=it.filter(Char::isDigit).take(3)},"Duración en minutos",vm.busy,KeyboardType.Number)
   if(internal!=null)nextLabel(days.toList(),internal,Instant.now())?.let{Text("Próxima actividad prevista: $it")}
   Text("Solo se reprograman actividades que aún no han comenzado.")
   if(vm.busy)LinearProgressIndicator(Modifier.fillMaxWidth())
   if(vm.message.isNotBlank())Text(vm.message)
  }
 },confirmButton={TextButton(onClick={vm.editRoutine(routine.id,ScheduleUpdate(days.sorted(),internal!!,minutes!!),onClose)},enabled=!vm.busy&&days.isNotEmpty()&&internal!=null&&minutes!=null&&minutes in 1..720){Text("Guardar")}},dismissButton={TextButton(onClick=onClose,enabled=!vm.busy){Text("Cancelar")}})
}
