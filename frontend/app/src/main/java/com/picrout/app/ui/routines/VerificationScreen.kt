package com.picrout.app.ui.routines

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.picrout.app.data.repositories.AuthViewModel
import com.picrout.app.ui.theme.Primary
import java.io.ByteArrayOutputStream

private fun jpeg(bitmap:Bitmap):String? {
 val scale=minOf(1f,1280f/maxOf(bitmap.width,bitmap.height))
 val resized=if(scale<1f)Bitmap.createScaledBitmap(bitmap,(bitmap.width*scale).toInt().coerceAtLeast(1),(bitmap.height*scale).toInt().coerceAtLeast(1),true)else bitmap
 for(quality in listOf(88,75,60,40)){
  val out=ByteArrayOutputStream();if(resized.compress(Bitmap.CompressFormat.JPEG,quality,out)&&out.size()<=1048576)return Base64.encodeToString(out.toByteArray(),Base64.NO_WRAP)
 }
 return null
}
@Composable fun VerificationScreen(vm:AuthViewModel,onBack:()->Unit){
 val v=vm.verification ?: return
 var captured by remember(v.id){mutableStateOf<Bitmap?>(null)}
 var stage by remember(v.id){mutableStateOf("final")}
 var acknowledged by remember(v.id){mutableStateOf(false)}
 var question by remember(v.id,v.round){mutableStateOf(0)}
 var answers by remember(v.id,v.round){mutableStateOf(List(5){-1})}
 val camera=rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()){bitmap->captured=bitmap;acknowledged=false;if(bitmap==null)vm.notice("Captura cancelada.")}
 fun capture(which:String){stage=which;captured=null;acknowledged=false;try{camera.launch(null)}catch(_:Exception){vm.notice("No fue posible abrir la cámara del dispositivo.")}}
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
  TextButton(onClick=onBack,enabled=!vm.busy){Text("Volver")}
  Text(v.name,style=MaterialTheme.typography.headlineMedium,color=Primary)
  Text(when(v.method){"single_photo"->"Fotografía única";"before_after"->"Antes y después";"quiz"->"Cuestionario";else->"Verificación"})
  Text(when(v.status){"completed"->"Evidencia aceptada";"rejected"->"Evidencia no aceptada";"technical_error"->"Error técnico";"processing"->"Analizando evidencia";else->"Preparada"},style=MaterialTheme.typography.titleLarge)
  v.reason?.let{Text(it)};v.correction?.let{Text(it)}
  if(v.status=="completed"){Text("Puntos correspondientes: ${v.points ?: 0}");Text("El abono al saldo estará disponible en fase 04.")}
  else if(v.method=="quiz"){
   if(v.questions.size==5&&v.status=="ready"){
    val q=v.questions[question]
    Text("Pregunta ${question+1} de 5")
    LinearProgressIndicator(progress={ (question+1)/5f },modifier=Modifier.fillMaxWidth())
    Text(q.question,style=MaterialTheme.typography.titleMedium)
    q.options.forEachIndexed{i,option->Row{RadioButton(selected=answers[question]==i,onClick={answers=answers.toMutableList().also{it[question]=i}},enabled=!vm.busy);Text(option,Modifier.padding(top=12.dp))}}
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedButton(onClick={question--},enabled=question>0&&!vm.busy){Text("Anterior")};Button(onClick={question++},enabled=question<4&&!vm.busy){Text("Siguiente")}}
    Button(onClick={vm.submitQuiz(v.round,answers)},enabled=v.canQuiz&&answers.all{it>=0}&&!vm.busy){Text("Enviar respuestas")}
   }else if(v.canQuiz)Button(onClick={vm.generateQuiz()},enabled=!vm.busy){Text("Generar cuestionario")}
  }else{
   Text("Usa únicamente objetos sin personas ni información personal. Las fotos se envían al servidor y al proveedor de IA para su evaluación.")
   if(v.method=="before_after"){
    Text(if(v.initialReceived)"Foto inicial aceptada" else "Foto inicial pendiente")
    if(v.initialReceived){
     OutlinedButton(onClick={vm.loadInitialPhoto()},enabled=!vm.busy){Text("Ver foto inicial")}
     val initial=remember(vm.initialImage){try{vm.initialImage?.let{val bytes=Base64.decode(it,Base64.DEFAULT);BitmapFactory.decodeByteArray(bytes,0,bytes.size)}}catch(_:Exception){null}}
     initial?.let{Image(it.asImageBitmap(),contentDescription="Foto inicial",modifier=Modifier.fillMaxWidth().heightIn(max=220.dp))}
    }
   }
   if(v.canInitial)Button(onClick={capture("initial")},enabled=!vm.busy){Text("Capturar foto inicial")}
   if(v.canFinal)Button(onClick={capture("final")},enabled=!vm.busy){Text("Capturar foto final")}
   captured?.let{bitmap->
    Text(if(stage=="initial")"Vista previa inicial" else "Vista previa final")
    Image(bitmap.asImageBitmap(),contentDescription="Foto capturada",modifier=Modifier.fillMaxWidth().heightIn(max=280.dp))
    Row{Checkbox(checked=acknowledged,onCheckedChange={acknowledged=it},enabled=!vm.busy);Text("Confirmo que solo hay objetos y que autorizo esta evaluación.",Modifier.padding(top=10.dp))}
    OutlinedButton(onClick={capture(stage)},enabled=!vm.busy){Text("Repetir captura")}
    Button(onClick={val data=jpeg(bitmap);if(data==null)vm.notice("La fotografía es demasiado grande.")else{vm.sendEvidence(stage,data);captured=null;acknowledged=false}},enabled=acknowledged&&!vm.busy&&(if(stage=="initial")v.canInitial else v.canFinal)){Text("Enviar evidencia")}
   }
   if(!v.canInitial&&!v.canFinal&&v.status!="processing"&&v.status!="technical_error")Text("La captura no está disponible en este momento. Actualiza para consultar el horario del servidor.")
  }
  if(v.canRetry)Button(onClick={vm.retryEvidence()},enabled=!vm.busy){Text("Reintentar evaluación")}
  OutlinedButton(onClick={vm.refreshVerification()},enabled=!vm.busy){Text("Actualizar estado")}
  if(vm.busy)LinearProgressIndicator(Modifier.fillMaxWidth())
  if(vm.message.isNotBlank())Text(vm.message)
 }
}
