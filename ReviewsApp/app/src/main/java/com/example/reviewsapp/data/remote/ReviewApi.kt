package com.example.reviewsapp.data.remote
import com.example.reviewsapp.data.model.Review
import retrofit2.http.*
interface ReviewApi {
    @GET("api/review") suspend fun getReviews(): List<Review>
    @GET("api/review/{id}") suspend fun getReviewById(@Path("id") id: Int): Review
    @POST("api/review") suspend fun addReview(@Body review: Review): Review
    @PUT("api/review/{id}") suspend fun updateReview(@Path("id") id: Int, @Body review: Review)
    @DELETE("api/review/{id}") suspend fun deleteReview(@Path("id") id: Int)
}
