
package com.example.calendar.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import android.os.Build
import com.example.calendar.R
import com.example.calendar.SecureCalendarApplication
import com.example.calendar.di.AppViewModelFactory
import com.example.calendar.presentation.auth.LocalAuthViewModel
import com.example.calendar.presentation.auth.*
import com.example.calendar.presentation.calendar.CalendarScreen
import com.example.calendar.presentation.calendar.CalendarViewModel
import com.example.calendar.presentation.comparison.*
import com.example.calendar.presentation.editor.EventEditorScreen
import com.example.calendar.presentation.profile.*
import com.example.calendar.presentation.profile.ProfileViewModel
import com.example.calendar.domain.model.LocalAccount
import java.time.LocalDate


enum class AppPage {
    LOGIN,
    REGISTER,
    CALENDAR,
    COMPARISON,
    PROFILE
}

@Composable
fun SecureCalendarApp(
    calendarViewModel: CalendarViewModel = viewModel(
        factory = AppViewModelFactory(LocalContext.current.applicationContext.let { it as SecureCalendarApplication }.container)
    ),
    authViewModel: LocalAuthViewModel = viewModel(
        factory = AppViewModelFactory(LocalContext.current.applicationContext.let { it as SecureCalendarApplication }.container)
    ),
    profileViewModel: ProfileViewModel = viewModel(
        factory = AppViewModelFactory(LocalContext.current.applicationContext.let { it as SecureCalendarApplication }.container)
    ),
    comparisonViewModel: ComparisonViewModel = viewModel(
        factory = AppViewModelFactory(LocalContext.current.applicationContext.let { it as SecureCalendarApplication }.container)
    )
) {
    val application = LocalContext.current.applicationContext as SecureCalendarApplication
    val authOperation by authViewModel.state.collectAsState()
    val profileKeyState by profileViewModel.keyState.collectAsState()
    val profileServerState by profileViewModel.serverState.collectAsState()
    val comparison by comparisonViewModel.state.collectAsState()
    var activeAccount by remember { mutableStateOf<LocalAccount?>(null) }
    var page by remember {
        mutableStateOf(AppPage.LOGIN)
    }

    var loginState by remember {
        mutableStateOf(LoginUiState())
    }

    var registerState by remember {
        mutableStateOf(RegisterUiState())
    }

    var profileState by remember {
        mutableStateOf(ProfileUiState())
    }

    val context = LocalContext.current
    var pendingServerConnect by remember { mutableStateOf<(() -> Unit)?>(null) }
    val networkPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val action = pendingServerConnect
        pendingServerConnect = null
        if (granted) action?.invoke()
        else profileState = profileState.copy(serverAuthError = context.getString(R.string.server_network_permission_denied))
    }
    DisposableEffect(Unit) { onDispose { pendingServerConnect = null } }

    val events by calendarViewModel.events.collectAsState()
    val editor = calendarViewModel.editorState

    LaunchedEffect(authOperation.account) {
        authOperation.account?.let { account ->
            activeAccount = account
            profileViewModel.selectAccount(account.id, account.serverRegistrationStatus)
            comparisonViewModel.selectAccount(account.id)
            profileState = ProfileUiState(
                username = account.displayName,
                login = account.username,
                serverRegistrationStatus = account.serverRegistrationStatus.name,
                serverBaseUrl = application.container.serverEndpointSettings.current(),
                serverConfigured = true
            )
            loginState = LoginUiState()
            registerState = RegisterUiState()
            page = AppPage.CALENDAR
            authViewModel.consumeResult()
        }
    }

    BackHandler(enabled = page == AppPage.CALENDAR || page == AppPage.COMPARISON || page == AppPage.PROFILE || editor != null) {
        if (editor != null) calendarViewModel.closeEditor() else page = AppPage.CALENDAR
    }

    val showTabs = editor == null &&
            page in listOf(
        AppPage.CALENDAR,
        AppPage.COMPARISON,
        AppPage.PROFILE
    )

    Scaffold(
        bottomBar = {
            if (showTabs) {
                NavigationBar {
                    NavigationBarItem(
                        selected = page == AppPage.CALENDAR,
                        onClick = { page = AppPage.CALENDAR },
                        icon = {
                            Icon(
                                Icons.Default.CalendarMonth,
                                contentDescription = null
                            )
                        },
                        label = { Text(context.getString(R.string.calendar_title)) }
                    )

                    NavigationBarItem(
                        selected = page == AppPage.COMPARISON,
                        onClick = { page = AppPage.COMPARISON },
                        icon = {
                            Icon(
                                Icons.Default.CompareArrows,
                                contentDescription = null
                            )
                        },
                        label = { Text(context.getString(R.string.comparison_title)) }
                    )

                    NavigationBarItem(
                        selected = page == AppPage.PROFILE,
                        onClick = { page = AppPage.PROFILE },
                        icon = {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null
                            )
                        },
                        label = { Text(context.getString(R.string.profile_title)) }
                    )
                }
            }
        }
    ) { insets ->
        val modifier = Modifier.padding(insets)


        val editor = calendarViewModel.editorState

        if (editor != null) {
            EventEditorScreen(
                uiState = editor,
                onTitleChange = calendarViewModel::changeTitle,
                onStartDateChange = calendarViewModel::changeStartDate,
                onStartTimeChange = calendarViewModel::changeStartTime,
                onEndDateChange = calendarViewModel::changeEndDate,
                onEndTimeChange = calendarViewModel::changeEndTime,
                onPublicChange = calendarViewModel::changePublic,
                onSaveClick = calendarViewModel::saveEditor,
                onDeleteClick = calendarViewModel::deleteEditor,
                onBackClick = calendarViewModel::closeEditor,
                modifier = modifier
            )
    } else {
            when (page) {
                AppPage.LOGIN -> {
                    LoginScreen(
                        state = loginState.copy(isLoading = authOperation.isLoading, errorRes = authOperation.errorRes ?: loginState.errorRes),
                        onLoginChange = {
                            loginState = loginState.copy(
                                login = it,
                                loginError = null,
                                error = null
                            )
                        },
                        onPasswordChange = {
                            loginState = loginState.copy(
                                password = it,
                                passwordError = null,
                                error = null
                            )
                        },
                        onLoginClick = {
                            val loginError =
                                if (loginState.login.isBlank()) {
                                    context.getString(R.string.auth_required_login)
                                } else null

                            val passwordError =
                                if (loginState.password.isBlank()) {
                                    context.getString(R.string.auth_required_password)
                                } else null

                            loginState = loginState.copy(
                                loginError = loginError,
                                passwordError = passwordError
                            )

                            if (loginError == null && passwordError == null) {
                                authViewModel.login(loginState.login, loginState.password)
                                loginState = loginState.copy(password = "", isLoading = true, error = null)
                            }
                        },
                        onRegisterClick = {
                            page = AppPage.REGISTER
                        },
                        modifier = modifier
                    )
                }

                AppPage.REGISTER -> {
                    RegisterScreen(
                        state = registerState.copy(isLoading = authOperation.isLoading, errorRes = authOperation.errorRes ?: registerState.errorRes),
                        onUsernameChange = {
                            registerState = registerState.copy(
                                username = it,
                                usernameError = null
                            )
                        },
                        onLoginChange = {
                            registerState = registerState.copy(
                                login = it,
                                loginError = null
                            )
                        },
                        onPasswordChange = {
                            registerState = registerState.copy(
                                password = it,
                                passwordError = null
                            )
                        },
                        onConfirmPasswordChange = {
                            registerState = registerState.copy(
                                confirmPassword = it,
                                confirmPasswordError = null
                            )
                        },
                        onRegisterClick = {
                            val nameError =
                                if (registerState.username.isBlank()) {
                                    context.getString(R.string.auth_required_name)
                                } else null

                            val loginError =
                                if (registerState.login.isBlank()) {
                                    context.getString(R.string.auth_required_login)
                                } else null

                            val passwordError =
                                if (registerState.password.isBlank()) {
                                    context.getString(R.string.auth_required_password)
                                } else null

                            val confirmError = when {
                                registerState.confirmPassword.isBlank() ->
                                    context.getString(R.string.auth_confirm_password)

                                registerState.password !=
                                        registerState.confirmPassword ->
                                    context.getString(R.string.auth_passwords_mismatch)

                                else -> null
                            }

                            registerState = registerState.copy(
                                usernameError = nameError,
                                loginError = loginError,
                                passwordError = passwordError,
                                confirmPasswordError = confirmError
                            )

                            if (listOf(
                                    nameError,
                                    loginError,
                                    passwordError,
                                    confirmError
                                ).all { it == null }) {
                                authViewModel.register(registerState.username, registerState.login, registerState.password)
                                registerState = registerState.copy(password = "", confirmPassword = "", isLoading = true, error = null)
                            }
                        },
                        onLoginClick = {
                            page = AppPage.LOGIN
                        },
                        modifier = modifier
                    )
                }

                AppPage.CALENDAR -> {
                    CalendarScreen(
                        displayedMonth = calendarViewModel.displayedMonth,
                        selectedDate = calendarViewModel.selectedDate,
                        events = events,
                        onDateSelected = calendarViewModel::selectDate,
                        onPreviousMonth = calendarViewModel::previousMonth,
                        onNextMonth = calendarViewModel::nextMonth,
                        onTodayClick = calendarViewModel::goToday,
                        onEventClick = calendarViewModel::openEditEditor,
                        onAddEventClick = calendarViewModel::openCreateEditor,
                        modifier = modifier
                    )
                }

                AppPage.COMPARISON -> {
                    ComparisonScreen(
                        state = comparison,
                        events = events,
                        onUserSelected = {
                            comparisonViewModel.selectUser(it)
                        },
                        onPeriodStartChanged = {
                            comparisonViewModel.setPeriodStart(it)
                        },
                        onPeriodEndChanged = {
                            comparisonViewModel.setPeriodEnd(it)
                        },
                        onSearchClick = comparisonViewModel::searchUsers,
                        onRequestClick = comparisonViewModel::requestComparison,
                        onCancelRequest = comparisonViewModel::cancelRequest,
                        onAcceptRequest = comparisonViewModel::acceptRequest,
                        onRejectRequest = comparisonViewModel::rejectRequest,
                        onRetryClick = comparisonViewModel::retry,
                        modifier = modifier
                    )
                }

                AppPage.PROFILE -> {
                    ProfileScreen(
                        state = profileState.copy(
                            isConnected = profileServerState.connected,
                            serverRegistrationStatus = profileServerState.registrationStatus.name,
                            serverAuthenticated = profileServerState.authenticated,
                            publicKeyFingerprint = profileKeyState.fingerprint ?: profileState.publicKeyFingerprint,
                            isCreatingKey = profileKeyState.isCreating,
                            keyError = profileKeyState.error,
                            isServerAuthLoading = profileServerState.isLoading,
                            serverAuthError = profileState.serverAuthError ?: profileServerState.error,
                            serverBaseUrl = profileServerState.serverBaseUrl
                        ),
                        onShowQrClick = {},
                        onConnectClick = { password ->
                            profileState = profileState.copy(serverAuthError = null)
                            val account = activeAccount
                            if (account == null) {
                                android.util.Log.e("SecureCalendar.Profile", "Server connect callback has no active local account; password omitted")
                                profileState = profileState.copy(serverAuthError = context.getString(R.string.profile_local_session_missing))
                            } else {
                                val connect = {
                                    profileViewModel.connectToServer(
                                        ownerId = account.id, username = account.username,
                                        displayName = account.displayName, password = password
                                    )
                                }
                                if (Build.VERSION.SDK_INT >= 37 &&
                                    application.container.serverEndpointSettings.requiresLocalNetworkPermission() &&
                                    ContextCompat.checkSelfPermission(context, "android.permission.ACCESS_LOCAL_NETWORK") != PackageManager.PERMISSION_GRANTED) {
                                    pendingServerConnect = connect
                                    networkPermission.launch("android.permission.ACCESS_LOCAL_NETWORK")
                                } else connect()
                            }
                        },
                        onCreateKeyClick = profileViewModel::createKey,
                        onServerAddressSave = profileViewModel::updateServerAddress,
                        onLogoutClick = {
                            pendingServerConnect = null
                            activeAccount = null
                            application.container.sessionRepository.clearSession()
                            comparisonViewModel.selectAccount(null)
                            loginState = LoginUiState()
                            registerState = RegisterUiState()
                            profileState = ProfileUiState()
                            profileViewModel.clearAccount()
                            calendarViewModel.closeEditor()
                            page = AppPage.LOGIN
                        },
                        modifier = modifier
                    )
                }
            }
        }
    }

}
