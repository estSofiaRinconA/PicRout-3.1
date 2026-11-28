package com.picrout.app.core.network
import com.google.gson.annotations.SerializedName

data class RoutineDraft(val name:String,val description:String,val weekdays:List<Int>,@SerializedName("start_time") val startTime:String,@SerializedName("duration_minutes") val duration:Int)
data class RoutinePreview(val name:String,val description:String,val weekdays:List<Int>,@SerializedName("start_time") val startTime:String,@SerializedName("duration_minutes") val duration:Int,@SerializedName("end_time") val endTime:String,@SerializedName("next_day") val nextDay:Boolean,val saved:Boolean)
data class Schedule(val weekday:Int,@SerializedName("start_time") val startTime:String,@SerializedName("duration_minutes") val duration:Int)
data class Routine(val id:String,val name:String,val description:String,val category:String?,@SerializedName("verification_method") val method:String?,val points:Int?,val schedules:List<Schedule>)
data class RoutineList(val routines:List<Routine>,@SerializedName("server_now") val serverNow:String)
data class Occurrence(val id:String,val name:String,val status:String,@SerializedName("scheduled_start_at") val start:String,@SerializedName("scheduled_end_at") val end:String,@SerializedName("evidence_deadline_at") val deadline:String)
data class TodayList(val occurrences:List<Occurrence>,@SerializedName("server_now") val serverNow:String)

data class RoutineAnalysis(@SerializedName("analysis_id") val id:String,val category:String,val points:Int,val method:String)
data class CreatedRoutine(val id:String)
data class QuizQuestion(val position:Int,val question:String,val options:List<String>)
data class Verification(
 val id:String,val name:String,val method:String,val status:String,
 @SerializedName("initial_received") val initialReceived:Boolean,
 val round:Int,val questions:List<QuizQuestion>,val reason:String?,val correction:String?,val points:Int?,
 @SerializedName("can_initial") val canInitial:Boolean,@SerializedName("can_final") val canFinal:Boolean,
 @SerializedName("can_quiz") val canQuiz:Boolean,@SerializedName("can_retry") val canRetry:Boolean,
 @SerializedName("evidence_deadline_at") val deadline:String,
 @SerializedName("scheduled_end_at") val scheduledEnd:String,
 @SerializedName("server_now") val serverNow:String
)
data class PhotoPayload(val stage:String,val image:String,val acknowledged:Boolean)
data class PhotoResponse(val image:String)
data class QuizPayload(val action:String,val round:Int?=null,val answers:List<Int>?=null)

data class ScheduleUpdate(val weekdays:List<Int>,@SerializedName("start_time") val startTime:String,@SerializedName("duration_minutes") val duration:Int)
