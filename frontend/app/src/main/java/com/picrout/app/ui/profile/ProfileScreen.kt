package com.picrout.app.ui.profile
import androidx.compose.runtime.*
import androidx.compose.material3.*
import com.picrout.app.data.repositories.AuthViewModel
import com.picrout.app.ui.components.*
import com.picrout.app.ui.theme.*
import com.picrout.app.ui.gamification.ProgressPanel
@Composable fun ProfileScreen(vm:AuthViewModel){val p=vm.profile;var name by remember(p?.name){mutableStateOf(p?.name ?: "")};AuthLayout("Mi perfil","Tu espacio personal",vm.busy,vm.message){if(p!=null){Text(p.name,style=MaterialTheme.typography.titleLarge,color=Primary);Text(p.email,color=Muted);ProgressPanel(vm);Field(name,{name=it},"Nombre completo",vm.busy);Action("Guardar cambios",vm.busy){vm.update(name)}}else{Action("Consultar perfil",vm.busy){vm.restore()}};OutlinedButton(onClick={vm.logout()},enabled=!vm.busy){Text("Cerrar sesión")}}}
