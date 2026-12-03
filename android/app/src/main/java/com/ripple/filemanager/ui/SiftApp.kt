package com.ripple.filemanager.ui

import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.scaleOut
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.with
import androidx.compose.animation.togetherWith
import com.ripple.filemanager.FileItem
import com.ripple.filemanager.FileDetails


import androidx.compose.animation.core.*
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.DisposableEffect


import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ripple.filemanager.AppAction
import com.ripple.filemanager.AppState
import com.ripple.filemanager.ThemeMode
import com.ripple.filemanager.SortMode
import com.ripple.filemanager.ui.expressive.*
import com.ripple.filemanager.ui.theme.SiftTheme
import com.ripple.filemanager.ui.theme.JetBrainsMonoFamily
import com.ripple.filemanager.ui.theme.ManropeFontFamily
import com.ripple.filemanager.ui.theme.OutfitFontFamily
import com.ripple.filemanager.ui.theme.LocalAppFont
import com.ripple.filemanager.ui.theme.SkylineColors
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import android.os.Environment
import java.io.File
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.google.api.services.drive.DriveScopes
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.sp
import com.ripple.filemanager.ui.theme.PoppinsFontFamily
import kotlinx.coroutines.launch
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.ripple.filemanager.R

@Composable
fun getDynamicCornerShape(defaultRadius: Float, cornerRoundness: Float): RoundedCornerShape {
    return RoundedCornerShape((defaultRadius * (cornerRoundness * 2)).coerceIn(0f, 100f).dp)
}

@androidx.compose.runtime.Immutable
data class FlyingDelete(
    val id: String,
    val startRect: androidx.compose.ui.geometry.Rect,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val file: FileItem
)

@Composable
fun SiftApp(
    state: AppState,
    onActionOrig: (AppAction) -> Unit,
    snackbarHostState: androidx.compose.material3.SnackbarHostState,
    windowWidthSizeClass: androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
) {
    val isWideScreen = windowWidthSizeClass != WindowWidthSizeClass.Compact

    val haptics = com.ripple.filemanager.haptics.rememberHapticsController { state.haptics }
    androidx.compose.runtime.CompositionLocalProvider(
        com.ripple.filemanager.haptics.LocalHaptics provides haptics,
        LocalIconShapeType provides state.activeIconShape
    ) {
        val onAction: (AppAction) -> Unit = androidx.compose.runtime.remember(haptics, onActionOrig) { { action ->
            when (action) {
                is AppAction.DeleteSelectedFiles,
                is AppAction.PermanentlyDeleteTrashFiles,
                is AppAction.DeleteSelectedCleanerFiles -> haptics.delete()
                is AppAction.SetClipboard,
                is AppAction.PasteClipboard -> haptics.copyPaste()
                is AppAction.OpenFileViewer,
                is AppAction.PlayAudio -> haptics.fileOpen()
                is AppAction.SetShowSettingsScreen,
                is AppAction.ToggleHapticsMaster,
                is AppAction.ToggleHapticsOption,
                is AppAction.SetRecycleBinSettings -> haptics.settingsToggle()
                is AppAction.SetCleanerScreenVisible,
                is AppAction.SetCleanerCategory,
                is AppAction.SelectAllCleanerFiles,
                is AppAction.ClearCleanerSelection -> haptics.cleaner()
                is AppAction.CreateFolder,
                is AppAction.CreateFile -> haptics.fab()
                is AppAction.Reload,
                is AppAction.LoadFileDetails,
                is AppAction.AuthSuccess,
                is AppAction.SetGoogleDriveAuthStatus,
                is AppAction.SetMegaAuthStatus,
                is AppAction.SetDropboxAuthStatus,
                is AppAction.AutoRequestAccess -> {}
                else -> haptics.tap()
            }
            onActionOrig(action)
        } }

    BackHandler(enabled = state.isSelectionMode) {
        onAction(AppAction.ClearSelection)
    }

    val isDark = when (state.themeMode) {
        com.ripple.filemanager.ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
        com.ripple.filemanager.ThemeMode.DARK -> true
        com.ripple.filemanager.ThemeMode.LIGHT -> false
    }

    SiftTheme(
        darkTheme = isDark,
        darkSurfaceStyle = state.darkSurfaceStyle,
        isMonochrome = state.isMonochrome,
        dynamicColor = state.useDynamicSystemTheme,
        customHue = state.themeHue,
        lightnessOffset = state.themeLightnessOffset,
        fontStyle = state.fontStyle,
        textDecorations = state.textDecorations,
        mainTextScale = state.mainTextScale,
        subTextScale = state.subTextScale,
        invertText = state.invertText,
        cornerRoundness = state.cornerRoundness,
        iconShape = state.activeIconShape
    ) {
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val drawerScope = rememberCoroutineScope()
        var returnToCleanerOnCategoryBack by remember { mutableStateOf(false) }
        var returnToSettingsOnCategoryBack by remember { mutableStateOf(false) }

        var trashIconCenter by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
        var trashPulse by remember { mutableStateOf(false) }
        if (state.showMegaPopup) {
            if (state.isMegaAuthenticated) {
                ExpressiveConfirmationSheet(
                    title = "Log out of Mega?",
                    subtitle = state.megaAccountEmail ?: "Connected account",
                    confirmLabel = stringResource(R.string.logout_action),
                    cancelLabel = stringResource(R.string.cancel),
                    onConfirm = {
                        onAction(AppAction.SetMegaAuthStatus(false, null, null))
                        onAction(AppAction.SetShowMegaPopup(false))
                        if (state.location.startsWith("mega")) {
                            onAction(AppAction.SetLocation(android.os.Environment.getExternalStorageDirectory().absolutePath))
                        }
                    },
                    onDismissRequest = {
                        onAction(AppAction.SetShowMegaPopup(false))
                    }
                )
            } else {
                CloudLoginBottomSheet(
                    providerName = "Mega",
                    providerIcon = Icons.Outlined.Cloud,
                    providerCategory = "archives",
                    errorMessage = state.megaLoginError,
                    registerUrl = "https://mega.io/register",
                    recoveryUrl = "https://mega.io/recovery",
                    onLogin = { email, password ->
                        onAction(AppAction.SetMegaAuthStatus(true, email, password))
                    },
                    onDismissRequest = {
                        onAction(AppAction.SetShowMegaPopup(false))
                    }
                )
            }
        }

        if (!state.isAppLocked && state.authRequestReason != null && state.authRequestPath != null) {
            AuthDialog(
                reason = state.authRequestReason,
                errorMessage = state.authErrorMessage,
                isBiometricEnabled = state.isBiometricEnabled,
                isDefaultPassword = state.isDefaultLockPassword,
                onDismiss = { onAction(AppAction.CancelAuth) },
                onConfirm = { password ->
                    onAction(AppAction.AuthSuccess(
                        reason = state.authRequestReason,
                        path = state.authRequestPath,
                        fileId = state.authRequestFileId,
                        folderName = state.authRequestFolderName,
                        password = password
                    ))
                },
                onShowToast = { onAction(AppAction.ShowToast(it)) }
            )
        }

        val isAppReducedMotion = com.ripple.filemanager.ui.expressive.LocalReducedMotion.current
        val modalEnter = if (isAppReducedMotion) {
            fadeIn(androidx.compose.animation.core.snap())
        } else {
            slideInVertically(animationSpec = androidx.compose.animation.core.tween(220, easing = androidx.compose.animation.core.FastOutSlowInEasing)) { (it * 0.08f).toInt() } +
            fadeIn(animationSpec = androidx.compose.animation.core.tween(200, easing = androidx.compose.animation.core.FastOutSlowInEasing))
        }
        val modalExit = if (isAppReducedMotion) {
            fadeOut(androidx.compose.animation.core.snap())
        } else {
            slideOutVertically(animationSpec = androidx.compose.animation.core.tween(180, easing = androidx.compose.animation.core.FastOutSlowInEasing)) { (it * 0.08f).toInt() } +
            fadeOut(animationSpec = androidx.compose.animation.core.tween(150, easing = androidx.compose.animation.core.LinearEasing))
        }

        Box(modifier = Modifier.fillMaxSize()) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                DrawerContent(
                    state = state,
                    onAction = onAction,
                    cornerRoundness = state.cornerRoundness,
                    onCloseDrawer = { drawerScope.launch { drawerState.close() } }
                )
            }
        ) {
        Surface(
            color = com.ripple.filemanager.ui.expressive.ExpressiveTheme.colors.bg,
            contentColor = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxSize()
        ) {
            // Hoisted stable background layer drawn once behind navigation (never recomposed or animated during screen transitions)
            com.ripple.filemanager.ui.expressive.RippleBackground(modifier = Modifier.fillMaxSize())

            val currentScreen = when {
                state.showTrashScreen -> "trash"
                state.showCleanerScreen -> "cleaner"
                state.showVaultScreen -> "vault"
                state.showSettingsScreen -> "settings"
                else -> state.location
            }
            val isModalScreen = currentScreen in setOf("cleaner", "trash", "settings", "vault")

            if (isWideScreen) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Sidebar(
                        state = state,
                        currentLocation = state.location,
                        cornerRoundness = state.cornerRoundness,
                        onLocationSelected = { 
                            onAction(AppAction.SetLocation(it))
                            if (it == "drive" && !state.isGoogleDriveAuthenticated && !state.isMegaAuthenticated && !state.isDropboxAuthenticated) {
                                onAction(AppAction.SetErrorMessage("Sign in to a cloud server in the menu first."))
                            }
                        },
                        modifier = Modifier.width(280.dp)
                    )
                    MainContent(
                        state = state,
                        onAction = onAction,
                        snackbarHostState = snackbarHostState,
                        onDrawerOpen = { drawerScope.launch { drawerState.open() } },
                        returnToCleanerOnCategoryBack = returnToCleanerOnCategoryBack,
                        onResetReturnToCleaner = { returnToCleanerOnCategoryBack = false },
                        onSetReturnToCleaner = { returnToCleanerOnCategoryBack = it },
                        returnToSettingsOnCategoryBack = returnToSettingsOnCategoryBack,
                        onResetReturnToSettings = { returnToSettingsOnCategoryBack = false },
                        onSetReturnToSettings = { returnToSettingsOnCategoryBack = it },
                        modifier = Modifier.weight(1f)
                    )
                    if (state.selectedFiles.isNotEmpty()) {
                        val file = state.files.find { it.id == state.selectedFiles.first() }
                        DetailsPane(
                            file = file,
                            cornerRoundness = state.cornerRoundness,
                            onClose = { onAction(AppAction.ClearSelection) },
                            modifier = Modifier.width(320.dp).background(ExpressiveTheme.colors.container.copy(alpha = 0.7f))
                        )
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    MainContent(
                        state = state,
                        onAction = onAction,
                        snackbarHostState = snackbarHostState,
                        onDrawerOpen = { drawerScope.launch { drawerState.open() } },
                        returnToCleanerOnCategoryBack = returnToCleanerOnCategoryBack,
                        onResetReturnToCleaner = { returnToCleanerOnCategoryBack = false },
                        onSetReturnToCleaner = { returnToCleanerOnCategoryBack = it },
                        returnToSettingsOnCategoryBack = returnToSettingsOnCategoryBack,
                        onResetReturnToSettings = { returnToSettingsOnCategoryBack = false },
                        onSetReturnToSettings = { returnToSettingsOnCategoryBack = it },
                        modifier = Modifier.fillMaxSize()
                    )
                    var fabMenuExpanded by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
                    var showCreateFolderDialog by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
                    var showCreateFileDialog by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
                    var showCleanerIntroDialog by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }

                    androidx.activity.compose.BackHandler(enabled = fabMenuExpanded) {
                        fabMenuExpanded = false
                    }

                    val animEnabled = !com.ripple.filemanager.ui.expressive.LocalReducedMotion.current

                    val scrimAlphaState = androidx.compose.animation.core.animateFloatAsState(
                        targetValue = if (fabMenuExpanded && !isModalScreen) 0.35f else 0f,
                        animationSpec = if (animEnabled) androidx.compose.animation.core.tween(if (fabMenuExpanded) 180 else 150) else androidx.compose.animation.core.snap(),
                        label = "scrim_alpha"
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = scrimAlphaState.value }
                            .background(androidx.compose.ui.graphics.Color.Black)
                            .then(
                                if (fabMenuExpanded && !isModalScreen) {
                                    Modifier.clickable(
                                        indication = null,
                                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                                    ) { fabMenuExpanded = false }
                                } else {
                                    Modifier
                                }
                            )
                    )

                    if (!state.isSelectionMode && !isModalScreen) {
                          val navBottom = androidx.compose.foundation.layout.WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                          val hasClipboardItems = state.clipboardPaths.isNotEmpty()
                          
                          // Menu and Small FABs (Absolute Positioned above the Bottom Row)
                          Box(
                              modifier = Modifier
                                  .align(Alignment.BottomEnd)
                                  .padding(end = 24.dp, bottom = navBottom + 24.dp + 68.dp + 16.dp)
                          ) {
                              val actions = kotlinx.collections.immutable.persistentListOf(
                                  FabMenuAction("New folder", Icons.Default.CreateNewFolder) { showCreateFolderDialog = true; fabMenuExpanded = false }
                              )
                              Column(
                                  horizontalAlignment = Alignment.End,
                                  verticalArrangement = Arrangement.spacedBy(12.dp),
                                  modifier = Modifier.align(Alignment.BottomEnd)
                              ) {
                                  actions.reversed().forEachIndexed { index, action ->
                                      val delay = if (fabMenuExpanded && animEnabled) index * 40 else 0
                                      androidx.compose.animation.AnimatedVisibility(
                                          visible = fabMenuExpanded,
                                          enter = if (animEnabled) {
                                              androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(180, delayMillis = delay)) +
                                              androidx.compose.animation.scaleIn(
                                                  initialScale = 0.6f,
                                                  animationSpec = androidx.compose.animation.core.spring(
                                                      dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
                                                      stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
                                                  )
                                              ) +
                                              androidx.compose.animation.slideInVertically(
                                                  initialOffsetY = { it / 2 },
                                                  animationSpec = androidx.compose.animation.core.tween(200, delayMillis = delay, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                                              )
                                          } else {
                                              androidx.compose.animation.fadeIn(androidx.compose.animation.core.snap())
                                          },
                                          exit = if (animEnabled) {
                                              androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(120)) + androidx.compose.animation.scaleOut(targetScale = 0.6f, animationSpec = androidx.compose.animation.core.tween(150))
                                          } else {
                                              androidx.compose.animation.fadeOut(androidx.compose.animation.core.snap())
                                          }
                                      ) {
                                          Surface(
                                              color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                              shape = getDynamicCornerShape(50f, state.cornerRoundness),
                                              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                              onClick = action.onClick
                                          ) {
                                              Row(
                                                  verticalAlignment = Alignment.CenterVertically,
                                                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                              ) {
                                                  Icon(
                                                      action.icon,
                                                      contentDescription = action.label,
                                                      tint = MaterialTheme.colorScheme.primary,
                                                      modifier = Modifier.size(20.dp)
                                                  )
                                                  Text(
                                                      text = action.label,
                                                      color = MaterialTheme.colorScheme.onSurface,
                                                      fontFamily = PoppinsFontFamily,
                                                      fontSize = 14.sp
                                                  )
                                              }
                                          }
                                      }
                                  }
                              }
                          }
                          

                            
                            if (showCreateFolderDialog) {
                                val colors = ExpressiveTheme.colors
                                var folderName by remember { mutableStateOf("") }
                                GradientAlertDialog(
                                    onDismissRequest = { showCreateFolderDialog = false },
                                    title = {
                                        Text(
                                            "New folder",
                                            fontFamily = LocalAppFont.current,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.text
                                        )
                                    },
                                    text = {
                                        OutlinedTextField(
                                            value = folderName,
                                            onValueChange = { folderName = it },
                                            label = { Text(stringResource(R.string.folder_name_label)) },
                                            singleLine = true,
                                            shape = RoundedCornerShape(16.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = colors.accent,
                                                unfocusedBorderColor = colors.line.copy(alpha = 0.5f),
                                                focusedTextColor = colors.text,
                                                unfocusedTextColor = colors.text,
                                                focusedLabelColor = colors.accent,
                                                unfocusedLabelColor = colors.muted
                                            )
                                        )
                                    },
                                    confirmButton = {
                                        Button(
                                            onClick = {
                                                if (folderName.isNotBlank()) {
                                                    onAction(AppAction.CreateFolder(folderName))
                                                }
                                                showCreateFolderDialog = false
                                            },
                                            shape = CircleShape,
                                            colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.ink)
                                        ) {
                                            Text(stringResource(R.string.save_action), fontFamily = LocalAppFont.current, fontWeight = FontWeight.SemiBold)
                                        }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { haptics.tap(); showCreateFolderDialog = false }) {
                                            Text(stringResource(R.string.cancel), fontFamily = LocalAppFont.current, color = colors.muted)
                                        }
                                    },
                                    containerColor = colors.container,
                                    shape = RoundedCornerShape(28.dp)
                                )
                            }
                            
                            if (showCreateFileDialog) {
                                val colors = ExpressiveTheme.colors
                                var fileName by remember { mutableStateOf("") }
                                GradientAlertDialog(
                                    onDismissRequest = { showCreateFileDialog = false },
                                    title = {
                                        Text(
                                            "New file",
                                            fontFamily = LocalAppFont.current,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.text
                                        )
                                    },
                                    text = {
                                        OutlinedTextField(
                                            value = fileName,
                                            onValueChange = { fileName = it },
                                            label = { Text(stringResource(R.string.file_name_label)) },
                                            singleLine = true,
                                            shape = RoundedCornerShape(16.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = colors.accent,
                                                unfocusedBorderColor = colors.line.copy(alpha = 0.5f),
                                                focusedTextColor = colors.text,
                                                unfocusedTextColor = colors.text,
                                                focusedLabelColor = colors.accent,
                                                unfocusedLabelColor = colors.muted
                                            )
                                        )
                                    },
                                    confirmButton = {
                                        Button(
                                            onClick = {
                                                if (fileName.isNotBlank()) {
                                                    onAction(AppAction.CreateFile(fileName))
                                                }
                                                showCreateFileDialog = false
                                            },
                                            shape = CircleShape,
                                            colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.ink)
                                        ) {
                                            Text(stringResource(R.string.save_action), fontFamily = LocalAppFont.current, fontWeight = FontWeight.SemiBold)
                                        }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { haptics.tap(); showCreateFileDialog = false }) {
                                            Text(stringResource(R.string.cancel), fontFamily = LocalAppFont.current, color = colors.muted)
                                        }
                                    },
                                    containerColor = colors.container,
                                    shape = RoundedCornerShape(28.dp)
                                )
                            }
                        } // end if (!state.isSelectionMode)
                    } // end MainContent Box
            }




            if (state.showBatchRenameDialog) {
                val selectedFilesList = state.files.filter { state.selectedFiles.contains(it.id) }.sortedBy { it.name }.map { it.name }
                val firstFile = state.files.find { it.id == state.selectedFiles.firstOrNull() }
                val initialName = firstFile?.name?.substringBeforeLast(".") ?: ""
                val initialExt = if (firstFile?.name?.contains(".") == true) firstFile.name.substringAfterLast(".") else ""
                BatchRenameDialog(
                    initialBaseName = initialName,
                    initialExtension = initialExt,
                    selectedFileNames = selectedFilesList,
                    cornerRoundness = state.cornerRoundness,
                    onDismiss = { onAction(AppAction.SetShowBatchRenameDialog(false)) },
                    onRename = { base, ext, pad, start, isPrefix, style ->
                        onAction(AppAction.BatchRenameFiles(base, ext, pad, start, isPrefix, style))
                    }
                )
            }

            AnimatedVisibility(
                visible = state.viewingFile != null,
                enter = modalEnter,
                exit = modalExit
            ) {
            if (state.viewingFile != null) {
                val viewingFile = state.viewingFile!!
                val viewingExt = viewingFile.name.substringAfterLast('.', "").lowercase(java.util.Locale.getDefault())
                val isViewingImage = viewingFile.type == "image" || viewingExt in setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "heic")
                val isViewingVideo = viewingFile.type == "video" || viewingExt in setOf("mp4", "mkv", "mov", "webm", "avi", "3gp", "m4v", "ts")
                if (isViewingImage) {
                    val baseImages = state.files.filter {
                        val fExt = it.name.substringAfterLast('.', "").lowercase(java.util.Locale.getDefault())
                        it.type == "image" || fExt in setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "heic")
                    }
                    val imageFiles = if (baseImages.none { it.id == viewingFile.id }) listOf(viewingFile) + baseImages else baseImages
                    val initialIndex = imageFiles.indexOfFirst { it.id == viewingFile.id }.coerceAtLeast(0)
                    ImageViewerScreen(
                        files = imageFiles,
                        initialIndex = initialIndex,
                        cornerRoundness = state.cornerRoundness,
                        onAction = onAction,
                        onClose = { onAction(AppAction.CloseFileViewer) },
                        onDeleteClick = { file ->
                            onAction(AppAction.ClearSelection)
                            onAction(AppAction.ToggleSelection(file.id))
                            onAction(AppAction.DeleteSelectedFiles)
                        },
                        onNavigateToFolder = { path ->
                            onAction(AppAction.SetLocation(path))
                        }
                    )
                } else if (isViewingVideo) {
                    val baseVideos = state.files.filter {
                        val fExt = it.name.substringAfterLast('.', "").lowercase(java.util.Locale.getDefault())
                        it.type == "video" || fExt in setOf("mp4", "mkv", "mov", "webm", "avi", "3gp", "m4v", "ts")
                    }
                    val videoFiles = if (baseVideos.none { it.id == viewingFile.id }) listOf(viewingFile) + baseVideos else baseVideos
                    val initialIndex = videoFiles.indexOfFirst { it.id == viewingFile.id }.coerceAtLeast(0)
                    VideoPlayerScreen(
                        files = videoFiles,
                        initialIndex = initialIndex,
                        onClose = { onAction(AppAction.CloseFileViewer) },
                        onDeleteClick = { file ->
                            onAction(AppAction.ClearSelection)
                            onAction(AppAction.ToggleSelection(file.id))
                            onAction(AppAction.DeleteSelectedFiles)
                            onAction(AppAction.CloseFileViewer)
                        }
                    )
                } else {
                    val isDocument = viewingFile.name.endsWith(".pdf", true) ||
                                     viewingFile.name.endsWith(".docx", true) ||
                                     viewingFile.name.endsWith(".txt", true) ||
                                     viewingFile.name.endsWith(".json", true) ||
                                     viewingFile.name.endsWith(".md", true) ||
                                     viewingFile.name.endsWith(".xml", true) ||
                                     viewingFile.name.endsWith(".html", true) ||
                                     viewingFile.name.endsWith(".htm", true) ||
                                     viewingFile.name.endsWith(".csv", true) ||
                                     viewingFile.name.endsWith(".log", true) ||
                                     viewingFile.type == "doc"
                    if (isDocument) {
                        DocumentViewerScreen(
                            fileItem = viewingFile,
                            onClose = { onAction(AppAction.CloseFileViewer) },
                            onAction = onAction,
                            cornerRoundness = state.cornerRoundness
                        )
                    } else {
                        FileViewerScreen(
                            fileItem = viewingFile,
                            onClose = { onAction(AppAction.CloseFileViewer) },
                            cornerRoundness = state.cornerRoundness
                        )
                    }
                }
            }
            }

        }
    }

    } // end ModalNavigationDrawer

    if (state.isAppLocked) {
        AppLockOverlay(
            isBiometricEnabled = state.isBiometricEnabled,
            isDefaultPassword = state.isDefaultLockPassword,
            errorMessage = state.appLockErrorMessage,
            onUnlock = { password -> onAction(AppAction.UnlockApp(password)) }
        )
    }
    } // end root Lock Box
}

    } // end CompositionLocalProvider

@Composable
fun DrawerContent(
    state: AppState,
    onAction: (AppAction) -> Unit,
    cornerRoundness: Float,
    onCloseDrawer: () -> Unit
) {
    val haptics = com.ripple.filemanager.haptics.LocalHaptics.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var showGDrivePopup by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var showDropboxPopup by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var showSmbConnections by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var showFtpConnections by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var showSftpConnections by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var showWebDavConnections by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var showNextcloudConnections by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    
    val launchDrivePicker = rememberDrivePickerLauncher { success, pickedIds ->
        showGDrivePopup = false
        if (success) {
            pickedIds?.let { onAction(AppAction.SetDrivePickedIds(it)) }
            onCloseDrawer()
            onAction(AppAction.SetLocation("drive"))
        }
    }

    val googleSignInLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = com.google.android.gms.auth.api.signin.GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(com.google.android.gms.common.api.ApiException::class.java)
            if (account?.email != null) {
                onAction(AppAction.SetGoogleDriveAuthStatus(true, account.email!!))
                launchDrivePicker()
            }
        } catch (e: Exception) {
            onAction(AppAction.SetErrorMessage("Google Login Failed: ${e.message}"))
            showGDrivePopup = false
        }
    }
    ExpressiveDrawerContent(
        state = state,
        onAction = onAction,
        onCloseDrawer = onCloseDrawer,
        onConnectGoogleDrive = {
            if (state.isGoogleDriveAuthenticated) {
                showGDrivePopup = true
            } else {
                val gso = com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestEmail()
                    .requestScopes(com.google.android.gms.common.api.Scope(com.google.api.services.drive.DriveScopes.DRIVE_FILE))
                    .build()
                val client = com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(context, gso)
                client.signOut().addOnCompleteListener {
                    googleSignInLauncher.launch(client.signInIntent)
                }
            }
        },
        onConnectMega = { onAction(AppAction.SetShowMegaPopup(true)) },
        onConnectDropbox = { showDropboxPopup = true },
        onConnectNextcloud = { showNextcloudConnections = true },
        onConnectWebDav = { showWebDavConnections = true },
        onConnectSftp = { showSftpConnections = true },
        onConnectFtp = { showFtpConnections = true },
        onConnectSmb = { showSmbConnections = true }
    )

    if (showGDrivePopup) {
        val gso = com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(com.google.android.gms.common.api.Scope(com.google.api.services.drive.DriveScopes.DRIVE_FILE))
            .build()
        val googleSignInClient = com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(context, gso)

        if (state.isGoogleDriveAuthenticated) {
            ExpressiveConfirmationSheet(
                title = "Log out of Google Drive?",
                subtitle = state.googleDriveAccountEmail ?: "Connected account",
                confirmLabel = stringResource(R.string.logout_action),
                cancelLabel = stringResource(R.string.cancel),
                onConfirm = {
                    googleSignInClient.signOut().addOnCompleteListener {
                        onAction(AppAction.SetGoogleDriveAuthStatus(false, null))
                    }
                    showGDrivePopup = false
                    if (state.location.startsWith("drive")) {
                        onAction(AppAction.SetLocation(android.os.Environment.getExternalStorageDirectory().absolutePath))
                    }
                },
                onDismissRequest = {
                    showGDrivePopup = false
                }
            )
        }
    }



        if (showDropboxPopup) {
            if (state.isDropboxAuthenticated) {
                ExpressiveConfirmationSheet(
                    title = "Log out of Dropbox?",
                    subtitle = state.dropboxAccountEmail ?: "Connected account",
                    confirmLabel = stringResource(R.string.logout_action),
                    cancelLabel = stringResource(R.string.cancel),
                    onConfirm = {
                        onAction(AppAction.SetDropboxAuthStatus(false, null))
                        showDropboxPopup = false
                        if (state.location.startsWith("dropbox")) {
                            onAction(AppAction.SetLocation(android.os.Environment.getExternalStorageDirectory().absolutePath))
                        }
                    },
                    onDismissRequest = {
                        showDropboxPopup = false
                    }
                )
            } else {
                CloudLoginBottomSheet(
                    providerName = "Dropbox",
                    providerIcon = Icons.Outlined.Cloud,
                    providerCategory = "videos",
                    registerUrl = "https://dropbox.com/register",
                    recoveryUrl = "https://www.dropbox.com/forgot",
                    onLogin = { email, password ->
                        onAction(AppAction.SetDropboxAuthStatus(true, email))
                        showDropboxPopup = false
                    },
                    onDismissRequest = {
                        showDropboxPopup = false
                    }
                )
            }
        }

        if (showSmbConnections) {
            SmbConnectionsDialog(
                state = state.smbState,
                onAction = onAction,
                onDismiss = { showSmbConnections = false }
            )
        }

        if (showFtpConnections) {
            FtpConnectionsDialog(
                state = state.ftpState,
                onAction = onAction,
                onDismiss = { showFtpConnections = false }
            )
        }

        if (showSftpConnections) {
            SftpConnectionsDialog(
                state = state.sftpState,
                onAction = onAction,
                onDismiss = { showSftpConnections = false }
            )
        }

        if (showWebDavConnections) {
            WebDavConnectionsDialog(
                state = state.webDavState,
                onAction = onAction,
                onDismiss = { showWebDavConnections = false }
            )
        }

        if (showNextcloudConnections) {
            NextcloudConnectionsDialog(
                state = state.webDavState,
                onAction = onAction,
                onDismiss = { showNextcloudConnections = false }
            )
        }
}

@Composable
fun DrawerMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    cornerRoundness: Float,
    onClick: () -> Unit
) {
    val haptics = com.ripple.filemanager.haptics.LocalHaptics.current
    Surface(
        shape = getDynamicCornerShape(14f, cornerRoundness),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, com.ripple.filemanager.ui.theme.SkylineColors.Border),
        onClick = { haptics.tap(); onClick() },
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Surface(
                shape = getDynamicCornerShape(12f, cornerRoundness),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        icon,
                        contentDescription = label,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                label,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

fun handleFileOpen(
    file: FileItem,
    context: android.content.Context,
    state: AppState,
    focusManager: androidx.compose.ui.focus.FocusManager,
    onAction: (AppAction) -> Unit
) {
    if (file.path.startsWith("/")) {
        onAction(AppAction.LogRecentAction(file.path, "Opened"))
    }
    val ext = file.name.substringAfterLast('.', "").lowercase(java.util.Locale.getDefault())

    // 1. Binary Office formats (Excel, PowerPoint, Word Binary, OpenDocument) -> Delegate to external office apps
    val isExternalOfficeDoc = ext in setOf("xlsx", "xls", "pptx", "ppt", "doc", "ods", "odp", "rtf")
    if (isExternalOfficeDoc) {
        if (state.query.isNotEmpty()) { focusManager.clearFocus(); onAction(AppAction.SetQuery("")) }
        val mime = getMimeTypeForFile(file.name)
        openFileInExternalApp(context, file, mime) { msg -> onAction(AppAction.ShowToast(msg)) }
        return
    }

    // 2. In-App Viewable Documents (PDF, Word DOCX, Markdown, Text, Code) & Images
    if (ext == "pdf" || ext == "docx" || file.type == "image" || listOf("txt", "json", "md", "csv", "xml", "log", "kt", "java", "py", "html", "htm").contains(ext)) {
        if (file.type == "image" && state.viewerImage == "Device default") {
            if (state.query.isNotEmpty()) { focusManager.clearFocus(); onAction(AppAction.SetQuery("")) }
            openFileInExternalApp(context, file, "image/*")
        } else if (file.type != "image" && state.viewerTextPdf == "Device default") {
            if (state.query.isNotEmpty()) { focusManager.clearFocus(); onAction(AppAction.SetQuery("")) }
            openFileInExternalApp(context, file, getMimeTypeForFile(file.name))
        } else {
            focusManager.clearFocus()
            onAction(AppAction.ViewFile(file))
            if (state.query.isNotEmpty()) { onAction(AppAction.SetQuery("")) }
        }
    } else if (file.path.startsWith("drive_id:")) {
        val id = file.path.removePrefix("drive_id:")
        val url = "https://drive.google.com/file/d/$id/view"
        val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    } else if (file.type == "audio") {
        if (state.viewerMusic == "Device default") {
            openFileInExternalApp(context, file, "audio/*")
        } else {
            onAction(AppAction.PlayAudio(file))
        }
    } else if (file.type == "video" || ext in setOf("mp4", "mkv", "mov", "webm", "avi", "3gp", "m4v", "ts")) {
        if (state.isAudioPlaying) {
            onAction(AppAction.ToggleAudioPlayback)
        }
        if (state.viewerVideo == "Device default") {
            if (state.query.isNotEmpty()) { focusManager.clearFocus(); onAction(AppAction.SetQuery("")) }
            openFileInExternalApp(context, file, "video/*")
        } else {
            focusManager.clearFocus()
            onAction(AppAction.ViewFile(file))
            if (state.query.isNotEmpty()) { onAction(AppAction.SetQuery("")) }
        }
    } else if (file.name.endsWith(".apk", ignoreCase = true)) {
        try {
            val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", java.io.File(file.path))
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
            onAction(AppAction.ShowToast(context.getString(R.string.error_opening_apk, e.message ?: "")))
        }
    } else {
        openFileInExternalApp(context, file, "*/*")
    }
}

@androidx.compose.runtime.Immutable
data class FabMenuAction(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val onClick: () -> Unit)

/**
 * Same decision chain as the single-pane onFileClick block below
 * (lock check -> archive check -> handleFileOpen), pulled out so the
 * dual-pane screen's onOpenFile callback can reuse it without duplicating
 * the whole if/else chain. Selection-mode and folder handling aren't
 * included here since dual-pane doesn't support multi-select yet and
 * folders are already routed to onNavigate before this is called.
 */
fun handleFileTapForPane(
    file: FileItem,
    state: AppState,
    context: android.content.Context,
    focusManager: androidx.compose.ui.focus.FocusManager,
    onAction: (AppAction) -> Unit,
    onShowArchiveOptions: (FileItem) -> Unit
) {
    if (file.isLocked) {
        onAction(AppAction.RequestAuth(com.ripple.filemanager.AuthReason.OPEN_FILE, file.path, fileId = file.id, folderName = file.name))
    } else if (file.name.lowercase().endsWith(".zip") || file.name.lowercase().endsWith(".rar") || file.name.lowercase().endsWith(".tar") || file.name.lowercase().endsWith(".gz") || file.name.lowercase().endsWith(".bz2") || file.name.lowercase().endsWith(".xz")) {
        onShowArchiveOptions(file)
    } else {
        handleFileOpen(file, context, state, focusManager, onAction)
    }
}

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun MainContent(
    state: AppState,
    onAction: (AppAction) -> Unit,
    snackbarHostState: SnackbarHostState,
    onDrawerOpen: () -> Unit = {},
    returnToCleanerOnCategoryBack: Boolean = false,
    onResetReturnToCleaner: () -> Unit = {},
    onSetReturnToCleaner: (Boolean) -> Unit = {},
    returnToSettingsOnCategoryBack: Boolean = false,
    onResetReturnToSettings: () -> Unit = {},
    onSetReturnToSettings: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptics = com.ripple.filemanager.haptics.LocalHaptics.current
    val context = LocalContext.current
    val isDark = when (state.themeMode) {
        com.ripple.filemanager.ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
        com.ripple.filemanager.ThemeMode.DARK -> true
        com.ripple.filemanager.ThemeMode.LIGHT -> false
    }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var extractTargetFile by remember { mutableStateOf<FileItem?>(null) }
    var viewingArchive by remember { mutableStateOf<FileItem?>(null) }
    var showArchiveOptionsFor by remember { mutableStateOf<FileItem?>(null) }
    var fileForSafExtraction by remember { mutableStateOf<FileItem?>(null) }
    
    val archiveViewModel: com.ripple.filemanager.archive.ArchiveViewModel = viewModel()
    val archiveProgress by archiveViewModel.archiveProgress.collectAsState()
    
    val safExtractLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null && fileForSafExtraction != null) {
            val file = fileForSafExtraction!!
            val sourceUri = if (file.path.startsWith("content://")) android.net.Uri.parse(file.path) else android.net.Uri.fromFile(File(file.path))
            archiveViewModel.extract(sourceUri, uri)
            showArchiveOptionsFor = null
            fileForSafExtraction = null
        }
    }
    
    var isExtracting by remember { mutableStateOf(false) }
    // Search is always visible in the new header design
    var infoDialogFile by remember { mutableStateOf<FileItem?>(null) }
    var fileToDelete by remember { mutableStateOf<FileItem?>(null) }
    var showSmbConnections by remember { mutableStateOf(false) }
    var showFtpConnections by remember { mutableStateOf(false) }
    var showSftpConnections by remember { mutableStateOf(false) }
    var showWebDavConnections by remember { mutableStateOf(false) }
    var showNextcloudConnections by remember { mutableStateOf(false) }
    var showDropboxPopup by remember { mutableStateOf(false) }
    var fileDetails by remember { mutableStateOf<FileDetails?>(null) }
    var showSortMenu by remember { mutableStateOf(false) }
    var backProgress by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }

    var capturedTargetFolderName by remember { mutableStateOf<String?>(null) }
    var pillNavExpanded by remember { mutableStateOf(false) }
    var showNewCloudConnectionSheet by remember { mutableStateOf(false) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var showCreateFileDialog by remember { mutableStateOf(false) }
    var showFirstTimeHideWarning by remember { mutableStateOf(false) }
    var pendingHideFiles by remember { mutableStateOf<List<FileItem>>(emptyList()) }

    LaunchedEffect(state.unlockedFileToOpen) {
        state.unlockedFileToOpen?.let { file ->
            handleFileOpen(file, context, state, focusManager, onAction)
            onAction(AppAction.ClearUnlockedFileToOpen)
        }
    }
    
    LaunchedEffect(state.isPasteComplete) {
        if (state.isPasteComplete) {
            val fileCount = state.clipboardPaths.size
            snackbarHostState.showSnackbar("Pasted $fileCount item(s) into ${capturedTargetFolderName ?: "folder"}")
            capturedTargetFolderName = null
        }
    }

    val launchDrivePicker = rememberDrivePickerLauncher { success, pickedIds ->
        if (success) {
            pickedIds?.let { onAction(AppAction.SetDrivePickedIds(it)) }
            onAction(AppAction.SetLocation("drive"))
        }
    }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(com.google.android.gms.common.api.ApiException::class.java)
            if (account?.email != null) {
                onAction(AppAction.SetGoogleDriveAuthStatus(true, account.email!!))
                launchDrivePicker()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            onAction(AppAction.SetErrorMessage("Google Login Failed: ${e.message}"))
        }
    }

    val authRecoverLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            onAction(AppAction.ClearRecoverableAuthIntent)
            onAction(AppAction.Reload)
        } else {
            onAction(AppAction.ClearRecoverableAuthIntent)
        }
    }

    LaunchedEffect(infoDialogFile) {
        if (infoDialogFile != null) {
            onAction(AppAction.LoadFileDetails(infoDialogFile!!.path) { fileDetails = it })
        } else {
            fileDetails = null
        }
    }
    
    val isImeVisible = androidx.compose.foundation.layout.WindowInsets.Companion.isImeVisible
    BackHandler(enabled = state.query.isNotEmpty() && !isImeVisible) {
        focusManager.clearFocus()
        onAction(AppAction.SetQuery(""))
    }

    BackHandler(enabled = state.selectedFiles.isNotEmpty()) {
        onAction(AppAction.ClearSelection)
    }

    val canDualPaneGoBack = if (state.dualPaneMode != com.ripple.filemanager.DualPaneMode.OFF) {
        if (state.activePaneSide == com.ripple.filemanager.PaneSide.LEFT) {
            state.driveFolderStack.isNotEmpty() || state.location != "home"
        } else {
            state.secondPaneState.folderStack.isNotEmpty() || state.secondPaneState.location != "home"
        }
    } else false

    val targetLocation = when {
        state.showTrashScreen -> "trash"
        state.showCleanerScreen -> "cleaner"
        state.showSettingsScreen -> "settings"
        else -> state.location
    }
    val isModalScreen = targetLocation in setOf("cleaner", "trash", "settings")

    androidx.activity.compose.PredictiveBackHandler(
        enabled = !isModalScreen && (if (state.dualPaneMode != com.ripple.filemanager.DualPaneMode.OFF) canDualPaneGoBack else (state.selectedFiles.isEmpty() && state.query.isEmpty() && state.location != "home"))
    ) { progress ->
        try {
            progress.collect { backEvent ->
                backProgress = backEvent.progress
            }
            if (state.dualPaneMode != com.ripple.filemanager.DualPaneMode.OFF) {
                onAction(AppAction.NavigateBackInPane(state.activePaneSide))
            } else if (state.location.startsWith("category/")) {
                if (returnToCleanerOnCategoryBack) {
                    onResetReturnToCleaner()
                    if (returnToSettingsOnCategoryBack) {
                        onResetReturnToSettings()
                        onAction(AppAction.SetShowSettingsScreen(true))
                    }
                    onAction(AppAction.SetLocation("home"))
                    onAction(AppAction.SetCleanerScreenVisible(true))
                } else {
                    onAction(AppAction.SetLocation("home"))
                }
            } else if (state.location.startsWith("/")) {
                val parent = File(state.location).parent
                val rootPath = Environment.getExternalStorageDirectory().absolutePath
                if (parent != null && parent.length >= rootPath.length) {
                    onAction(AppAction.SetLocation(parent))
                } else {
                    onAction(AppAction.SetLocation("home"))
                }
            } else if (state.location == "drive" || state.location.startsWith("drive_id:") ||
                       state.location == "mega" || state.location.startsWith("mega_id:") ||
                       state.location == "dropbox" || state.location.startsWith("dropbox_id:")) {
                onAction(AppAction.NavigateBackInDrive)
            } else {
                onAction(AppAction.SetLocation("home"))
            }
        } catch (e: java.util.concurrent.CancellationException) {
            // Cancelled
        } finally {
            backProgress = 0f
        }
    }
    
    val files = state.files

    

    val exprBg = com.ripple.filemanager.ui.expressive.ExpressiveTheme.colors.bg
    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        snackbarHost = {
            val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val isThreeButton = navBottom > 24.dp
            val finalBottomPadding = if (isThreeButton) navBottom + 25.dp else 23.dp
            val toastBottomPadding = finalBottomPadding + 56.dp + 14.dp
            
            ExpressiveToastHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .imePadding()
                    .padding(bottom = toastBottomPadding)
            )
        },
        topBar = {}
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(onPress = { focusManager.clearFocus() })
                    }
                    .graphicsLayer {
                        val scale = 1f - (backProgress * 0.1f)
                        scaleX = scale
                        scaleY = scale
                        translationX = backProgress * 150f
                        alpha = 1f - (backProgress * 0.3f)
                    }
            ) {



            val screenKey = when {
                state.showTrashScreen -> "trash"
                state.showCleanerScreen -> "cleaner"
                state.showVaultScreen -> "vault"
                state.showSettingsScreen -> "settings"
                state.location == "home" -> "home"
                state.location == "send" -> "send"
                state.location.startsWith("category/") -> state.location
                state.dualPaneMode != com.ripple.filemanager.DualPaneMode.OFF -> "dual_pane"
                else -> "browse"
            }

            if (state.errorMessage != null && screenKey == "home" && state.files.isEmpty() && state.recentFiles.isEmpty()) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    OrionTopBar(
                        title = stringResource(R.string.something_went_wrong),
                        subtitle = "Filo",
                        onBack = onDrawerOpen,
                        actions = {
                            OrionSettingsAndTrashActions(
                                onSettingsClick = { onAction(AppAction.SetShowSettingsScreen(true)) },
                                onTrashClick = { onAction(AppAction.SetTrashScreenVisible(true)) },
                                trashBadgeCount = state.trashFiles.size
                            )
                        }
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(bottom = 110.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        OrionEmptyState(
                            icon = Icons.Outlined.ErrorOutline,
                            title = stringResource(R.string.something_went_wrong),
                            body = state.errorMessage ?: "",
                            accent = ExpressiveTokens.OrionRose,
                            actionLabel = if (state.recoverableAuthIntent != null) {
                                stringResource(R.string.grant_permission)
                            } else {
                                stringResource(R.string.retry)
                            },
                            onAction = {
                                if (state.recoverableAuthIntent != null) {
                                    authRecoverLauncher.launch(state.recoverableAuthIntent)
                                } else {
                                    onAction(AppAction.Reload)
                                }
                            }
                        )
                    }
                }
            } else {

                    val onFileClickCommon: (com.ripple.filemanager.FileItem) -> Unit = { file ->
                        if (file.path.startsWith("/")) {
                            onAction(com.ripple.filemanager.AppAction.LogRecentAction(file.path, if (file.type == "folder") "Visited" else "Opened"))
                        }
                        if (file.isLocked) {
                            onAction(com.ripple.filemanager.AppAction.RequestAuth(com.ripple.filemanager.AuthReason.OPEN_FILE, file.path, fileId = file.id, folderName = file.name))
                        } else if (state.isSelectionMode) {
                            onAction(com.ripple.filemanager.AppAction.ToggleSelection(file.id))
                        } else if (file.type == "folder") {
                            if (state.query.isNotEmpty()) { focusManager.clearFocus(); onAction(com.ripple.filemanager.AppAction.SetQuery("")) }
                            onAction(com.ripple.filemanager.AppAction.SetLocation(file.path, file.name))
                        } else if (file.name.lowercase().endsWith(".zip") || file.name.lowercase().endsWith(".rar") || file.name.lowercase().endsWith(".tar") || file.name.lowercase().endsWith(".gz") || file.name.lowercase().endsWith(".bz2") || file.name.lowercase().endsWith(".xz")) {
                            showArchiveOptionsFor = file
                        } else {
                            handleFileOpen(file, context, state, focusManager, onAction)
                        }
                    }

                    val isReducedMotion = com.ripple.filemanager.ui.expressive.LocalReducedMotion.current
                    fun getNavTabGroup(loc: String): String = when {
                        loc == "home" -> "home"
                        loc == "send" -> "send"
                        loc.startsWith("category/") -> "category"
                        loc == "cleaner" || loc == "trash" || loc == "settings" || loc == "vault" -> "modal"
                        else -> "browse"
                    }
                    val tabOrder = mapOf("home" to 0, "browse" to 1, "send" to 2)
                    val modalOrder = mapOf("settings" to 0, "vault" to 1, "cleaner" to 2, "trash" to 3)

                    AnimatedContent(
                        targetState = screenKey,
                        transitionSpec = {
                            if (isReducedMotion) {
                                (fadeIn(animationSpec = androidx.compose.animation.core.snap()))
                                    .togetherWith(
                                        fadeOut(animationSpec = androidx.compose.animation.core.snap())
                                    )
                            } else {
                                val initialGroup = getNavTabGroup(initialState)
                                val targetGroup = getNavTabGroup(targetState)
                                val initialTab = tabOrder[initialGroup]
                                val targetTab = tabOrder[targetGroup]

                                val isTabSwitch = initialTab != null && targetTab != null && initialTab != targetTab
                                com.ripple.filemanager.ui.TabSwitchLatencyTracker.onTransitionStart(initialState, targetState)

                                val isForward = when {
                                    // 1. Between distinct main tabs: follow horizontal tab order (Home < Browse < Send)
                                    isTabSwitch -> {
                                        targetTab!! > initialTab!!
                                    }
                                    // 2. From modal to modal (e.g. Cleaner -> Trash)
                                    initialGroup == "modal" && targetGroup == "modal" -> {
                                        val initM = modalOrder[initialState] ?: 0
                                        val targetM = modalOrder[targetState] ?: 0
                                        targetM >= initM
                                    }
                                    // 3. Modal screens: modal is forward relative to main tabs, backward when leaving modal to main tab
                                    targetGroup == "modal" && initialGroup != "modal" && initialGroup != "category" -> true
                                    initialGroup == "modal" && targetGroup != "modal" && targetGroup != "category" -> false
                                    // 4. Modal (Cleaner) <-> Category
                                    initialGroup == "modal" && targetGroup == "category" -> true
                                    initialGroup == "category" && targetGroup == "modal" -> false
                                    // 5. From category to another main tab (browse, send): forward
                                    initialGroup == "category" && targetTab != null && targetTab > 0 -> true
                                    // 6. Home/Main <-> Category
                                    initialGroup != "category" && targetGroup == "category" -> true
                                    initialGroup == "category" && targetGroup != "category" -> false
                                    // 7. Within file paths (folder open vs back navigation)
                                    initialState.startsWith("/") && targetState.startsWith("/") -> {
                                        if (targetState.startsWith(initialState) && targetState != initialState) true
                                        else if (initialState.startsWith(targetState) && initialState != targetState) false
                                        else targetState.length > initialState.length
                                    }
                                    // 8. Default: forward if target path is longer than initial
                                    targetState.length > initialState.length -> true
                                    else -> false
                                }

                                val ease = com.ripple.filemanager.ui.expressive.ExpressiveMotion.EmphasizedEasing
                                if (isTabSwitch) {
                                    // Smooth 200ms tab switch with subtle parallax
                                    if (isForward) {
                                        (slideInHorizontally(
                                            animationSpec = androidx.compose.animation.core.tween(200, easing = ease)
                                        ) { fullWidth -> fullWidth / 8 } +
                                         fadeIn(
                                            animationSpec = androidx.compose.animation.core.tween(180, easing = ease)
                                        )).togetherWith(
                                            slideOutHorizontally(
                                                animationSpec = androidx.compose.animation.core.tween(180, easing = ease)
                                            ) { fullWidth -> -fullWidth / 8 } +
                                            fadeOut(
                                                animationSpec = androidx.compose.animation.core.tween(130, easing = androidx.compose.animation.core.LinearEasing)
                                            )
                                        ).apply {
                                            targetContentZIndex = 1f
                                        }
                                    } else {
                                        (slideInHorizontally(
                                            animationSpec = androidx.compose.animation.core.tween(200, easing = ease)
                                        ) { fullWidth -> -fullWidth / 8 } +
                                         fadeIn(
                                            animationSpec = androidx.compose.animation.core.tween(180, easing = ease)
                                        )).togetherWith(
                                            slideOutHorizontally(
                                                animationSpec = androidx.compose.animation.core.tween(180, easing = ease)
                                            ) { fullWidth -> fullWidth / 8 } +
                                            fadeOut(
                                                animationSpec = androidx.compose.animation.core.tween(130, easing = androidx.compose.animation.core.LinearEasing)
                                            )
                                        ).apply {
                                            targetContentZIndex = 0f
                                        }
                                    }
                                } else if (isForward) {
                                    (slideInHorizontally(
                                        animationSpec = androidx.compose.animation.core.tween(260, easing = ease)
                                    ) { fullWidth -> fullWidth / 3 } +
                                     fadeIn(
                                        animationSpec = androidx.compose.animation.core.tween(210, easing = ease)
                                    )).togetherWith(
                                        slideOutHorizontally(
                                            animationSpec = androidx.compose.animation.core.tween(240, easing = ease)
                                        ) { fullWidth -> -fullWidth / 4 } +
                                        fadeOut(
                                            animationSpec = androidx.compose.animation.core.tween(160, easing = androidx.compose.animation.core.LinearEasing)
                                        )
                                    ).apply {
                                        targetContentZIndex = 1f
                                    }
                                } else {
                                    (slideInHorizontally(
                                        animationSpec = androidx.compose.animation.core.tween(260, easing = ease)
                                    ) { fullWidth -> -fullWidth / 4 } +
                                     fadeIn(
                                        animationSpec = androidx.compose.animation.core.tween(210, easing = ease)
                                    )).togetherWith(
                                        slideOutHorizontally(
                                            animationSpec = androidx.compose.animation.core.tween(240, easing = ease)
                                        ) { fullWidth -> fullWidth / 3 } +
                                        fadeOut(
                                            animationSpec = androidx.compose.animation.core.tween(160, easing = androidx.compose.animation.core.LinearEasing)
                                        )
                                    ).apply {
                                        targetContentZIndex = 0f
                                    }
                                }
                            }
                        },
                        label = "screen_content",
                        modifier = Modifier.weight(1f).fillMaxWidth().clipToBounds()
                    ) { currentTargetLocation ->
                        DisposableEffect(currentTargetLocation) {
                            ScreenCompositionTracker.onScreenEnter(currentTargetLocation)
                            TabSwitchLatencyTracker.onTransitionSettled(currentTargetLocation)
                            onDispose {
                                ScreenCompositionTracker.onScreenExit(currentTargetLocation)
                            }
                        }

                        if (currentTargetLocation == "cleaner") {
                            BackHandler(enabled = true) {
                                if (state.currentCleanerCategory != null) {
                                    onAction(AppAction.SetCleanerCategory(null))
                                } else {
                                    onAction(AppAction.SetCleanerScreenVisible(false))
                                }
                            }
                            CleanerScreen(
                                state = state,
                                onAction = onAction,
                                snackbarHostState = snackbarHostState,
                                onNavigateToCategory = { filterKey ->
                                    onSetReturnToCleaner(true)
                                    if (state.showSettingsScreen) {
                                        onSetReturnToSettings(true)
                                        onAction(AppAction.SetShowSettingsScreen(false))
                                    }
                                    onAction(AppAction.SetCleanerScreenVisible(false))
                                    onAction(AppAction.SetLocation("category/$filterKey"))
                                }
                            )
                        } else if (currentTargetLocation == "trash") {
                            BackHandler(enabled = true) {
                                onAction(AppAction.SetTrashScreenVisible(false))
                            }
                            TrashScreen(
                                state = state,
                                onAction = onAction,
                                onClose = { onAction(AppAction.SetTrashScreenVisible(false)) }
                            )
                        } else if (currentTargetLocation == "vault") {
                            BackHandler(enabled = true) {
                                onAction(AppAction.SetVaultScreenVisible(false))
                            }
                            VaultScreen(
                                state = state,
                                onAction = onAction,
                                onOpenFile = { file -> handleFileOpen(file, context, state, focusManager, onAction) },
                                onClose = { onAction(AppAction.SetVaultScreenVisible(false)) }
                            )
                        } else if (currentTargetLocation == "settings") {
                            BackHandler(enabled = true) {
                                onAction(AppAction.SetShowSettingsScreen(false))
                            }
                            SettingsScreen(state = state, onAction = onAction)
                        } else if (currentTargetLocation == "home") {
                            ExpressiveHomeScreen(
                                state = state,
                                onAction = onAction,
                                onMenuClick = onDrawerOpen,
                                onTrashClick = { onAction(com.ripple.filemanager.AppAction.SetTrashScreenVisible(true)) },
                                onOrganiseClick = { onAction(com.ripple.filemanager.AppAction.OrganiseDownloads) },
                                onOpenNewConnection = { showNewCloudConnectionSheet = true },
                                onFileClick = onFileClickCommon,
                                onFileMenuClick = { file -> infoDialogFile = file },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else if (currentTargetLocation == "send") {
                            ExpressiveSendScreen(
                                state = state,
                                onAction = onAction,
                                onMenuClick = onDrawerOpen,
                                onTrashClick = { onAction(com.ripple.filemanager.AppAction.SetTrashScreenVisible(true)) },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else if (currentTargetLocation.startsWith("category/")) {
                            val categoryKey = currentTargetLocation.removePrefix("category/")
                            ExpressiveCategoryDetailScreen(
                                categoryKey = categoryKey,
                                state = state,
                                onAction = onAction,
                                onBack = {
                                    if (returnToCleanerOnCategoryBack) {
                                        onResetReturnToCleaner()
                                        if (returnToSettingsOnCategoryBack) {
                                            onResetReturnToSettings()
                                            onAction(AppAction.SetShowSettingsScreen(true))
                                        }
                                        onAction(AppAction.SetLocation("home"))
                                        onAction(AppAction.SetCleanerScreenVisible(true))
                                    } else {
                                        onAction(com.ripple.filemanager.AppAction.SetLocation("home"))
                                    }
                                },
                                onTrashClick = { onAction(com.ripple.filemanager.AppAction.SetTrashScreenVisible(true)) },
                                onFileClick = onFileClickCommon,
                                onFileMenuClick = { file -> infoDialogFile = file },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else if (state.dualPaneMode != com.ripple.filemanager.DualPaneMode.OFF) {
                            com.ripple.filemanager.ui.dualpane.DualPaneFileManagerScreen(
                                state = state,
                                mode = state.dualPaneMode,
                                onNavigate = { side, path, name ->
                                    if (side == com.ripple.filemanager.PaneSide.LEFT) {
                                        onAction(com.ripple.filemanager.AppAction.SetLocation(path, name))
                                    } else {
                                        onAction(com.ripple.filemanager.AppAction.SetLocationForPane(path, name))
                                    }
                                },
                                onBack = { side -> onAction(com.ripple.filemanager.AppAction.NavigateBackInPane(side)) },
                                onSetActivePane = { side -> onAction(com.ripple.filemanager.AppAction.SetActivePane(side)) },
                                onOpenFile = { _, file ->
                                    handleFileTapForPane(
                                        file = file,
                                        state = state,
                                        context = context,
                                        focusManager = focusManager,
                                        onAction = onAction,
                                        onShowArchiveOptions = { showArchiveOptionsFor = it }
                                    )
                                },
                                onDropFile = { sourceSide, file, destSide, mode, conflictResolution ->
                                    onAction(com.ripple.filemanager.AppAction.TransferFileBetweenPanes(sourceSide, file, destSide, mode, conflictResolution))
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            ExpressiveBrowseScreen(
                                state = state,
                                onAction = onAction,
                                onFileClick = onFileClickCommon,
                                onFileMenuClick = { file -> infoDialogFile = file },
                                onMenuClick = onDrawerOpen,
                                onTrashClick = { onAction(com.ripple.filemanager.AppAction.SetTrashScreenVisible(true)) },
                                onOrganiseClick = { onAction(com.ripple.filemanager.AppAction.OrganiseDownloads) },
                                onOpenNewConnection = { showNewCloudConnectionSheet = true },
                                onConnectGoogleDrive = {
                                    if (state.isGoogleDriveAuthenticated) {
                                        launchDrivePicker()
                                    } else {
                                        val gso = com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN)
                                            .requestEmail()
                                            .requestScopes(com.google.android.gms.common.api.Scope(com.google.api.services.drive.DriveScopes.DRIVE_FILE))
                                            .build()
                                        val client = com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(context, gso)
                                        client.signOut().addOnCompleteListener {
                                            googleSignInLauncher.launch(client.signInIntent)
                                        }
                                    }
                                },
                                onConnectMega = { onAction(com.ripple.filemanager.AppAction.SetShowMegaPopup(true)) },
                                onConnectDropbox = { showDropboxPopup = true },
                                onConnectNextcloud = { showNextcloudConnections = true },
                                onConnectWebDav = { showWebDavConnections = true },
                                onConnectSftp = { showSftpConnections = true },
                                onConnectFtp = { showFtpConnections = true },
                                onConnectSmb = { showSmbConnections = true },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        } 
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            val selectedFileItems = remember(state.selectedFiles, state.files, state.recentFiles, state.cleanerData) {
                val allItems = (state.files + state.recentFiles + (state.cleanerData?.let { cd ->
                    cd.documents.files + cd.images.files + cd.videos.files +
                    cd.audio.files + cd.apps.files + cd.archives.files +
                    cd.downloads.files + cd.large.files + cd.duplicates.files + cd.emptyFolders.files
                } ?: emptyList())).distinctBy { it.id }
                allItems.filter { it.id in state.selectedFiles }
            }
            val isAllSelectedHidden = selectedFileItems.isNotEmpty() && selectedFileItems.all { it.name.startsWith(".") }

            val selectedFiles = androidx.compose.runtime.remember(state.files, state.selectedFiles) {
                state.files.filter { it.id in state.selectedFiles }
            }
            val selectedApks = androidx.compose.runtime.remember(selectedFiles) {
                selectedFiles.filter { it.name.endsWith(".apk", ignoreCase = true) || it.name.endsWith(".apks", ignoreCase = true) }
            }
            val showInstallFab = state.isSelectionMode && selectedApks.isNotEmpty() && selectedApks.size == selectedFiles.size

            var showSingleApkInstallPopup by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
            var showBatchApkInstallPopup by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.currentAudioFile != null && !state.showFullScreenPlayer,
                    enter = androidx.compose.animation.slideInVertically(initialOffsetY = { it }) + androidx.compose.animation.fadeIn(),
                    exit = androidx.compose.animation.slideOutVertically(targetOffsetY = { it }) + androidx.compose.animation.fadeOut(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .then(
                            if (targetLocation.startsWith("category/") && state.clipboardPaths.isEmpty() && state.pasteProgress == null) {
                                Modifier.navigationBarsPadding().padding(bottom = 14.dp)
                            } else {
                                Modifier
                            }
                        )
                ) {
                    MiniMusicPlayer(
                        state = state,
                        onAction = onAction
                    )
                }
                var showDowngradeWarningSingle by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                var showDowngradeWarningBatch by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                var batchSheetMode by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<com.ripple.filemanager.ui.InstallMode?>(null) }
                var parsedBatchApks by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<List<com.ripple.filemanager.ui.ParsedApkItem>?>(null) }

                androidx.compose.runtime.LaunchedEffect(selectedApks, showBatchApkInstallPopup) {
                    if (selectedApks.size > 1 && showBatchApkInstallPopup) {
                        parsedBatchApks = null
                        val results = mutableListOf<com.ripple.filemanager.ui.ParsedApkItem>()
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            val pm = context.packageManager
                            for (apk in selectedApks) {
                                if (apk.path.startsWith("/")) {
                                    val pi = pm.getPackageArchiveInfo(apk.path, android.content.pm.PackageManager.GET_ACTIVITIES)
                                    if (pi != null) {
                                        pi.applicationInfo?.sourceDir = apk.path
                                        pi.applicationInfo?.publicSourceDir = apk.path
                                        val label = pi.applicationInfo?.loadLabel(pm)?.toString() ?: apk.name
                                        val vName = pi.versionName ?: "Unknown"
                                        
                                        var isDowngrade = false
                                        var installedVName: String? = null
                                        var installedVCode: Long? = null
                                        try {
                                            val installed = pm.getPackageInfo(pi.packageName, 0)
                                            installedVName = installed.versionName
                                            installedVCode = installed.longVersionCode
                                            if (pi.longVersionCode < installed.longVersionCode) {
                                                isDowngrade = true
                                            }
                                        } catch (e: Exception) {}
                                        
                                        results.add(com.ripple.filemanager.ui.ParsedApkItem(apk, label, vName, pi.longVersionCode, isDowngrade, installedVName, installedVCode))
                                    } else {
                                        results.add(com.ripple.filemanager.ui.ParsedApkItem(apk, apk.name, "Unknown", 0L, false, null, null))
                                    }
                                } else {
                                    results.add(com.ripple.filemanager.ui.ParsedApkItem(apk, apk.name, "Unknown", 0L, false, null, null))
                                }
                            }
                        }
                        parsedBatchApks = results
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = showSingleApkInstallPopup && showInstallFab && selectedApks.size == 1,
                    enter = androidx.compose.animation.scaleIn(
                        initialScale = 0.9f, 
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(1f, 1f), 
                        animationSpec = androidx.compose.animation.core.tween(120)
                    ) + androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(120)),
                    exit = androidx.compose.animation.scaleOut(
                        targetScale = 0.9f, 
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(1f, 1f), 
                        animationSpec = androidx.compose.animation.core.tween(120)
                    ) + androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(120))
                ) {
                    val singleApk = selectedApks.firstOrNull() ?: return@AnimatedVisibility
                    var apkInfo by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<android.content.pm.PackageInfo?>(null) }
                    var installedInfo by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<android.content.pm.PackageInfo?>(null) }
                    var hasLoaded by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                    
                    androidx.compose.runtime.LaunchedEffect(singleApk) {
                        hasLoaded = false
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            if (singleApk.path.startsWith("/")) {
                                val pm = context.packageManager
                                val pi = pm.getPackageArchiveInfo(singleApk.path, android.content.pm.PackageManager.GET_ACTIVITIES)
                                if (pi != null) {
                                    pi.applicationInfo?.sourceDir = singleApk.path
                                    pi.applicationInfo?.publicSourceDir = singleApk.path
                                    apkInfo = pi
                                    try {
                                        installedInfo = pm.getPackageInfo(pi.packageName, 0)
                                    } catch (e: Exception) {
                                        installedInfo = null
                                    }
                                }
                            }
                        }
                        hasLoaded = true
                    }
                    
                    if (!hasLoaded) {
                        Box(modifier = Modifier.padding(bottom = 8.dp).size(56.dp), contentAlignment = Alignment.Center) {
                            ExpressiveCircularLoader(size = 28.dp, strokeWidth = 3.dp, color = ExpressiveTheme.colors.accent)
                        }
                    } else {
                        val pm = context.packageManager
                        val appLabel = apkInfo?.applicationInfo?.loadLabel(pm)?.toString() ?: singleApk.name
                        val modes = com.ripple.filemanager.ui.evaluateInstallModes(
                            selectedApk = if (apkInfo != null) com.ripple.filemanager.ui.ApkVersionInfo(apkInfo!!.packageName, apkInfo!!.longVersionCode, apkInfo!!.versionName ?: "Unknown") else com.ripple.filemanager.ui.ApkVersionInfo("", 0, "Unknown"),
                            installedApp = if (installedInfo != null) com.ripple.filemanager.ui.ApkVersionInfo(installedInfo!!.packageName, installedInfo!!.longVersionCode, installedInfo!!.versionName ?: "Unknown") else null,
                            shizukuConnected = state.hasShizuku
                        )
                        
                        val vText = if (apkInfo != null) {
                            if (installedInfo != null) "${installedInfo!!.versionName ?: "Unknown"} (${installedInfo!!.longVersionCode}) -> ${apkInfo!!.versionName ?: "Unknown"} (${apkInfo!!.longVersionCode})" else "${apkInfo!!.versionName ?: "Unknown"} (${apkInfo!!.longVersionCode})"
                        } else {
                            "Unknown Version"
                        }
                        
                        com.ripple.filemanager.ui.SingleApkInstallPopup(
                            appName = appLabel,
                            versionText = vText,
                            modes = modes,
                            onNormalInstall = { 
                                showSingleApkInstallPopup = false
                                handleFileOpen(singleApk, context, state, focusManager, onAction)
                            },
                            onDowngradeInstall = {
                                showSingleApkInstallPopup = false
                                showDowngradeWarningSingle = true
                            },
                            onSilentInstall = {
                                showSingleApkInstallPopup = false
                                onAction(com.ripple.filemanager.AppAction.SilentInstallApk(singleApk.path, downgrade = false))
                            },
                            modifier = Modifier.padding(bottom = 8.dp, end = 16.dp),
                            cornerRoundness = state.cornerRoundness
                        )
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = showBatchApkInstallPopup && showInstallFab && selectedApks.size > 1,
                    enter = androidx.compose.animation.scaleIn(
                        initialScale = 0.9f, 
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(1f, 1f), 
                        animationSpec = androidx.compose.animation.core.tween(120)
                    ) + androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(120)),
                    exit = androidx.compose.animation.scaleOut(
                        targetScale = 0.9f, 
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(1f, 1f), 
                        animationSpec = androidx.compose.animation.core.tween(120)
                    ) + androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(120))
                ) {
                    val parsed = parsedBatchApks
                    if (parsed == null) {
                        Box(modifier = Modifier.padding(bottom = 8.dp, end = 16.dp).size(56.dp), contentAlignment = Alignment.Center) {
                            ExpressiveCircularLoader(size = 28.dp, strokeWidth = 3.dp, color = ExpressiveTheme.colors.accent)
                        }
                    } else {
                        val normalCount = parsed.count { !it.isDowngrade }
                        val downgradeCount = parsed.count { it.isDowngrade }
                        
                        com.ripple.filemanager.ui.BatchApkInstallPopup(
                            selectedCount = parsed.size,
                            normalPillText = "$normalCount apps",
                            normalPillIsCoral = normalCount < parsed.size,
                            downgradePillText = "$downgradeCount apps",
                            downgradePillIsCoral = downgradeCount == 0,
                            silentPillText = "$normalCount apps",
                            silentPillIsCoral = normalCount < parsed.size,
                            isShizukuConnected = state.hasShizuku,
                            onNormalClick = {
                                showBatchApkInstallPopup = false
                                batchSheetMode = com.ripple.filemanager.ui.InstallMode.NORMAL
                            },
                            onDowngradeClick = {
                                showBatchApkInstallPopup = false
                                batchSheetMode = com.ripple.filemanager.ui.InstallMode.DOWNGRADE
                            },
                            onSilentClick = {
                                showBatchApkInstallPopup = false
                                batchSheetMode = com.ripple.filemanager.ui.InstallMode.SILENT
                            },
                            modifier = Modifier.padding(bottom = 8.dp, end = 16.dp),
                            cornerRoundness = state.cornerRoundness
                        )
                    }
                }


                if (showDowngradeWarningSingle) {
                    val colors = ExpressiveTheme.colors
                    val (roseBg, roseFg) = orionTonal(ExpressiveTokens.OrionRose)
                    AlertDialog(
                        onDismissRequest = { showDowngradeWarningSingle = false },
                        shape = RoundedCornerShape(28.dp),
                        containerColor = colors.container,
                        title = {
                            Text(
                                "Downgrade Warning",
                                fontFamily = LocalAppFont.current,
                                fontWeight = FontWeight.SemiBold,
                                color = roseFg
                            )
                        },
                        text = {
                            Text(
                                "Android OS strictly forbids downgrading most apps to prevent security vulnerabilities.\n\nTo install this older version, the currently installed app MUST be completely uninstalled first, WHICH WILL PERMANENTLY DELETE ALL ITS DATA.\n\nWould you like to proceed with a clean downgrade (wipes data)?",
                                fontFamily = LocalAppFont.current,
                                color = colors.muted
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    showDowngradeWarningSingle = false
                                    onAction(com.ripple.filemanager.AppAction.SilentInstallApk(selectedApks.first().path, downgrade = true, forceUninstall = true))
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = roseBg, contentColor = roseFg)
                            ) {
                                Text("Wipe Data & Downgrade", fontFamily = LocalAppFont.current, fontWeight = FontWeight.SemiBold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = {
                                showDowngradeWarningSingle = false
                                onAction(com.ripple.filemanager.AppAction.SilentInstallApk(selectedApks.first().path, downgrade = true, forceUninstall = false))
                            }) {
                                Text("Try Keeping Data (May Fail)", fontFamily = LocalAppFont.current, color = colors.muted)
                            }
                        }
                    )
                }

                if (showDowngradeWarningBatch) {
                    val colors = ExpressiveTheme.colors
                    val (roseBg, roseFg) = orionTonal(ExpressiveTokens.OrionRose)
                    AlertDialog(
                        onDismissRequest = { showDowngradeWarningBatch = false },
                        shape = RoundedCornerShape(28.dp),
                        containerColor = colors.container,
                        title = {
                            Text(
                                "Batch Downgrade Warning",
                                fontFamily = LocalAppFont.current,
                                fontWeight = FontWeight.SemiBold,
                                color = roseFg
                            )
                        },
                        text = {
                            Text(
                                "Android OS strictly forbids downgrading most apps. To install older versions, the currently installed apps MUST be completely uninstalled first, WHICH WILL PERMANENTLY DELETE ALL THEIR DATA.\n\nWould you like to proceed with a clean downgrade for all selected apps (wipes data)?",
                                fontFamily = LocalAppFont.current,
                                color = colors.muted
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    showDowngradeWarningBatch = false
                                    val filteredApks = parsedBatchApks?.filter { it.isDowngrade } ?: emptyList()
                                    onAction(com.ripple.filemanager.AppAction.BatchInstallApks(filteredApks.map { it.file.path }, downgrade = true, silent = true, forceUninstall = true))
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = roseBg, contentColor = roseFg)
                            ) {
                                Text("Wipe Data & Downgrade", fontFamily = LocalAppFont.current, fontWeight = FontWeight.SemiBold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = {
                                showDowngradeWarningBatch = false
                                val filteredApks = parsedBatchApks?.filter { it.isDowngrade } ?: emptyList()
                                onAction(com.ripple.filemanager.AppAction.BatchInstallApks(filteredApks.map { it.file.path }, downgrade = true, silent = true, forceUninstall = false))
                            }) {
                                Text("Try Keeping Data (May Fail)", fontFamily = LocalAppFont.current, color = colors.muted)
                            }
                        }
                    )
                }

                if (batchSheetMode != null) {
                    val filteredApks = parsedBatchApks?.filter {
                        when (batchSheetMode) {
                            com.ripple.filemanager.ui.InstallMode.NORMAL -> !it.isDowngrade
                            com.ripple.filemanager.ui.InstallMode.SILENT -> !it.isDowngrade
                            com.ripple.filemanager.ui.InstallMode.DOWNGRADE -> it.isDowngrade
                            else -> true
                        }
                    } ?: emptyList()
                    
                    val batchApks = filteredApks.map { parsedApk ->
                        val vTransition = if (parsedApk.installedVersionName != null) "${parsedApk.installedVersionName} (${parsedApk.installedVersionCode}) -> ${parsedApk.versionName} (${parsedApk.versionCode})" else "${parsedApk.versionName} (${parsedApk.versionCode})"
                        com.ripple.filemanager.ui.BatchApkItem(
                            name = parsedApk.appName,
                            initial = parsedApk.appName.take(1).uppercase(),
                            versionTransition = vTransition,
                            note = null,
                            isNoteWarning = false,
                            overrideMode = null
                        )
                    }
                    com.ripple.filemanager.ui.BatchInstallSheet(
                        fileCount = batchApks.size,
                        selectedMode = batchSheetMode!!,
                        apks = batchApks,
                        isShizukuConnected = state.hasShizuku,
                        cornerRoundness = state.cornerRoundness,
                        onRemove = { /* implement remove later */ },
                        onCancel = { batchSheetMode = null },
                        onInstall = {
                            val mode = batchSheetMode
                            batchSheetMode = null
                            if (mode == com.ripple.filemanager.ui.InstallMode.DOWNGRADE) {
                                showDowngradeWarningBatch = true
                            } else {
                                val isSilent = mode == com.ripple.filemanager.ui.InstallMode.SILENT
                                onAction(com.ripple.filemanager.AppAction.BatchInstallApks(filteredApks.map { it.file.path }, downgrade = false, silent = isSilent))
                            }
                        }
                    )
                }

                if (!isModalScreen) {
                    UnifiedBottomPill(
                        state = state,
                        archiveProgress = archiveProgress,
                        onCancelExtract = { archiveViewModel.cancelExtraction() },
                        onAction = onAction,
                        capturedTargetFolderName = capturedTargetFolderName,
                        onCaptureTargetFolder = { capturedTargetFolderName = it },
                        showNavDock = !targetLocation.startsWith("category/"),
                        modifier = Modifier.fillMaxWidth(),
                        rippleNavContent = {
                            val activeTab = when {
                                state.location == "send" -> ExpressiveTab.SEND
                                state.location == "home" -> ExpressiveTab.HOME
                                else -> ExpressiveTab.BROWSE
                            }
                            ExpressiveNavShell(
                                activeTab = activeTab,
                                onTabSelected = { tab ->
                                    haptics.tap()
                                    when (tab) {
                                        ExpressiveTab.HOME -> {
                                            com.ripple.filemanager.ui.TabSwitchLatencyTracker.onActionDispatched("home")
                                            onAction(AppAction.SelectNavTab(com.ripple.filemanager.NavTab.HOME))
                                        }
                                        ExpressiveTab.BROWSE -> {
                                            val defaultBrowse = android.os.Environment.getExternalStorageDirectory().absolutePath
                                            val targetStorageId = com.ripple.filemanager.getStorageIdForLocation(state.location, state.sdCardPath)
                                            val browseTarget = state.storageStates[targetStorageId]?.lastLocation
                                                ?: state.lastBrowseLocation.ifEmpty { defaultBrowse }
                                            com.ripple.filemanager.ui.TabSwitchLatencyTracker.onActionDispatched(browseTarget)
                                            onAction(AppAction.SetLocation(browseTarget))
                                        }
                                        ExpressiveTab.SEND -> {
                                            com.ripple.filemanager.ui.TabSwitchLatencyTracker.onActionDispatched("send")
                                            if (state.isSelectionMode && state.selectedFiles.isNotEmpty()) {
                                                val selectedItems = state.selectedFiles.mapNotNull { id -> state.files.find { it.id == id } }
                                                onAction(AppAction.NearbyShareAction.StageFiles(selectedItems))
                                                onAction(AppAction.ClearSelection)
                                            }
                                            onAction(AppAction.SetLocation("send"))
                                        }
                                    }
                                },
                                onFabClick = {
                                    haptics.tap()
                                    pillNavExpanded = true
                                },
                                isSelectionMode = false,
                                selectedCount = state.selectedFiles.size,
                                onClearSelection = { onAction(AppAction.ClearSelection) },
                                onCopy = { onAction(AppAction.SetClipboard("copy")) },
                                onMove = { onAction(AppAction.SetClipboard("cut")) },
                                onShare = {
                                    haptics.tap()
                                    val uris = state.selectedFiles.mapNotNull { id ->
                                        state.files.find { it.id == id }?.path?.let { p ->
                                            androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", java.io.File(p))
                                        }
                                    }
                                    if (uris.isNotEmpty()) {
                                        val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND_MULTIPLE).apply {
                                            type = "*/*"
                                            putParcelableArrayListExtra(android.content.Intent.EXTRA_STREAM, ArrayList(uris))
                                            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(android.content.Intent.createChooser(sendIntent, "Share files"))
                                    }
                                },
                                onDelete = {
                                    haptics.tap()
                                    showDeleteConfirm = true
                                },
                                onSelectAll = { onAction(AppAction.SelectAll()) },
                                onMoveToVault = {
                                    haptics.tap()
                                    onAction(AppAction.MoveSelectedToVault)
                                },
                                isFabExpanded = pillNavExpanded || showNewCloudConnectionSheet
                            )

                            if (pillNavExpanded) {
                                CreateBottomSheet(
                                    onDismissRequest = { pillNavExpanded = false },
                                    onNewFolder = { showCreateFolderDialog = true },
                                    onNewFile = { showCreateFileDialog = true },
                                    onAddCloud = {
                                        pillNavExpanded = false
                                        showNewCloudConnectionSheet = true
                                    },
                                    onReceive = { onAction(AppAction.SetLocation("send")) }
                                )
                            }

                            if (showNewCloudConnectionSheet) {
                                NewCloudConnectionSheet(
                                    onDismissRequest = { showNewCloudConnectionSheet = false },
                                    onConnectGoogleDrive = {
                                        if (state.isGoogleDriveAuthenticated) {
                                            launchDrivePicker()
                                        } else {
                                            val gso = com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN)
                                                .requestEmail()
                                                .requestScopes(com.google.android.gms.common.api.Scope(com.google.api.services.drive.DriveScopes.DRIVE_FILE))
                                                .build()
                                            val client = com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(context, gso)
                                            client.signOut().addOnCompleteListener {
                                                googleSignInLauncher.launch(client.signInIntent)
                                            }
                                        }
                                    },
                                    onConnectMega = { onAction(com.ripple.filemanager.AppAction.SetShowMegaPopup(true)) },
                                    onConnectDropbox = { showDropboxPopup = true },
                                    onConnectNextcloud = { showNextcloudConnections = true },
                                    onConnectWebDav = { showWebDavConnections = true },
                                    onConnectSftp = { showSftpConnections = true },
                                    onConnectFtp = { showFtpConnections = true },
                                    onConnectSmb = { showSmbConnections = true }
                                )
                            }
                        }
                    )
                }

                if (showCreateFolderDialog) {
                    val colors = ExpressiveTheme.colors
                    var folderName by remember { mutableStateOf("") }
                    GradientAlertDialog(
                        onDismissRequest = { showCreateFolderDialog = false },
                        title = {
                            Text(
                                "New folder",
                                fontFamily = LocalAppFont.current,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.text
                            )
                        },
                        text = {
                            OutlinedTextField(
                                value = folderName,
                                onValueChange = { folderName = it },
                                label = { Text(stringResource(R.string.folder_name_label)) },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = colors.accent,
                                    unfocusedBorderColor = colors.line.copy(alpha = 0.5f),
                                    focusedTextColor = colors.text,
                                    unfocusedTextColor = colors.text,
                                    focusedLabelColor = colors.accent,
                                    unfocusedLabelColor = colors.muted
                                )
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    if (folderName.isNotBlank()) {
                                        onAction(AppAction.CreateFolder(folderName))
                                    }
                                    showCreateFolderDialog = false
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.ink)
                            ) {
                                Text(stringResource(R.string.save_action), fontFamily = LocalAppFont.current, fontWeight = FontWeight.SemiBold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { haptics.tap(); showCreateFolderDialog = false }) {
                                Text(stringResource(R.string.cancel), fontFamily = LocalAppFont.current, color = colors.muted)
                            }
                        },
                        containerColor = colors.container,
                        shape = RoundedCornerShape(28.dp)
                    )
                }

                if (showCreateFileDialog) {
                    val colors = ExpressiveTheme.colors
                    var fileName by remember { mutableStateOf("") }
                    GradientAlertDialog(
                        onDismissRequest = { showCreateFileDialog = false },
                        title = {
                            Text(
                                "New file",
                                fontFamily = LocalAppFont.current,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.text
                            )
                        },
                        text = {
                            OutlinedTextField(
                                value = fileName,
                                onValueChange = { fileName = it },
                                label = { Text(stringResource(R.string.file_name_label)) },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = colors.accent,
                                    unfocusedBorderColor = colors.line.copy(alpha = 0.5f),
                                    focusedTextColor = colors.text,
                                    unfocusedTextColor = colors.text,
                                    focusedLabelColor = colors.accent,
                                    unfocusedLabelColor = colors.muted
                                )
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    if (fileName.isNotBlank()) {
                                        onAction(AppAction.CreateFile(fileName))
                                    }
                                    showCreateFileDialog = false
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.ink)
                            ) {
                                Text(stringResource(R.string.save_action), fontFamily = LocalAppFont.current, fontWeight = FontWeight.SemiBold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { haptics.tap(); showCreateFileDialog = false }) {
                                Text(stringResource(R.string.cancel), fontFamily = LocalAppFont.current, color = colors.muted)
                            }
                        },
                        containerColor = colors.container,
                        shape = RoundedCornerShape(28.dp)
                    )
                }

            }

            val topReduced = com.ripple.filemanager.ui.expressive.LocalReducedMotion.current
            androidx.compose.animation.AnimatedVisibility(
                visible = !isModalScreen && state.isSelectionMode && state.selectedFiles.isNotEmpty(),
                enter = if (topReduced) {
                    androidx.compose.animation.fadeIn(androidx.compose.animation.core.snap())
                } else {
                    androidx.compose.animation.slideInVertically(
                        animationSpec = com.ripple.filemanager.ui.expressive.ExpressiveMotion.IntOffsetSpringSpec
                    ) { -it } + androidx.compose.animation.fadeIn(
                        animationSpec = com.ripple.filemanager.ui.expressive.ExpressiveMotion.FastTween
                    )
                },
                exit = if (topReduced) {
                    androidx.compose.animation.fadeOut(androidx.compose.animation.core.snap())
                } else {
                    androidx.compose.animation.slideOutVertically(
                        animationSpec = com.ripple.filemanager.ui.expressive.ExpressiveMotion.IntOffsetExitTween
                    ) { -it } + androidx.compose.animation.fadeOut(
                        animationSpec = com.ripple.filemanager.ui.expressive.ExpressiveMotion.ExitTween
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
            ) {
                ExpressiveSelectionBar(
                    selectedCount = state.selectedFiles.size,
                    selectedItems = selectedFileItems,
                    onClearSelection = {
                        haptics.tap()
                        onAction(AppAction.ClearSelection)
                    },
                    onSelectAll = {
                        haptics.tap()
                        onAction(AppAction.SelectAll())
                    },
                    onSelectNone = {
                        haptics.tap()
                        onAction(AppAction.SelectNone)
                    },
                    onBatchRename = {
                        haptics.tap()
                        onAction(AppAction.SetShowBatchRenameDialog(true))
                    },
                    onRenameSingle = { path, newName ->
                        onAction(AppAction.RenameFile(path, newName))
                    },
                    onBatchRenameSubmit = { baseName, extension, padding, startNumber, isPrefix, style ->
                        onAction(AppAction.BatchRenameFiles(baseName, extension, padding, startNumber, isPrefix, style))
                    },
                    isRecycleBinEnabled = state.isRecycleBinEnabled,
                    isDriveLocation = state.location == "drive" || state.location.startsWith("drive_id:"),
                    onShare = {
                        haptics.tap()
                        val uris = selectedFileItems.mapNotNull { item ->
                            runCatching {
                                if (item.path.startsWith("content://")) {
                                    android.net.Uri.parse(item.path)
                                } else {
                                    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(item.path))
                                }
                            }.getOrNull()
                        }
                        if (uris.size == 1) {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "*/*"
                                putExtra(Intent.EXTRA_STREAM, uris.first())
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share file"))
                        } else if (uris.size > 1) {
                            val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                                type = "*/*"
                                putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share files"))
                        }
                    },
                    onCopy = {
                        haptics.tap()
                        onAction(AppAction.SetClipboard("copy"))
                    },
                    onCut = {
                        haptics.tap()
                        onAction(AppAction.SetClipboard("cut"))
                    },
                    onPaste = if (state.clipboardPaths.isNotEmpty()) {
                        {
                            haptics.tap()
                            capturedTargetFolderName = state.currentFolderName ?: "Current Folder"
                            onAction(AppAction.PasteClipboard(state.location))
                            onAction(AppAction.ClearSelection)
                        }
                    } else null,
                    onDelete = {
                        haptics.delete()
                        onAction(AppAction.DeleteSelectedFiles)
                    },
                    onMoveToVault = {
                        haptics.tap()
                        onAction(AppAction.MoveSelectedToVault)
                    },
                    onInstallApks = if (showInstallFab) {
                        {
                            haptics.tap()
                            if (selectedApks.size == 1) {
                                showSingleApkInstallPopup = !showSingleApkInstallPopup
                                showBatchApkInstallPopup = false
                            } else {
                                showBatchApkInstallPopup = !showBatchApkInstallPopup
                                showSingleApkInstallPopup = false
                            }
                        }
                    } else null,
                    isSingleApk = selectedApks.size == 1
                )
            }
        }
        
        androidx.compose.animation.AnimatedVisibility(
            visible = state.showFullScreenPlayer,
            enter = androidx.compose.animation.slideInVertically(
                initialOffsetY = { it },
                animationSpec = androidx.compose.animation.core.tween(260, easing = androidx.compose.animation.core.FastOutSlowInEasing)
            ) + androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(200)),
            exit = androidx.compose.animation.slideOutVertically(
                targetOffsetY = { it },
                animationSpec = androidx.compose.animation.core.tween(220, easing = androidx.compose.animation.core.FastOutSlowInEasing)
            ) + androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(180))
        ) {
            FullScreenMusicPlayer(state = state, onAction = onAction)
        }
        
        if (showDeleteConfirm) {
            val isDrive = state.location == "drive"
            val targetFile = fileToDelete
            
            val allAvailableFiles = remember(state.files, state.cleanerData) {
                (state.files + (state.cleanerData?.let { cd ->
                    cd.documents.files + cd.images.files + cd.videos.files + 
                    cd.audio.files + cd.apps.files + cd.archives.files + 
                    cd.downloads.files + cd.large.files + cd.duplicates.files
                } ?: emptyList())).distinctBy { it.id }
            }
            
            val selectedFilesList = remember(state.selectedFiles, allAvailableFiles, targetFile) {
                if (targetFile != null) {
                    listOf(targetFile)
                } else {
                    state.selectedFiles.mapNotNull { id -> allAvailableFiles.find { it.id == id } }
                }
            }
            
            val titleText = when {
                targetFile != null -> "Delete \"${targetFile.name}\"?"
                selectedFilesList.size == 1 -> "Delete \"${selectedFilesList.first().name}\"?"
                state.selectedFiles.size == 1 -> "Delete selected item?"
                state.selectedFiles.size > 1 -> "Delete ${state.selectedFiles.size} items?"
                selectedFilesList.size > 1 -> "Delete ${selectedFilesList.size} items?"
                else -> "Delete selected items?"
            }
            
            val warningText = if (isDrive) {
                "Deleting is irreversible proceed"
            } else if (state.isRecycleBinEnabled) {
                "Files will be moved to Trash."
            } else {
                "This action cannot be undone."
            }

            ExpressiveConfirmationSheet(
                title = titleText,
                subtitle = warningText,
                confirmLabel = stringResource(R.string.delete_action),
                cancelLabel = stringResource(R.string.cancel),
                onConfirm = {
                    haptics.delete()
                    if (targetFile != null) {
                        onAction(AppAction.ClearSelection)
                        onAction(AppAction.ToggleSelection(targetFile.id))
                        onAction(AppAction.DeleteSelectedFiles)
                        fileToDelete = null
                    } else {
                        onAction(AppAction.DeleteSelectedFiles)
                    }
                    showDeleteConfirm = false
                },
                onDismissRequest = { 
                    haptics.tap()
                    showDeleteConfirm = false 
                    fileToDelete = null
                }
            )
        }

        if (showDropboxPopup) {
            if (state.isDropboxAuthenticated) {
                ExpressiveConfirmationSheet(
                    title = "Log out of Dropbox?",
                    subtitle = state.dropboxAccountEmail ?: "Connected account",
                    confirmLabel = stringResource(R.string.logout_action),
                    cancelLabel = stringResource(R.string.cancel),
                    onConfirm = {
                        onAction(AppAction.SetDropboxAuthStatus(false, null))
                        showDropboxPopup = false
                        if (state.location.startsWith("dropbox")) {
                            onAction(AppAction.SetLocation(android.os.Environment.getExternalStorageDirectory().absolutePath))
                        }
                    },
                    onDismissRequest = {
                        showDropboxPopup = false
                    }
                )
            } else {
                CloudLoginBottomSheet(
                    providerName = "Dropbox",
                    providerIcon = Icons.Outlined.Cloud,
                    providerCategory = "videos",
                    registerUrl = "https://dropbox.com/register",
                    recoveryUrl = "https://www.dropbox.com/forgot",
                    onLogin = { email, password ->
                        onAction(AppAction.SetDropboxAuthStatus(true, email))
                        showDropboxPopup = false
                    },
                    onDismissRequest = {
                        showDropboxPopup = false
                    }
                )
            }
        }

        if (showSmbConnections) {
            SmbConnectionsDialog(
                state = state.smbState,
                onAction = onAction,
                onDismiss = { showSmbConnections = false }
            )
        }

        if (showFtpConnections) {
            FtpConnectionsDialog(
                state = state.ftpState,
                onAction = onAction,
                onDismiss = { showFtpConnections = false }
            )
        }

        if (showSftpConnections) {
            SftpConnectionsDialog(
                state = state.sftpState,
                onAction = onAction,
                onDismiss = { showSftpConnections = false }
            )
        }

        if (showWebDavConnections) {
            WebDavConnectionsDialog(
                state = state.webDavState,
                onAction = onAction,
                onDismiss = { showWebDavConnections = false }
            )
        }

        if (showNextcloudConnections) {
            NextcloudConnectionsDialog(
                state = state.webDavState,
                onAction = onAction,
                onDismiss = { showNextcloudConnections = false }
            )
        }

        if (extractTargetFile != null) {
            if (!isExtracting) {
                FolderPickerDialog(
                    onDismiss = { extractTargetFile = null },
                    onFolderSelected = { path ->
                        isExtracting = true
                        onAction(AppAction.ExtractZip(extractTargetFile!!.path, path))
                    },
                    cornerRoundness = state.cornerRoundness
                )
            } else {
                if (state.extractProgress == null) {
                    isExtracting = false
                    extractTargetFile = null
                } else {
                    val colors = ExpressiveTheme.colors
                    GradientAlertDialog(
                        onDismissRequest = {},
                        title = {
                            Text(
                                "Extracting archive",
                                fontFamily = LocalAppFont.current,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.text
                            )
                        },
                        text = {
                            Column {
                                Text(
                                    stringResource(R.string.extracting_file, extractTargetFile!!.name),
                                    fontFamily = LocalAppFont.current,
                                    color = colors.text
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                LinearProgressIndicator(
                                    progress = { state.extractProgress ?: 0f },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                    color = colors.accent,
                                    trackColor = colors.insetCard
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    stringResource(R.string.extraction_progress_percent, ((state.extractProgress ?: 0f) * 100).toInt()),
                                    fontFamily = LocalAppFont.current,
                                    fontSize = 13.sp,
                                    color = colors.muted
                                )
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = { onAction(AppAction.ToggleExtractPause) },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.ink)
                            ) {
                                Text(if (state.isExtractPaused) "Resume" else "Pause", fontFamily = LocalAppFont.current, fontWeight = FontWeight.SemiBold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { onAction(AppAction.CancelExtract) }) {
                                Text(stringResource(R.string.cancel), fontFamily = LocalAppFont.current, color = colors.muted)
                            }
                        },
                        containerColor = colors.container,
                        shape = RoundedCornerShape(28.dp)
                    )
                }
            }
        }

        if (viewingArchive != null) {
            com.ripple.filemanager.ui.ArchiveViewerDialog(
                archiveFile = viewingArchive!!,
                onDismiss = { viewingArchive = null },
                onExtractRequest = {
                    fileForSafExtraction = viewingArchive
                    safExtractLauncher.launch(null)
                    viewingArchive = null
                }
            )
        }
        
        if (showArchiveOptionsFor != null) {
            val file = showArchiveOptionsFor!!
            var isRar by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(file.name.lowercase().endsWith(".rar")) }
            androidx.compose.runtime.LaunchedEffect(file.path) {
                val sourceUri = if (file.path.startsWith("content://")) android.net.Uri.parse(file.path) else android.net.Uri.fromFile(File(file.path))
                isRar = archiveViewModel.detectIsRar(sourceUri)
            }
            com.ripple.filemanager.ui.ArchiveExtractDialog(
                cornerRoundness = state.cornerRoundness,
                archiveName = file.name,
                itemCount = file.size,
                isRar = isRar,
                onExtractHere = {
                    val sourceUri = if (file.path.startsWith("content://")) android.net.Uri.parse(file.path) else android.net.Uri.fromFile(File(file.path))
                    if (file.path.startsWith("content://")) {
                        fileForSafExtraction = file
                        safExtractLauncher.launch(null)
                    } else {
                        val destUri = android.net.Uri.fromFile(File(file.path).parentFile)
                        archiveViewModel.extract(sourceUri, destUri)
                    }
                    showArchiveOptionsFor = null
                },
                onExtractTo = {
                    fileForSafExtraction = file
                    safExtractLauncher.launch(null)
                },
                onViewContents = {
                    viewingArchive = file
                    showArchiveOptionsFor = null
                },
                onDelete = {
                    onAction(AppAction.ClearSelection)
                    onAction(AppAction.ToggleSelection(file.id))
                    onAction(AppAction.DeleteSelectedFiles)
                    showArchiveOptionsFor = null
                },
                onDismiss = { showArchiveOptionsFor = null }
            )
        }

        val progressState = archiveProgress
        if (progressState is com.ripple.filemanager.archive.ArchiveProgress.Complete) {
            androidx.compose.runtime.LaunchedEffect(progressState) {
                kotlinx.coroutines.delay(1500)
                archiveViewModel.resetState()
                onAction(AppAction.Reload)
            }
        } else if (progressState is com.ripple.filemanager.archive.ArchiveProgress.NeedsPassword) {
            com.ripple.filemanager.ui.ArchivePasswordDialog(
                cornerRoundness = state.cornerRoundness,
                archiveName = "Encrypted Archive",
                attemptFailed = progressState.attemptFailed,
                onSubmit = { password -> archiveViewModel.submitPassword(password) },
                onDismiss = { archiveViewModel.cancelExtraction() }
            )
        } else if (progressState is com.ripple.filemanager.archive.ArchiveProgress.Failed) {
            com.ripple.filemanager.ui.ArchiveFailedDialog(
                cornerRoundness = state.cornerRoundness,
                archiveName = "Extraction Error",
                reason = progressState.reason,
                onDismiss = { archiveViewModel.resetState() }
            )
        }
        
        if (state.extractResultPath != null) {
            val colors = ExpressiveTheme.colors
            GradientAlertDialog(
                onDismissRequest = { onAction(AppAction.ClearExtractResult) },
                title = {
                    Text(
                        "Extraction complete",
                        fontFamily = LocalAppFont.current,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.text
                    )
                },
                text = {
                    Text(
                        stringResource(R.string.extract_open_prompt),
                        fontFamily = LocalAppFont.current,
                        color = colors.muted
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val path = state.extractResultPath
                            onAction(AppAction.ClearExtractResult)
                            if (path != null) {
                                onAction(AppAction.SetLocation(path))
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.ink)
                    ) {
                        Text(stringResource(R.string.open_action), fontFamily = LocalAppFont.current, fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { onAction(AppAction.ClearExtractResult) }) {
                        Text(stringResource(R.string.cancel), fontFamily = LocalAppFont.current, color = colors.muted)
                    }
                },
                containerColor = colors.container,
                shape = RoundedCornerShape(28.dp)
            )
        }
        
        if (infoDialogFile != null) {
            val targetFile = infoDialogFile!!
            var showRenameForThisFile by remember { mutableStateOf(false) }
            var renameText by remember { mutableStateOf(targetFile.name) }

            if (showRenameForThisFile) {
                val colors = ExpressiveTheme.colors
                GradientAlertDialog(
                    onDismissRequest = { showRenameForThisFile = false },
                    title = {
                        Text(
                            "Rename",
                            fontFamily = LocalAppFont.current,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.text
                        )
                    },
                    text = {
                        OutlinedTextField(
                            value = renameText,
                            onValueChange = { renameText = it },
                            label = { Text("New name") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.accent,
                                unfocusedBorderColor = colors.line.copy(alpha = 0.5f),
                                focusedTextColor = colors.text,
                                unfocusedTextColor = colors.text,
                                focusedLabelColor = colors.accent,
                                unfocusedLabelColor = colors.muted
                            )
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (renameText.isNotBlank()) {
                                    onAction(AppAction.RenameFile(targetFile.path, renameText.trim()))
                                }
                                showRenameForThisFile = false
                                infoDialogFile = null
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.ink)
                        ) {
                            Text(stringResource(R.string.save_action), fontFamily = LocalAppFont.current, fontWeight = FontWeight.SemiBold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showRenameForThisFile = false }) {
                            Text(stringResource(R.string.cancel), fontFamily = LocalAppFont.current, color = colors.muted)
                        }
                    },
                    containerColor = colors.container,
                    shape = RoundedCornerShape(28.dp)
                )
            }

            FileInfoBottomSheet(
                file = targetFile,
                fileDetails = fileDetails,
                onDismissRequest = { infoDialogFile = null },
                onShare = {
                    haptics.tap()
                    infoDialogFile = null
                    val uri = if (targetFile.path.startsWith("content://")) {
                        android.net.Uri.parse(targetFile.path)
                    } else {
                        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(targetFile.path))
                    }
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "*/*"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share ${targetFile.name}"))
                },
                onRename = {
                    haptics.tap()
                    renameText = targetFile.name
                    showRenameForThisFile = true
                },
                onToggleHide = {
                    haptics.tap()
                    infoDialogFile = null
                    val isUnhide = targetFile.name.startsWith(".")
                    if (!isUnhide && !state.hasSeenHideWarning) {
                        pendingHideFiles = listOf(targetFile)
                        showFirstTimeHideWarning = true
                    } else {
                        onAction(AppAction.ToggleHideFiles(listOf(targetFile)))
                    }
                },
                onDelete = {
                    haptics.tap()
                    fileToDelete = targetFile
                    infoDialogFile = null
                    showDeleteConfirm = true
                }
            )
        }

        if (state.isDownloading) {
            val colors = ExpressiveTheme.colors
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.52f))
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = colors.container,
                    border = BorderStroke(1.dp, colors.line.copy(alpha = colors.lineAlpha))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 32.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        ExpressiveCircularLoader(size = 38.dp, strokeWidth = 3.dp, color = colors.accent)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            stringResource(R.string.downloading_file),
                            fontFamily = LocalAppFont.current,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.text
                        )
                    }
                }
            }
        }

        if (state.incomingNearbyRequest != null) {
            val req = state.incomingNearbyRequest
            com.ripple.filemanager.ui.expressive.IncomingTransferBottomSheet(
                request = req,
                onAccept = {
                    onAction(com.ripple.filemanager.AppAction.NearbyShareAction.AcceptIncoming(req.sessionId))
                },
                onDecline = {
                    onAction(com.ripple.filemanager.AppAction.NearbyShareAction.DeclineIncoming(req.sessionId))
                }
            )
        }

        if (state.receivedFilesPrompt != null) {
            val prompt = state.receivedFilesPrompt
            com.ripple.filemanager.ui.expressive.ReceivedFilesBottomSheet(
                prompt = prompt,
                onOpen = { fileItem ->
                    onAction(com.ripple.filemanager.AppAction.NearbyShareAction.DismissReceivedFilesPrompt)
                    handleFileOpen(fileItem, context, state, focusManager, onAction)
                },
                onOpenFolder = { folderPath ->
                    onAction(com.ripple.filemanager.AppAction.NearbyShareAction.DismissReceivedFilesPrompt)
                    onAction(com.ripple.filemanager.AppAction.NavTabTapped("browse"))
                    onAction(com.ripple.filemanager.AppAction.SetLocation(folderPath, "RippleReceived"))
                },
                onDismiss = {
                    onAction(com.ripple.filemanager.AppAction.NearbyShareAction.DismissReceivedFilesPrompt)
                }
            )
        }

        if (state.incomingSharePrompt != null) {
            val prompt = state.incomingSharePrompt
            com.ripple.filemanager.ui.expressive.SaveToRippleSheet(
                prompt = prompt,
                onSave = { destinationPath ->
                    onAction(com.ripple.filemanager.AppAction.SaveIncomingShare(destinationPath))
                },
                onDismiss = {
                    onAction(com.ripple.filemanager.AppAction.DismissIncomingShare)
                }
            )
        }

        if (showFirstTimeHideWarning) {
            val colors = ExpressiveTheme.colors
            GradientAlertDialog(
                onDismissRequest = {
                    showFirstTimeHideWarning = false
                    pendingHideFiles = emptyList()
                },
                title = {
                    Text(
                        "Hiding files",
                        fontFamily = LocalAppFont.current,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.text
                    )
                },
                text = {
                    Text(
                        "Hiding renames the file so other apps can't see it. You can unhide it anytime from here.",
                        fontFamily = LocalAppFont.current,
                        fontSize = 14.sp,
                        color = colors.muted
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showFirstTimeHideWarning = false
                            onAction(AppAction.SetHasSeenHideWarning(true))
                            if (pendingHideFiles.isNotEmpty()) {
                                onAction(AppAction.ToggleHideFiles(pendingHideFiles))
                                if (state.isSelectionMode) {
                                    onAction(AppAction.ClearSelection)
                                }
                                pendingHideFiles = emptyList()
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.ink)
                    ) {
                        Text("Got it", fontFamily = LocalAppFont.current, fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showFirstTimeHideWarning = false
                            pendingHideFiles = emptyList()
                        }
                    ) {
                        Text(stringResource(R.string.cancel), fontFamily = LocalAppFont.current, color = colors.muted)
                    }
                },
                shape = RoundedCornerShape(28.dp),
                containerColor = colors.container
            )
        }

        if (state.pendingHideConflict != null) {
            val colors = ExpressiveTheme.colors
            val conflict = state.pendingHideConflict!!
            GradientAlertDialog(
                onDismissRequest = {
                    onAction(AppAction.DismissHideConflict)
                },
                title = {
                    Text(
                        "Item already exists",
                        fontFamily = LocalAppFont.current,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.text
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "An item named \"${conflict.targetName}\" already exists in this destination.",
                            fontFamily = LocalAppFont.current,
                            fontSize = 14.sp,
                            color = colors.text
                        )
                        Text(
                            "Would you like to overwrite it, rename to \"${conflict.suggestedName}\", or skip?",
                            fontFamily = LocalAppFont.current,
                            fontSize = 13.sp,
                            color = colors.muted
                        )
                    }
                },
                confirmButton = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                onAction(AppAction.ResolveHideConflict(com.ripple.filemanager.data.core.ConflictResolution.Rename(conflict.suggestedName)))
                            }
                        ) {
                            Text("Rename", fontFamily = LocalAppFont.current, color = colors.accent, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = {
                                onAction(AppAction.ResolveHideConflict(com.ripple.filemanager.data.core.ConflictResolution.Overwrite))
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.ink)
                        ) {
                            Text("Overwrite", fontFamily = LocalAppFont.current, fontWeight = FontWeight.SemiBold)
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            onAction(AppAction.DismissHideConflict)
                        }
                    ) {
                        Text("Skip", fontFamily = LocalAppFont.current, color = colors.muted)
                    }
                },
                shape = RoundedCornerShape(28.dp),
                containerColor = colors.container
            )
        }
    }
}

@Composable
fun Sidebar(
    state: AppState,
    currentLocation: String,
    onLocationSelected: (String) -> Unit,
    cornerRoundness: Float,
    modifier: Modifier = Modifier
) {
    val colors = ExpressiveTheme.colors
    val haptics = com.ripple.filemanager.haptics.LocalHaptics.current
    val totalGb = state.storageTotalGb.coerceAtLeast(1f)
    val usedGb = (totalGb - state.storageFreeGb).coerceIn(0f, totalGb)
    val usedFraction = (usedGb / totalGb).coerceIn(0f, 1f)
    val pct = (usedFraction * 100f).toInt()
    val freeText = String.format(java.util.Locale.US, "%.1f GB free", state.storageFreeGb)
    val usedText = String.format(java.util.Locale.US, "%.1f GB", usedGb)
    val totalText = String.format(java.util.Locale.US, "%.0f GB", totalGb)

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(colors.container)
            .border(1.dp, colors.line.copy(alpha = colors.lineAlpha * 0.7f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 4.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(colors.accent, OrionShapes.Cookie9Shape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.FolderOpen, contentDescription = null, tint = colors.ink, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    stringResource(R.string.app_name_title),
                    fontFamily = LocalAppFont.current,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.text
                )
                Text(
                    stringResource(R.string.app_subtitle),
                    fontFamily = LocalAppFont.current,
                    fontSize = 12.sp,
                    color = colors.muted
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            NavButton("Home", "home", Icons.Default.Home, currentLocation, cornerRoundness) { haptics.tap(); onLocationSelected(it) }
            NavButton("Browse", android.os.Environment.getExternalStorageDirectory().absolutePath, Icons.Default.Folder, currentLocation, cornerRoundness) { haptics.tap(); onLocationSelected(it) }
            NavButton("Send", "send", Icons.Default.SwapHoriz, currentLocation, cornerRoundness) { haptics.tap(); onLocationSelected(it) }
            NavButton("Drive", "drive", Icons.Default.Cloud, currentLocation, cornerRoundness) { haptics.tap(); onLocationSelected(it) }
        }

        Spacer(modifier = Modifier.weight(1f))

        val (sbBg, sbFg) = orionTonal(ExpressiveTokens.OrionBlue)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(sbBg)
                .padding(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    stringResource(R.string.device_storage_label),
                    fontFamily = LocalAppFont.current,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = sbFg
                )
                Text(
                    stringResource(R.string.storage_percentage, pct),
                    fontFamily = LocalAppFont.current,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = sbFg
                )
            }
            LinearProgressIndicator(
                progress = { usedFraction },
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp).height(8.dp).clip(CircleShape),
                color = sbFg,
                trackColor = sbFg.copy(alpha = 0.22f)
            )
            Text(
                "$freeText · $usedText / $totalText",
                fontFamily = LocalAppFont.current,
                fontSize = 12.sp,
                color = sbFg.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun NavButton(label: String, id: String, icon: androidx.compose.ui.graphics.vector.ImageVector, currentId: String, cornerRoundness: Float, onSelect: (String) -> Unit) {
    val colors = ExpressiveTheme.colors
    val active = if (id == "drive") {
        currentId == "drive" || currentId.startsWith("drive_id:") ||
        currentId == "mega" || currentId.startsWith("mega_id:") ||
        currentId == "dropbox" || currentId.startsWith("dropbox_id:")
    } else if (id.startsWith("/")) {
        currentId.startsWith("/")
    } else {
        currentId == id
    }
    val bg = if (active) colors.accent else Color.Transparent
    val fg = if (active) colors.ink else colors.muted
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .orionSpringClick(shape) { onSelect(id) }
            .background(bg, shape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(21.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            label,
            fontFamily = LocalAppFont.current,
            fontSize = 14.5.sp,
            color = fg,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}

@Composable
fun RippleBottomNav(
    currentLocation: String, 
    onLocationSelected: (String) -> Unit, 
    onTabTapped: (String) -> Unit,
    tapCounters: kotlinx.collections.immutable.ImmutableMap<String, Int>,
    cornerRoundness: Float, 
    modifier: Modifier = Modifier
) {
    val haptics = com.ripple.filemanager.haptics.LocalHaptics.current
    val items = listOf(
        Triple("home", androidx.compose.material.icons.Icons.Filled.Home, androidx.compose.material.icons.Icons.Outlined.Home),
        Triple("recent", androidx.compose.material.icons.Icons.Filled.Schedule, androidx.compose.material.icons.Icons.Outlined.Schedule),
        Triple("pinned", androidx.compose.material.icons.Icons.Filled.PushPin, androidx.compose.material.icons.Icons.Outlined.PushPin),
        Triple("drive", androidx.compose.material.icons.Icons.Filled.Cloud, androidx.compose.material.icons.Icons.Outlined.Cloud)
    )
    
    val selectedIndex = items.indexOfFirst { (id, _, _) ->
        if (id == "drive") {
            currentLocation == "drive" || currentLocation.startsWith("drive_id:") ||
            currentLocation == "mega" || currentLocation.startsWith("mega_id:") ||
            currentLocation == "dropbox" || currentLocation.startsWith("dropbox_id:")
        } else if (id == "home") {
            currentLocation == "home" || currentLocation.startsWith(android.os.Environment.getExternalStorageDirectory().absolutePath)
        } else {
            currentLocation == id
        }
    }.coerceAtLeast(0)

    val selectedId = items.getOrNull(selectedIndex)?.first ?: "home"

    BottomNavBar(
        items = items.map { (id, activeIcon, inactiveIcon) ->
            val label = when(id) {
                "home"    -> "Home"
                "recent"  -> "Recent"
                "pinned" -> "Pinned"
                "drive"   -> "Cloud"
                else      -> id
            }
            BottomNavItem(id = id, activeIcon = activeIcon, inactiveIcon = inactiveIcon, label = label)
        },
        selectedId = selectedId,
        tapCounters = tapCounters,
        cornerRoundness = cornerRoundness,
        onSelect = { 
            onTabTapped(it)
            onLocationSelected(it) 
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchRenameDialog(
    initialBaseName: String,
    initialExtension: String,
    selectedFileNames: List<String>,
    cornerRoundness: Float,
    onDismiss: () -> Unit,
    onRename: (String, String, Int, Int, Boolean, String) -> Unit
) {
    val colors = ExpressiveTheme.colors
    val haptics = com.ripple.filemanager.haptics.LocalHaptics.current
    var baseName by remember { mutableStateOf(initialBaseName) }
    var extension by remember { mutableStateOf(initialExtension) }
    var startNumberStr by remember { mutableStateOf("1") }
    var paddingStr by remember { mutableStateOf("0") }
    var isPrefix by remember { mutableStateOf(false) }
    var numberingStyle by remember { mutableStateOf("None") }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(28.dp),
            color = colors.container,
            border = BorderStroke(1.dp, colors.line.copy(alpha = colors.lineAlpha))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Batch rename",
                    fontFamily = LocalAppFont.current,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.text
                )

                // Live Preview Section (Orion segmented cards)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Live preview",
                        fontFamily = LocalAppFont.current,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.muted,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    val pad = paddingStr.toIntOrNull() ?: 0
                    val previewNames = selectedFileNames.take(4)
                    var currentStart = startNumberStr.toIntOrNull() ?: 1

                    previewNames.forEachIndexed { idx, _ ->
                        val numString = currentStart.toString()
                        val paddedNumStr = if (pad > numString.length) {
                            "0".repeat(pad - numString.length) + numString
                        } else {
                            numString
                        }
                        val numberStr = when (numberingStyle) {
                            "None" -> ""
                            "(1)" -> "($paddedNumStr)"
                            "0001" -> paddedNumStr
                            else -> paddedNumStr
                        }
                        val newNameBuilder = StringBuilder()
                        if (numberingStyle != "None" && isPrefix) {
                            newNameBuilder.append(numberStr)
                            if (numberingStyle == "0001") newNameBuilder.append("_") else newNameBuilder.append(" ")
                        }
                        newNameBuilder.append(baseName)
                        if (numberingStyle != "None" && !isPrefix) {
                            if (numberingStyle == "0001") newNameBuilder.append("_") else newNameBuilder.append(" ")
                            newNameBuilder.append(numberStr)
                        }
                        if (extension.isNotEmpty()) {
                            newNameBuilder.append(".").append(extension.removePrefix("."))
                        }
                        val rowShape = orionSegmentedShape(idx, previewNames.size, outerRadius = 16.dp, innerRadius = 5.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(rowShape)
                                .background(colors.card)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = newNameBuilder.toString().trim(),
                                fontFamily = LocalAppFont.current,
                                fontSize = 13.sp,
                                color = colors.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        currentStart++
                    }
                    if (selectedFileNames.size > 4) {
                        Text(
                            text = "+${selectedFileNames.size - 4} more files",
                            fontFamily = LocalAppFont.current,
                            fontSize = 11.5.sp,
                            color = colors.muted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = baseName,
                        onValueChange = { baseName = it },
                        label = { Text(stringResource(R.string.base_name_label)) },
                        modifier = Modifier.weight(2f),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accent,
                            unfocusedBorderColor = colors.line.copy(alpha = 0.5f),
                            focusedTextColor = colors.text,
                            unfocusedTextColor = colors.text
                        )
                    )
                    OutlinedTextField(
                        value = extension,
                        onValueChange = { extension = it },
                        label = { Text(stringResource(R.string.file_type_label)) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accent,
                            unfocusedBorderColor = colors.line.copy(alpha = 0.5f),
                            focusedTextColor = colors.text,
                            unfocusedTextColor = colors.text
                        )
                    )
                }

                Text(
                    stringResource(R.string.numbering_style_label),
                    fontFamily = LocalAppFont.current,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.muted
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    listOf("None", "(1)", "0001").forEach { style ->
                        OrionChoicePill(
                            selected = numberingStyle == style,
                            label = style,
                            onClick = { haptics.tap(); numberingStyle = style }
                        )
                    }
                }

                if (numberingStyle != "None") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = startNumberStr,
                            onValueChange = { startNumberStr = it },
                            label = { Text(stringResource(R.string.starts_from_label)) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.accent,
                                unfocusedBorderColor = colors.line.copy(alpha = 0.5f),
                                focusedTextColor = colors.text,
                                unfocusedTextColor = colors.text
                            )
                        )
                        OutlinedTextField(
                            value = paddingStr,
                            onValueChange = { paddingStr = it },
                            label = { Text(stringResource(R.string.leading_zeros_label)) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.accent,
                                unfocusedBorderColor = colors.line.copy(alpha = 0.5f),
                                focusedTextColor = colors.text,
                                unfocusedTextColor = colors.text
                            )
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OrionChoicePill(
                            selected = isPrefix,
                            label = stringResource(R.string.prefix_label),
                            onClick = { haptics.tap(); isPrefix = true }
                        )
                        OrionChoicePill(
                            selected = !isPrefix,
                            label = stringResource(R.string.suffix_label),
                            onClick = { haptics.tap(); isPrefix = false }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${selectedFileNames.size} selected",
                        fontFamily = LocalAppFont.current,
                        fontSize = 12.sp,
                        color = colors.muted
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onDismiss) {
                            Text(stringResource(R.string.cancel), fontFamily = LocalAppFont.current, color = colors.muted)
                        }
                        Button(
                            onClick = {
                                val pad = paddingStr.toIntOrNull() ?: 0
                                val start = startNumberStr.toIntOrNull() ?: 1
                                onRename(baseName, extension, pad, start, isPrefix, numberingStyle)
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.ink)
                        ) {
                            Text(stringResource(R.string.rename_action), fontFamily = LocalAppFont.current, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun FabMenuItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    cornerRoundness: Float,
    onClick: () -> Unit
) {
    val haptics = com.ripple.filemanager.haptics.LocalHaptics.current
    androidx.compose.material3.Surface(
        shape = getDynamicCornerShape(24f, cornerRoundness),
        color = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHigh,
        onClick = onClick
    ) {
        androidx.compose.foundation.layout.Row(
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
        ) {
            androidx.compose.material3.Text(
                text = label,
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(end = 12.dp)
            )
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.size(40.dp)
                    .background(
                        androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer,
                        getDynamicCornerShape(20f, cornerRoundness)
                    ),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ViewerPreferenceItem(
    label: String,
    currentValue: String,
    cornerRoundness: Float,
    onValueChange: (String) -> Unit
) {
    val haptics = com.ripple.filemanager.haptics.LocalHaptics.current
    var expanded by remember { mutableStateOf(false) }
    Surface(
        shape = getDynamicCornerShape(16f, cornerRoundness),
        color = com.ripple.filemanager.ui.theme.SkylineColors.Surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, com.ripple.filemanager.ui.theme.SkylineColors.Border),
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = com.ripple.filemanager.ui.theme.SkylineColors.TextPrimary)
            androidx.compose.foundation.layout.Box {
                Surface(
                    shape = getDynamicCornerShape(12f, cornerRoundness),
                    color = com.ripple.filemanager.ui.theme.SkylineColors.Surface2,
                    border = androidx.compose.foundation.BorderStroke(1.dp, com.ripple.filemanager.ui.theme.SkylineColors.Border),
                    onClick = { expanded = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(currentValue, style = MaterialTheme.typography.bodyMedium, color = com.ripple.filemanager.ui.theme.SkylineColors.TextPrimary)
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = stringResource(R.string.select_content_desc), tint = com.ripple.filemanager.ui.theme.SkylineColors.TextDim, modifier = Modifier.size(18.dp))
                    }
                }
                androidx.compose.material3.DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(stringResource(R.string.in_app_viewer)) },
                        onClick = { onValueChange("In-app"); expanded = false }
                    )
                    androidx.compose.material3.DropdownMenuItem(
                        text = { Text(stringResource(R.string.device_default_viewer)) },
                        onClick = { onValueChange("Device default"); expanded = false }
                    )
                }
            }
        }
    }
}

fun getMimeTypeForFile(fileName: String): String {
    val ext = fileName.substringAfterLast('.', "").lowercase(java.util.Locale.getDefault())
    return when (ext) {
        "pdf" -> "application/pdf"
        "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        "doc" -> "application/msword"
        "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        "xls" -> "application/vnd.ms-excel"
        "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
        "ppt" -> "application/vnd.ms-powerpoint"
        "ods" -> "application/vnd.oasis.opendocument.spreadsheet"
        "odp" -> "application/vnd.oasis.opendocument.presentation"
        "odt" -> "application/vnd.oasis.opendocument.text"
        "rtf" -> "application/rtf"
        "csv" -> "text/csv"
        "html", "htm" -> "text/html"
        "xml" -> "text/xml"
        "json" -> "application/json"
        "txt", "log", "md", "kt", "java", "py", "js", "ts", "css", "sh", "properties", "conf", "ini" -> "text/plain"
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        "webp" -> "image/webp"
        "gif" -> "image/gif"
        "svg" -> "image/svg+xml"
        "bmp" -> "image/bmp"
        "heic" -> "image/heic"
        "heif" -> "image/heif"
        "mp3" -> "audio/mpeg"
        "wav" -> "audio/wav"
        "ogg" -> "audio/ogg"
        "flac" -> "audio/flac"
        "m4a", "aac" -> "audio/mp4"
        "mp4" -> "video/mp4"
        "mkv" -> "video/x-matroska"
        "webm" -> "video/webm"
        "avi" -> "video/x-msvideo"
        "mov" -> "video/quicktime"
        "zip" -> "application/zip"
        "rar" -> "application/vnd.rar"
        "7z" -> "application/x-7z-compressed"
        "apk" -> "application/vnd.android.package-archive"
        else -> "*/*"
    }
}

fun openFileInExternalApp(context: android.content.Context, file: com.ripple.filemanager.FileItem, defaultMime: String = "*/*", onShowToast: ((String) -> Unit)? = null) {
    try {
        val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", java.io.File(file.path))
        val resolvedMime = getMimeTypeForFile(file.name)
        val mimeType = if (resolvedMime != "*/*") resolvedMime else defaultMime
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = android.content.Intent.createChooser(intent, "Open with").apply {
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    } catch (e: Exception) {
        e.printStackTrace()
        val ext = file.name.substringAfterLast('.', "").uppercase(java.util.Locale.getDefault())
        val msg = "No app found to open $ext file. Please install a compatible office viewer (such as Google Sheets, Microsoft 365, or WPS Office)."
        if (onShowToast != null) {
            onShowToast(msg)
        } else {
            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
fun GradientProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    trackColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surfaceContainerHigh
) {
    val haptics = com.ripple.filemanager.haptics.LocalHaptics.current
    val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "gradient")
    val offsetState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(2000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Restart
        ),
        label = "offset"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val gradientColors = androidx.compose.runtime.remember(primaryColor, tertiaryColor, secondaryColor) {
        listOf(primaryColor, tertiaryColor, secondaryColor, primaryColor)
    }

    androidx.compose.foundation.Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val progressWidth = width * progress
        val strokeW = height
        val offset = offsetState.value

        // Draw track
        drawLine(
            color = trackColor,
            start = androidx.compose.ui.geometry.Offset(0f, height / 2),
            end = androidx.compose.ui.geometry.Offset(width, height / 2),
            strokeWidth = strokeW,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )

        // Draw progress with gradient
        if (progressWidth > 0) {
            val brush = androidx.compose.ui.graphics.Brush.linearGradient(
                colors = gradientColors,
                start = androidx.compose.ui.geometry.Offset(offset, 0f),
                end = androidx.compose.ui.geometry.Offset(offset + 500f, 0f),
                tileMode = androidx.compose.ui.graphics.TileMode.Mirror
            )
            drawLine(
                brush = brush,
                start = androidx.compose.ui.geometry.Offset(0f, height / 2),
                end = androidx.compose.ui.geometry.Offset(progressWidth, height / 2),
                strokeWidth = strokeW,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
    }
}

@Composable
fun StorageCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    titleText: String,
    usedText: String,
    totalText: String,
    freeText: String,
    progress: Float,
    cornerRoundness: Float,
    onClick: () -> Unit
) {
    val haptics = com.ripple.filemanager.haptics.LocalHaptics.current
        BlueprintCard(
            modifier = modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                ),
            heroEmphasis = false,
            cornerRoundness = cornerRoundness
        ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Top mono label (e.g. LOCAL / GDRIVE) and total size
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                com.ripple.filemanager.ui.MonoLabel(
                    text = titleText.uppercase(),
                    color = com.ripple.filemanager.ui.theme.SkylineColors.TextDim,
                    fontSize = 11
                )
                com.ripple.filemanager.ui.MonoLabel(
                    text = totalText,
                    color = com.ripple.filemanager.ui.theme.SkylineColors.TextDim,
                    fontSize = 10
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Fraunces headline (Free space), allowed to wrap
            Text(
                text = freeText,
                style = MaterialTheme.typography.headlineMedium,
                color = com.ripple.filemanager.ui.theme.SkylineColors.TextPrimary
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // Subline: OF x GB · y GB USED
            com.ripple.filemanager.ui.MonoLabel(
                text = "OF $totalText · $usedText",
                color = com.ripple.filemanager.ui.theme.SkylineColors.TextDim,
                fontSize = 10
            )
        }
    }
}

@Composable
fun AuthDialog(
    reason: com.ripple.filemanager.AuthReason?,
    errorMessage: String?,
    isBiometricEnabled: Boolean,
    isDefaultPassword: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (password: String?) -> Unit,
    onShowToast: ((String) -> Unit)? = null
) {
    val colors = ExpressiveTheme.colors
    val context = LocalContext.current
    val activity = remember(context) { context.findFragmentActivity() }
    val prefs = remember { context.getSharedPreferences("sift_prefs", android.content.Context.MODE_PRIVATE) }
    val biometricActive = isBiometricEnabled || prefs.getBoolean("lock_biometric_enabled", false)
    val biometricReady = remember(context) {
        checkBiometricAvailability(context) == BiometricAvailability.READY || canAuthenticateDeviceCredential(context)
    }

    var password by remember { mutableStateOf("") }
    var biometricHint by remember { mutableStateOf<String?>(null) }

    val titleText = if (reason == com.ripple.filemanager.AuthReason.OPEN_VAULT) "Unlock Vault" else "Authenticate"
    val subtitleText = if (reason == com.ripple.filemanager.AuthReason.OPEN_VAULT) {
        "Verify your identity to access Vault"
    } else {
        "Use your fingerprint or lock password"
    }

    fun triggerBiometric() {
        val hostActivity = activity ?: return
        launchBiometricPrompt(
            activity = hostActivity,
            title = titleText,
            subtitle = subtitleText,
            onSuccess = { onConfirm(null) },
            onFallbackToPassword = { msg ->
                if (!msg.isNullOrBlank()) {
                    biometricHint = msg
                    onShowToast?.invoke(msg)
                }
            }
        )
    }

    LaunchedEffect(biometricActive, activity) {
        if (biometricActive && biometricReady && activity != null) {
            triggerBiometric()
        }
    }

    GradientAlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.container,
        shape = RoundedCornerShape(28.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OrionTonalIcon(
                    icon = if (reason == com.ripple.filemanager.AuthReason.OPEN_VAULT) Icons.Outlined.EnhancedEncryption else Icons.Outlined.Lock,
                    accent = if (reason == com.ripple.filemanager.AuthReason.OPEN_VAULT) ExpressiveTokens.OrionIndigo else ExpressiveTokens.OrionAmber,
                    size = 40.dp,
                    shape = OrionShapes.Cookie9Shape
                )
                Column {
                    Text(
                        text = titleText,
                        fontFamily = LocalAppFont.current,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.text
                    )
                    if (isDefaultPassword) {
                        Text(
                            text = "Default password: 0000",
                            fontFamily = LocalAppFont.current,
                            fontSize = 11.5.sp,
                            color = colors.muted
                        )
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.enter_global_password)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accent,
                        unfocusedBorderColor = colors.line.copy(alpha = 0.5f),
                        focusedTextColor = colors.text,
                        unfocusedTextColor = colors.text
                    )
                )
                if (biometricActive && biometricReady && activity != null) {
                    OutlinedButton(
                        onClick = { triggerBiometric() },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, colors.line.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Fingerprint,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Use Fingerprint",
                            fontFamily = LocalAppFont.current,
                            fontWeight = FontWeight.Medium,
                            color = colors.text
                        )
                    }
                }
                if (biometricHint != null) {
                    Text(
                        text = biometricHint!!,
                        fontFamily = LocalAppFont.current,
                        color = colors.muted,
                        fontSize = 12.sp
                    )
                }
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        fontFamily = LocalAppFont.current,
                        color = ExpressiveTokens.OrionRose,
                        fontSize = 13.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (password.isNotEmpty()) {
                        onConfirm(password)
                    }
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.ink)
            ) {
                Text(stringResource(R.string.verify_action), fontFamily = LocalAppFont.current, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), fontFamily = LocalAppFont.current, color = colors.muted)
            }
        }
    )
}

@Composable
fun AppLockOverlay(
    isBiometricEnabled: Boolean,
    isDefaultPassword: Boolean,
    errorMessage: String?,
    onUnlock: (password: String?) -> Unit
) {
    val colors = ExpressiveTheme.colors
    val context = LocalContext.current
    val activity = remember(context) { context.findFragmentActivity() }
    val prefs = remember { context.getSharedPreferences("sift_prefs", android.content.Context.MODE_PRIVATE) }
    val biometricActive = isBiometricEnabled || prefs.getBoolean("lock_biometric_enabled", false)
    val biometricReady = remember(context) {
        checkBiometricAvailability(context) == BiometricAvailability.READY || canAuthenticateDeviceCredential(context)
    }

    var password by remember { mutableStateOf("") }
    var biometricHint by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = true) {}

    fun triggerBiometric() {
        val hostActivity = activity ?: return
        launchBiometricPrompt(
            activity = hostActivity,
            title = "Unlock Filo",
            subtitle = "Verify your identity to continue",
            onSuccess = { onUnlock(null) },
            onFallbackToPassword = { msg ->
                if (!msg.isNullOrBlank()) {
                    biometricHint = msg
                }
            }
        )
    }

    LaunchedEffect(biometricActive, activity) {
        if (biometricActive && biometricReady && activity != null) {
            triggerBiometric()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.bg
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(colors.container)
                    .border(1.dp, colors.line.copy(alpha = colors.lineAlpha), RoundedCornerShape(30.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OrionTonalIcon(
                    icon = Icons.Outlined.Lock,
                    accent = ExpressiveTokens.OrionIndigo,
                    size = 64.dp,
                    shape = OrionShapes.Cookie9Shape
                )

                Text(
                    text = "Filo is locked",
                    fontFamily = LocalAppFont.current,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.text
                )

                Text(
                    text = if (biometricActive && biometricReady) {
                        "Use fingerprint or your lock password to unlock"
                    } else {
                        "Enter your lock password to unlock"
                    },
                    fontFamily = LocalAppFont.current,
                    fontSize = 13.sp,
                    color = colors.muted,
                    textAlign = TextAlign.Center
                )

                if (isDefaultPassword) {
                    Text(
                        text = "Default password is 0000",
                        fontFamily = LocalAppFont.current,
                        fontSize = 12.sp,
                        color = colors.accent
                    )
                }

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.enter_global_password)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.card,
                        unfocusedContainerColor = colors.card,
                        focusedBorderColor = colors.accent,
                        unfocusedBorderColor = colors.line.copy(alpha = colors.lineAlpha),
                        focusedTextColor = colors.text,
                        unfocusedTextColor = colors.text
                    )
                )

                if (biometricHint != null) {
                    Text(
                        text = biometricHint!!,
                        fontFamily = LocalAppFont.current,
                        color = colors.muted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        fontFamily = LocalAppFont.current,
                        color = ExpressiveTokens.OrionRose,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Button(
                    onClick = {
                        if (password.isNotEmpty()) {
                            onUnlock(password)
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.ink),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = "Unlock",
                        fontFamily = LocalAppFont.current,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }

                if (biometricActive && biometricReady && activity != null) {
                    OutlinedButton(
                        onClick = { triggerBiometric() },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, colors.line.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Fingerprint,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Use Fingerprint",
                            fontFamily = LocalAppFont.current,
                            fontWeight = FontWeight.Medium,
                            color = colors.text
                        )
                    }
                }
            }
        }
    }
}

