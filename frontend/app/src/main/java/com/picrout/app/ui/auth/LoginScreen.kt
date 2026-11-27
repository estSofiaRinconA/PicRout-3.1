package com.picrout.app.ui.auth
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.ui.text.input.KeyboardType
import com.picrout.app.data.repositories.AuthViewModel
import com.picrout.app.ui.components.*
@Composable fun LoginScreen(vm:AuthViewModel){var email by remember{mutableStateOf("")};var password by remember{mutableStateOf("")};AuthLayout("¡Bienvenido!","Comienza tu mejor racha",vm.busy,vm.message){Field(email,{email=it},"Correo electrónico",vm.busy,KeyboardType.Email);PasswordField(password,{password=it},"Contraseña",vm.busy);Action("Iniciar sesión",vm.busy){if(email.isBlank()||password.isBlank())vm.notice("Completa los campos.") else vm.login(email,password)};TextButton(onClick={vm.navigate("recovery")},enabled=!vm.busy){Text("¿Olvidaste tu contraseña?")};TextButton(onClick={vm.navigate("register")},enabled=!vm.busy){Text("Crear una cuenta")}}}
