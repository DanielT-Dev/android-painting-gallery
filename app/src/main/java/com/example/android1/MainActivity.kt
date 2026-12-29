
package com.example.android1
import kotlinx.coroutines.flow.distinctUntilChanged
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.android1.api.ApiClient
import com.example.android1.api.PaintingRepository
import com.example.android1.api.TokenManager
import com.example.android1.data.PaintingDatabase
import com.example.android1.model.Painting
import com.example.android1.ui.ItemEditScreen
import com.example.android1.ui.ItemListScreen
import com.example.android1.ui.LoginScreen
import kotlinx.coroutines.launch
import com.example.android1.worker.PaintingSyncScheduler
import com.example.android1.data.NetworkMonitor
import androidx.compose.runtime.collectAsState
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.android1.ui.AddItemScreen
import com.example.android1.ui.SensorScreen
import com.example.android1.ui.MapScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                PaintingApp()
            }
        }
    }
}

@Composable
fun PaintingApp() {
    val context = LocalContext.current.applicationContext
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    val tokenManager = remember {
        TokenManager(context)
    }

    val database = remember {
        PaintingDatabase.getDatabase(context)
    }

    val repository = remember {
        PaintingRepository(
            ApiClient.create(context),
            tokenManager,
            database.paintingDao()
        )
    }

    val paintings = remember {
        mutableStateListOf<Painting>()
    }

    var addLoading by remember { mutableStateOf(false) }
    var addError by remember { mutableStateOf<String?>(null) }

    var loginLoading by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf<String?>(null) }

    var listLoading by remember { mutableStateOf(false) }
    var listError by remember { mutableStateOf<String?>(null) }

    var editLoading by remember { mutableStateOf(false) }
    var editError by remember { mutableStateOf<String?>(null) }

    var startDestination by remember {
        mutableStateOf<String?>(null)
    }

    val networkMonitor = remember {
        NetworkMonitor(context)
    }

    val isOnline by networkMonitor.isOnline.collectAsState(
        initial = false
    )
    LaunchedEffect(networkMonitor) {
        var previousState: Boolean? = null

        networkMonitor.isOnline
            .distinctUntilChanged()
            .collect { online ->
                if (previousState == false && online) {
                    com.example.android1.worker.SyncNotification.show(context)
                }

                previousState = online
            }
    }

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { }

    LaunchedEffect(Unit) {
        val authenticated = tokenManager.getToken() != null

        if (authenticated) {
            PaintingSyncScheduler.schedule(context)
        }

        startDestination = if (authenticated) "items" else "login"
    }

    fun refreshPaintings() {
        scope.launch {
            listLoading = true
            listError = null

            try {
                val result = repository.getPaintings()

                paintings.clear()
                paintings.addAll(result)
            } catch (e: Exception) {
                listError = e.localizedMessage
                    ?: "Failed to load paintings."
            } finally {
                listLoading = false
            }
        }
    }

    if (startDestination != null) {
        NavHost(
            navController = navController,
            startDestination = startDestination!!
        ) {

            composable("add_item") {
                AddItemScreen(
                    onSave = { newPainting ->
                        scope.launch {
                            addLoading = true
                            addError = null

                            try {
                                val createdPainting =
                                    repository.createPainting(newPainting)

                                paintings.add(createdPainting)

                                navController.popBackStack()
                            } catch (e: Exception) {
                                addError = e.localizedMessage
                                    ?: "Failed to add painting."
                            } finally {
                                addLoading = false
                            }
                        }
                    },
                    onCancel = {
                        navController.popBackStack()
                    },
                    isSaving = addLoading,
                    error = addError
                )
            }
            composable("login") {
                LoginScreen(
                    onLogin = { username, password ->
                        scope.launch {
                            loginLoading = true
                            loginError = null

                            try {
                                repository.login(username, password)
                                PaintingSyncScheduler.schedule(context)

                                if (
                                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    notificationPermissionLauncher.launch(
                                        Manifest.permission.POST_NOTIFICATIONS
                                    )
                                }

                                navController.navigate("items") {
                                    popUpTo("login") {
                                        inclusive = true
                                    }
                                }
                            } catch (e: Exception) {
                                loginError = e.localizedMessage
                                    ?: "Login failed."
                            } finally {
                                loginLoading = false
                            }
                        }
                    },
                    isLoading = loginLoading,
                    error = loginError
                )
            }

            composable("items") {
                LaunchedEffect(Unit) {
                    refreshPaintings()
                }

                ItemListScreen(
                    onAdd = {
                        addError = null
                        navController.navigate("add_item")
                    },
                    items = paintings,
                    onEdit = { painting ->
                        painting.id?.let { id ->
                            editError = null
                            navController.navigate("item/$id")
                        }
                    },
                    onRefresh = {
                        refreshPaintings()
                    },
                    isLoading = listLoading,
                    isOnline = isOnline,
                    error = listError,
                    onLogout = {
                        scope.launch {
                            try {
                                repository.logout()

                                paintings.clear()
                                listError = null

                                navController.navigate("login") {
                                    popUpTo("items") {
                                        inclusive = true
                                    }
                                }
                            } catch (e: Exception) {
                                android.util.Log.e(
                                    "PaintingApp",
                                    "Logout failed",
                                    e
                                )

                                listError = "Logout failed: ${e.localizedMessage}"
                            }
                        }
                    },
                    onSensors = {
                        navController.navigate("sensors")
                    },
                    onMap = {
                        navController.navigate("map")
                    },
                )
            }

            composable("sensors") {
                SensorScreen(
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable("map") {
                MapScreen(
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = "item/{itemId}",
                arguments = listOf(
                    navArgument("itemId") {
                        type = NavType.LongType
                    }
                )
            ) { entry ->

                val itemId = entry.arguments?.getLong("itemId")

                val painting = paintings.find {
                    it.id == itemId
                }

                if (painting != null) {
                    ItemEditScreen(
                        item = painting,
                        onSave = { updatedPainting ->
                            scope.launch {
                                editLoading = true
                                editError = null

                                try {
                                    val savedPainting =
                                        repository.updatePainting(updatedPainting)

                                    val index = paintings.indexOfFirst {
                                        it.id == savedPainting.id
                                    }

                                    if (index != -1) {
                                        paintings[index] = savedPainting
                                    }

                                    navController.popBackStack()
                                } catch (e: Exception) {
                                    editError = e.localizedMessage
                                        ?: "Failed to save painting."
                                } finally {
                                    editLoading = false
                                }
                            }
                        },
                        onCancel = {
                            navController.popBackStack()
                        },
                        isSaving = editLoading,
                        error = editError
                    )
                }
            }
        }
    }
}
