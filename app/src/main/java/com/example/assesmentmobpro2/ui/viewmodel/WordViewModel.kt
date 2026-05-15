package com.example.assesmentmobpro2.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.assesmentmobpro2.GameApplication
import com.example.assesmentmobpro2.data.Word
import com.example.assesmentmobpro2.repository.WordRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WordUiState(
    val wordList: List<Word> = emptyList(),
    val isLoading: Boolean = false
)

data class WordDetails(
    val id: Int = 0,
    val word: String = "",
    val hint: String = "",
    val level: String = "1"
)

fun WordDetails.toWord(): Word = Word(
    id = id,
    word = word,
    hint = hint,
    level = level.toIntOrNull() ?: 1
)

fun Word.toWordDetails(): WordDetails = WordDetails(
    id = id,
    word = word,
    hint = hint,
    level = level.toString()
)

class WordViewModel(private val wordRepository: WordRepository) : ViewModel() {

    val wordUiState: StateFlow<WordUiState> = wordRepository.getAllWordsStream()
        .map { WordUiState(wordList = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = WordUiState()
        )

    var wordDetails by mutableStateOf(WordDetails())
        private set

    fun updateUiState(details: WordDetails) {
        wordDetails = details
    }

    suspend fun saveWord(): Boolean {
        return if (validateInput()) {
            wordRepository.insertWord(wordDetails.toWord())
            true
        } else false
    }

    suspend fun updateWord(): Boolean {
        return if (validateInput()) {
            wordRepository.updateWord(wordDetails.toWord())
            true
        } else false
    }

    suspend fun deleteWord(word: Word) {
        wordRepository.deleteWord(word)
    }

    private fun validateInput(details: WordDetails = wordDetails): Boolean {
        return with(details) {
            word.isNotBlank() && hint.isNotBlank() && level.toIntOrNull() != null
        }
    }

    fun getWord(id: Int) {
        viewModelScope.launch {
            wordRepository.getWordById(id)?.let {
                wordDetails = it.toWordDetails()
            }
        }
    }

    fun resetWordDetails() {
        wordDetails = WordDetails()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GameApplication)
                WordViewModel(application.wordRepository)
            }
        }
    }
}
