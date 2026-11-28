package com.picrout.app.data.repositories
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.*
import com.picrout.app.core.network.*
import com.picrout.app.core.session.SessionStore
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import org.json.JSONObject
import retrofit2.HttpException

class AuthViewModel(application: Application): AndroidViewModel(application) {
    private val api=ApiClient.api
    private val store=SessionStore(application)
    private var session:Session?=store.read()
    var screen by mutableStateOf(if(session!=null) "loading" else "login");private set
    var profile by mutableStateOf<Profile?>(null);private set
    var busy by mutableStateOf(false);private set
    var message by mutableStateOf("");private set
    var recoveryEmail by mutableStateOf("");private set
    var codeSent by mutableStateOf(false);private set
    fun navigate(to:String){if(!busy){message="";if(to=="recovery"){codeSent=false;recoveryEmail=""};screen=to}}
    fun notice(text:String){message=text}
    private fun launch(block:suspend ()->Unit){if(busy)return;busy=true;message="";viewModelScope.launch{
        try{block()}catch(e:CancellationException){throw e}catch(e:Exception){message=if(e is HttpException) try{JSONObject(e.response()?.errorBody()?.string() ?: "{}").optString("message","Error de conexión.")}catch(_:Exception){"No fue posible completar la solicitud."} else "No fue posible conectar o guardar la sesión. Intenta nuevamente."}finally{busy=false}
    }}
    private fun save(s:Session){store.save(s);session=s}
    private fun bearer()="Bearer "+requireNotNull(session).access
    private suspend fun <T> authorized(block:suspend (String)->T):T {
        try{return block(bearer())}catch(e:HttpException){if(e.code()!=401)throw e}
        try{save(api.refresh(mapOf("refresh_token" to requireNotNull(session).refresh)))}catch(e:HttpException){if(e.code()==401){store.clear();session=null;profile=null;progress=null;routines=emptyList();today=null;preview=null;analysis=null;verification=null;initialImage=null;routineError=false;screen="login"};throw e}
        return block(bearer())
    }
    var progress by mutableStateOf<Progress?>(null);private set
    fun loadProgress()=launch {progress=authorized{api.progress(it)}}
    fun redeemReward(id:String)=launch {progress=authorized{api.redeem(it,mapOf("reward_id" to id))};message="Canje registrado."}
    fun equipReward(id:String)=launch {progress=authorized{api.equip(it,mapOf("reward_id" to id))};message="Personalización actualizada."}
    var routines by mutableStateOf<List<Routine>>(emptyList());private set
    var today by mutableStateOf<TodayList?>(null);private set
    var preview by mutableStateOf<RoutinePreview?>(null);private set
    var routineError by mutableStateOf(false);private set
    fun loadRoutines()=launch {
        routineError=false
        try { val list=authorized{api.routines(it)}; val daily=authorized{api.today(it)}; routines=list.routines;today=daily }
        catch(e:Exception){routineError=true;throw e}
    }
    private suspend fun refreshAfterChange(){
        try {routines=authorized{api.routines(it)}.routines;today=authorized{api.today(it)};routineError=false}
        catch(e:Exception){routineError=true;throw e}
    }
    fun editRoutine(id:String,schedule:ScheduleUpdate,onSaved:()->Unit)=launch {
        authorized{api.editRoutine(it,id,schedule)};message="Horario actualizado.";onSaved();refreshAfterChange()
    }
    fun deleteRoutine(id:String,onDeleted:()->Unit)=launch {
        authorized{api.deleteRoutine(it,id)};message="Rutina eliminada.";onDeleted();refreshAfterChange()
    }
    fun previewRoutine(draft:RoutineDraft)=launch { preview=null;preview=authorized{api.preview(it,draft)} }
    var analysis by mutableStateOf<RoutineAnalysis?>(null);private set
    var verification by mutableStateOf<Verification?>(null);private set
    var initialImage by mutableStateOf<String?>(null);private set
    fun analyzeRoutine(draft:RoutineDraft)=launch { analysis=null;preview=null;analysis=authorized{api.analyze(it,draft)} }
    fun createAnalyzedRoutine(onCreated:()->Unit)=launch {
        val id=analysis?.id ?: return@launch
        authorized{api.createRoutine(it,mapOf("analysis_id" to id))};analysis=null;preview=null;message="Rutina guardada."
        onCreated()
        try {routines=authorized{api.routines(it)}.routines;today=authorized{api.today(it)};routineError=false}
        catch(e:Exception){routineError=true;throw e}
    }
    fun openVerification(occurrenceId:String)=launch {verification=null;initialImage=null;verification=authorized{api.startVerification(it,mapOf("occurrence_id" to occurrenceId))}}
    fun closeVerification(){if(!busy){verification=null;initialImage=null;message=""}}
    fun refreshVerification()=launch {val id=verification?.id ?: return@launch;verification=authorized{api.verification(it,id)}}
    fun pollVerification(){if(busy)return;val id=verification?.id ?: return;viewModelScope.launch {
        if(busy)return@launch;busy=true
        try{val updated=authorized{api.verification(it,id)};if(verification?.id==id)verification=updated}
        catch(e:CancellationException){throw e}catch(_:Exception){}finally{busy=false}
    }}
    private suspend fun recoverVerification(id:String){try{val updated=authorized{api.verification(it,id)};if(verification?.id==id)verification=updated}catch(e:CancellationException){throw e}catch(_:Exception){}}
    fun loadInitialPhoto()=launch {val id=verification?.id ?: return@launch;initialImage=authorized{api.initialPhoto(it,id)}.image}
    fun sendEvidence(stage:String,image:String,onSuccess:()->Unit)=launch {val id=verification?.id ?: return@launch;try{verification=authorized{api.sendPhoto(it,id,PhotoPayload(stage,image,true))};onSuccess()}catch(e:CancellationException){throw e}catch(e:Exception){recoverVerification(id);throw e}}
    fun retryEvidence()=launch {val id=verification?.id ?: return@launch;verification=authorized{api.retry(it,id)}}
    fun generateQuiz()=launch {val id=verification?.id ?: return@launch;try{verification=authorized{api.quiz(it,id,QuizPayload("generate"))}}catch(e:CancellationException){throw e}catch(e:Exception){recoverVerification(id);throw e}}
    fun submitQuiz(round:Int,answers:List<Int>)=launch {val id=verification?.id ?: return@launch;verification=authorized{api.quiz(it,id,QuizPayload("submit",round,answers))}}
    fun clearPreview(){preview=null;analysis=null}

    init { if(session!=null) restore() }
    fun restore()=launch { try{profile=authorized{api.profile(it)};screen="profile"}catch(e:Exception){if(screen!="login")screen="loading";throw e} }
    fun login(email:String,password:String)=launch{save(api.login(mapOf("email" to email.trim(),"password" to password)));screen="loading";profile=authorized{api.profile(it)};screen="profile"}
    fun register(name:String,email:String,password:String)=launch{val r=api.register(mapOf("name" to name,"email" to email.trim(),"password" to password));if(r.session!=null){save(r.session);screen="loading";profile=authorized{api.profile(it)};screen="profile"}else{screen="login";message=r.message}}
    fun forgot(email:String)=launch{val normalized=email.trim();message=api.forgot(mapOf("email" to normalized)).message;recoveryEmail=normalized;codeSent=true}
    fun reset(code:String,password:String)=launch{message=api.reset(mapOf("email" to recoveryEmail,"code" to code.trim(),"new_password" to password)).message;screen="login";codeSent=false;recoveryEmail=""}
    fun update(name:String)=launch{profile=authorized{api.update(it,mapOf("name" to name))};message="Perfil actualizado."}
    fun logout()=launch{try{if(session!=null)authorized{api.logout(it)};message="Sesión cerrada."}catch(e:CancellationException){throw e}catch(_:Exception){message="Sesión local cerrada; no se pudo confirmar el cierre remoto."}finally{store.clear();session=null;profile=null;progress=null;routines=emptyList();today=null;preview=null;analysis=null;verification=null;initialImage=null;routineError=false;screen="login"}}
}
