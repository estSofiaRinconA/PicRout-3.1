package com.picrout.app.core.network
import com.google.gson.annotations.SerializedName

data class PointMovement(val id:String,val amount:Int,val label:String,@SerializedName("created_at") val createdAt:String)
data class Reward(val id:String,val name:String,val description:String,val price:Int,val owned:Boolean,val equipped:Boolean)
data class ProgressDay(val date:String,val completed:Boolean)
data class Progress(val balance:Long,val earned:Long,val spent:Long,val xp:Long,val level:Long,@SerializedName("level_xp") val levelXp:Long,val streak:Long,@SerializedName("best_streak") val bestStreak:Long,val completed:Long,@SerializedName("week_completed") val weekCompleted:Long,@SerializedName("month_completed") val monthCompleted:Long,@SerializedName("year_completed") val yearCompleted:Long,val week:List<ProgressDay>,val movements:List<PointMovement>,val rewards:List<Reward>)
