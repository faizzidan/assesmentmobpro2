package com.example.assesmentmobpro2

import android.app.Application
import com.example.assesmentmobpro2.data.AppDatabase
import com.example.assesmentmobpro2.data.UserPreferencesRepository
import com.example.assesmentmobpro2.data.dataStore
import com.example.assesmentmobpro2.repository.WordRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class GameApplication : Application() {
    lateinit var wordRepository: WordRepository
    lateinit var userPreferencesRepository: UserPreferencesRepository

    override fun onCreate() {
        super.onCreate()
        val database = AppDatabase.getDatabase(this)
        wordRepository = WordRepository(database.wordDao())
        userPreferencesRepository = UserPreferencesRepository(dataStore)
        
        // Prepopulate database in code
        prepopulateDatabase()
    }

    private fun prepopulateDatabase() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            val isPrepopulated = userPreferencesRepository.isDataPrepopulated.first()
            if (!isPrepopulated) {
                val initialWords = listOf(
                    // Level 1: Presiden Indonesia
                    com.example.assesmentmobpro2.data.Word(word = "SOEKARNO", hint = "Presiden pertama Indonesia", level = 1),
                    com.example.assesmentmobpro2.data.Word(word = "SOEHARTO", hint = "Presiden dengan masa jabatan terlama", level = 1),
                    com.example.assesmentmobpro2.data.Word(word = "HABIBIE", hint = "Presiden yang ahli pesawat terbang", level = 1),
                    com.example.assesmentmobpro2.data.Word(word = "GUSDUR", hint = "Bapak Pluralisme Indonesia", level = 1),
                    com.example.assesmentmobpro2.data.Word(word = "JOKOWI", hint = "Presiden sebelum Prabowo", level = 1),

                    // Level 2: Peta & Geografi Indonesia
                    com.example.assesmentmobpro2.data.Word(word = "SUMATERA", hint = "Pulau paling barat yang besar di Indonesia", level = 2),
                    com.example.assesmentmobpro2.data.Word(word = "KALIMANTAN", hint = "Pulau yang dijuluki Borneo", level = 2),
                    com.example.assesmentmobpro2.data.Word(word = "MERAUKE", hint = "Kota paling timur di Indonesia", level = 2),
                    com.example.assesmentmobpro2.data.Word(word = "SABANG", hint = "Kota paling barat di Indonesia", level = 2),
                    com.example.assesmentmobpro2.data.Word(word = "NUSANTARA", hint = "Nama Ibu Kota Baru Indonesia (IKN)", level = 2),

                    // Level 3: Meme & Viral Indonesia
                    com.example.assesmentmobpro2.data.Word(word = "SULE", hint = "Komedian ikonik dengan rambut pirang panjang", level = 3),
                    com.example.assesmentmobpro2.data.Word(word = "ALIF", hint = "Meme 'Kamu nanya?' (Alif Cepmek)", level = 3),
                    com.example.assesmentmobpro2.data.Word(word = "AKWOKWOK", hint = "Cara tertawa khas netizen Indonesia", level = 3),
                    com.example.assesmentmobpro2.data.Word(word = "PINJAM", hint = "Meme 'Pinjam Dulu Seratus'", level = 3),
                    com.example.assesmentmobpro2.data.Word(word = "CIAMIK", hint = "Kata viral untuk sesuatu yang bagus/mantap", level = 3),

                    // Level 4: Campuran Lanjut
                    com.example.assesmentmobpro2.data.Word(word = "MEGAWATI", hint = "Presiden wanita pertama Indonesia", level = 4),
                    com.example.assesmentmobpro2.data.Word(word = "SULAWESI", hint = "Pulau yang bentuknya seperti huruf K", level = 4),
                    com.example.assesmentmobpro2.data.Word(word = "LOMBOK", hint = "Pulau tetangga Bali yang indah", level = 4),
                    com.example.assesmentmobpro2.data.Word(word = "INDOMIE", hint = "Mie instan kebanggaan Indonesia", level = 4),
                    com.example.assesmentmobpro2.data.Word(word = "ANJAY", hint = "Kata seru yang sempat viral dan kontroversial", level = 4),

                    // Level 5: Pengetahuan Umum Lokal
                    com.example.assesmentmobpro2.data.Word(word = "PRABOWO", hint = "Presiden Indonesia saat ini", level = 5),
                    com.example.assesmentmobpro2.data.Word(word = "CATUR", hint = "Dewi Persik vs ... (Meme viral)", level = 5),
                    com.example.assesmentmobpro2.data.Word(word = "MUKIDI", hint = "Tokoh cerita lucu yang sempat viral", level = 5),
                    com.example.assesmentmobpro2.data.Word(word = "JAKARTA", hint = "Kota dengan kemacetan yang jadi meme", level = 5),
                    com.example.assesmentmobpro2.data.Word(word = "BALI", hint = "Destinasi wisata nomor 1 di peta Indonesia", level = 5)
                )
                wordRepository.insertAll(initialWords)
                userPreferencesRepository.setDataPrepopulated(true)
            }
        }
    }
}
