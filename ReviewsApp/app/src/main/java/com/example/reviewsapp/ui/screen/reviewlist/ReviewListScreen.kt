package com.example.reviewsapp.ui.screen.reviewlist
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.reviewsapp.ui.viewmodel.ReviewViewModel
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun ReviewListScreen(onAddReviewClick:()->Unit,onEditReviewClick:(Int)->Unit,viewModel:ReviewViewModel) {
    val reviews by viewModel.reviews.collectAsState(); val loading by viewModel.isLoading.collectAsState(); val message by viewModel.message.collectAsState()
    LaunchedEffect(viewModel) { viewModel.loadReviews() }
    Scaffold(topBar={TopAppBar(title={Text("Reviews")})},floatingActionButton={Button(onClick=onAddReviewClick){Text("Add review")}}) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            message?.let { Text(it,color=MaterialTheme.colorScheme.error) }
            Button(onClick={viewModel.clearMessage();viewModel.loadReviews()}) { Text("Refresh reviews") }
            if(loading) { Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally){CircularProgressIndicator();Text("Loading reviews...")} }
            else if(reviews.isEmpty()) Text("No reviews available yet.")
            else LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) { items(reviews,key={it.id}) { review -> Card(Modifier.fillMaxWidth().clickable{onEditReviewClick(review.id)}) { Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) { Text(review.author,style=MaterialTheme.typography.titleMedium);Text(review.comment);Text("Score: ${review.score}/5");Text(review.date,style=MaterialTheme.typography.bodySmall);Text("Tap to edit",style=MaterialTheme.typography.labelSmall) } } } }
        }
    }
}
