package com.example.assesmentmobpro2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.assesmentmobpro2.data.Word
import com.example.assesmentmobpro2.ui.viewmodel.WordViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordListScreen(
    viewModel: WordViewModel,
    onAddClick: () -> Unit,
    onEditClick: (Int) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.wordUiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    var wordToDelete by remember { mutableStateOf<Word?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelola Kata") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Kata")
            }
        }
    ) { innerPadding ->
        if (uiState.wordList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Daftar kata kosong")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.wordList) { word ->
                    WordItem(
                        word = word,
                        onEdit = { onEditClick(word.id) },
                        onDelete = { wordToDelete = word }
                    )
                }
            }
        }

        // Delete Confirmation Dialog
        wordToDelete?.let { word ->
            AlertDialog(
                onDismissRequest = { wordToDelete = null },
                title = { Text("Hapus Kata") },
                text = { Text("Apakah Anda yakin ingin menghapus kata '${word.word}'?") },
                confirmButton = {
                    TextButton(onClick = {
                        coroutineScope.launch {
                            viewModel.deleteWord(word)
                            wordToDelete = null
                        }
                    }) {
                        Text("Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { wordToDelete = null }) {
                        Text("Batal")
                    }
                }
            )
        }
    }
}

@Composable
fun WordItem(
    word: Word,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = word.word, style = MaterialTheme.typography.titleLarge)
                Text(text = "Hint: ${word.hint}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Level: ${word.level}", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}
