package com.example.unscramble

import androidx.lifecycle.ViewModel
import com.example.unscramble.data.MAX_NO_OF_WORDS
import com.example.unscramble.data.SCORE_INCREASE
import com.example.unscramble.data.allWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel(
    private val words: Set<String> = allWords
) : ViewModel() {

    private val usedWords: MutableSet<String> = mutableSetOf()
    private var userGuess: String = ""
    private var currentWord: String = ""

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState = _uiState.asStateFlow()

    init {
        resetGame()
    }

    private fun pickRandomWordAndShuffle(): String {
        val availableWords = words - usedWords
        val word = availableWords.random()
        usedWords.add(word)

        var shuffledWord = word.toCharArray()
            .also { it.shuffle() }
            .concatToString()

        while (shuffledWord == word) {
            shuffledWord = word.toCharArray()
                .also { it.shuffle() }
                .concatToString()
        }

        currentWord = word
        return shuffledWord
    }

    fun updateUserGuess(guessedWord: String) {
        userGuess = guessedWord
    }

    fun checkUserGuess() {
        if (userGuess.equals(currentWord, ignoreCase = true)) {
            updateGameState(_uiState.value.score + SCORE_INCREASE)
        } else {
            _uiState.update { it.copy(isGuessedWordWrong = true) }
        }

        updateUserGuess("")
    }

    private fun updateGameState(updatedScore: Int) {
        if (usedWords.size == MAX_NO_OF_WORDS) {
            _uiState.update {
                it.copy(
                    isGuessedWordWrong = false,
                    score = updatedScore,
                    isGameOver = true
                )
            }
        } else {
            val nextWord = pickRandomWordAndShuffle()
            _uiState.update {
                it.copy(
                    currentScrambledWord = nextWord,
                    currentWordCount = it.currentWordCount + 1,
                    score = updatedScore,
                    isGuessedWordWrong = false
                )
            }
        }
    }

    fun skipWord() {
        updateGameState(_uiState.value.score)
        updateUserGuess("")
    }

    fun resetGame() {
        usedWords.clear()
        userGuess = ""
        val firstWord = pickRandomWordAndShuffle()

        _uiState.value = GameUiState(
            currentScrambledWord = firstWord
        )
    }
}
