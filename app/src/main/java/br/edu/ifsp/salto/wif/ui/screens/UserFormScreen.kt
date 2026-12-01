package br.edu.ifsp.salto.wif.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifsp.salto.wif.domain.java.SuapCredentialsValidator
import br.edu.ifsp.salto.wif.domain.model.Turma
import br.edu.ifsp.salto.wif.domain.model.UserRole
import br.edu.ifsp.salto.wif.domain.model.UserStatus
import br.edu.ifsp.salto.wif.domain.model.WifUser
import br.edu.ifsp.salto.wif.ui.components.LgpdNoticeBanner
import br.edu.ifsp.salto.wif.ui.components.WifDropdownField
import br.edu.ifsp.salto.wif.ui.components.WifTopBar
import br.edu.ifsp.salto.wif.ui.theme.WifColors

/**
 * Formulário de cadastro e edição de usuários pela Equipe CAE (Manter Usuários).
 */
@Composable
fun UserFormScreen(
    editingUser: WifUser?,
    turmas: List<Turma>,
    errorMessage: String?,
    onBack: () -> Unit,
    onSaveUser: (WifUser) -> Unit
) {
    var name by remember(editingUser) { mutableStateOf(editingUser?.name ?: "") }
    var prontuario by remember(editingUser) { mutableStateOf(editingUser?.prontuario ?: "") }
    var role by remember(editingUser) { mutableStateOf(editingUser?.role ?: UserRole.ALUNO) }
    var email by remember(editingUser) { mutableStateOf(editingUser?.email ?: "") }
    var password by remember(editingUser) { mutableStateOf(editingUser?.password ?: "ifsp2026") }
    var selectedTurma by remember(editingUser, turmas) {
        val initial = editingUser?.turmaId?.let { id -> turmas.firstOrNull { it.id == id } }
            ?: turmas.firstOrNull()
        mutableStateOf(initial)
    }
    var status by remember(editingUser) { mutableStateOf(editingUser?.status ?: UserStatus.ATIVO) }
    var localError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WifColors.Background)
    ) {
        WifTopBar(
            subtitleTag = "EQUIPE CAE • CONTROLE DE ACESSO",
            title = if (editingUser == null) "Cadastrar usuário" else "Editar usuário",
            showBack = true,
            onBackClick = onBack,
            showBell = false
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LabeledTextField(
                label = "Nome completo *",
                value = name,
                onValueChange = {
                    name = it
                    localError = null
                },
                placeholder = "Ex.: Mariana Oliveira"
            )

            LabeledTextField(
                label = "Prontuário SUAP *",
                value = prontuario,
                onValueChange = { raw ->
                    prontuario = raw.uppercase()
                    localError = null
                    if (editingUser == null && SuapCredentialsValidator.isValidProntuario(raw)) {
                        email = SuapCredentialsValidator.buildInstitutionalEmail(
                            raw,
                            role == UserRole.ALUNO
                        )
                    }
                },
                placeholder = "Ex.: SL3012456"
            )

            WifDropdownField(
                label = "Perfil de acesso *",
                selectedLabel = role.displayName,
                options = UserRole.entries.map { it to it.displayName },
                onOptionSelected = { newRole ->
                    role = newRole
                    if (editingUser == null && SuapCredentialsValidator.isValidProntuario(prontuario)) {
                        email = SuapCredentialsValidator.buildInstitutionalEmail(
                            prontuario,
                            newRole == UserRole.ALUNO
                        )
                    }
                }
            )

            if (role == UserRole.ALUNO && turmas.isNotEmpty()) {
                WifDropdownField(
                    label = "Turma vinculada",
                    selectedLabel = selectedTurma?.displayAudience ?: "Selecionar turma",
                    options = turmas.map { it to it.displayAudience },
                    onOptionSelected = { selectedTurma = it }
                )
            }

            LabeledTextField(
                label = "E-mail institucional *",
                value = email,
                onValueChange = {
                    email = it
                    localError = null
                },
                placeholder = "usuario@ifsp.edu.br"
            )

            LabeledTextField(
                label = "Senha de acesso *",
                value = password,
                onValueChange = {
                    password = it
                    localError = null
                },
                placeholder = "Mínimo 4 caracteres"
            )

            WifDropdownField(
                label = "Situação *",
                selectedLabel = status.label,
                options = UserStatus.entries.map { it to it.label },
                onOptionSelected = { status = it }
            )

            LgpdNoticeBanner(
                text = "Os dados cadastrados seguem a Política de Privacidade e a LGPD (Lei nº 13.709/2018)."
            )

            val displayError = localError ?: errorMessage
            if (!displayError.isNullOrBlank()) {
                Surface(
                    color = WifColors.DangerBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = displayError,
                        color = WifColors.DangerText,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    when {
                        name.isBlank() -> localError = "Informe o nome completo."
                        !SuapCredentialsValidator.isValidProntuario(prontuario) -> {
                            localError = "Informe um prontuário válido (ex.: SL3012456)."
                        }
                        email.isBlank() -> localError = "Informe o e-mail institucional."
                        !SuapCredentialsValidator.isValidPassword(password) -> {
                            localError = "A senha deve ter ao menos 4 caracteres."
                        }
                        else -> {
                            val turma = if (role == UserRole.ALUNO) selectedTurma else null
                            onSaveUser(
                                WifUser(
                                    id = editingUser?.id ?: 0L,
                                    name = name.trim(),
                                    prontuario = SuapCredentialsValidator.normalizeProntuario(prontuario),
                                    email = email.trim(),
                                    password = password,
                                    role = role,
                                    course = turma?.course ?: "Análise e Desenvolvimento de Sistemas",
                                    turmaId = turma?.id,
                                    turmaName = turma?.name,
                                    ingressoAno = turma?.anoIngresso,
                                    turno = turma?.turno,
                                    status = status
                                )
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = WifColors.IfspGreen,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = if (editingUser == null) "Cadastrar usuário" else "Salvar alterações",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = onBack,
                border = BorderStroke(1.dp, WifColors.CardBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Cancelar",
                    color = WifColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
