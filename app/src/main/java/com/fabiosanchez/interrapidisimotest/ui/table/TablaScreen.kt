package com.fabiosanchez.interrapidisimotest.ui.table

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.fabiosanchez.interrapidisimotest.data.local.entity.TablaEntity
import com.fabiosanchez.interrapidisimotest.ui.theme.InterDarkBlue
import com.fabiosanchez.interrapidisimotest.ui.theme.InterOrange

@Composable
fun TablaScreen(navController: NavHostController, viewModel: TablaViewModel = hiltViewModel()) {
    val tableState = viewModel.tableState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getCurrentUserTables()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFFF8F9FA)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header estilizado
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = InterDarkBlue,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "Listado de Tablas",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Información técnica y sincronización",
                        color = InterOrange,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                when (val state = tableState.value) {
                    is TablaState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = InterOrange)
                        }
                    }
                    is TablaState.Success -> {
                        val tables = state.tables
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Text(
                                    text = "Toca una tabla para ver sus detalles",
                                    fontSize = 13.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                            items(tables) { table ->
                                TableItemCard(table)
                            }
                        }
                    }
                    is TablaState.Error -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(text = state.message, color = InterDarkBlue, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.setupTables() },
                                colors = ButtonDefaults.buttonColors(containerColor = InterOrange),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(text = "Actualizar Datos", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TableItemCard(table: TablaEntity?) {
    val showDetails = remember { mutableStateOf(false) }

    Card(
        onClick = { showDetails.value = true },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(10.dp),
                color = InterDarkBlue.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = null,
                        tint = InterDarkBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = table?.nombreTabla ?: "Sin nombre",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = InterDarkBlue
                )
                Text(
                    text = "PK: ${table?.pk ?: "N/A"}",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
            
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = InterOrange,
                modifier = Modifier.size(20.dp)
            )
        }
    }

    if (showDetails.value) {
        TableDetailsDialog(table) { showDetails.value = false }
    }
}

@Composable
fun TableDetailsDialog(table: TablaEntity?, onDismissRequest: () -> Unit) {
    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            val scrollState = rememberScrollState()
            Column(modifier = Modifier.fillMaxSize()) {
                // Dialog Header
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = InterDarkBlue
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Detalles Técnicos",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismissRequest) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.White)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(scrollState)
                ) {
                    Text(
                        text = table?.nombreTabla ?: "Detalles de tabla",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InterDarkBlue
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    DetailSection("General")
                    InfoRowTabla("Clave Primaria (PK)", table?.pk)
                    InfoRowTabla("Número de Campos", table?.numeroCampos.toString())
                    InfoRowTabla("Batch Size", table?.batchSize.toString())
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    DetailSection("Sincronización")
                    InfoRowTabla("Fecha Edición", table?.fechaActualizacionSincro)
                    InfoRowTabla("Método App", table?.metodoApp)
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    DetailSection("Configuración SQL")
                    Text(text = "Query de Creación:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = InterDarkBlue)
                    Surface(
                        color = Color(0xFFF1F3F5),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        Text(
                            text = table?.queryCreacion ?: "No disponible",
                            fontSize = 12.sp,
                            modifier = Modifier.padding(12.dp),
                            color = Color.DarkGray
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    InfoRowTabla("Filtro", table?.filtro)
                    InfoRowTabla("Estado Error", table?.error)
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun DetailSection(title: String) {
    Column {
        Text(
            text = title.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = InterOrange,
            letterSpacing = 1.sp
        )
        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), thickness = 1.dp, color = InterOrange.copy(alpha = 0.2f))
    }
}

@Composable
fun InfoRowTabla(title: String, value: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color.Gray)
        Text(text = value ?: "N/A", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InterDarkBlue, textAlign = TextAlign.End)
    }
}
