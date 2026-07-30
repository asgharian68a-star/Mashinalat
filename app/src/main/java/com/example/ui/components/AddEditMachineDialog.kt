package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Country
import com.example.data.model.ListingType
import com.example.data.model.Machine
import com.example.data.model.MachineCategory
import com.example.data.model.MachineCondition
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMachineDialog(
    machineToEdit: Machine? = null,
    country: Country,
    onDismiss: () -> Unit,
    onSave: (Machine) -> Unit,
    onUploadStorageFile: suspend (fileName: String, folder: String) -> String
) {
    val isEditMode = machineToEdit != null
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf(machineToEdit?.title ?: "") }
    var selectedCategory by remember { mutableStateOf(machineToEdit?.category ?: MachineCategory.EXCAVATOR) }
    var brand by remember { mutableStateOf(machineToEdit?.brand ?: "") }
    var model by remember { mutableStateOf(machineToEdit?.model ?: "") }
    var year by remember { mutableStateOf(machineToEdit?.year?.toString() ?: "2023") }
    var workingHours by remember { mutableStateOf(machineToEdit?.workingHours?.toString() ?: "1200") }
    var capacity by remember { mutableStateOf(machineToEdit?.capacity ?: "22 Tons") }
    var attachmentsInput by remember { mutableStateOf(machineToEdit?.attachments?.joinToString(", ") ?: "Standard Bucket, Hydraulic Breaker") }

    var listingType by remember { mutableStateOf(machineToEdit?.listingType ?: ListingType.RENTAL) }
    var dailyRate by remember { mutableStateOf(machineToEdit?.dailyRate?.toInt()?.toString() ?: "250") }
    var weeklyRate by remember { mutableStateOf(machineToEdit?.weeklyRate?.toInt()?.toString() ?: "1500") }
    var monthlyRate by remember { mutableStateOf(machineToEdit?.monthlyRate?.toInt()?.toString() ?: "5200") }
    var salePrice by remember { mutableStateOf(machineToEdit?.salePrice?.toInt()?.toString() ?: "85000") }

    var city by remember { mutableStateOf(machineToEdit?.city ?: "Tehran") }
    var workingRadiusKm by remember { mutableStateOf(machineToEdit?.workingRadiusKm?.toString() ?: "100") }
    var lat by remember { mutableStateOf(machineToEdit?.lat?.toString() ?: "35.6892") }
    var lng by remember { mutableStateOf(machineToEdit?.lng?.toString() ?: "51.3890") }

    var operatorIncluded by remember { mutableStateOf(machineToEdit?.operatorIncluded ?: true) }
    var fuelIncluded by remember { mutableStateOf(machineToEdit?.fuelIncluded ?: false) }
    var insuranceInfo by remember { mutableStateOf(machineToEdit?.insuranceInfo ?: "Comprehensive Heavy Equipment Coverage Policy #IR-998231") }
    var description by remember { mutableStateOf(machineToEdit?.description ?: "") }

    var photos by remember { mutableStateOf(machineToEdit?.photoUrls ?: listOf("https://images.unsplash.com/photo-1579684385127-1ef15d508118?w=800")) }
    var videos by remember { mutableStateOf(machineToEdit?.videoUrls ?: listOf("machine_walkaround_hd.mp4")) }
    var docs by remember { mutableStateOf(machineToEdit?.documentUrls ?: listOf("Registration_Certificate.pdf", "Safety_Inspection.pdf")) }

    var isUploading by remember { mutableStateOf(false) }
    var uploadStatusMessage by remember { mutableStateOf("") }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    val finalTitle = title.ifBlank { "$brand $model ${selectedCategory.displayName}" }
                    val newMachine = Machine(
                        id = machineToEdit?.id ?: "m_${System.currentTimeMillis()}",
                        title = finalTitle,
                        category = selectedCategory,
                        brand = brand.ifBlank { "Caterpillar" },
                        model = model.ifBlank { "320D" },
                        year = year.toIntOrNull() ?: 2023,
                        workingHours = workingHours.toIntOrNull() ?: 1200,
                        condition = MachineCondition.USED,
                        listingType = listingType,
                        dailyRate = dailyRate.toDoubleOrNull() ?: 250.0,
                        weeklyRate = weeklyRate.toDoubleOrNull() ?: 1500.0,
                        monthlyRate = monthlyRate.toDoubleOrNull() ?: 5200.0,
                        salePrice = salePrice.toDoubleOrNull() ?: 85000.0,
                        currency = country.currencyCode,
                        countryCode = country.code,
                        city = city,
                        lat = lat.toDoubleOrNull() ?: 35.6892,
                        lng = lng.toDoubleOrNull() ?: 51.3890,
                        isAvailable = machineToEdit?.isAvailable ?: true,
                        ownerName = machineToEdit?.ownerName ?: "Your Machinery Co.",
                        ownerPhone = machineToEdit?.ownerPhone ?: "+98 912 345 6789",
                        description = description.ifBlank { "Heavy duty $selectedCategory in prime mechanical condition." },
                        capacity = capacity,
                        attachments = attachmentsInput.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                        photoUrls = photos,
                        videoUrls = videos,
                        workingRadiusKm = workingRadiusKm.toIntOrNull() ?: 100,
                        operatorIncluded = operatorIncluded,
                        fuelIncluded = fuelIncluded,
                        insuranceInfo = insuranceInfo,
                        documentUrls = docs,
                        availableCalendarDates = listOf("2026-08-01", "2026-08-02", "2026-08-03", "2026-08-04", "2026-08-05")
                    )
                    onSave(newMachine)
                },
                colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                enabled = !isUploading,
                modifier = Modifier.testTag("save_machine_button")
            ) {
                Text(if (isEditMode) "Update Machine" else "Save Machine to Firestore")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = {
            Text(
                text = if (isEditMode) "Edit Machine Listing" else "Add New Heavy Machine",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Basic Identification", fontWeight = FontWeight.Bold, color = IndustrialOrange, fontSize = 13.sp)

                // Category selection dropdown
                ExposedDropdownMenuBox(
                    expanded = categoryDropdownExpanded,
                    onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedCategory.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Machine Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = categoryDropdownExpanded,
                        onDismissRequest = { categoryDropdownExpanded = false }
                    ) {
                        MachineCategory.values().forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.displayName) },
                                onClick = {
                                    selectedCategory = cat
                                    categoryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = { Text("Brand (e.g. CAT, Komatsu)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = model,
                        onValueChange = { model = it },
                        label = { Text("Model (e.g. 320D)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it },
                        label = { Text("Year") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = workingHours,
                        onValueChange = { workingHours = it },
                        label = { Text("Engine Hours") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = capacity,
                        onValueChange = { capacity = it },
                        label = { Text("Capacity (e.g. 22 Tons)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = attachmentsInput,
                        onValueChange = { attachmentsInput = it },
                        label = { Text("Attachments (Comma sep.)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider()
                Text("Pricing & Listing Type", fontWeight = FontWeight.Bold, color = IndustrialOrange, fontSize = 13.sp)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Listing Mode: ", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = listingType == ListingType.RENTAL,
                        onClick = { listingType = ListingType.RENTAL },
                        label = { Text("Rental") }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    FilterChip(
                        selected = listingType == ListingType.SALE,
                        onClick = { listingType = ListingType.SALE },
                        label = { Text("Sale") }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    FilterChip(
                        selected = listingType == ListingType.AUCTION,
                        onClick = { listingType = ListingType.AUCTION },
                        label = { Text("Both") }
                    )
                }

                if (listingType == ListingType.RENTAL || listingType == ListingType.AUCTION) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dailyRate,
                            onValueChange = { dailyRate = it },
                            label = { Text("Daily (${country.currencySymbol})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = weeklyRate,
                            onValueChange = { weeklyRate = it },
                            label = { Text("Weekly (${country.currencySymbol})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = monthlyRate,
                            onValueChange = { monthlyRate = it },
                            label = { Text("Monthly (${country.currencySymbol})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (listingType == ListingType.SALE || listingType == ListingType.AUCTION) {
                    OutlinedTextField(
                        value = salePrice,
                        onValueChange = { salePrice = it },
                        label = { Text("Sale Price (${country.currencySymbol})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                HorizontalDivider()
                Text("Location & Operation Radius", fontWeight = FontWeight.Bold, color = IndustrialOrange, fontSize = 13.sp)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("Location / City") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = workingRadiusKm,
                        onValueChange = { workingRadiusKm = it },
                        label = { Text("Working Radius (km)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider()
                Text("Operator & Terms & Insurance", fontWeight = FontWeight.Bold, color = IndustrialOrange, fontSize = 13.sp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Operator Included with Machine?", fontSize = 13.sp)
                    Switch(checked = operatorIncluded, onCheckedChange = { operatorIncluded = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Fuel Included in Daily Rate?", fontSize = 13.sp)
                    Switch(checked = fuelIncluded, onCheckedChange = { fuelIncluded = it })
                }

                OutlinedTextField(
                    value = insuranceInfo,
                    onValueChange = { insuranceInfo = it },
                    label = { Text("Insurance Policy Details") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Machine Detailed Description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                HorizontalDivider()
                Text("Firebase Storage Uploads (Unlimited Photos & Videos & Docs)", fontWeight = FontWeight.Bold, color = IndustrialOrange, fontSize = 13.sp)

                if (uploadStatusMessage.isNotBlank()) {
                    Text(text = uploadStatusMessage, fontSize = 11.sp, color = SafetyGreen)
                }

                // Photo Upload Simulator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Photos (${photos.size} uploaded)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Button(
                        onClick = {
                            scope.launch {
                                isUploading = true
                                uploadStatusMessage = "Uploading photo to Firebase Storage..."
                                val url = onUploadStorageFile("photo_${System.currentTimeMillis()}.jpg", "machine_photos")
                                photos = photos + url
                                uploadStatusMessage = "Uploaded photo successfully!"
                                isUploading = false
                            }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Photo", fontSize = 11.sp)
                    }
                }

                // Video Upload Simulator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Videos (${videos.size} attached)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Button(
                        onClick = {
                            scope.launch {
                                isUploading = true
                                uploadStatusMessage = "Uploading video to Firebase Storage..."
                                val url = onUploadStorageFile("video_${System.currentTimeMillis()}.mp4", "machine_videos")
                                videos = videos + url
                                uploadStatusMessage = "Uploaded video successfully!"
                                isUploading = false
                            }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Video", fontSize = 11.sp)
                    }
                }

                // Documents Upload Simulator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Documents (${docs.size} uploaded)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Button(
                        onClick = {
                            scope.launch {
                                isUploading = true
                                uploadStatusMessage = "Uploading PDF document to Firebase Storage..."
                                val url = onUploadStorageFile("doc_${System.currentTimeMillis()}.pdf", "machine_documents")
                                docs = docs + "Doc_${docs.size + 1}.pdf"
                                uploadStatusMessage = "Uploaded document to Firebase Storage!"
                                isUploading = false
                            }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Document", fontSize = 11.sp)
                    }
                }
            }
        }
    )
}
