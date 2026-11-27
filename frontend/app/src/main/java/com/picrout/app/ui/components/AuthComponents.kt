package com.picrout.app.ui.components
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.picrout.app.R
import com.picrout.app.ui.theme.*
@Composable fun AuthLayout(title:String,subtitle:String,busy:Boolean,message:String,content:@Composable ColumnScope.()->Unit){
    Surface(color=Background,modifier=Modifier.fillMaxSize()){
        Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(horizontal=24.dp,vertical=22.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(14.dp)){
            Image(painterResource(R.drawable.ic_picrout),contentDescription="PicRout",modifier=Modifier.size(68.dp))
            Text("PicRout",style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Bold,color=Primary)
            Text(title,style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
            Text(subtitle,color=Muted,style=MaterialTheme.typography.bodyMedium)
            Card(colors=CardDefaults.cardColors(containerColor=androidx.compose.ui.graphics.Color.White),modifier=Modifier.fillMaxWidth()){
                Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){content();if(busy){LinearProgressIndicator(Modifier.fillMaxWidth());Text("Conectando con PicRout…",style=MaterialTheme.typography.bodySmall)};if(message.isNotBlank())Text(message,color=Deep,style=MaterialTheme.typography.bodyMedium)}
            }
            Text("Convierte tu día a día en tu mejor racha",color=Muted,style=MaterialTheme.typography.bodySmall)
        }
    }
}
@Composable fun Field(value:String,onChange:(String)->Unit,label:String,busy:Boolean=false,kind:KeyboardType=KeyboardType.Text){OutlinedTextField(value,onChange,label={Text(label)},singleLine=true,enabled=!busy,modifier=Modifier.fillMaxWidth(),keyboardOptions=KeyboardOptions(keyboardType=kind))}
@Composable fun PasswordField(value:String,onChange:(String)->Unit,label:String,busy:Boolean){var visible by remember{mutableStateOf(false)};OutlinedTextField(value,onChange,label={Text(label)},singleLine=true,enabled=!busy,modifier=Modifier.fillMaxWidth(),visualTransformation=if(visible)VisualTransformation.None else PasswordVisualTransformation(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Password),trailingIcon={TextButton(onClick={visible=!visible},enabled=!busy){Text(if(visible)"Ocultar" else "Ver")}})}
@Composable fun Action(label:String,busy:Boolean,onClick:()->Unit){Button(onClick=onClick,enabled=!busy,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(label)}}
