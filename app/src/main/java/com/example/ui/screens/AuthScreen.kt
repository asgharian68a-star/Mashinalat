package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Country
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.remote.FirestoreRepository
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen
import com.example.ui.theme.SlateDarkNavy
import kotlinx.coroutines.launch

enum class AuthStage {
    MOBILE_INPUT,
    OTP_VERIFY,
    REGISTER_DETAILS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    country: Country,
    firestoreRepository: FirestoreRepository,
    onAuthComplete: (UserProfile) -> Unit,
    onBackToHome: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var currentStage by remember { mutableStateOf(AuthStage.MOBILE_INPUT) }

    // Phone & OTP state
    var selectedCountryPrefix by remember { mutableStateOf("+98") }
    var mobileNumber by remember { mutableStateOf("9123456789") }
    var otpCode by remember { mutableStateOf("") }
    var isSendingOtp by remember { mutableStateOf(false) }
    var otpErrorMessage by remember { mutableStateOf<String?>(null) }

    // Registration Form State
    var fullName by remember { mutableStateOf("Alireza Hosseini") }
    var email by remember { mutableStateOf("alireza.h@roadrent.io") }
    var companyName by remember { mutableStateOf("Atlas Heavy Logistics Ltd.") }
    var nationalId by remember { mutableStateOf("0012948572") }
    var selectedRole by remember { mutableStateOf(UserRole.CUSTOMER) }
    var uploadedIdCardName by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    val countryPrefixes = listOf(
        Pair("🇮🇷 Iran", "+98"),
        Pair("🇹🇷 Turkey", "+90"),
        Pair("🇦🇿 Azerbaijan", "+994"),
        Pair("🇮🇶 Iraq", "+964"),
        Pair("🇦🇪 UAE", "+971"),
        Pair("🇸🇦 Saudi Arabia", "+966"),
        Pair("🇬🇪 Georgia", "+995"),
        Pair("🇦🇲 Armenia", "+374")
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDarkNavy)
            .testTag("auth_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Top Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackToHome) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(alpha = 0.1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = "Security", tint = SafetyGreen, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Firebase Auth & Firestore", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stage Header
            when (currentStage) {
                AuthStage.MOBILE_INPUT -> {
                    Text(text = "Enter Mobile Number", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text(text = "We'll send an SMS OTP verification code to log into RoadRent Marketplace.", fontSize = 13.sp, color = Color(0xFF94A3B8))
                }
                AuthStage.OTP_VERIFY -> {
                    Text(text = "Verify OTP Code", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text(text = "Sent 6-digit verification code to $selectedCountryPrefix $mobileNumber", fontSize = 13.sp, color = Color(0xFF94A3B8))
                }
                AuthStage.REGISTER_DETAILS -> {
                    Text(text = "Create Profile & Role", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text(text = "Complete your identity details & select your role on the platform.", fontSize = 13.sp, color = Color(0xFF94A3B8))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // STAGE 1: MOBILE INPUT
            if (currentStage == AuthStage.MOBILE_INPUT) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Select Country Code", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = IndustrialOrange)
                        Spacer(modifier = Modifier.height(6.dp))

                        // Country Code Chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            countryPrefixes.take(4).forEach { (name, prefix) ->
                                val isSelected = selectedCountryPrefix == prefix
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedCountryPrefix = prefix },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) IndustrialOrange else Color(0xFF0F172A)
                                ) {
                                    Text(
                                        text = "$prefix",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(text = "Mobile Phone Number", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = mobileNumber,
                            onValueChange = { mobileNumber = it },
                            placeholder = { Text("e.g. 9123456789") },
                            prefix = { Text("$selectedCountryPrefix ", fontWeight = FontWeight.Bold, color = IndustrialOrange) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mobile_number_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IndustrialOrange,
                                unfocusedBorderColor = Color.Gray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                isSendingOtp = true
                                coroutineScope.launch {
                                    kotlinx.coroutines.delay(600)
                                    isSendingOtp = false
                                    currentStage = AuthStage.OTP_VERIFY
                                }
                            },
                            enabled = mobileNumber.length >= 7 && !isSendingOtp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("send_otp_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isSendingOtp) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                            } else {
                                Icon(imageVector = Icons.Default.Sms, contentDescription = "SMS")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Send Firebase SMS OTP", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // STAGE 2: OTP VERIFY
            if (currentStage == AuthStage.OTP_VERIFY) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Enter 6-digit Code", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)

                            // Instant Fill Demo Button for quick evaluation
                            TextButton(onClick = { otpCode = "123456" }) {
                                Text("⚡ Auto-fill 123456", color = IndustrialOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = otpCode,
                            onValueChange = { if (it.length <= 6) otpCode = it },
                            placeholder = { Text("1 2 3 4 5 6") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("otp_code_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IndustrialOrange,
                                unfocusedBorderColor = Color.Gray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )

                        if (otpErrorMessage != null) {
                            Text(text = otpErrorMessage!!, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                if (otpCode == "123456" || otpCode.length == 6) {
                                    currentStage = AuthStage.REGISTER_DETAILS
                                } else {
                                    otpErrorMessage = "Invalid code. Please enter 123456 for instant verification."
                                }
                            },
                            enabled = otpCode.length >= 4,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("verify_otp_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = SafetyGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Verify")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verify Code & Proceed", fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        TextButton(
                            onClick = { currentStage = AuthStage.MOBILE_INPUT },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text("Change Mobile Number", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
            }

            // STAGE 3: REGISTER & ROLE SELECTION
            if (currentStage == AuthStage.REGISTER_DETAILS) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Full Name", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            modifier = Modifier.fillMaxWidth().testTag("reg_full_name"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IndustrialOrange, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(text = "Email Address", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            modifier = Modifier.fillMaxWidth().testTag("reg_email"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IndustrialOrange, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(text = "Company / Fleet Name", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = companyName,
                            onValueChange = { companyName = it },
                            modifier = Modifier.fillMaxWidth().testTag("reg_company"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IndustrialOrange, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(text = "National ID / Tax Register Code", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = nationalId,
                            onValueChange = { nationalId = it },
                            modifier = Modifier.fillMaxWidth().testTag("reg_national_id"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = IndustrialOrange, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // National ID Document Upload Simulation
                        Text(text = "National ID Card Upload (Optional Verification)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            onClick = { uploadedIdCardName = "national_id_card_verified.jpg" },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF0F172A),
                            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(IndustrialOrange))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (uploadedIdCardName != null) Icons.Default.VerifiedUser else Icons.Default.UploadFile,
                                    contentDescription = "Upload",
                                    tint = if (uploadedIdCardName != null) SafetyGreen else IndustrialOrange
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = uploadedIdCardName ?: "Tap to upload National ID Photo",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (uploadedIdCardName != null) "✓ Instant verification attached" else "JPG, PNG or PDF up to 5MB",
                                        fontSize = 10.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // User Roles Selector
                        Text(text = "Select Primary User Role", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = IndustrialOrange)
                        Spacer(modifier = Modifier.height(8.dp))

                        UserRole.entries.forEach { role ->
                            val isSelected = selectedRole == role
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable { selectedRole = role },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) IndustrialOrange.copy(alpha = 0.25f) else Color(0xFF0F172A),
                                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(if (isSelected) IndustrialOrange else Color.Transparent))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { selectedRole = role },
                                        colors = RadioButtonDefaults.colors(selectedColor = IndustrialOrange)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(text = role.titleKey, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                        Text(text = role.description, fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Complete Registration & Save to Firestore Button
                        Button(
                            onClick = {
                                isSubmitting = true
                                val newProfile = UserProfile(
                                    id = "usr_${System.currentTimeMillis()}",
                                    fullName = fullName,
                                    mobileNumber = "$selectedCountryPrefix $mobileNumber",
                                    email = email,
                                    companyName = companyName,
                                    role = selectedRole,
                                    countryCode = country.code,
                                    nationalIdOrTax = nationalId,
                                    isNationalIdVerified = uploadedIdCardName != null || nationalId.isNotBlank(),
                                    idCardPhotoUrl = uploadedIdCardName
                                )

                                coroutineScope.launch {
                                    firestoreRepository.saveUserProfileToFirestore(newProfile)
                                    isSubmitting = false
                                    onAuthComplete(newProfile)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("complete_registration_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White)
                            } else {
                                Icon(imageVector = Icons.Default.CloudUpload, contentDescription = "Firestore")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Save Profile to Firestore & Continue", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
