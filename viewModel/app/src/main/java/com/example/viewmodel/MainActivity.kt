
package com.example.viewmodel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.viewmodel.viewmodels.CounterViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                CounterHistoryApp()
            }
        }
    }
}

@Composable
fun CounterHistoryApp(
    viewModel: CounterViewModel = viewModel()
) {

    val count = viewModel.count
    val history = viewModel.history

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),

            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // App title
            Text(
                text = "Counter History",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(35.dp))

            // Current counter
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.displayLarge
            )

            Spacer(modifier = Modifier.height(25.dp))

            // Counter buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Button(
                    onClick = {
                        viewModel.decrement()
                    }
                ) {
                    Text("-")
                }

                Button(
                    onClick = {
                        viewModel.reset()
                    }
                ) {
                    Text("Reset")
                }

                Button(
                    onClick = {
                        viewModel.increment()
                    }
                ) {
                    Text("+")
                }
            }

            Spacer(modifier = Modifier.height(35.dp))

            // History heading
            Text(
                text = "History",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(15.dp))

            // History list
            if (history.isEmpty()) {

                Text(
                    text = "No history yet",
                    style = MaterialTheme.typography.bodyMedium
                )

            } else {

                history.forEachIndexed { index, value ->

                    Text(
                        text = "${index + 1}. $value",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(5.dp)
                    )
                }
            }
        }
    }
}
