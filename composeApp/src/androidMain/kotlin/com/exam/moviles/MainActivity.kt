package com.exam.moviles

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.exam.moviles.repository.NoSqlRepository
import com.exam.moviles.repository.SqlRepository
import com.exam.moviles.ui.App
import com.exam.moviles.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sqlRepo   = SqlRepository(applicationContext)
        val noSqlRepo = NoSqlRepository(applicationContext)
        viewModel = MainViewModel(sqlRepo, noSqlRepo)

        setContent { App(viewModel) }
    }
}
