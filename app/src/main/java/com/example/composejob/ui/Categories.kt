package com.example.composejob.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Carpenter
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.ElectricalServices
import androidx.compose.material.icons.outlined.FormatPaint
import androidx.compose.material.icons.outlined.Foundation
import androidx.compose.material.icons.outlined.Handyman
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Plumbing
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.ui.graphics.vector.ImageVector

/** Saved by name, so renaming one leaves older listings without an icon. */
val Categories: Map<String, ImageVector> = linkedMapOf(
    "Plumbing" to Icons.Outlined.Plumbing,
    "Electrical" to Icons.Outlined.ElectricalServices,
    "Carpentry" to Icons.Outlined.Carpenter,
    "Building" to Icons.Outlined.Foundation,
    "Painting" to Icons.Outlined.FormatPaint,
    "Cleaning" to Icons.Outlined.CleaningServices,
    "Cars" to Icons.Outlined.DirectionsCar,
    "Repairs" to Icons.Outlined.Build,
    "Hair and beauty" to Icons.Outlined.Spa,
    "Tailoring" to Icons.Outlined.ContentCut,
    "Catering" to Icons.Outlined.Restaurant,
    "Moving and delivery" to Icons.Outlined.LocalShipping,
    "Tutoring" to Icons.Outlined.School,
    "Care" to Icons.Outlined.VolunteerActivism,
    "Computers and design" to Icons.Outlined.Computer,
    "Gardens and farming" to Icons.Outlined.Agriculture,
    "Other" to Icons.Outlined.Handyman
)

fun categoryIcon(category: String): ImageVector = Categories[category] ?: Icons.Outlined.Handyman
