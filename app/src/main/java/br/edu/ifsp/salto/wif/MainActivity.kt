package br.edu.ifsp.salto.wif

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.ifsp.salto.wif.ui.BottomTab
import br.edu.ifsp.salto.wif.ui.WifDestination
import br.edu.ifsp.salto.wif.ui.WifViewModel
import br.edu.ifsp.salto.wif.ui.components.WifIcons
import br.edu.ifsp.salto.wif.ui.screens.AcademicHistoryScreen
import br.edu.ifsp.salto.wif.ui.screens.LoginScreen
import br.edu.ifsp.salto.wif.ui.screens.NoticeDetailScreen
import br.edu.ifsp.salto.wif.ui.screens.NoticesFeedScreen
import br.edu.ifsp.salto.wif.ui.screens.ProfessorHomeScreen
import br.edu.ifsp.salto.wif.ui.screens.ProfileScreen
import br.edu.ifsp.salto.wif.ui.screens.PublishNoticeScreen
import br.edu.ifsp.salto.wif.ui.screens.TurmaFormScreen
import br.edu.ifsp.salto.wif.ui.screens.TurmasListScreen
import br.edu.ifsp.salto.wif.ui.screens.UserFormScreen
import br.edu.ifsp.salto.wif.ui.screens.UserManagementScreen
import br.edu.ifsp.salto.wif.ui.theme.WifColors
import br.edu.ifsp.salto.wif.ui.theme.WifTheme

class MainActivity : ComponentActivity() {

    private val viewModel: WifViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WifTheme {
                WifAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun WifAppRoot(viewModel: WifViewModel) {
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val notices by viewModel.notices.collectAsStateWithLifecycle()
    val turmas by viewModel.turmas.collectAsStateWithLifecycle()
    val users by viewModel.users.collectAsStateWithLifecycle()
    val grades by viewModel.grades.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val userFormError by viewModel.userFormError.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val isSubScreen = destination is WifDestination.NoticeDetail ||
        destination is WifDestination.PublishNotice ||
        destination is WifDestination.TurmaForm ||
        destination is WifDestination.UserForm

    BackHandler(enabled = isSubScreen) {
        viewModel.navigateBackToMain()
    }

    Scaffold(
        containerColor = WifColors.Background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            val user = currentUser
            val mainDest = destination as? WifDestination.MainTabs
            if (user != null && mainDest != null) {
                val tabs = viewModel.tabsForRole(user.role)
                NavigationBar(
                    containerColor = WifColors.Surface,
                    tonalElevation = 4.dp
                ) {
                    tabs.forEach { tab ->
                        val selected = mainDest.tab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                val icon = when (tab) {
                                    BottomTab.INICIO -> Icons.Default.Home
                                    BottomTab.AVISOS -> WifIcons.Bell
                                    BottomTab.HISTORICO -> WifIcons.Document
                                    BottomTab.TURMAS -> WifIcons.School
                                    BottomTab.USUARIOS -> WifIcons.Group
                                    BottomTab.PERFIL -> Icons.Default.Person
                                }
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    modifier = Modifier.size(21.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = WifColors.IfspGreen,
                                selectedTextColor = WifColors.IfspGreen,
                                indicatorColor = WifColors.IfspGreenSoft,
                                unselectedIconColor = WifColors.TextMuted,
                                unselectedTextColor = WifColors.TextMuted
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val dest = destination) {
                WifDestination.Login -> {
                    LoginScreen(
                        errorMessage = authError,
                        onLoginSubmit = viewModel::login,
                        onClearError = viewModel::clearAuthError
                    )
                }

                is WifDestination.MainTabs -> {
                    val user = currentUser ?: return@Box
                    when (dest.tab) {
                        BottomTab.INICIO -> ProfessorHomeScreen(
                            currentUser = user,
                            notices = notices,
                            turmas = turmas,
                            onPublishNewClick = { viewModel.openPublishNotice(null) },
                            onSeeAllNoticesClick = { viewModel.selectTab(BottomTab.AVISOS) },
                            onNoticeClick = { viewModel.openNoticeDetail(it.id) },
                            onEditNoticeClick = { viewModel.openPublishNotice(it.id) }
                        )

                        BottomTab.AVISOS -> NoticesFeedScreen(
                            currentUser = user,
                            notices = notices,
                            onNoticeClick = { viewModel.openNoticeDetail(it.id) },
                            onCreateNoticeClick = { viewModel.openPublishNotice(null) }
                        )

                        BottomTab.HISTORICO -> AcademicHistoryScreen(
                            currentUser = user,
                            allGrades = grades,
                            onSyncSuap = viewModel::syncWithSuap
                        )

                        BottomTab.TURMAS -> TurmasListScreen(
                            currentUser = user,
                            turmas = turmas,
                            onNewTurmaClick = { viewModel.openTurmaForm(null) },
                            onManageTurmaClick = { viewModel.openTurmaForm(it.id) }
                        )

                        BottomTab.USUARIOS -> UserManagementScreen(
                            currentUser = user,
                            users = users,
                            onNewUserClick = { viewModel.openUserForm(null) },
                            onEditUserClick = { viewModel.openUserForm(it.id) }
                        )

                        BottomTab.PERFIL -> ProfileScreen(
                            currentUser = user,
                            onSyncClick = viewModel::syncWithSuap,
                            onLogoutClick = viewModel::backToLogin
                        )
                    }
                }

                is WifDestination.NoticeDetail -> {
                    val user = currentUser ?: return@Box
                    val notice = notices.firstOrNull { it.id == dest.noticeId }
                    if (notice != null) {
                        NoticeDetailScreen(
                            notice = notice,
                            currentUser = user,
                            onBack = viewModel::navigateBackToMain,
                            onMarkAsRead = viewModel::markNoticeAsRead,
                            onEditNotice = { viewModel.openPublishNotice(it.id) }
                        )
                    } else {
                        viewModel.navigateBackToMain()
                    }
                }

                is WifDestination.PublishNotice -> {
                    val user = currentUser ?: return@Box
                    val editing = dest.editingNoticeId?.let { id -> notices.firstOrNull { it.id == id } }
                    PublishNoticeScreen(
                        currentUser = user,
                        turmas = turmas,
                        editingNotice = editing,
                        onBack = viewModel::navigateBackToMain,
                        onSaveNotice = viewModel::saveNotice,
                        onDeleteNotice = viewModel::deleteNotice
                    )
                }

                is WifDestination.TurmaForm -> {
                    val editing = dest.editingTurmaId?.let { id -> turmas.firstOrNull { it.id == id } }
                    TurmaFormScreen(
                        editingTurma = editing,
                        onBack = viewModel::navigateBackToMain,
                        onSaveTurma = viewModel::saveTurma
                    )
                }

                is WifDestination.UserForm -> {
                    val editing = dest.editingUserId?.let { id -> users.firstOrNull { it.id == id } }
                    UserFormScreen(
                        editingUser = editing,
                        turmas = turmas,
                        errorMessage = userFormError,
                        onBack = viewModel::navigateBackToMain,
                        onSaveUser = viewModel::saveUser
                    )
                }
            }
        }
    }
}
