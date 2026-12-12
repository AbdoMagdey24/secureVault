package com.example.securevault.presentation.scanner

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.securevault.domain.model.VaultVerificationResult
import org.jetbrains.compose.resources.stringResource
import securevault.shared.generated.resources.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    viewModel: ScannerViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateToResult: (VaultVerificationResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var menuExpanded by remember { mutableStateOf(false) }

    val pleaseSelectImageText = stringResource(Res.string.please_select_image_message)

    val mediaPicker = rememberMediaPicker { bytes ->
        viewModel.handleIntent(ScannerIntent.OnImagePicked(bytes))
    }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is ScannerEffect.NavigateToLogin -> onNavigateToLogin()
                is ScannerEffect.NavigateToResult -> onNavigateToResult(effect.result)
                is ScannerEffect.ShowSnackbar -> {
                    val msg = if (effect.message == "please_select_image") pleaseSelectImageText else effect.message
                    snackbarHostState.showSnackbar(msg)
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.scanner_title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Text("⋮", style = MaterialTheme.typography.titleLarge)
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(Res.string.switch_language_label)) },
                                onClick = {
                                    menuExpanded = false
                                    viewModel.handleIntent(ScannerIntent.OnLanguageToggled)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(Res.string.logout_button)) },
                                onClick = {
                                    menuExpanded = false
                                    viewModel.handleIntent(ScannerIntent.OnLogoutClicked)
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(Res.string.scanner_instructions),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Image Preview or Camera Viewfinder Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.selectedImageBitmap != null) {
                    Image(
                        bitmap = uiState.selectedImageBitmap!!,
                        contentDescription = "Selected Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Button(
                        onClick = { viewModel.handleIntent(ScannerIntent.OnClearImage) },
                        enabled = !uiState.isLoading,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(stringResource(Res.string.clear_button))
                    }
                } else {
                    QrScannerCameraView(
                        onQrScanned = { rawCode ->
                            viewModel.handleIntent(ScannerIntent.OnQrScanned(rawCode))
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { mediaPicker.launchCamera() },
                        enabled = !uiState.isLoading,
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text(stringResource(Res.string.open_camera_button))
                    }

                    Button(
                        onClick = { mediaPicker.launchGallery() },
                        enabled = !uiState.isLoading,
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text(stringResource(Res.string.open_gallery_button))
                    }
                }

                Button(
                    onClick = { viewModel.handleIntent(ScannerIntent.OnUploadImage) },
                    enabled = !uiState.isLoading,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(stringResource(Res.string.upload_verify_button))
                }
            }
        }
    }
}
