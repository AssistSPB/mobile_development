
package com.example.unscramble.ui

import com.example.unscramble.GameViewModel
import com.example.unscramble.data.MAX_NO_OF_WORDS
import com.example.unscramble.data.SCORE_INCREASE
import com.example.unscramble.data.allWords
import com.example.unscramble.data.getUnscrambledWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameViewModelTest {

    @Test
    fun gameViewModel_IncorrectGuess_ErrorFlagSet() {
        val viewModel = GameViewModel(allWords)

        viewModel.updateUserGuess("wrong")
        viewModel.checkUserGuess()

        assertTrue(viewModel.uiState.value.isGuessedWordWrong)
    }

    @Test
    fun gameViewModel_Initialization_FirstWordLoaded() {
        val viewModel = GameViewModel(allWords)

        val currentWord = getUnscrambledWord(
            viewModel.uiState.value.currentScrambledWord
        )

        assertTrue(allWords.contains(currentWord))
        assertEquals(1, viewModel.uiState.value.currentWordCount)
        assertEquals(0, viewModel.uiState.value.score)
    }

    @Test
    fun gameViewModel_AllWordsGuessed_UiStateUpdatedCorrectly() {
        val viewModel = GameViewModel(allWords)

        repeat(MAX_NO_OF_WORDS) {
            val correctWord = getUnscrambledWord(
                viewModel.uiState.value.currentScrambledWord
            )

            viewModel.updateUserGuess(correctWord)
            viewModel.checkUserGuess()
        }

        assertTrue(viewModel.uiState.value.isGameOver)
        assertEquals(MAX_NO_OF_WORDS, viewModel.uiState.value.currentWordCount)
        assertEquals(
            MAX_NO_OF_WORDS * SCORE_INCREASE,
            viewModel.uiState.value.score
        )
    }

    @Test
    fun gameViewModel_WordSkipped_ScoreUnchangedAndWordCountIncreased() {
        val viewModel = GameViewModel(allWords)

        val initialScore = viewModel.uiState.value.score
        val initialWordCount = viewModel.uiState.value.currentWordCount

        viewModel.skipWord()

        assertEquals(initialScore, viewModel.uiState.value.score)
        assertEquals(
            initialWordCount + 1,
            viewModel.uiState.value.currentWordCount
        )
        assertFalse(viewModel.uiState.value.isGameOver)
    }
}
