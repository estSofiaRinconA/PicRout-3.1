package com.picrout.app.ui.auth
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.ui.text.input.KeyboardType
import com.picrout.app.data.repositories.AuthViewModel
import com.picrout.app.ui.components.*
@Composable fun RegisterScreen(vm:AuthViewModel){var name by remember{mutableStateOf("")};var email by remember{mutableStateOf("")};var password by remember{mutableStateOf("")};var confirm by remember{mutableStateOf("")};AuthLayout("Crea tu cuenta","Construye nuevos hábitos",vm.busy,vm.message){Field(name,{name=it},"Nombre completo",vm.busy);Field(email,{email=it},"Correo electrónico",vm.busy,KeyboardType.Email);PasswordField(password,{password=it},"Contraseña",vm.busy);PasswordField(confirm,{confirm=it},"Confirmar contraseña",vm.busy);Action("Registrarme",vm.busy){when{password.length<8->vm.notice("Usa al menos 8 caracteres.");password!=confirm->vm.notice("Las contraseñas no coinciden.");else->vm.register(name,email,password)}};TextButton(onClick={vm.navigate("login")},enabled=!vm.busy){Text("Ya tengo una cuenta")}}}
