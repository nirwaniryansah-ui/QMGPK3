package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Emergency
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.auth.AuthScreen
import com.example.auth.signOutUser
import com.example.data.K3Defaults
import com.example.data.K3Repository
import com.example.data.UiState
import com.example.ui.screens.ConditionFormSheet
import com.example.ui.screens.ConditionsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DocumentsScreen
import com.example.ui.screens.EmergencyContactsScreen
import com.example.ui.screens.ForwardReportSheet
import com.example.ui.screens.HazardFormSheet
import com.example.ui.screens.HazardsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.util.ReportShareHelper
import com.example.util.SafetyAlertNotifier
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun AppNavigation() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            K3MainShell(
                currentUserId = user.uid,
                userEmail = user.email,
                userDisplayName = user.displayName ?: "Petugas QM-GP"
            )
        }
    }
}

private data class NavDestination(
    val tab: K3Tab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val Destinations = listOf(
    NavDestination(K3Tab.ANALYTICS, Icons.Rounded.Analytics, Icons.Outlined.Analytics, "nav_analytics"),
    NavDestination(K3Tab.HAZARDS, Icons.Rounded.WarningAmber, Icons.Outlined.WarningAmber, "nav_hazards"),
    NavDestination(K3Tab.CONDITIONS, Icons.Rounded.HealthAndSafety, Icons.Outlined.HealthAndSafety, "nav_conditions"),
    NavDestination(K3Tab.DOCUMENTS, Icons.Rounded.Description, Icons.Outlined.Description, "nav_documents"),
    NavDestination(K3Tab.EMERGENCY, Icons.Rounded.Emergency, Icons.Outlined.Emergency, "nav_emergency")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun K3MainShell(
    currentUserId: String,
    userEmail: String?,
    userDisplayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: K3ViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                K3ViewModel(K3Repository(db), currentUserId)
            }
        }
    )

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val overlayScreen by viewModel.overlayScreen.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val hazardsState by viewModel.hazardsState.collectAsStateWithLifecycle()
    val conditionsState by viewModel.conditionsState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val documentsState by viewModel.documentsState.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadAlertCount.collectAsStateWithLifecycle()
    val analytics by viewModel.analyticsState.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val pendingForwardPayload by viewModel.pendingForwardPayload.collectAsStateWithLifecycle()

    var showHazardSheet by remember { mutableStateOf(false) }
    var showConditionSheet by remember { mutableStateOf(false) }
    val seenNotifIds = remember { mutableSetOf<String>() }
    var initializedNotifs by remember { mutableStateOf(false) }

    val profile = (profileState as? UiState.Success)?.data
    val notificationsEnabled = profile?.notificationsEnabled ?: true

    LaunchedEffect(notificationsState, notificationsEnabled) {
        val state = notificationsState
        if (state is UiState.Success) {
            if (!initializedNotifs) {
                seenNotifIds.addAll(state.data.map { it.id })
                initializedNotifs = true
            } else {
                state.data.filter { !it.readFlag && it.id.isNotBlank() && seenNotifIds.add(it.id) }
                    .forEach { fresh ->
                        if (notificationsEnabled) {
                            SafetyAlertNotifier.postAlert(context, fresh)
                        }
                    }
            }
        }
    }

    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeFeedback()
        }
    }

    BackHandler(enabled = overlayScreen != K3OverlayScreen.NONE || selectedTab != K3Tab.ANALYTICS) {
        if (overlayScreen != K3OverlayScreen.NONE) {
            viewModel.closeOverlay()
        } else {
            viewModel.selectTab(K3Tab.ANALYTICS)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        if (overlayScreen != K3OverlayScreen.NONE) {
                            IconButton(
                                onClick = { viewModel.closeOverlay() },
                                modifier = Modifier.testTag("overlay_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back)
                                )
                            }
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (overlayScreen == K3OverlayScreen.NONE) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    shadowElevation = 2.dp,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.pt_ttri_logo),
                                        contentDescription = "Logo PT. TTRI",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(4.dp),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                            }
                            Column {
                                Text(
                                    text = when (overlayScreen) {
                                        K3OverlayScreen.ALERTS -> "Notifikasi Real-Time"
                                        K3OverlayScreen.PROFILE -> "Profil & Divisi"
                                        K3OverlayScreen.NONE -> when (selectedTab) {
                                            K3Tab.ANALYTICS -> "K3 QM-GP"
                                            K3Tab.HAZARDS -> "Identifikasi Bahaya"
                                            K3Tab.CONDITIONS -> "Kondisi Karyawan"
                                            K3Tab.DOCUMENTS -> "Dokumen K3"
                                            K3Tab.EMERGENCY -> "Darurat IMIP"
                                        }
                                    },
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "${K3Defaults.COMPANY} • ${K3Defaults.DEPARTMENT}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.openOverlay(K3OverlayScreen.ALERTS) },
                            modifier = Modifier.testTag("topbar_alert_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadCount > 0) {
                                        Badge {
                                            Text(if (unreadCount > 9) "9+" else "$unreadCount")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = stringResource(R.string.cd_notification_bell)
                                )
                            }
                        }
                        IconButton(
                            onClick = { viewModel.openOverlay(K3OverlayScreen.PROFILE) },
                            modifier = Modifier.testTag("topbar_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Badge,
                                contentDescription = "Profil karyawan"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                if (!useRail && overlayScreen == K3OverlayScreen.NONE) {
                    NavigationBar(
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Destinations.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.label
                                    )
                                },
                                label = { Text(dest.tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && overlayScreen == K3OverlayScreen.NONE) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        Destinations.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.label
                                    )
                                },
                                label = { Text(dest.tab.label) },
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    when (overlayScreen) {
                        K3OverlayScreen.ALERTS -> NotificationsScreen(
                            notificationsState = notificationsState,
                            isAdmin = isAdmin,
                            onMarkRead = { id -> viewModel.markNotificationRead(id) },
                            onMarkAllRead = { list -> viewModel.markAllNotificationsRead(list) },
                            onForwardNotification = { notif ->
                                viewModel.openForwardSheet(ReportShareHelper.notificationPayload(notif))
                            }
                        )
                        K3OverlayScreen.PROFILE -> ProfileScreen(
                            email = userEmail,
                            defaultDisplayName = userDisplayName,
                            isAdmin = isAdmin,
                            profileState = profileState,
                            isSubmitting = isSubmitting,
                            onSaveProfile = { name, nik, pos, notifEnabled, isExisting ->
                                viewModel.saveProfile(name, nik, pos, notifEnabled, isExisting)
                            },
                            onSignOut = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            }
                        )
                        K3OverlayScreen.NONE -> when (selectedTab) {
                            K3Tab.ANALYTICS -> DashboardScreen(
                                analytics = analytics,
                                profileState = profileState,
                                isAdmin = isAdmin,
                                hazardsLoading = hazardsState is UiState.Loading,
                                conditionsLoading = conditionsState is UiState.Loading,
                                unreadAlerts = unreadCount,
                                onQuickAddHazard = { showHazardSheet = true },
                                onQuickAddCondition = { showConditionSheet = true },
                                onOpenAlerts = { viewModel.openOverlay(K3OverlayScreen.ALERTS) },
                                onOpenDocuments = { viewModel.selectTab(K3Tab.DOCUMENTS) },
                                onOpenEmergency = { viewModel.selectTab(K3Tab.EMERGENCY) }
                            )
                            K3Tab.HAZARDS -> HazardsScreen(
                                hazardsState = hazardsState,
                                isAdmin = isAdmin,
                                isSubmitting = isSubmitting,
                                onAddHazard = { showHazardSheet = true },
                                onUpdateStatus = { id, status, control ->
                                    viewModel.updateHazardStatus(id, status, control)
                                },
                                onDeleteHazard = { id -> viewModel.deleteHazard(id) },
                                onForwardHazard = { report ->
                                    viewModel.openForwardSheet(ReportShareHelper.hazardPayload(report))
                                }
                            )
                            K3Tab.CONDITIONS -> ConditionsScreen(
                                conditionsState = conditionsState,
                                isAdmin = isAdmin,
                                isSubmitting = isSubmitting,
                                onAddCondition = { showConditionSheet = true },
                                onUpdateCondition = { id, status, health, action ->
                                    viewModel.updateConditionStatus(id, status, health, action)
                                },
                                onDeleteCondition = { id -> viewModel.deleteCondition(id) },
                                onForwardCondition = { report ->
                                    viewModel.openForwardSheet(ReportShareHelper.conditionPayload(report))
                                }
                            )
                            K3Tab.DOCUMENTS -> DocumentsScreen(
                                documentsState = documentsState,
                                isAdmin = isAdmin,
                                isSubmitting = isSubmitting,
                                onSaveDocument = { existingId, num, title, cat, ver, sum, body, eff, url, done ->
                                    viewModel.saveDocument(
                                        existingDocId = existingId,
                                        docNumber = num,
                                        title = title,
                                        category = cat,
                                        version = ver,
                                        summary = sum,
                                        content = body,
                                        effectiveDate = eff,
                                        referenceUrl = url,
                                        updatedByName = profile?.fullName?.ifBlank { userDisplayName } ?: userDisplayName,
                                        onComplete = done
                                    )
                                },
                                onDeleteDocument = { id -> viewModel.deleteDocument(id) }
                            )
                            K3Tab.EMERGENCY -> EmergencyContactsScreen(
                                onCopiedMessage = { msg -> viewModel.showFeedback(msg) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showHazardSheet) {
        HazardFormSheet(
            defaultLocation = K3Defaults.WORK_LOCATIONS.first(),
            reporterName = profile?.fullName?.ifBlank { userDisplayName } ?: userDisplayName,
            reporterNik = profile?.employeeNik?.ifBlank { "TTRI-QM" } ?: "TTRI-QM",
            isSubmitting = isSubmitting,
            onDismiss = { showHazardSheet = false },
            onSubmit = { loc, spot, cat, title, desc, l, s, control, hasPhoto ->
                viewModel.submitHazard(
                    reporterName = profile?.fullName?.ifBlank { userDisplayName } ?: userDisplayName,
                    reporterNik = profile?.employeeNik?.ifBlank { "TTRI-QM" } ?: "TTRI-QM",
                    locationZone = loc,
                    specificSpot = spot,
                    category = cat,
                    title = title,
                    description = desc,
                    likelihood = l,
                    severity = s,
                    controlMeasure = control,
                    hasPhotoEvidence = hasPhoto,
                    onComplete = { ok -> if (ok) showHazardSheet = false }
                )
            }
        )
    }

    if (showConditionSheet) {
        ConditionFormSheet(
            defaultLocation = K3Defaults.WORK_LOCATIONS.first(),
            defaultName = profile?.fullName?.ifBlank { userDisplayName } ?: userDisplayName,
            defaultNik = profile?.employeeNik ?: "",
            isSubmitting = isSubmitting,
            onDismiss = { showConditionSheet = false },
            onSubmit = { name, nik, loc, shift, health, fatigue, apd, symptoms, action ->
                viewModel.submitCondition(
                    employeeName = name,
                    employeeNik = nik,
                    locationZone = loc,
                    shift = shift,
                    healthStatus = health,
                    fatigueLevel = fatigue,
                    apdCompliant = apd,
                    symptoms = symptoms,
                    actionTaken = action,
                    onComplete = { ok -> if (ok) showConditionSheet = false }
                )
            }
        )
    }

    pendingForwardPayload?.let { payload ->
        ForwardReportSheet(
            payload = payload,
            onDismiss = { viewModel.dismissForwardSheet() },
            onFeedback = { msg -> viewModel.showFeedback(msg) }
        )
    }
}
