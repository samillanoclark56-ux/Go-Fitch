package com.example.gofetchcustomer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gofetchcustomer.ui.theme.GoFetchCustomerTheme

private val GoFetchGreen = Color(0xFF087F5B)
private val GoFetchDark = Color(0xFF12352B)
private val GoFetchMint = Color(0xFFE8F5EF)
private val GoFetchBackground = Color(0xFFF7F9F7)
private val GoFetchMuted = Color(0xFF718078)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GoFetchCustomerTheme(dynamicColor = false) {
                GoFetchHomeScreen()
            }
        }
    }
}

@Composable
fun GoFetchHomeScreen() {
    var pickup by remember { mutableStateOf("My current location") }
    var destination by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) }
    var bookingMessage by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = GoFetchBackground,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Text("⌂", fontSize = 21.sp) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Text("▤", fontSize = 19.sp) },
                    label = { Text("Activity") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Text("♙", fontSize = 19.sp) },
                    label = { Text("Account") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(18.dp))
            Header()
            Spacer(Modifier.height(25.dp))

            Text(
                text = "Where are you going?",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = GoFetchDark
            )
            Text(
                text = "Book a ride. Get there with ease.",
                color = GoFetchMuted,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 5.dp)
            )

            Spacer(Modifier.height(20.dp))
            LocationFields(
                pickup = pickup,
                onPickupChange = { pickup = it },
                destination = destination,
                onDestinationChange = {
                    destination = it
                    bookingMessage = false
                }
            )

            Spacer(Modifier.height(16.dp))
            MapPreview()

            Spacer(Modifier.height(18.dp))
            RideOptionCard()

            Spacer(Modifier.height(18.dp))
            Button(
                onClick = { bookingMessage = destination.isNotBlank() },
                enabled = destination.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoFetchGreen,
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFFB8CEC4),
                    disabledContentColor = Color.White
                )
            ) {
                Text("Find a ride", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Text("→", fontSize = 20.sp)
            }

            if (bookingMessage) {
                Text(
                    text = "Booking flow preview: destination saved as “$destination”. Rider matching will be connected in the next milestone.",
                    color = GoFetchGreen,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }

            Spacer(Modifier.height(25.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Your safety matters", fontWeight = FontWeight.SemiBold, color = GoFetchDark)
                Text("GOFETCH CARE", color = GoFetchGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                "Ride with confidence. Always check your rider details before starting a trip.",
                color = GoFetchMuted,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 5.dp, bottom = 22.dp)
            )
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(GoFetchGreen, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("G", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text("GOFETCH", color = GoFetchDark, fontSize = 19.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Text("RIDE • BOOK • GO", color = GoFetchMuted, fontSize = 9.sp, letterSpacing = 1.2.sp)
            }
        }
        Surface(shape = CircleShape, color = Color.White) {
            TextButton(onClick = { }) {
                Text("Help", color = GoFetchGreen, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun LocationFields(
    pickup: String,
    onPickupChange: (String) -> Unit,
    destination: String,
    onDestinationChange: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).background(GoFetchGreen, CircleShape))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("PICK-UP LOCATION", color = GoFetchMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    OutlinedTextField(
                        value = pickup,
                        onValueChange = onPickupChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium,
                        placeholder = { Text("Enter pickup point") }
                    )
                }
            }
            Row(
                modifier = Modifier.padding(start = 4.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.width(2.dp).height(18.dp).background(Color(0xFFD5E4DC)))
                Text("  ↓", color = GoFetchMuted, fontSize = 13.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).background(Color(0xFFE89A38), CircleShape))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("DROP-OFF DESTINATION", color = GoFetchMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    OutlinedTextField(
                        value = destination,
                        onValueChange = onDestinationChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium,
                        placeholder = { Text("Where to?") }
                    )
                }
            }
        }
    }
}

@Composable
private fun MapPreview() {
    Card(
        modifier = Modifier.fillMaxWidth().height(150.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE4EEE7))
    ) {
        Box(Modifier.fillMaxSize()) {
            // Temporary map-style preview. Live maps and GPS will be added in a later milestone.
            Box(Modifier.fillMaxWidth().height(18.dp).background(Color(0xFFD6E5DA)).padding(top = 2.dp))
            Box(
                Modifier
                    .fillMaxWidth(0.72f)
                    .height(12.dp)
                    .align(Alignment.Center)
                    .background(Color(0xFFF8FBF8), RoundedCornerShape(20.dp))
            )
            Box(
                Modifier
                    .width(12.dp)
                    .height(120.dp)
                    .align(Alignment.Center)
                    .background(Color(0xFFF8FBF8), RoundedCornerShape(20.dp))
            )
            Surface(
                modifier = Modifier.align(Alignment.Center),
                color = GoFetchGreen,
                shape = CircleShape,
                shadowElevation = 3.dp
            ) {
                Text("  G  ", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
            }
            Surface(
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                color = Color.White.copy(alpha = 0.94f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("MAP PREVIEW", color = GoFetchDark, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
            }
            Text(
                "Live map appears when Maps is connected",
                color = GoFetchDark,
                fontSize = 11.sp,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp)
            )
        }
    }
}

@Composable
private fun RideOptionCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = GoFetchMint),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(48.dp).background(Color.White, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("🏍", fontSize = 25.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Motorcycle", color = GoFetchDark, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("Quick and convenient ride", color = GoFetchMuted, fontSize = 12.sp)
            }
            Text("GO", color = GoFetchGreen, fontWeight = FontWeight.Black, fontSize = 13.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GoFetchHomePreview() {
    GoFetchCustomerTheme(dynamicColor = false) {
        GoFetchHomeScreen()
    }
}
