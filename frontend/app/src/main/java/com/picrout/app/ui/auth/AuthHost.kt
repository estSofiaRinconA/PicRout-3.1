package com.picrout.app.ui.auth
import androidx.compose.runtime.*
import androidx.compose.material3.*
import com.picrout.app.data.repositories.AuthViewModel
import com.picrout.app.ui.components.*
import com.picrout.app.ui.profile.ProfileScreen
@Composable fun AuthHost(vm:AuthViewModel){when(vm.screen){"register"->RegisterScreen(vm);"recovery"->RecoveryScreen(vm);"profile"->ProfileScreen(vm);"loading"->AuthLayout("Conectando","Estamos recuperando tu sesión",vm.busy,vm.message){Action("Reintentar",vm.busy){vm.restore()};TextButton(onClick={vm.logout()},enabled=!vm.busy){Text("Cerrar sesión")}};else->LoginScreen(vm)}}
