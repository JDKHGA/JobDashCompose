package com.example.composejob

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview

class RichTextState {
    var text = mutableStateOf(TextFieldValue(""))
    var isBold = mutableStateOf(false)
    var isItalic = mutableStateOf(false)
    var isUnderline = mutableStateOf(false)

    fun toggleBold() {
        isBold.value = !isBold.value
    }

    fun toggleItalic() {
        isItalic.value = !isItalic.value
    }

    fun toggleUnderline() {
        isUnderline.value = !isUnderline.value
    }

    fun getCurrentTextStyle(): TextStyle {
        return TextStyle(
            fontWeight = if (isBold.value) FontWeight.Bold else FontWeight.Normal,
            fontStyle = if (isItalic.value) FontStyle.Italic else FontStyle.Normal,
            textDecoration = if (isUnderline.value) TextDecoration.Underline else TextDecoration.None
        )
    }
}

@Composable
fun RichTextEditorWithToolbar(state: RichTextState) {
    Column {
        // Toolbar with formatting buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            OutlinedButton(onClick = { state.toggleBold() }) { Text("B") }
            OutlinedButton(onClick = { state.toggleItalic() }) { Text("I") }
            OutlinedButton(onClick = { state.toggleUnderline() }) { Text("U") }
        }

        // RichTextEditor
        BasicTextField(
            value = state.text.value,
            onValueChange = { newValue -> state.text.value = newValue },
            textStyle = state.getCurrentTextStyle(),
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(Color.Gray.copy(alpha = 0.1f))
                .padding(8.dp)
        )
    }
}
