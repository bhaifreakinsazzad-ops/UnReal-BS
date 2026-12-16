package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppLocale
import com.example.ui.AppShell
import com.example.ui.MainViewModel
import com.example.ui.screens.AuthFlowScreen
import com.example.ui.theme.UnRealTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repo = (application as UnRealApplication).repository

        setContent {
            val vm: MainViewModel = viewModel(factory = MainViewModel.factory(repo))
            val activeUser by vm.activeUser.collectAsState()
            val locale by vm.locale.collectAsState()

            UnRealTheme(isBangla = locale == AppLocale.BN) {
                if (activeUser == null) {
                    AuthFlowScreen(viewModel = vm)
                } else {
                    AppShell(viewModel = vm)
                }
            }
        }
    }
}
