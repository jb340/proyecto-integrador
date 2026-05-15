package com.example.proyectointegrador.ui.reports.create

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.proyectointegrador.ui.components.ErrorBanner
import com.example.proyectointegrador.ui.components.PrimaryButton
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReportScreen(
    photoPath: String?,
    onPhotoConsumed: () -> Unit,
    onOpenCamera: () -> Unit,
    onBack: () -> Unit,
    onReportCreated: () -> Unit,
    viewModel: CreateReportViewModel = viewModel(factory = CreateReportViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(photoPath) {
        if (!photoPath.isNullOrBlank()) {
            viewModel.onPhotoCaptured(photoPath)
            onPhotoConsumed()
        }
    }

    LaunchedEffect(state.success) {
        if (state.success) onReportCreated()
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.fetchLocation()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nuevo reporte") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.titulo,
                onValueChange = viewModel::onTituloChange,
                label = { Text("Título") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.descripcion,
                onValueChange = viewModel::onDescripcionChange,
                label = { Text("Descripción") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            PhotoSection(
                photoPath = state.photoPath,
                onTakePhoto = onOpenCamera
            )

            LocationSection(
                latLng = state.location,
                loading = state.loadingLocation,
                onFetch = { locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
            )

            state.error?.let { ErrorBanner(message = it) }

            Spacer(Modifier.height(8.dp))

            PrimaryButton(
                text = "Guardar reporte",
                onClick = viewModel::submit,
                enabled = state.canSubmit,
                loading = state.submitting
            )
        }
    }
}

@Composable
private fun PhotoSection(photoPath: String?, onTakePhoto: () -> Unit) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Evidencia fotográfica", style = MaterialTheme.typography.titleSmall)
        if (photoPath != null && File(photoPath).exists()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(File(photoPath))
                    .crossfade(true)
                    .build(),
                contentDescription = "Foto capturada",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(12.dp))
            )
            OutlinedButton(
                onClick = onTakePhoto,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Camera, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("Volver a tomar")
            }
        } else {
            OutlinedButton(
                onClick = onTakePhoto,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Icon(Icons.Default.Camera, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("Tomar foto")
            }
        }
    }
}

@Composable
private fun LocationSection(
    latLng: com.example.proyectointegrador.domain.model.LatLng?,
    loading: Boolean,
    onFetch: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Ubicación GPS", style = MaterialTheme.typography.titleSmall)
        OutlinedButton(
            onClick = onFetch,
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(Modifier.size(8.dp))
                Text("Obteniendo ubicación…")
            } else {
                Icon(Icons.Default.LocationOn, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(if (latLng == null) "Obtener ubicación" else "Volver a obtener")
            }
        }
        if (latLng != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp))
                Text(
                    text = "Lat: %.6f   Lng: %.6f".format(latLng.lat, latLng.lng),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
