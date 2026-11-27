package com.picrout.app.core.network
import com.google.gson.annotations.SerializedName

data class RoutineDraft(val name:String,val description:String,val weekdays:List<Int>,@SerializedName("start_time") val startTime:String,@SerializedName("duration_minutes") val duration:Int)
data class RoutinePreview(val name:String,val description:String,val weekdays:List<Int>,@SerializedName("start_time") val startTime:String,@SerializedName("duration_minutes") val duration:Int,@SerializedName("end_time") val endTime:String,@SerializedName("next_day") val nextDay:Boolean,val saved:Boolean)
data class Schedule(val weekday:Int,@SerializedName("start_time") val startTime:String,@SerializedName("duration_minutes") val duration:Int)
data class Routine(val id:String,val name:String,val description:String,val category:String?,@SerializedName("verification_method") val method:String?,val points:Int?,val schedules:List<Schedule>)
data class RoutineList(val routines:List<Routine>,@SerializedName("server_now") val serverNow:String)
data class Occurrence(val id:String,val name:String,val status:String,@SerializedName("scheduled_start_at") val start:String,@SerializedName("scheduled_end_at") val end:String,@SerializedName("evidence_deadline_at") val deadline:String)
data class TodayList(val occurrences:List<Occurrence>,@SerializedName("server_now") val serverNow:String)
