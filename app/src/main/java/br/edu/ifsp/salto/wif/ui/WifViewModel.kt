package br.edu.ifsp.salto.wif.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import br.edu.ifsp.salto.wif.data.WifRepository
import br.edu.ifsp.salto.wif.domain.model.DisciplineGrade
import br.edu.ifsp.salto.wif.domain.model.Notice
import br.edu.ifsp.salto.wif.domain.model.NoticeStatus
import br.edu.ifsp.salto.wif.domain.model.Turma
import br.edu.ifsp.salto.wif.domain.model.UserRole
import br.edu.ifsp.salto.wif.domain.model.WifUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface WifDestination {
    data object Login : WifDestination
    data class MainTabs(val tab: BottomTab) : WifDestination
    data class NoticeDetail(val noticeId: Long) : WifDestination
    data class PublishNotice(val editingNoticeId: Long? = null) : WifDestination
    data class TurmaForm(val editingTurmaId: Long? = null) : WifDestination
    data class UserForm(val editingUserId: Long? = null) : WifDestination
}

enum class BottomTab(val label: String) {
    INICIO("Início"),
    AVISOS("Avisos"),
    HISTORICO("Histórico"),
    TURMAS("Turmas"),
    USUARIOS("Usuários"),
    PERFIL("Perfil")
}

class WifViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WifRepository(application)

    val turmas: StateFlow<List<Turma>> = repository.turmas
    val users: StateFlow<List<WifUser>> = repository.users
    val notices: StateFlow<List<Notice>> = repository.notices
    val grades: StateFlow<List<DisciplineGrade>> = repository.grades

    private val _currentUser = MutableStateFlow<WifUser?>(null)
    val currentUser: StateFlow<WifUser?> = _currentUser.asStateFlow()

    private val _destination = MutableStateFlow<WifDestination>(WifDestination.Login)
    val destination: StateFlow<WifDestination> = _destination.asStateFlow()

    private val _lastMainTab = MutableStateFlow(BottomTab.AVISOS)

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _userFormError = MutableStateFlow<String?>(null)
    val userFormError: StateFlow<String?> = _userFormError.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun clearAuthError() {
        _authError.value = null
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun login(prontuario: String, password: String) {
        val user = repository.authenticate(prontuario, password)
        if (user == null) {
            _authError.value = "Prontuário ou senha inválidos, ou usuário inativo."
        } else {
            _authError.value = null
            enterSession(user)
        }
    }

    private fun enterSession(user: WifUser) {
        _currentUser.value = user
        val defaultTab = defaultTabFor(user.role)
        _lastMainTab.value = defaultTab
        _destination.value = WifDestination.MainTabs(defaultTab)
    }

    fun backToLogin() {
        _currentUser.value = null
        _destination.value = WifDestination.Login
    }

    fun selectTab(tab: BottomTab) {
        _lastMainTab.value = tab
        _destination.value = WifDestination.MainTabs(tab)
    }

    fun openNoticeDetail(noticeId: Long) {
        _destination.value = WifDestination.NoticeDetail(noticeId)
    }

    fun openPublishNotice(editingNoticeId: Long? = null) {
        _destination.value = WifDestination.PublishNotice(editingNoticeId)
    }

    fun openTurmaForm(editingTurmaId: Long? = null) {
        _destination.value = WifDestination.TurmaForm(editingTurmaId)
    }

    fun openUserForm(editingUserId: Long? = null) {
        _userFormError.value = null
        _destination.value = WifDestination.UserForm(editingUserId)
    }

    fun navigateBackToMain() {
        val user = _currentUser.value
        if (user == null) {
            _destination.value = WifDestination.Login
        } else {
            _destination.value = WifDestination.MainTabs(_lastMainTab.value)
        }
    }

    fun markNoticeAsRead(noticeId: Long) {
        val user = _currentUser.value ?: return
        repository.markNoticeAsRead(noticeId, user.id)
        _toastMessage.value = "Aviso marcado como lido."
    }

    fun saveNotice(notice: Notice) {
        repository.saveNotice(notice)
        _toastMessage.value = if (notice.status == NoticeStatus.RASCUNHO) {
            "Rascunho salvo com sucesso."
        } else {
            "Aviso publicado e sincronizado com o portal web."
        }
        navigateBackToMain()
    }

    fun deleteNotice(noticeId: Long) {
        repository.deleteNotice(noticeId)
        _toastMessage.value = "Comunicado excluído."
        navigateBackToMain()
    }

    fun saveTurma(turma: Turma) {
        repository.saveTurma(turma)
        _toastMessage.value = if (turma.id == 0L) "Turma criada com sucesso." else "Turma atualizada."
        navigateBackToMain()
    }

    fun saveUser(user: WifUser) {
        val result = repository.saveUser(user)
        result.onSuccess {
            _userFormError.value = null
            if (_currentUser.value?.id == user.id) {
                _currentUser.value = user
            }
            _toastMessage.value = if (user.id == 0L) "Usuário cadastrado." else "Dados do usuário atualizados."
            navigateBackToMain()
        }.onFailure { err ->
            _userFormError.value = err.message ?: "Erro ao salvar usuário."
        }
    }

    fun syncWithSuap() {
        repository.refreshAll(_currentUser.value?.id)
        _toastMessage.value = "Dados sincronizados com o SUAP e portal web."
    }

    fun tabsForRole(role: UserRole): List<BottomTab> = when (role) {
        UserRole.ALUNO -> listOf(BottomTab.AVISOS, BottomTab.HISTORICO, BottomTab.PERFIL)
        UserRole.PROFESSOR -> listOf(BottomTab.INICIO, BottomTab.AVISOS, BottomTab.TURMAS, BottomTab.PERFIL)
        UserRole.COORDENADOR -> listOf(BottomTab.TURMAS, BottomTab.AVISOS, BottomTab.PERFIL)
        UserRole.CAE -> listOf(BottomTab.USUARIOS, BottomTab.AVISOS, BottomTab.PERFIL)
    }

    private fun defaultTabFor(role: UserRole): BottomTab = when (role) {
        UserRole.ALUNO -> BottomTab.AVISOS
        UserRole.PROFESSOR -> BottomTab.INICIO
        UserRole.COORDENADOR -> BottomTab.TURMAS
        UserRole.CAE -> BottomTab.USUARIOS
    }
}
