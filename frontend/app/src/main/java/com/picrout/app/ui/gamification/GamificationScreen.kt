package com.picrout.app.ui.gamification
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.picrout.app.data.repositories.AuthViewModel
import com.picrout.app.core.network.Reward
import com.picrout.app.ui.theme.*

@Composable fun ProgressPanel(vm:AuthViewModel){
 val p=vm.progress
 var history by remember{mutableStateOf(false)}
 var showStreak by remember{mutableStateOf(false)}
 Card(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
  Text("Mi progreso",style=MaterialTheme.typography.titleLarge,color=Primary)
  if(p==null){Text("Progreso no disponible.");TextButton(onClick={vm.loadProgress()},enabled=!vm.busy){Text("Consultar progreso")}}
  else{
   Text("${p.balance} puntos disponibles",style=MaterialTheme.typography.headlineSmall,color=Primary)
   Text("Nivel ${p.level} · ${p.xp} XP acumulada")
   LinearProgressIndicator(progress={p.levelXp.toFloat()/100f},modifier=Modifier.fillMaxWidth())
   Text("${p.levelXp}/100 XP del nivel")
   Text("${p.completed} actividades completadas")
   p.rewards.firstOrNull{it.equipped}?.let{Text("Distintivo: ${it.name}")}
   Text("Últimos 7 días")
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){p.week.forEach{d->Column{Text(d.date.takeLast(2));Text(if(d.completed)"✓" else "—",color=Primary)}}}
   Text("7 días: ${p.weekCompleted} · 30 días: ${p.monthCompleted} · 365 días: ${p.yearCompleted}")
   TextButton(onClick={showStreak=!showStreak}){Text(if(showStreak)"Ocultar rachas" else "Consultar rachas")}
   if(showStreak){Text("Racha: ${p.streak} días de actividad · Mejor: ${p.bestStreak}");Text("Los días de descanso no rompen tu racha. No pierdes puntos por descansar.")}
   Text("Obtenidos: ${p.earned} · Gastados: ${p.spent}")
   TextButton(onClick={history=!history}){Text(if(history)"Ocultar movimientos" else "Últimos movimientos")}
   if(history){if(p.movements.isEmpty())Text("Sin movimientos todavía.");p.movements.forEach{m->Text("${m.label}: ${if(m.amount>0)"+" else ""}${m.amount} pts · ${m.createdAt.take(10)}")}}
   TextButton(onClick={vm.loadProgress()},enabled=!vm.busy){Text("Actualizar progreso")}
  }
 }}
}
@Composable fun RewardScreen(vm:AuthViewModel){
 val p=vm.progress
 var pending by remember{mutableStateOf<Reward?>(null)}
 pending?.let{r->AlertDialog(onDismissRequest={pending=null},title={Text("Confirmar canje")},text={Text("Canjear ${r.name} por ${r.price} puntos virtuales.")},confirmButton={TextButton(onClick={pending=null;vm.redeemReward(r.id)},enabled=!vm.busy){Text("Confirmar")}},dismissButton={TextButton(onClick={pending=null}){Text("Cancelar")}})}
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
  Text("Tienda",style=MaterialTheme.typography.headlineMedium,color=Primary)
  Text("Recompensas virtuales, sin dinero real.")
  if(p==null)Text("No se pudo consultar el catálogo.") else{
   Text("Saldo: ${p.balance} puntos",style=MaterialTheme.typography.titleLarge)
   Text("Catálogo e inventario")
   p.rewards.forEach{r->Card(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
    Text(r.name,style=MaterialTheme.typography.titleMedium);Text(r.description)
    if(r.owned){Text(if(r.equipped)"Equipado" else "Adquirido");OutlinedButton(onClick={vm.equipReward(if(r.equipped)"none" else r.id)},enabled=!vm.busy){Text(if(r.equipped)"Desequipar" else "Equipar")}}
    else{Text("${r.price} puntos");Button(onClick={pending=r},enabled=!vm.busy&&p.balance>=r.price){Text("Canjear")}}
   }}}
  }
  TextButton(onClick={vm.loadProgress()},enabled=!vm.busy){Text("Actualizar tienda")}
  if(vm.busy)LinearProgressIndicator(Modifier.fillMaxWidth())
  if(vm.message.isNotBlank())Text(vm.message)
 }
}
