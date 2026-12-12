package com.example.gofetchcustomer

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import com.example.gofetchcustomer.BuildConfig
import com.example.gofetchcustomer.ui.theme.GoFetchCustomerTheme

private val GoFetchGreen = Color(0xFF087F5B)
private val GoFetchDark = Color(0xFF12352B)
private val GoFetchMint = Color(0xFFE8F5EF)
private val GoFetchBackground = Color(0xFFF7F9F7)
private val GoFetchMuted = Color(0xFF718078)
private val JagnaCenter = GeoPoint(9.6530, 124.3690)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Configuration.getInstance().userAgentValue = "GOFETCH/1.0 (Android; customer ride-booking app)"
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
    val context = LocalContext.current
    var pickup by remember { mutableStateOf("My current location") }
    var destination by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) }
    var bookingMessage by remember { mutableStateOf(false) }
    var destinationPoint by remember { mutableStateOf<GeoPoint?>(null) }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasLocationPermission = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    val mapView = remember {
        MapView(context).apply {
            if (BuildConfig.MAPTILER_API_KEY.isNotBlank()) {
                setTileSource(
                    XYTileSource(
                        "MapTiler Streets",
                        0,
                        20,
                        256,
                        ".png?key=${BuildConfig.MAPTILER_API_KEY}",
                        arrayOf("https://api.maptiler.com/maps/streets-v2/")
                    )
                )
            }
            setMultiTouchControls(true)
            setTilesScaledToDpi(true)
            controller.setZoom(14.5)
            controller.setCenter(JagnaCenter)
            overlays.add(CopyrightOverlay(context))
        }
    }
    val locationOverlay = remember(mapView) {
        MyLocationNewOverlay(GpsMyLocationProvider(context), mapView)
    }
    var destinationMarker by remember { mutableStateOf<Marker?>(null) }

    DisposableEffect(mapView) {
        mapView.onResume()
        onDispose {
            locationOverlay.disableMyLocation()
            mapView.onPause()
            mapView.onDetach()
        }
    }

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
                .padding(horizontal = 18.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Header()
            Spacer(Modifier.height(22.dp))

            Text(
                text = "Where are you going?",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = GoFetchDark
            )
            Text(
                text = "Your ride around town, made simple.",
                color = GoFetchMuted,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 5.dp)
            )

            Spacer(Modifier.height(18.dp))
            LocationFields(
                pickup = pickup,
                onPickupChange = { pickup = it },
                destination = destination,
                onDestinationChange = {
                    destination = it
                    destinationPoint = null
                    bookingMessage = false
                }
            )

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Choose your drop-off on the map", color = GoFetchDark, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                TextButton(
                    onClick = {
                        if (hasLocationPermission) {
                            val point = locationOverlay.myLocation
                            if (point != null) {
                                mapView.controller.animateTo(point)
                                pickup = "Current location (%.5f, %.5f)".format(point.latitude, point.longitude)
                            }
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                            )
                        }
                    }
                ) {
                    Text("My location", color = GoFetchGreen, fontWeight = FontWeight.Bold)
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth().height(265.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F0EA)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { mapView },
                    update = { map ->
                        if (hasLocationPermission && !locationOverlay.isMyLocationEnabled) {
                            locationOverlay.enableMyLocation()
                            map.overlays.add(locationOverlay)
                        }
                        destinationMarker?.let { map.overlays.remove(it) }
                        destinationMarker = destinationPoint?.let { point ->
                            Marker(map).apply {
                                position = point
                                title = "GOFETCH drop-off"
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                map.overlays.add(this)
                            }
                        }
                        map.invalidate()
                    }
                )
            }

            if (BuildConfig.MAPTILER_API_KEY.isBlank()) {
                Text(
                    "Map provider setup needed: add MAPTILER_API_KEY to local.properties, then sync Gradle.",
                    color = GoFetchMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 7.dp, start = 3.dp)
                )
            }

            Text(
                text = if (destinationPoint == null) "Tip: tap the map to pin your drop-off point." else
                    "Drop-off pinned: %.5f, %.5f".format(destinationPoint!!.latitude, destinationPoint!!.longitude),
                color = GoFetchMuted,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 7.dp, start = 3.dp)
            )

            Spacer(Modifier.height(16.dp))
            RideOptionCard()
            Spacer(Modifier.height(16.dp))

            Button(
                onClick = { bookingMessage = destination.isNotBlank() || destinationPoint != null },
                enabled = destination.isNotBlank() || destinationPoint != null,
                modifier = Modifier.fillMaxWidth().height(56.dp),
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
                    text = if (destinationPoint != null) "Drop-off pin selected. Rider matching and live fare estimates will be connected in the next milestone."
                    else "Destination saved: $destination. Choose a point on the map to add an exact drop-off pin.",
                    color = GoFetchGreen,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }

            Spacer(Modifier.height(22.dp))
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

    DisposableEffect(mapView) {
        val eventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(point: GeoPoint): Boolean {
                destinationPoint = point
                destination = "Pinned location (%.5f, %.5f)".format(point.latitude, point.longitude)
                bookingMessage = false
                return true
            }
            override fun longPressHelper(point: GeoPoint): Boolean = false
        })
        mapView.overlays.add(eventsOverlay)
        onDispose { mapView.overlays.remove(eventsOverlay) }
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
            GoFetchLogo(Modifier.size(46.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text("GOFETCH", color = GoFetchDark, fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                Text("RIDE • BOOK • GO", color = GoFetchMuted, fontSize = 9.sp, letterSpacing = 1.3.sp)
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
private fun GoFetchLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(GoFetchGreen, RoundedCornerShape(15.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text("G", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Black)
        Box(
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 5.dp, bottom = 5.dp)
                .size(9.dp).background(Color(0xFFFFC857), CircleShape)
        )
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
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(9.dp).background(GoFetchGreen, CircleShape))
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
                modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.width(2.dp).height(16.dp).background(Color(0xFFD5E4DC)))
                Text("  ↓", color = GoFetchMuted, fontSize = 13.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(9.dp).background(Color(0xFFE89A38), CircleShape))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("DROP-OFF DESTINATION", color = GoFetchMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    OutlinedTextField(
                        value = destination,
                        onValueChange = onDestinationChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium,
                        placeholder = { Text("Where to? Or tap map") }
                    )
                }
            }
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
            modifier = Modifier.fillMaxWidth().padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(48.dp).background(Color.White, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) { Text("🏍️", fontSize = 25.sp) }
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
