package uk.ac.chester.fieldjournal.ui.screens

import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import uk.ac.chester.fieldjournal.data.PhotoStore
import uk.ac.chester.fieldjournal.ui.components.RequestLocationPermission
import uk.ac.chester.fieldjournal.ui.theme.FieldJournalTheme
import java.io.File

@Composable
fun NewEntryScreen(
    onSave: (photoPath: String, note: String) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val photoStore = remember { PhotoStore(context) }

    var photoPath by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingPhotoPath by rememberSaveable { mutableStateOf<String?>(null) }
    var note by rememberSaveable { mutableStateOf("") }
    var locationDenied by rememberSaveable { mutableStateOf(false) }
    var cameraAvailable by rememberSaveable {
        mutableStateOf(
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
        )
    }

    val takePicture = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { saved ->
        val pending = pendingPhotoPath
        if (pending != null) {
            if (saved) {
                photoPath?.let { photoStore.delete(it) }
                photoPath = pending
            } else {
                photoStore.delete(pending)
            }
        }
        pendingPhotoPath = null
    }

    val discard = {
        photoPath?.let { photoStore.delete(it) }
        onCancel()
    }

    BackHandler(onBack = discard)

    RequestLocationPermission(onResult = { granted -> locationDenied = !granted })

    NewEntryContent(
        photoPath = photoPath,
        note = note,
        locationDenied = locationDenied,
        cameraAvailable = cameraAvailable,
        onNoteChanged = { note = it },
        onTakePhoto = {
            val file = photoStore.createPhotoFile()
            pendingPhotoPath = file.absolutePath
            try {
                takePicture.launch(photoStore.uriFor(file))
            } catch (e: ActivityNotFoundException) {
                photoStore.delete(file.absolutePath)
                pendingPhotoPath = null
                cameraAvailable = false
            }
        },
        onSave = { photoPath?.let { onSave(it, note.trim()) } },
        onCancel = discard,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewEntryContent(
    photoPath: String?,
    note: String,
    locationDenied: Boolean,
    cameraAvailable: Boolean,
    onNoteChanged: (String) -> Unit,
    onTakePhoto: () -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("New entry") },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (photoPath == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (cameraAvailable) {
                        Button(onClick = onTakePhoto) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Take photo")
                        }
                    } else {
                        Text(
                            text = "No camera is available on this device, so a photo cannot be taken.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else {
                AsyncImage(
                    model = File(photoPath),
                    contentDescription = "Photo for this entry",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
                OutlinedButton(onClick = onTakePhoto) {
                    Text("Retake photo")
                }
            }
            OutlinedTextField(
                value = note,
                onValueChange = onNoteChanged,
                label = { Text("Note") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            if (locationDenied) {
                Text(
                    text = "Location is not allowed, so this entry will be saved without a location.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onSave,
                enabled = photoPath != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save entry")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NewEntryContentPreview() {
    FieldJournalTheme {
        NewEntryContent(
            photoPath = null,
            note = "",
            locationDenied = false,
            cameraAvailable = true,
            onNoteChanged = {},
            onTakePhoto = {},
            onSave = {},
            onCancel = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun NewEntryContentWithPhotoPreview() {
    FieldJournalTheme {
        NewEntryContent(
            photoPath = "",
            note = "Morning walk by the canal",
            locationDenied = false,
            cameraAvailable = true,
            onNoteChanged = {},
            onTakePhoto = {},
            onSave = {},
            onCancel = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun NewEntryContentLocationDeniedPreview() {
    FieldJournalTheme {
        NewEntryContent(
            photoPath = null,
            note = "",
            locationDenied = true,
            cameraAvailable = true,
            onNoteChanged = {},
            onTakePhoto = {},
            onSave = {},
            onCancel = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun NewEntryContentNoCameraPreview() {
    FieldJournalTheme {
        NewEntryContent(
            photoPath = null,
            note = "",
            locationDenied = false,
            cameraAvailable = false,
            onNoteChanged = {},
            onTakePhoto = {},
            onSave = {},
            onCancel = {}
        )
    }
}
