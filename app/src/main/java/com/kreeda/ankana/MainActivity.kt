package com.kreeda.ankana

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.room.Room

class MainActivity : ComponentActivity() {
    private lateinit var kreedaViewModel: KreedaViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = Room.databaseBuilder(
            applicationContext,
            KreedaDatabase::class.java,
            "kreeda_database"
        )
            .fallbackToDestructiveMigration()
            .allowMainThreadQueries()
            .build()

        kreedaViewModel = KreedaViewModel(database, FirebaseChallengeRepository())
        kreedaViewModel.loadInitialData()

        setContent {
            KreedaAnkanaTheme {
                KreedaAnkanaApp(kreedaViewModel)
            }
        }
    }
}
