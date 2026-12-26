package com.example.reviewsapp.ui.viewmodel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reviewsapp.data.model.Review
import com.example.reviewsapp.data.repository.ReviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
class ReviewViewModel(private val repository: ReviewRepository) : ViewModel() {
    private val _reviews = MutableStateFlow<List<Review>>(emptyList()); val reviews = _reviews.asStateFlow()
    private val _selectedReview = MutableStateFlow<Review?>(null); val selectedReview = _selectedReview.asStateFlow()
    private val _isLoading = MutableStateFlow(false); val isLoading = _isLoading.asStateFlow()
    private val _message = MutableStateFlow<String?>(null); val message = _message.asStateFlow()
    fun clearMessage() { _message.value = null }
    fun clearSelection() { _selectedReview.value = null }
    fun loadReviews() { viewModelScope.launch { _isLoading.value=true; repository.getReviews().onSuccess { _reviews.value=it; _message.value=null }.onFailure { _message.value="Could not load reviews. Check your connection." }; _isLoading.value=false } }
    fun getReviewById(id:Int) { viewModelScope.launch { _isLoading.value=true; repository.getReviewById(id).onSuccess { _selectedReview.value=it; _message.value=null }.onFailure { _message.value="Could not load this review." }; _isLoading.value=false } }
    fun addReview(review:Review, done:(Boolean)->Unit) { viewModelScope.launch { repository.addReview(review).onSuccess { _reviews.value=listOf(it)+_reviews.value; _message.value=null; done(true) }.onFailure { _message.value="Could not add review."; done(false) } } }
    fun updateReview(review:Review, done:(Boolean)->Unit) { viewModelScope.launch { repository.updateReview(review.id,review).onSuccess { _reviews.value=_reviews.value.map { old -> if(old.id==review.id) review else old }; _selectedReview.value=review; _message.value=null; done(true) }.onFailure { _message.value="Could not update review."; done(false) } } }
    fun deleteReview(id:Int, done:(Boolean)->Unit) { viewModelScope.launch { repository.deleteReview(id).onSuccess { _reviews.value=_reviews.value.filterNot { it.id==id }; _selectedReview.value=null; _message.value=null; done(true) }.onFailure { _message.value="Could not delete review."; done(false) } } }
}
