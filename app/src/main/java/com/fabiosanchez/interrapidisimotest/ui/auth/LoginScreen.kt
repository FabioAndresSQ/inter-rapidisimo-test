package com.fabiosanchez.interrapidisimotest.ui.auth

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.fabiosanchez.interrapidisimotest.R
import com.fabiosanchez.interrapidisimotest.navigation.Home
import com.fabiosanchez.interrapidisimotest.ui.theme.InterDarkBlue
import com.fabiosanchez.interrapidisimotest.ui.theme.InterOrange

@Composable
fun LoginScreen(navController: NavHostController, viewModel: LoginViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val versionMessage by viewModel.versionMessage.collectAsState()
    val loginState by viewModel.loginState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.checkAppVersion(context)
    }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (loginState is LoginState.Loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = InterOrange)
                }
            } else {
                if (versionMessage.isNullOrEmpty()) {
                    LoginView(navController, viewModel)
                } else {
                    WrongVersionView(navController, versionMessage!!, viewModel)
                }
            }
        }
    }
}

@Composable
fun LoginView(navController: NavHostController, viewModel: LoginViewModel) {
    val user by viewModel.user.collectAsState()
    val password by viewModel.password.collectAsState()
    val loginState by viewModel.loginState.collectAsState()
    val showNullIdDialog by viewModel.showNullIdDialog.collectAsState()
    val showErrorDialog by viewModel.showErrorDialog.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    LaunchedEffect(Unit) {
        if (loginState !is LoginState.Idle) {
            viewModel.getUser {
                navController.navigate(Home)
            }
        }
    }

    // Popup de alerta para identificación nula
    if (showNullIdDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onCancelLogin() },
            title = { Text(text = "Identificación no encontrada", fontWeight = FontWeight.Bold) },
            text = { Text(text = "Su identificación es nula. ¿Desea continuar con el proceso o cancelar?") },
            confirmButton = {
                TextButton(onClick = { viewModel.onContinueLogin() }) {
                    Text("Continuar", color = InterOrange)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onCancelLogin() }) {
                    Text("Cancelar", color = Color.Gray)
                }
            }
        )
    }

    // Popup de alerta para error en inicio de sesión
    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissErrorDialog() },
            title = { Text(text = "Error de Inicio de Sesión", fontWeight = FontWeight.Bold, color = Color.Red) },
            text = { Text(text = errorMessage) },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissErrorDialog() }) {
                    Text("Aceptar", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // --- HEADER ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(bottomStart = 60.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(InterDarkBlue, InterDarkBlue.copy(alpha = 0.8f))
                    )
                )
        ) {
            Image(
                painter = painterResource(id = R.drawable.inter_header),
                contentDescription = "Header Inter Rapidisimo",
                modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp),
                contentScale = ContentScale.Fit,
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = "Bienvenido",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // --- FORMULARIO ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Acceda a su cuenta",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = InterDarkBlue,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            OutlinedTextField(
                value = user,
                onValueChange = { viewModel.onUserChange(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Usuario") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = InterDarkBlue) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = InterOrange,
                    focusedLabelColor = InterOrange
                ),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                supportingText = {Text(text = "Test User: cGFtLm1lcmVkeTIx - Agrega \\n para error")}
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { viewModel.onPasswordChange(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Contraseña") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = InterDarkBlue) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = InterOrange,
                    focusedLabelColor = InterOrange
                ),
                shape = RoundedCornerShape(12.dp),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                supportingText = {Text(text = "Test Password: SW50ZXIyMDIx - Agrega \\n para error")}
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.login { navController.navigate(Home) { popUpTo(0) { inclusive = true } } } },
                enabled = loginState !is LoginState.LoginIn,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = InterDarkBlue)
            ) {
                if (loginState is LoginState.LoginIn) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                } else {
                    Text("INICIAR SESIÓN", fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Prueba Inter Rapidisimo",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun WrongVersionView(navController: NavHostController, versionMessage: String, viewModel: LoginViewModel) {
    Dialog(onDismissRequest = {}) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(id = android.R.drawable.ic_dialog_alert),
                    contentDescription = null,
                    tint = InterOrange,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text("Nueva versión disponible", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = InterDarkBlue)
                Spacer(modifier = Modifier.height(8.dp))
                Text(versionMessage, textAlign = TextAlign.Center, color = Color.Gray)
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        viewModel.updateVersionMessage("")
                        viewModel.getUser { navController.navigate(Home) { popUpTo(0) { inclusive = true } } }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = InterOrange)
                ) {
                    Text("ACTUALIZAR AHORA", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen(rememberNavController())
}
