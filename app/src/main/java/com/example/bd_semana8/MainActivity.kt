package com.example.bd_semana8

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

// ── Colores ───────────────────────────────────────────────────────────────────
private val Purple    = Color(0xFF6650A4)
private val PurpleL   = Color(0xFF7965AF)
private val BgColor   = Color(0xFFF5F0FF)
private val White     = Color(0xFFFFFFFF)
private val Divider   = Color(0xFFE0D8F5)
private val GreenEdit = Color(0xFF2E7D32)
private val RedDel    = Color(0xFFB00020)

// ── Activity ──────────────────────────────────────────────────────────────────
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = BgColor) {
                    UserScreen()
                }
            }
        }
    }
}

// ── Pantalla principal ────────────────────────────────────────────────────────
@Composable
fun UserScreen() {
    val context = LocalContext.current
    val scope   = rememberCoroutineScope()
    val api     = RetrofitClient.apiService

    // ── Estado del formulario ─────────────────────────────────────────────────
    var name     by remember { mutableStateOf("") }
    var lastname by remember { mutableStateOf("") }
    var age      by remember { mutableStateOf("") }
    var gender   by remember { mutableStateOf("") }
    var phone    by remember { mutableStateOf("") }
    var email    by remember { mutableStateOf("") }

    var editingId  by remember { mutableStateOf<Int?>(null) }
    var users      by remember { mutableStateOf<List<User>>(emptyList()) }
    var isLoading  by remember { mutableStateOf(false) }
    var expanded   by remember { mutableStateOf(false) }

    val genderOptions = listOf("Male", "Female", "Other")

    // ── Errores de validación ─────────────────────────────────────────────────
    var nameError     by remember { mutableStateOf(false) }
    var lastnameError by remember { mutableStateOf(false) }
    var ageError      by remember { mutableStateOf(false) }
    var genderError   by remember { mutableStateOf(false) }
    var phoneError    by remember { mutableStateOf(false) }
    var emailError    by remember { mutableStateOf(false) }

    // ── Helpers ───────────────────────────────────────────────────────────────
    fun clearForm() {
        name = ""; lastname = ""; age = ""; gender = ""; phone = ""; email = ""
        editingId = null
        nameError = false; lastnameError = false; ageError = false
        genderError = false; phoneError = false; emailError = false
    }

    // ── Cargar lista desde API ────────────────────────────────────────────────
    suspend fun loadUsers() {
        isLoading = true
        try {
            val response = api.getAllUsers()
            if (response.isSuccessful) {
                users = response.body() ?: emptyList()
            } else {
                Toast.makeText(context, "Error al cargar usuarios: ${response.code()}", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Sin conexion. Verifica que XAMPP este activo.", Toast.LENGTH_LONG).show()
        } finally {
            isLoading = false
        }
    }

    // Cargar al iniciar la pantalla
    LaunchedEffect(Unit) { loadUsers() }

    // ── UI ────────────────────────────────────────────────────────────────────
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 48.dp)
    ) {

        // Título
        Column(
            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(Purple, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) { Text("☁️", fontSize = 28.sp) }
            Spacer(modifier = Modifier.height(10.dp))
            Text("User Manager", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Purple)
            Text(
                text = if (editingId == null) "MySQL + Retrofit2" else "Editando ID: $editingId",
                fontSize = 13.sp,
                color = if (editingId == null) Color.Gray else GreenEdit,
                fontWeight = if (editingId != null) FontWeight.SemiBold else FontWeight.Normal
            )
        }

        // Formulario
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (editingId == null) White else Color(0xFFF0FFF0)
            ),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (editingId == null) "Nuevo Usuario" else "Actualizar Usuario",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = if (editingId == null) Purple else GreenEdit
                )

                OutlinedTextField(
                    value = name, onValueChange = { name = it; nameError = false },
                    label = { Text("Name") }, isError = nameError,
                    supportingText = { if (nameError) Text("Campo requerido") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Purple, focusedLabelColor = Purple)
                )
                OutlinedTextField(
                    value = lastname, onValueChange = { lastname = it; lastnameError = false },
                    label = { Text("Lastname") }, isError = lastnameError,
                    supportingText = { if (lastnameError) Text("Campo requerido") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Purple, focusedLabelColor = Purple)
                )
                OutlinedTextField(
                    value = age, onValueChange = { age = it; ageError = false },
                    label = { Text("Age") }, isError = ageError,
                    supportingText = { if (ageError) Text("Edad invalida") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Purple, focusedLabelColor = Purple)
                )

                // Dropdown Gender
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (genderError) 2.dp else 1.dp,
                                color = if (genderError) Color.Red else if (expanded) Purple else Color(0xFF79747E),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { expanded = true }
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (gender.isEmpty()) "Gender" else gender,
                                color = if (gender.isEmpty()) Color.Gray else Color.Black,
                                fontSize = 16.sp
                            )
                            Text("▼", color = Color.Gray, fontSize = 12.sp)
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            genderOptions.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt) },
                                    onClick = { gender = opt; genderError = false; expanded = false }
                                )
                            }
                        }
                    }
                    if (genderError) Text("Selecciona un genero", color = Color.Red, fontSize = 12.sp,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp))
                }

                OutlinedTextField(
                    value = phone, onValueChange = { phone = it; phoneError = false },
                    label = { Text("Phone") }, isError = phoneError,
                    supportingText = { if (phoneError) Text("Campo requerido") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Purple, focusedLabelColor = Purple)
                )
                OutlinedTextField(
                    value = email, onValueChange = { email = it; emailError = false },
                    label = { Text("Email") }, isError = emailError,
                    supportingText = { if (emailError) Text("Email invalido") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Purple, focusedLabelColor = Purple)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Botón Insert / Update
                Button(
                    onClick = {
                        nameError     = name.isBlank()
                        lastnameError = lastname.isBlank()
                        ageError      = age.toIntOrNull() == null
                        genderError   = gender.isBlank()
                        phoneError    = phone.isBlank()
                        emailError    = email.isBlank() || !email.contains("@")

                        if (!nameError && !lastnameError && !ageError &&
                            !genderError && !phoneError && !emailError) {
                            val u = User(
                                name = name, lastname = lastname,
                                age = age.toIntOrNull() ?: 0,
                                gender = gender, phone = phone, email = email
                            )
                            scope.launch {
                                try {
                                    if (editingId == null) {
                                        val r = api.createUser(u)
                                        if (r.isSuccessful) {
                                            Toast.makeText(context, "Usuario creado correctamente", Toast.LENGTH_SHORT).show()
                                            clearForm(); loadUsers()
                                        } else Toast.makeText(context, "Error: ${r.code()}", Toast.LENGTH_LONG).show()
                                    } else {
                                        val r = api.updateUser(editingId!!, u)
                                        if (r.isSuccessful) {
                                            Toast.makeText(context, "Usuario actualizado correctamente", Toast.LENGTH_SHORT).show()
                                            clearForm(); loadUsers()
                                        } else Toast.makeText(context, "Error: ${r.code()}", Toast.LENGTH_LONG).show()
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Sin conexion. Verifica XAMPP.", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (editingId == null) Purple else GreenEdit
                    )
                ) {
                    Text(
                        if (editingId == null) "Insert User" else "Update User",
                        fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                    )
                }

                if (editingId != null) {
                    OutlinedButton(
                        onClick = { clearForm() },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Purple)
                    ) { Text("Cancelar edicion", fontSize = 14.sp) }
                }
            }
        }

        // Lista de usuarios
        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Purple)
            }
        } else if (users.isNotEmpty()) {
            Text(
                "Usuarios registrados: ${users.size}",
                fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Purple,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            users.forEach { user ->
                UserCard(
                    user = user,
                    onEdit = {
                        editingId = user.id
                        name      = user.name
                        lastname  = user.lastname
                        age       = user.age.toString()
                        gender    = user.gender
                        phone     = user.phone
                        email     = user.email
                    },
                    onDelete = {
                        scope.launch {
                            try {
                                val r = api.deleteUser(user.id!!)
                                if (r.isSuccessful) {
                                    Toast.makeText(context, "Usuario eliminado", Toast.LENGTH_SHORT).show()
                                    loadUsers()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Sin conexion. Verifica XAMPP.", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = White)
            ) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("No hay usuarios registrados", color = Color.Gray, fontSize = 14.sp)
                }
            }
        }
    }
}

// ── Tarjeta de usuario ────────────────────────────────────────────────────────
@Composable
fun UserCard(user: User, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 6.dp)) {
                Box(
                    modifier = Modifier.size(40.dp).background(BgColor, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = user.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                        fontWeight = FontWeight.Bold, color = Purple, fontSize = 18.sp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("${user.name} ${user.lastname}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("ID: ${user.id}", fontSize = 11.sp, color = Color.Gray)
                }
            }

            HorizontalDivider(color = Divider)

            InfoRow("Edad",     "${user.age} a\u00f1os")
            InfoRow("G\u00e9nero",   user.gender)
            InfoRow("Tel\u00e9fono", user.phone)
            InfoRow("Email",    user.email)

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenEdit)
                ) { Text("Edit", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                Button(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RedDel)
                ) { Text("Delete", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text("$label: ", fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
            color = PurpleL, modifier = Modifier.width(80.dp))
        Text(value, fontSize = 13.sp, color = Color.DarkGray)
    }
}
