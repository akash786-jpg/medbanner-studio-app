package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.BannerProjectRepository
import com.example.data.local.MedBannerRoomDatabase
import com.example.ui.auth.AuthGateScreen
import com.example.ui.auth.signOut
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.editor.SplitViewEditorScreen
import com.example.ui.gallery.TemplateGalleryScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.BannerStudioViewModel
import com.example.viewmodel.WorkspaceTab
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MedBannerStudioRoot()
            }
        }
    }
}

@Composable
fun MedBannerStudioRoot() {
    // Commit the initial Window / SurfaceSyncGroup frame immediately (<5ms) before
    // initializing Firebase Auth, Firestore, Room, or decoding font/image resources.
    var isSurfaceSynced by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        isSurfaceSynced = true
    }

    if (!isSurfaceSynced) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
    } else {
        MedBannerStudioAppContent()
    }
}

@Composable
fun MedBannerStudioAppContent() {
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null) {
        AuthGateScreen(
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        val uid = user.uid
        // Key composition and ViewModel by uid so signing out or switching accounts
        // tears down and recreates Firestore listeners and local state cleanly.
        key(uid) {
            AuthenticatedMedBannerWorkspace(
                currentUserId = uid,
                userEmail = user.email
            )
        }
    }
}

@Composable
private fun AuthenticatedMedBannerWorkspace(
    currentUserId: String,
    userEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val studioViewModel: BannerStudioViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val firestore = FirebaseFirestore.getInstance(databaseId)
                val dao = MedBannerRoomDatabase.getInstance(app).bannerProjectDao()
                val repository = BannerProjectRepository(
                    db = firestore,
                    dao = dao
                )
                BannerStudioViewModel(
                    repository = repository,
                    currentUserId = currentUserId
                )
            }
        }
    )

    val activeProject by studioViewModel.activeProject.collectAsStateWithLifecycle()
    val activeWorkspaceTab by studioViewModel.activeWorkspaceTab.collectAsStateWithLifecycle()
    val projectInEditor = activeProject

    val handleSignOut: () -> Unit = {
        val credentialManager = CredentialManager.create(context)
        signOut(
            credentialManager = credentialManager,
            scope = scope
        )
    }

    if (projectInEditor != null) {
        SplitViewEditorScreen(
            project = projectInEditor,
            viewModel = studioViewModel
        )
    } else {
        BackHandler(enabled = activeWorkspaceTab == WorkspaceTab.PROJECTS) {
            studioViewModel.selectWorkspaceTab(WorkspaceTab.GALLERY)
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 700.dp

            if (useNavigationRail) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        WorkspaceTab.entries.forEach { tab ->
                            val isSelected = activeWorkspaceTab == tab
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = { studioViewModel.selectWorkspaceTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = when (tab) {
                                            WorkspaceTab.GALLERY -> Icons.Default.GridView
                                            WorkspaceTab.PROJECTS -> Icons.Default.FolderOpen
                                        },
                                        contentDescription = tab.title
                                    )
                                },
                                label = { Text(tab.title) },
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    ) {
                        WorkspaceTabContent(
                            activeTab = activeWorkspaceTab,
                            studioViewModel = studioViewModel,
                            userEmail = userEmail,
                            onSignOutClicked = handleSignOut
                        )
                    }
                }
            } else {
                Scaffold(
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        NavigationBar {
                            WorkspaceTab.entries.forEach { tab ->
                                val isSelected = activeWorkspaceTab == tab
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { studioViewModel.selectWorkspaceTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = when (tab) {
                                                WorkspaceTab.GALLERY -> Icons.Default.GridView
                                                WorkspaceTab.PROJECTS -> Icons.Default.FolderOpen
                                            },
                                            contentDescription = tab.title
                                        )
                                    },
                                    label = { Text(tab.title) },
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    WorkspaceTabContent(
                        activeTab = activeWorkspaceTab,
                        studioViewModel = studioViewModel,
                        userEmail = userEmail,
                        onSignOutClicked = handleSignOut,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkspaceTabContent(
    activeTab: WorkspaceTab,
    studioViewModel: BannerStudioViewModel,
    userEmail: String?,
    onSignOutClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (activeTab) {
        WorkspaceTab.GALLERY -> {
            TemplateGalleryScreen(
                viewModel = studioViewModel,
                userEmail = userEmail,
                onSignOutClicked = onSignOutClicked,
                modifier = modifier
            )
        }
        WorkspaceTab.PROJECTS -> {
            DashboardScreen(
                viewModel = studioViewModel,
                userEmail = userEmail,
                onSignOutClicked = onSignOutClicked,
                onBrowseGallery = { studioViewModel.selectWorkspaceTab(WorkspaceTab.GALLERY) },
                modifier = modifier
            )
        }
    }
}
