package com.example.hospitalbookingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HospitalBookingApp()
                }
            }
        }
    }
}

@Composable
fun HospitalBookingApp() {
    var currentScreen by remember { mutableStateOf(Screen.LOGIN) }

    val patients = remember { mutableStateListOf(
        Patient("PT-0001", "John Doe", "Male", "34", "+60 195229999"),
        Patient("PT-0002", "Sarah Johnson", "Female", "28", "+60 189876543"),
        Patient("PT-0003", "Michael Brown", "Male", "45", "+60 102345678")
    )}

    val doctors = remember { mutableStateListOf(
        Doctor("DOC-001", "Dr. Arjun Mehta", "Cardiologist", "Mon, Wed, Fri", "09:00 AM - 01:00 PM", "+60 198765431"),
        Doctor("DOC-002", "Dr. Priya Sharma", "Neurologist", "Tue, Thu, Sat", "10:00 AM - 02:00 PM", "+60 131234567")
    )}

    val appointments = remember { mutableStateListOf(
        Appointment("APT-001", "John Doe (P12345)", "Dr. Sarah Johnson (Cardiology)", "May 22, 2025", "10:30 AM", "Regular check-up", "Booked")
    )}

    val payments = remember { mutableStateListOf(
        Payment("APT-2024-0512", "Rahul Sharma", "RM 2,450.00", "Paid", "Credit Card", "12 May 2024"),
        Payment("APT-2024-0511", "Priya Patel", "RM 1,850.00", "Paid", "Online Banking", "11 May 2024"),
        Payment("APT-2024-0577", "Neha Singh", "RM 2,750.00", "Unpaid", "Online Banking", "07 May 2024")
    )}

    val medicalRecords = remember { mutableStateListOf(
        MedicalRecord("REC-001", "John Doe", "Dr. Sarah Johnson", "Viral Fever", "Apr 28, 2026"),
        MedicalRecord("REC-002", "Emma Wilson", "Dr. Michael Brown", "Hypertension", "Apr 25, 2026")
    )}

    when (currentScreen) {
        Screen.LOGIN -> LoginScreen(onLoginSuccess = { currentScreen = Screen.DASHBOARD })
        Screen.DASHBOARD -> DashboardScreen(onNavigate = { currentScreen = it }, onLogout = { currentScreen = Screen.LOGIN })
        Screen.PATIENT_MNG -> PatientManagementScreen(patients, onBack = { currentScreen = Screen.DASHBOARD })
        Screen.DOCTOR_MNG -> DoctorManagementScreen(doctors, onBack = { currentScreen = Screen.DASHBOARD })
        Screen.APPOINTMENT_MNG -> AppointmentBookingScreen(appointments, onBack = { currentScreen = Screen.DASHBOARD })
        Screen.PAYMENT_MNG -> PaymentManagementScreen(payments, onBack = { currentScreen = Screen.DASHBOARD })
        Screen.MEDICAL_RECORDS -> MedicalRecordsScreen(medicalRecords, onBack = { currentScreen = Screen.DASHBOARD })
    }
}

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.LocalHospital, contentDescription = "Hospital Logo", tint = Color(0xFF1E88E5), modifier = Modifier.size(80.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text("Hospital Booking Management System", fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = Color(0xFF0D47A1))
        Text("Staff Login", fontSize = 16.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it; errorMessage = "" },
            label = { Text("Username") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; errorMessage = "" },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                    Icon(if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null)
                }
            },
            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = Color.Red, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (username.trim().isNotBlank() && password.trim().isNotBlank()) {
                    onLoginSuccess()
                } else {
                    errorMessage = "Validation Error: Fields cannot be left empty."
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Login", color = Color.White, fontSize = 16.sp)
        }
    }
}

@Composable
fun DashboardScreen(onNavigate: (Screen) -> Unit, onLogout: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().background(Color(0xFF1E88E5)).padding(24.dp)) {
            Column {
                Text("Hospital Booking Management System", color = Color.White, fontSize = 16.sp)
                Text("Welcome, Staff", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { DashboardItem("1. Patient Management", "Add, view, edit and manage patient information.", Icons.Default.People) { onNavigate(Screen.PATIENT_MNG) } }
            item { DashboardItem("2. Doctor Management", "Add, view, edit and manage doctor details.", Icons.Default.MedicalInformation) { onNavigate(Screen.DOCTOR_MNG) } }
            item { DashboardItem("3. Appointment Booking", "Schedule, view and manage patient appointments.", Icons.Default.CalendarMonth) { onNavigate(Screen.APPOINTMENT_MNG) } }
            item { DashboardItem("4. Payment Management", "View payments, transactions and billing details.", Icons.Default.Payments) { onNavigate(Screen.PAYMENT_MNG) } }
            item { DashboardItem("5. Medical Records", "Access and manage patient medical records.", Icons.Default.Assignment) { onNavigate(Screen.MEDICAL_RECORDS) } }
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Logout", color = Color.White, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun DashboardItem(title: String, desc: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE0E0E0))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Color(0xFF1E88E5), modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF0D47A1))
                Text(desc, fontSize = 12.sp, color = Color.Gray)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
        }
    }
}

@Composable
fun PatientManagementScreen(patients: MutableList<Patient>, onBack: () -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Add New Patient", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") })
                    OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Age") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = gender, onValueChange = { gender = it }, label = { Text("Gender (Male/Female)") })
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if(name.isNotBlank()) {
                        patients.add(Patient("PT-000${patients.size + 1}", name, gender, age, phone))
                        showDialog = false; name = ""; age = ""; gender = ""; phone = ""
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp).padding(bottom = 70.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Patient Management", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = { showDialog = true }) { Icon(Icons.Default.Add, null, tint = Color(0xFF1E88E5)) }
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search patient") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(patients.filter { it.name.contains(searchQuery, ignoreCase = true) }) { patient ->
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(patient.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("ID: ${patient.id} | ${patient.gender}, ${patient.age} Years", fontSize = 12.sp, color = Color.Gray)
                                Text(patient.phone, fontSize = 12.sp, color = Color.DarkGray)
                            }
                            Text("Edit", color = Color(0xFF1E88E5), modifier = Modifier.clickable { }.padding(horizontal = 4.dp))
                            Text("Delete", color = Color.Red, modifier = Modifier.clickable { patients.remove(patient) }.padding(horizontal = 4.dp))
                        }
                    }
                }
            }
        }

        Button(
            onClick = { onBack() },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
                .height(48.dp)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Back to Main Dashboard Menu", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DoctorManagementScreen(doctors: MutableList<Doctor>, onBack: () -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var spec by remember { mutableStateOf("") }
    var days by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Add New Doctor", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Doctor Name") })
                    OutlinedTextField(value = spec, onValueChange = { spec = it }, label = { Text("Specialization") })
                    OutlinedTextField(value = days, onValueChange = { days = it }, label = { Text("Available Days") })
                    OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Available Time") })
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if(name.isNotBlank()){
                        doctors.add(Doctor("DOC-00${doctors.size+1}", name, spec, days, time, phone))
                        showDialog = false; name = ""; spec = ""; days = ""; time = ""; phone = ""
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp).padding(bottom = 70.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Doctor Management", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = { showDialog = true }) { Icon(Icons.Default.Add, null, tint = Color(0xFF1E88E5)) }
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search doctor") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(doctors.filter { it.name.contains(searchQuery, ignoreCase = true) }) { doc ->
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Color(0xFFE0E0E0))) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFE3F2FD)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Person, tint = Color(0xFF1E88E5), contentDescription = null)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(doc.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(doc.specialization, color = Color(0xFF1E88E5), fontSize = 13.sp)
                                Text(doc.days, fontSize = 12.sp, color = Color.Gray)
                                Text(doc.time, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text("Edit", color = Color.Gray, modifier = Modifier.clickable { }.padding(horizontal = 4.dp), fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Delete", color = Color.Red, modifier = Modifier.clickable { doctors.remove(doc) }.padding(horizontal = 4.dp), fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = { onBack() },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
                .height(48.dp)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Back to Main Dashboard Menu", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AppointmentBookingScreen(appointments: MutableList<Appointment>, onBack: () -> Unit) {
    var patientName by remember { mutableStateOf("John Doe (P12345)") }
    var doctorName by remember { mutableStateOf("Dr. Sarah Johnson (Cardiology)") }
    var date by remember { mutableStateOf("May 22, 2025") }
    var time by remember { mutableStateOf("10:30 AM") }
    var reason by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Booked") }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp).padding(bottom = 70.dp)) {
            Text("Appointment Booking", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Schedule patient appointments quickly and easily.", fontSize = 12.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(value = patientName, onValueChange = { patientName = it }, label = { Text("Select Patient") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = doctorName, onValueChange = { doctorName = it }, label = { Text("Select Doctor") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Appointment Date") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Appointment Time") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = status, onValueChange = { status = it }, label = { Text("Status") }, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (reason.isNotBlank()) {
                        appointments.add(Appointment("APT-00${appointments.size+1}", patientName, doctorName, date, time, reason, status))
                        reason = ""
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(44.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5))
            ) {
                Text("Save Appointment")
            }
        }

        Button(
            onClick = { onBack() },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
                .height(48.dp)
        ) {
            Icon(Icons.Default.Cancel, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Cancel & Return to Dashboard", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PaymentManagementScreen(payments: MutableList<Payment>, onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp).padding(bottom = 70.dp)) {
            Text("Payment Management", fontSize = 22.sp, fontWeight = FontWeight.Bold)

            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Total Paid", fontSize = 12.sp, color = Color.Gray)
                        Text("RM78,450.00", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF2E7D32))
                        Text("18 Payments", fontSize = 11.sp, color = Color.Gray)
                    }
                }
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Total Unpaid", fontSize = 12.sp, color = Color.Gray)
                        Text("RM24,650.00", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFC62828))
                        Text("6 Payments", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(payments) { payment ->
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Color(0xFFE0E0E0))) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(payment.patientName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(payment.id, fontSize = 12.sp, color = Color.Gray)
                                Text("${payment.method} • ${payment.date}", fontSize = 12.sp, color = Color.DarkGray)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(payment.amount, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Box(
                                    modifier = Modifier.padding(top = 4.dp).background(if (payment.status == "Paid") Color(0xFFE8F5E9) else Color(0xFFFFEBEE)).padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(payment.status, color = if (payment.status == "Paid") Color(0xFF2E7D32) else Color(0xFFC62828), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = { onBack() },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
                .height(48.dp)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Back to Main Dashboard Menu", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun MedicalRecordsScreen(records: MutableList<MedicalRecord>, onBack: () -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var pName by remember { mutableStateOf("") }
    var dName by remember { mutableStateOf("") }
    var diagnosis by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Add Medical Record", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = pName, onValueChange = { pName = it }, label = { Text("Patient Name") })
                    OutlinedTextField(value = dName, onValueChange = { dName = it }, label = { Text("Attending Doctor") })
                    OutlinedTextField(value = diagnosis, onValueChange = { diagnosis = it }, label = { Text("Diagnosis") })
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Record Date") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if(pName.isNotBlank()){
                        records.add(MedicalRecord("REC-00${records.size+1}", pName, dName, diagnosis, date))
                        showDialog = false; pName = ""; dName = ""; diagnosis = ""; date = ""
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp).padding(bottom = 70.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Medical Records", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = { showDialog = true }) { Icon(Icons.Default.Add, null, tint = Color(0xFF1E88E5)) }
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search medical record") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(records.filter { it.patientName.contains(searchQuery, ignoreCase = true) }) { record ->
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)), border = BorderStroke(1.dp, Color(0xFFEEEEEE))) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(record.patientName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(record.doctorName, fontSize = 13.sp, color = Color(0xFF1E88E5))
                                }
                                Text(record.date, fontSize = 12.sp, color = Color.Gray)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Diagnosis: ${record.diagnosis}", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                Text("View", color = Color.Gray, modifier = Modifier.padding(horizontal = 6.dp).clickable { })
                                Text("Edit", color = Color.Gray, modifier = Modifier.padding(horizontal = 6.dp).clickable { })
                                Text("Delete", color = Color.Red, modifier = Modifier.padding(horizontal = 6.dp).clickable { records.remove(record) })
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = { onBack() },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
                .height(48.dp)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Back to Main Dashboard Menu", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}