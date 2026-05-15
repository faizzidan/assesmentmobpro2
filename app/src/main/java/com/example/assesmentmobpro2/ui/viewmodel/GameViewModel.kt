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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class GameUiState(
    val currentWord: String = "",
    val scrambledWord: String = "",
    val hint: String = "",
    val guess: String = "",
    val isGameOver: Boolean = false,
    val isCorrect: Boolean = false,
    val score: Int = 0,
    val currentLevel: Int = 1,
    val noWordsInLevel: Boolean = false
)

class GameViewModel(private val wordRepository: WordRepository) : ViewModel() {

    var uiState by mutableStateOf(GameUiState())
        private set

    private var wordsInLevel: List<Word> = emptyList()
    private var currentWordIndex = 0
    private var gameJob: kotlinx.coroutines.Job? = null

    fun startGame(level: Int) {
        gameJob?.cancel()
        gameJob = viewModelScope.launch {
            uiState = uiState.copy(
                currentLevel = level, 
                noWordsInLevel = false, 
                isGameOver = false,
                score = 0
            )
            
            wordRepository.getWordsByLevelStream(level).collect { words ->
                if (words.isNotEmpty()) {
                    val isFirstTime = wordsInLevel.isEmpty()
                    wordsInLevel = words
                    if (isFirstTime) {
                        currentWordIndex = 0
                        nextWord()
                    }
                    uiState = uiState.copy(noWordsInLevel = false)
                } else {
                    wordsInLevel = emptyList()
                    uiState = uiState.copy(noWordsInLevel = true)
                }
            }
        }
    }

    private fun nextWord() {
        if (currentWordIndex < wordsInLevel.size) {
            val wordObj = wordsInLevel[currentWordIndex]
            uiState = uiState.copy(
                currentWord = wordObj.word,
                scrambledWord = scrambleWord(wordObj.word),
                hint = wordObj.hint,
                guess = "",
                isCorrect = false
            )
        } else {
            uiState = uiState.copy(isGameOver = true)
        }
    }

    fun updateGuess(guess: String) {
        uiState = uiState.copy(guess = guess)
    }

    fun checkGuess() {
        if (uiState.guess.equals(uiState.currentWord, ignoreCase = true)) {
            uiState = uiState.copy(isCorrect = true, score = uiState.score + 10)
            currentWordIndex++
            viewModelScope.launch {
                kotlinx.coroutines.delay(1000)
                nextWord()
            }
        } else {
            // Wrong guess logic if needed
        }
    }

    private fun scrambleWord(word: String): String {
        val chars = word.toCharArray()
        chars.shuffle()
        return String(chars)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GameApplication)
                GameViewModel(application.wordRepository)
            }
        }
    }
}
