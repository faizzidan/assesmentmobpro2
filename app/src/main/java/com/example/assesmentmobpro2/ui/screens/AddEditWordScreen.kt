package com.example.assesmentmobpro2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.assesmentmobpro2.ui.viewmodel.WordViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditWordScreen(
    viewModel: WordViewModel,
    wordId: Int? = null,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val wordDetails = viewModel.wordDetails
    val isEdit = wordId != null

    LaunchedEffect(wordId) {
        if (wordId != null) {
            viewModel.getWord(wordId)
        } else {
            viewModel.resetWordDetails()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Ubah Kata" else "Tambah Kata") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = wordDetails.word,
                onValueChange = { viewModel.updateUiState(wordDetails.copy(word = it)) },
                label = { Text("Kata") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = wordDetails.hint,
                onValueChange = { viewModel.updateUiState(wordDetails.copy(hint = it)) },
                label = { Text("Petunjuk") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = wordDetails.level,
                onValueChange = { viewModel.updateUiState(wordDetails.copy(level = it)) },
                label = { Text("Level (Angka)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            
            Button(
                onClick = {
                    coroutineScope.launch {
                        val success = if (isEdit) viewModel.updateWord() else viewModel.saveWord()
                        if (success) {
                            onBack()
                        } else {
                            // Show error/sanity check failed
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEdit) "Update" else "Simpan")
            }
        }
    }
}
