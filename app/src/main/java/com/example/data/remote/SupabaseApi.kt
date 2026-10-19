package com.example.data.remote

import com.example.data.model.Mall
import com.example.data.model.MenuItem
import com.example.data.model.Offer
import com.example.data.model.Vendor
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseApi {
    @GET("rest/v1/malls?select=*")
    suspend fun getMalls(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String
    ): Response<List<Mall>>

    @GET("rest/v1/vendors?select=*")
    suspend fun getVendors(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String,
        @Query("mall_id") mallIdFilter: String? = null
    ): Response<List<Vendor>>

    @GET("rest/v1/menu_items?select=*")
    suspend fun getMenuItems(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String,
        @Query("mall_id") mallIdFilter: String? = null
    ): Response<List<MenuItem>>

    @GET("rest/v1/offers?select=*")
    suspend fun getOffers(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String
    ): Response<List<Offer>>

    @PATCH("rest/v1/vendors")
    suspend fun updateVendorWaitTime(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String,
        @Query("id") vendorIdFilter: String,
        @Body payload: Map<String, Any>
    ): Response<Unit>
}
