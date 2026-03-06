package com.example.chatapp.connection

import com.example.chatapp.models.AuthResponse
import com.example.chatapp.models.DMCreate
import com.example.chatapp.models.LoginRequest
import com.example.chatapp.models.Message
import com.example.chatapp.models.RegisterRequest
import com.example.chatapp.models.Room
import com.example.chatapp.models.RoomCreate
import com.example.chatapp.models.UserInfo
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("auth/register")
    suspend fun register(@Body req: RegisterRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body req: LoginRequest): Response<AuthResponse>

    @GET("users")
    suspend fun listUsers(): Response<List<UserInfo>>

    @GET("rooms")
    suspend fun getRooms(@Query("token") token: String): Response<List<Room>>

    @POST("rooms")
    suspend fun createRoom(
        @Query("token") token: String,
        @Body room: RoomCreate
    ): Response<Room>

    @POST("rooms/dm")
    suspend fun createDM(
        @Query("token") token: String,
        @Body dm: DMCreate
    ): Response<Room>

    @GET("rooms/{roomId}/messages")
    suspend fun getMessages(
        @Path("roomId") roomId: Int,
        @Query("limit") limit: Int = 50
    ): Response<List<Message>>
}
