package com.example.mapapplication

import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST

interface PositionApi {
    @FormUrlEncoded
    @POST("map_project/createPosition.php")
    fun addPosition(
        @Field("latitude") lat: Double,
        @Field("longitude") lon: Double,
        @Field("date") date: String,
        @Field("imei") imei: String
    ): Call<ApiResponse>

    @GET("map_project/getPosition.php")
    fun getPositions(): Call<PositionResponse>
}

data class ApiResponse(val success: Boolean, val message: String)
data class PositionResponse(val success: Boolean, val positions: List<Position>)
data class Position(
    val id: Int,
    val latitude: Double,
    val longitude: Double,
    val date: String,
    val imei: String
)
