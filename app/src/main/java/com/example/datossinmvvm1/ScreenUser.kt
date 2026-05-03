package com.example.datossinmvvm1

import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.Room
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenUser() {
    val context = LocalContext.current
    val db = remember {
        Room.databaseBuilder(context, UserDatabase::class.java, "user_db").build()
    }
    val dao = db.userDao()
    val coroutineScope = rememberCoroutineScope()

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }

    // Cambiamos el String por una lista de objetos User para el CRUD profesional
    var userList by remember { mutableStateOf(listOf<User>()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CRUD Usuarios - Lab 07") },
                actions = {
                    // READ: Cargar lista en el AppBar
                    IconButton(onClick = {
                        coroutineScope.launch { userList = dao.getAll() }
                    }) {
                        Icon(Icons.Default.List, contentDescription = "Listar")
                    }
                    // DELETE: Eliminar último (Ejercicio 1)
                    IconButton(onClick = {
                        coroutineScope.launch {
                            dao.deleteLast()
                            userList = dao.getAll()
                        }
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar último")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // CREATE: Formulario
            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Apellido") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val user = User(0, firstName, lastName)
                    coroutineScope.launch {
                        dao.insert(user)
                        userList = dao.getAll() // Actualiza la lista al agregar
                        firstName = ""
                        lastName = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
            ) {
                Text("Agregar Usuario")
            }

            Text(text = "Usuarios Registrados:", fontSize = 18.sp, style = MaterialTheme.typography.titleMedium)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // LISTA DINÁMICA (READ & DELETE INDIVIDUAL)
            LazyColumn(modifier = Modifier.weight(1f)) {
                itemsIndexed(userList) { index, user ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Conteo visual (1, 2, 3...)
                            Text(text = "${index + 1}: ${user.firstName} ${user.lastName}", fontSize = 16.sp)

                            // DELETE: Botón individual por cada registro
                            IconButton(onClick = {
                                coroutineScope.launch {
                                    dao.delete(user)
                                    userList = dao.getAll()
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Borrar",
                                    tint = Color.Red
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Funciones de apoyo
suspend fun AgregarUsuario(user: User, dao: UserDao) {
    try {
        dao.insert(user)
    } catch (e: Exception) {
        Log.e("User", "Error: ${e.message}")
    }
}