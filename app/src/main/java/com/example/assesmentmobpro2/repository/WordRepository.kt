package com.example.assesmentmobpro2.repository

import com.example.assesmentmobpro2.data.Word
import com.example.assesmentmobpro2.data.WordDao
import kotlinx.coroutines.flow.Flow

class WordRepository(private val wordDao: WordDao) {
    fun getAllWordsStream(): Flow<List<Word>> = wordDao.getAllWords()

    fun getWordsByLevelStream(level: Int): Flow<List<Word>> = wordDao.getWordsByLevel(level)

    suspend fun getWordById(id: Int): Word? = wordDao.getWordById(id)

    suspend fun insertWord(word: Word) = wordDao.insertWord(word)

    suspend fun insertAll(words: List<Word>) = wordDao.insertAll(words)

    suspend fun updateWord(word: Word) = wordDao.updateWord(word)

    suspend fun deleteWord(word: Word) = wordDao.deleteWord(word)
}
