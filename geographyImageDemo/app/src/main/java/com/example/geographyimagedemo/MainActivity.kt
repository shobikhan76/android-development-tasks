
package com.example.geographyimagedemo
import androidx.compose.ui.res.stringResource
import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.Toast

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

import androidx.core.content.ContextCompat

import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                ScreenWithCard()
            }
        }
    }
}


// MAIN SCREEN

@Composable
fun ScreenWithCard() {

    var hasPermission by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium
        )

        Image(
            painter = painterResource(
                id = R.drawable.geolocation
            ),
            contentDescription = "Geolocation map",
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        )

        PermissionCard()

        LocationPermissionExample(
            onPermissionResult = { granted ->
                hasPermission = granted
            }
        )

        if (hasPermission) {

            UserLocationMapScreen(
                permissionGranted = true
            )
        }
    }
}


// PERMISSION INFORMATION CARD

@Composable
fun PermissionCard() {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = stringResource(R.string.welcome_title),
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = stringResource(R.string.welcome_description),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}


// LOCATION PERMISSION

@Composable
fun LocationPermissionExample(
    onPermissionResult: (Boolean) -> Unit
) {

    val context = LocalContext.current

    var hasPermission by remember {

        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||

                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val granted = permissions.values.any { it }

            hasPermission = granted

            onPermissionResult(granted)

            val message = if (granted) {
                R.string.location_granted
            } else {
                R.string.location_denied
            }

            Toast.makeText(
                context,
                context.getString(message),
                Toast.LENGTH_LONG
            ).show()
        }

    LaunchedEffect(hasPermission) {
        onPermissionResult(hasPermission)
    }

    Button(
        onClick = {

            if (hasPermission) {

                onPermissionResult(true)

            } else {

                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = stringResource(R.string.permission_button)
        )
    }
}


// GOOGLE MAPS AND USER LOCATION

@SuppressLint("MissingPermission")
@Composable
fun UserLocationMapScreen(
    permissionGranted: Boolean
) {

    val context = LocalContext.current

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    var userLocation by remember {
        mutableStateOf<LatLng?>(null)
    }

    val cameraPositionState = rememberCameraPositionState {

        position = CameraPosition.fromLatLngZoom(
            LatLng(50.0755, 14.4378),
            10f
        )
    }

    LaunchedEffect(permissionGranted) {

        if (permissionGranted) {

            fusedLocationClient.lastLocation
                .addOnSuccessListener { location: Location? ->

                    location?.let {

                        val current = LatLng(
                            it.latitude,
                            it.longitude
                        )

                        userLocation = current

                        cameraPositionState.position =
                            CameraPosition.fromLatLngZoom(
                                current,
                                15f
                            )
                    }
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(450.dp)
    ) {

        Text(
            text = "Your current location",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState
        ) {

            userLocation?.let { position ->

                Marker(
                    state = MarkerState(
                        position = position
                    ),
                    title = "You are here"
                )
            }
        }
    }
}
