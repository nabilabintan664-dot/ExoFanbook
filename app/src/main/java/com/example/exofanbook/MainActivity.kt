package com.example.exofanbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.exofanbook.ui.LoginScreen
import com.example.exofanbook.ui.MemberScreen
import com.example.exofanbook.ui.MemberViewModel
import com.example.exofanbook.ui.theme.ExoFanbookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExoFanbookTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        val vm: MemberViewModel = viewModel()
                        val s by vm.state.collectAsStateWithLifecycle()
                        if (s.sudahLogin) MemberScreen(vm) else LoginScreen(vm)
                    }
                }
            }
        }
    }
}