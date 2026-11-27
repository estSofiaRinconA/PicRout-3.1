package com.picrout.app.ui.routines

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
@Composable fun TimeField(time:String,period:String,onTime:(String)->Unit,onPeriod:(String)->Unit,busy:Boolean){
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){
  OutlinedTextField(time,{onTime(it.take(5))},label={Text("Hora (h:mm)")},singleLine=true,enabled=!busy,modifier=Modifier.weight(1f))
  listOf("AM","PM").forEach{p->FilterChip(selected=period==p,onClick={onPeriod(p)},label={Text(p)},enabled=!busy)}
 }
}
