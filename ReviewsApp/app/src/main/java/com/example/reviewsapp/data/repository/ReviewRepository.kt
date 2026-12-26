package com.example.reviewsapp.data.repository
import com.example.reviewsapp.data.model.Review
import com.example.reviewsapp.data.remote.RetrofitInstance
import retrofit2.HttpException
import java.io.IOException
class ReviewRepository {
    private val api = RetrofitInstance.api
    suspend fun getReviews(): Result<List<Review>> = safeCall { api.getReviews() }
    suspend fun getReviewById(id: Int): Result<Review> = safeCall { api.getReviewById(id) }
    suspend fun addReview(review: Review): Result<Review> = safeCall { api.addReview(review) }
    suspend fun updateReview(id: Int, review: Review): Result<Unit> = safeCall { api.updateReview(id, review) }
    suspend fun deleteReview(id: Int): Result<Unit> = safeCall { api.deleteReview(id) }
    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> = try { Result.success(block()) } catch (e: HttpException) { Result.failure(e) } catch (e: IOException) { Result.failure(e) }
}
