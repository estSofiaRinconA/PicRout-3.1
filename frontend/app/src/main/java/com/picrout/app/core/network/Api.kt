package com.picrout.app.core.network
import com.picrout.app.BuildConfig
import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

data class Session(@SerializedName("access_token") val access: String, @SerializedName("refresh_token") val refresh: String)
data class Message(val message: String)
data class Registration(val message: String, val session: Session?)
data class Profile(val id: String, val name: String, val email: String)
interface Api {
    @GET("progress") suspend fun progress(@Header("Authorization") token:String):Progress
    @POST("rewards/redeem") suspend fun redeem(@Header("Authorization") token:String,@Body body:Map<String,String>):Progress
    @POST("rewards/equip") suspend fun equip(@Header("Authorization") token:String,@Body body:Map<String,String>):Progress
    @POST("ai/analyze") suspend fun analyze(@Header("Authorization") token:String,@Body draft:RoutineDraft):RoutineAnalysis
    @POST("routines") suspend fun createRoutine(@Header("Authorization") token:String,@Body body:Map<String,String>):CreatedRoutine
    @POST("verification/start") suspend fun startVerification(@Header("Authorization") token:String,@Body body:Map<String,String>):Verification
    @GET("verification/{id}") suspend fun verification(@Header("Authorization") token:String,@Path("id") id:String):Verification
    @GET("verification/{id}/initial") suspend fun initialPhoto(@Header("Authorization") token:String,@Path("id") id:String):PhotoResponse
    @POST("verification/{id}/photos") suspend fun sendPhoto(@Header("Authorization") token:String,@Path("id") id:String,@Body body:PhotoPayload):Verification
    @POST("verification/{id}/quiz") suspend fun quiz(@Header("Authorization") token:String,@Path("id") id:String,@Body body:QuizPayload):Verification
    @POST("verification/{id}/retry") suspend fun retry(@Header("Authorization") token:String,@Path("id") id:String):Verification

    @PATCH("routines/{id}") suspend fun editRoutine(@Header("Authorization") token:String,@Path("id") id:String,@Body body:ScheduleUpdate):CreatedRoutine
    @DELETE("routines/{id}") suspend fun deleteRoutine(@Header("Authorization") token:String,@Path("id") id:String):CreatedRoutine
    @GET("routines") suspend fun routines(@Header("Authorization") token:String): RoutineList
    @GET("routines/today") suspend fun today(@Header("Authorization") token:String): TodayList
    @POST("routines/preview") suspend fun preview(@Header("Authorization") token:String,@Body draft:RoutineDraft):RoutinePreview
    @POST("auth/register") suspend fun register(@Body body: Map<String,String>): Registration
    @POST("auth/login") suspend fun login(@Body body: Map<String,String>): Session
    @POST("auth/refresh") suspend fun refresh(@Body body: Map<String,String>): Session
    @POST("auth/forgot-password") suspend fun forgot(@Body body: Map<String,String>): Message
    @POST("auth/reset-password") suspend fun reset(@Body body: Map<String,String>): Message
    @POST("auth/logout") suspend fun logout(@Header("Authorization") token: String): Message
    @GET("profile") suspend fun profile(@Header("Authorization") token: String): Profile
    @PATCH("profile") suspend fun update(@Header("Authorization") token: String,@Body body: Map<String,String>): Profile
}
object ApiClient {
    val api: Api = Retrofit.Builder().baseUrl(BuildConfig.API_URL)
        .client(OkHttpClient.Builder().connectTimeout(60,TimeUnit.SECONDS).readTimeout(150,TimeUnit.SECONDS).writeTimeout(30,TimeUnit.SECONDS).build())
        .addConverterFactory(GsonConverterFactory.create()).build().create(Api::class.java)
}
