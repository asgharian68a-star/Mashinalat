package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Country
import com.example.data.model.Language
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SlateDarkNavy
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    currentCountry: Country,
    currentLanguage: Language,
    onSelectCountry: (Country) -> Unit,
    onSelectLanguage: (Language) -> Unit,
    onProceed: () -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }
    var showCountryPicker by remember { mutableStateOf(false) }
    var showLangPicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SlateDarkNavy,
                        Color(0xFF1E293B),
                        Color(0xFF0F172A)
                    )
                )
            )
            .testTag("splash_screen")
    ) {
        // Decorative background geometric grid lines
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Language & Regional Selector Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Country Pill Button
                Surface(
                    onClick = { showCountryPicker = true },
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(IndustrialOrange, Color.White)))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = currentCountry.flag, fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = currentCountry.name, fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                // Language Pill Button
                Surface(
                    onClick = { showLangPicker = true },
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Language, contentDescription = "Language", tint = IndustrialOrange, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = currentLanguage.nativeName, fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Center Logo & Title Animation
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn() + scaleIn()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(IndustrialOrange),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Agriculture,
                            contentDescription = "RoadRent",
                            tint = Color.White,
                            modifier = Modifier.size(54.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "RoadRent",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = (-1).sp
                        )
                        Text(
                            text = ".",
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Black,
                            color = IndustrialOrange
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "HEAVY EQUIPMENT MARKETPLACE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        color = IndustrialOrange
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Cross-border Machinery Rental, Sales, OEM Parts & Technical Services across Iran, Turkey, Caucasus & Middle East",
                        fontSize = 13.sp,
                        color = Color(0xFF94A3B8),
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }

            // Bottom CTA Action Button
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = onProceed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("splash_start_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                ) {
                    Text(
                        text = "Explore Machinery Hub",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Next", tint = Color.White)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Powered by Firebase & Escrow Protected • 2026",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
        }

        // Country Picker Modal
        if (showCountryPicker) {
            AlertDialog(
                onDismissRequest = { showCountryPicker = false },
                title = { Text("Select Region / Country", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Country.ALL_COUNTRIES.forEach { c ->
                            TextButton(
                                onClick = {
                                    onSelectCountry(c)
                                    showCountryPicker = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${c.flag}  ${c.name}")
                                    Text(c.currencyCode, fontSize = 12.sp, color = IndustrialOrange)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showCountryPicker = false }) { Text("Close") }
                }
            )
        }

        // Language Picker Modal
        if (showLangPicker) {
            AlertDialog(
                onDismissRequest = { showLangPicker = false },
                title = { Text("Select Interface Language", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Language.ALL_LANGUAGES.forEach { lang ->
                            TextButton(
                                onClick = {
                                    onSelectLanguage(lang)
                                    showLangPicker = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(lang.nativeName, fontWeight = FontWeight.Bold)
                                    Text(lang.name, fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showLangPicker = false }) { Text("Close") }
                }
            )
        }
    }
}
