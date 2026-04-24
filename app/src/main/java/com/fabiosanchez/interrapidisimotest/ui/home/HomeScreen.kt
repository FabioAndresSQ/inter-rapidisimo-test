package com.fabiosanchez.interrapidisimotest.ui.home

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.fabiosanchez.interrapidisimotest.R
import com.fabiosanchez.interrapidisimotest.navigation.Localidad
import com.fabiosanchez.interrapidisimotest.navigation.Login
import com.fabiosanchez.interrapidisimotest.navigation.Tablas
import com.fabiosanchez.interrapidisimotest.ui.theme.InterDarkBlue
import com.fabiosanchez.interrapidisimotest.ui.theme.InterOrange

@Composable
fun HomeScreen(navController: NavHostController, viewModel: HomeViewModel = hiltViewModel()) {

    val homeState by viewModel.homeState.collectAsState()
    val user by viewModel.user.collectAsState()

    // Configuración de colores de barras de sistema
    val view = LocalView.current

    // Cargar usuario al iniciar la pantalla
    LaunchedEffect(Unit) {
        viewModel.getUser()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Mostrar indicador de carga si esta cargando
            if (homeState is HomeState.Loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = InterOrange)
                }
            } else {
                // Contenido principal si hay usuario activo
                if (user != null) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        
                        // --- HEADER ---
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(bottomEnd = 60.dp))
                                .background(InterDarkBlue)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.inter_header),
                                contentDescription = "Header",
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp).height(120.dp),
                                contentScale = ContentScale.Fit
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.BottomStart
                            ) {
                                Column {
                                    Text(
                                        text = "Hola, ${user?.name ?: "Usuario"}",
                                        color = Color.White,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Light
                                    )
                                }
                            }
                        }

                        // --- CONTENIDO ---
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            
                            // Tarjeta de Información
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = "Información del Perfil", 
                                        fontWeight = FontWeight.ExtraBold, 
                                        color = InterDarkBlue,
                                        fontSize = 18.sp
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 12.dp), 
                                        thickness = 0.5.dp,
                                        color = Color.LightGray
                                    )
                                    InfoRowHome("Identificación", user?.identification)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    InfoRowHome("Nombre de usuario", user?.user)
                                }
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            // Botones de Acción
                            Button(
                                onClick = { navController.navigate(Tablas) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = InterDarkBlue)
                            ) {
                                Text("CONSULTAR TABLAS", fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = { navController.navigate(Localidad) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = InterDarkBlue)
                            ) {
                                Text("LOCALIDADES", fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(32.dp))

                            TextButton(
                                onClick = {
                                    viewModel.logout() {
                                        navController.navigate(Login) { popUpTo(0) }
                                    }
                                },
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = Color.Red
                                )
                            ) {
                                Text("Cerrar Sesión", fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                } else {
                    // Vista alternativa si no hay usuario
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "Usuario no encontrado", color = InterDarkBlue)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    viewModel.logout() {
                                        navController.navigate(Login) { popUpTo(0) }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = InterDarkBlue)
                            ) {
                                Text(text = "Volver al Login")
                            }
                        }
                    }
                }
            }
        }
    }
}

// Componente auxiliar para mostrar filas de texto
@Composable
fun InfoRowHome(label: String, value: String?) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(text = "$label: ", fontWeight = FontWeight.Bold, color = InterDarkBlue)
        Text(text = value ?: "No disponible", color = Color.Gray)
    }
}
