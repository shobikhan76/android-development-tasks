package com.example.reviewsapp.ui.screen.reviewform
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.reviewsapp.data.model.Review
import com.example.reviewsapp.ui.viewmodel.ReviewViewModel
import java.time.LocalDateTime
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun ReviewFormScreen(reviewId:Int=-1,onBackClick:()->Unit,viewModel:ReviewViewModel) {
    val selected by viewModel.selectedReview.collectAsState(); val message by viewModel.message.collectAsState()
    var author by remember(reviewId){mutableStateOf("")}; var comment by remember(reviewId){mutableStateOf("")}; var score by remember(reviewId){mutableStateOf("5")}; var deleteDialog by remember{mutableStateOf(false)}; var saving by remember{mutableStateOf(false)}
    LaunchedEffect(reviewId){if(reviewId!=-1)viewModel.getReviewById(reviewId) else viewModel.clearSelection()}
    LaunchedEffect(selected,reviewId){if(reviewId!=-1 && selected?.id==reviewId){selected?.let{author=it.author;comment=it.comment;score=it.score.toString()}}}
    if(deleteDialog) AlertDialog(onDismissRequest={deleteDialog=false},title={Text("Delete review?")},text={Text("This action cannot be undone.")},confirmButton={Button(enabled=!saving,onClick={saving=true;viewModel.deleteReview(reviewId){ok->saving=false;deleteDialog=false;if(ok)onBackClick()}}){Text("Delete")}},dismissButton={TextButton(onClick={deleteDialog=false}){Text("Cancel")}})
    Scaffold(topBar={TopAppBar(title={Text(if(reviewId==-1)"Add review" else "Edit review")},navigationIcon={TextButton(onClick=onBackClick){Text("Back")}})}) { pad ->
        Column(Modifier.fillMaxWidth().padding(pad).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            message?.let{Text(it,color=MaterialTheme.colorScheme.error)}
            OutlinedTextField(author,{author=it},label={Text("Author")},modifier=Modifier.fillMaxWidth(),singleLine=true)
            OutlinedTextField(comment,{comment=it},label={Text("Comment")},modifier=Modifier.fillMaxWidth(),minLines=3)
            OutlinedTextField(score,{score=it.filter(Char::isDigit).take(1)},label={Text("Score (1–5)")},modifier=Modifier.fillMaxWidth(),singleLine=true)
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                Button(enabled=!saving,onClick={val n=score.toIntOrNull();if(author.isBlank()||comment.isBlank()||n==null||n !in 1..5)return@Button;val item=Review(if(reviewId==-1)0 else reviewId,author.trim(),comment.trim(),n,if(reviewId==-1)LocalDateTime.now().toString() else selected?.date?:LocalDateTime.now().toString());saving=true;if(reviewId==-1)viewModel.addReview(item){ok->saving=false;if(ok)onBackClick()}else viewModel.updateReview(item){ok->saving=false;if(ok)onBackClick()}}){Text(if(reviewId==-1)"Save review" else "Update review")}
                if(reviewId!=-1) Button(enabled=!saving,onClick={deleteDialog=true}){Text("Delete")}
            }
            Text("Author and comment are required. Score must be between 1 and 5.")
        }
    }
}
