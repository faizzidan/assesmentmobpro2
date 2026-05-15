package com.example.assesmentmobpro2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.assesmentmobpro2.ui.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    val uiState = viewModel.uiState

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Level ${uiState.currentLevel}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (uiState.noWordsInLevel) {
                Text("Tidak ada kata di level ini. Tambahkan kata terlebih dahulu!")
            } else if (uiState.isGameOver) {
                Text("Game Over!", style = MaterialTheme.typography.headlineMedium)
                Text("Skor Akhir: ${uiState.score}", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onBack) {
                    Text("Kembali ke Menu")
                }
            } else {
                Text("Skor: ${uiState.score}", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = uiState.scrambledWord,
                    style = MaterialTheme.typography.headlineLarge,
                    letterSpacing = 8.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text("Petunjuk: ${uiState.hint}", style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(32.dp))
                OutlinedTextField(
                    value = uiState.guess,
                    onValueChange = { viewModel.updateGuess(it) },
                    label = { Text("Tebakanmu") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.checkGuess() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cek")
                }
                if (uiState.isCorrect) {
                    Text("Benar!", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
