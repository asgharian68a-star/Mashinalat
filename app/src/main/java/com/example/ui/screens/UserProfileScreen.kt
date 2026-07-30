package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Country
import com.example.data.model.Language
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.remote.FirestoreRepository
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen
import com.example.ui.theme.SlateDarkNavy
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    currentCountry: Country,
    currentLanguage: Language,
    isDarkTheme: Boolean,
    firestoreRepository: FirestoreRepository,
    onSelectCountry: (Country) -> Unit,
    onSelectLanguage: (Language) -> Unit,
    onToggleDarkTheme: () -> Unit,
    onSwitchRole: (UserRole) -> Unit,
    onNavigateToRolePanel: (UserRole) -> Unit,
    onLogout: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val userProfile by firestoreRepository.currentUserProfile.collectAsState()

    var showEditDialog by remember { mutableStateOf(false) }
    var showIdVerifyDialog by remember { mutableStateOf(false) }
    var showRoleSwitchDialog by remember { mutableStateOf(false) }
    var showLangDialog by remember { mutableStateOf(false) }

    // Editable state variables
    var editName by remember { mutableStateOf(userProfile.fullName) }
    var editEmail by remember { mutableStateOf(userProfile.email) }
    var editCompany by remember { mutableStateOf(userProfile.companyName) }
    var editNationalId by remember { mutableStateOf(userProfile.nationalIdOrTax) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(bottom = 80.dp)
            .verticalScroll(rememberScrollState())
            .testTag("user_profile_screen")
    ) {
        // Top Header Banner with Profile Avatar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            colors = CardDefaults.cardColors(containerColor = SlateDarkNavy)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Firestore Sync Status Chip
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.CloudSync, contentDescription = "Firestore", tint = SafetyGreen, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Firestore Active", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Profile", tint = IndustrialOrange)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Avatar Photo with Upload Indicator
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(IndustrialOrange)
                        .border(3.dp, Color.White, CircleShape)
                        .clickable {
                            // Update photo simulator
                            coroutineScope.launch {
                                firestoreRepository.updateProfilePhoto("https://roadrent.io/photo_avatar.png")
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userProfile.fullName.take(1).uppercase(),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.CameraAlt, contentDescription = "Edit Photo", tint = SlateDarkNavy, modifier = Modifier.size(14.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = userProfile.fullName,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = userProfile.mobileNumber,
                        fontSize = 13.sp,
                        color = Color(0xFF94A3B8)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "• ${userProfile.companyName}", fontSize = 13.sp, color = IndustrialOrange)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Role & National ID Verification Badges Row
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Active Role Badge
                    Surface(
                        onClick = { showRoleSwitchDialog = true },
                        shape = RoundedCornerShape(20.dp),
                        color = IndustrialOrange
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.Badge, contentDescription = "Role", tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(userProfile.role.titleKey, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(imageVector = Icons.Default.SwapHoriz, contentDescription = "Switch", tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }

                    // National ID Status Badge
                    Surface(
                        onClick = { showIdVerifyDialog = true },
                        shape = RoundedCornerShape(20.dp),
                        color = if (userProfile.isNationalIdVerified) SafetyGreen.copy(alpha = 0.2f) else Color.Red.copy(alpha = 0.2f),
                        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(if (userProfile.isNationalIdVerified) SafetyGreen else Color.Red))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (userProfile.isNationalIdVerified) Icons.Default.Verified else Icons.Default.ErrorOutline,
                                contentDescription = "ID Verification",
                                tint = if (userProfile.isNationalIdVerified) SafetyGreen else Color.Red,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (userProfile.isNationalIdVerified) "National ID Verified" else "Verify National ID",
                                color = if (userProfile.isNationalIdVerified) SafetyGreen else Color.Red,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Role-Based Quick Access Banner (Redirects based on role!)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Active Role Dashboard", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = IndustrialOrange)
                    Text(text = "Switch or open ${userProfile.role.titleKey} workspace", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                }

                Button(
                    onClick = { onNavigateToRolePanel(userProfile.role) },
                    colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Open Panel", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Account Details Card
        Text(
            text = "ACCOUNT & VERIFICATION DETAILS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                ProfileDetailRow(icon = Icons.Default.Person, title = "Full Name", value = userProfile.fullName)
                Divider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                ProfileDetailRow(icon = Icons.Default.Phone, title = "Mobile Number", value = userProfile.mobileNumber)
                Divider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                ProfileDetailRow(icon = Icons.Default.Email, title = "Email", value = userProfile.email)
                Divider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                ProfileDetailRow(icon = Icons.Default.Business, title = "Company Name", value = userProfile.companyName)
                Divider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                ProfileDetailRow(
                    icon = Icons.Default.Fingerprint,
                    title = "National ID / Tax Code",
                    value = userProfile.nationalIdOrTax.ifBlank { "Not uploaded" }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Settings & Multilingual Preferences
        Text(
            text = "PREFERENCES & SETTINGS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                // Language Switcher Row (Persian, Azerbaijani, Turkish, Arabic, English)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLangDialog = true }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Translate, contentDescription = "Language", tint = IndustrialOrange)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Interface Language", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Text(currentLanguage.nativeName, color = IndustrialOrange, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }

                Divider(color = MaterialTheme.colorScheme.outlineVariant)

                // Dark Theme Toggle Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode, contentDescription = "Theme", tint = IndustrialOrange)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Dark Mode", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = { onToggleDarkTheme() },
                        colors = SwitchDefaults.colors(checkedThumbColor = IndustrialOrange, checkedTrackColor = IndustrialOrange.copy(alpha = 0.3f))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Logout Button
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(50.dp)
                .testTag("logout_button"),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
            border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(Color.Red))
        ) {
            Icon(imageVector = Icons.Default.Logout, contentDescription = "Logout")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Logout & Switch Account", fontWeight = FontWeight.Bold)
        }
    }

    // --- MODAL DIALOGS ---

    // Edit Profile Modal
    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit User Profile", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Full Name") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = editEmail, onValueChange = { editEmail = it }, label = { Text("Email") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = editCompany, onValueChange = { editCompany = it }, label = { Text("Company Name") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            val updated = userProfile.copy(fullName = editName, email = editEmail, companyName = editCompany)
                            firestoreRepository.saveUserProfileToFirestore(updated)
                            showEditDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                ) {
                    Text("Save to Firestore")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }

    // National ID Verification Modal
    if (showIdVerifyDialog) {
        AlertDialog(
            onDismissRequest = { showIdVerifyDialog = false },
            title = { Text("National ID / Commercial Register", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Upload your official government National ID Card or Commercial Registration document to receive verified merchant status on RoadRent.", fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(value = editNationalId, onValueChange = { editNationalId = it }, label = { Text("National ID Number") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            firestoreRepository.updateNationalIdVerificationStatus(true, "id_card_verified.jpg")
                            showIdVerifyDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyGreen)
                ) {
                    Text("Submit for Instant Verification")
                }
            },
            dismissButton = {
                TextButton(onClick = { showIdVerifyDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Role Switcher Modal
    if (showRoleSwitchDialog) {
        AlertDialog(
            onDismissRequest = { showRoleSwitchDialog = false },
            title = { Text("Switch User Role", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    UserRole.entries.forEach { role ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSwitchRole(role)
                                    coroutineScope.launch {
                                        firestoreRepository.saveUserProfileToFirestore(userProfile.copy(role = role))
                                        showRoleSwitchDialog = false
                                    }
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = userProfile.role == role, onClick = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(role.titleKey, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(role.description, fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRoleSwitchDialog = false }) { Text("Close") }
            }
        )
    }

    // Language Selector Modal (Persian, Azerbaijani, Turkish, Arabic, English)
    if (showLangDialog) {
        AlertDialog(
            onDismissRequest = { showLangDialog = false },
            title = { Text("Select Language", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Language.ALL_LANGUAGES.take(5).forEach { lang ->
                        TextButton(
                            onClick = {
                                onSelectLanguage(lang)
                                showLangDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(lang.nativeName, fontWeight = FontWeight.Bold)
                                Text(lang.name, color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLangDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
fun ProfileDetailRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = title, tint = IndustrialOrange, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
