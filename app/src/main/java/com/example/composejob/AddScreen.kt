import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.composejob.AddRequestScreen
import com.example.composejob.AddServiceScreen
import com.example.composejob.ui.theme.e
import com.example.composejob.ui.theme.f

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun AddJobPage() {
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Offer a service", "Request a service")

    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.fillMaxWidth(),
                title = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Add a Job",  style = TextStyle(
                            fontWeight = FontWeight.Normal,
                            fontSize = 28.sp,
                            color = e
                        )
                        )
                    }
                }
            )
        },
        content = { paddingValues ->
            Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    tabs.forEachIndexed { index, tab ->
                        Tab(
                            text = { Text(tab) },
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index }
                        )
                    }
                }

                // Use Crossfade to smoothly transition between different screens
                Crossfade(selectedTabIndex) { tabIndex ->
                    when (tabIndex) {
                        0 -> AddServiceScreen()
                        1 -> AddRequestScreen()
                    }
                }
            }
        }
    )
}
