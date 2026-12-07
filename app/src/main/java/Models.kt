package com.example.hospitalbookingapp

data class Patient(val id: String, val name: String, val gender: String, val age: String, val phone: String)
data class Doctor(val id: String, val name: String, val specialization: String, val days: String, val time: String, val phone: String)
data class Appointment(val id: String, val patientName: String, val doctorName: String, val date: String, val time: String, val reason: String, val status: String)
data class Payment(val id: String, val patientName: String, val amount: String, val status: String, val method: String, val date: String)
data class MedicalRecord(val id: String, val patientName: String, val doctorName: String, val diagnosis: String, val date: String)

enum class Screen { LOGIN, DASHBOARD, PATIENT_MNG, DOCTOR_MNG, APPOINTMENT_MNG, PAYMENT_MNG, MEDICAL_RECORDS }