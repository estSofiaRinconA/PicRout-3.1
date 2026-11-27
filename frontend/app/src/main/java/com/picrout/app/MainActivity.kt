package com.picrout.app
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.picrout.app.ui.theme.PicRoutTheme
import com.picrout.app.data.repositories.AuthViewModel
import com.picrout.app.ui.auth.AuthHost
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);enableEdgeToEdge();setContent{PicRoutTheme{val vm:AuthViewModel=viewModel();AuthHost(vm)}}}}
