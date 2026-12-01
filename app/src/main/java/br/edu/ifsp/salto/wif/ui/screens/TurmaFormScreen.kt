package br.edu.ifsp.salto.wif.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifsp.salto.wif.domain.model.Turma
import br.edu.ifsp.salto.wif.domain.model.TurmaStatus
import br.edu.ifsp.salto.wif.ui.components.WifDropdownField
import br.edu.ifsp.salto.wif.ui.components.WifIcons
import br.edu.ifsp.salto.wif.ui.components.WifTopBar
import br.edu.ifsp.salto.wif.ui.theme.WifColors

/**
 * Tela 8 do protótipo: Editar / Cadastrar Turma ("GESTÃO ACADÊMICA" / "Manter Turma").
 */
@Composable
fun TurmaFormScreen(
    editingTurma: Turma?,
    onBack: () -> Unit,
    onSaveTurma: (Turma) -> Unit
) {
    val courses = listOf(
        "Análise e Desenvolvimento de Sistemas",
        "Engenharia de Controle e Automação",
        "Técnico em Informática Integrado",
        "Técnico em Automação Industrial"
    )
    val semesters = listOf(
        "1º semestre", "2º semestre", "3º semestre",
        "4º semestre", "5º semestre", "6º semestre"
    )
    val turnos = listOf("Matutino", "Vespertino", "Noturno", "Integral")

    var name by remember(editingTurma) { mutableStateOf(editingTurma?.name ?: "") }
    var course by remember(editingTurma) {
        mutableStateOf(editingTurma?.course ?: courses.first())
    }
    var semestre by remember(editingTurma) {
        mutableStateOf(editingTurma?.semestre ?: "2º semestre")
    }
    var turno by remember(editingTurma) {
        mutableStateOf(editingTurma?.turno ?: "Noturno")
    }
    var anoIngressoText by remember(editingTurma) {
        mutableStateOf((editingTurma?.anoIngresso ?: 2026).toString())
    }
    var studentCountText by remember(editingTurma) {
        mutableStateOf((editingTurma?.studentCount ?: 30).toString())
    }
    var status by remember(editingTurma) {
        mutableStateOf(editingTurma?.status ?: TurmaStatus.ATIVA)
    }
    var formError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WifColors.Background)
    ) {
        WifTopBar(
            subtitleTag = "GESTÃO ACADÊMICA",
            title = if (editingTurma == null) "Nova turma" else "Editar turma",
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
            Column {
                Text(
                    text = editingTurma?.name ?: "Cadastro de turma",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = WifColors.TextPrimary
                )
                Text(
                    text = "Atualize os dados da turma do seu curso.",
                    fontSize = 13.sp,
                    color = WifColors.TextSecondary
                )
            }

            LabeledTextField(
                label = "Nome da turma *",
                value = name,
                onValueChange = {
                    name = it
                    formError = null
                },
                placeholder = "Ex.: ADS 2026"
            )

            WifDropdownField(
                label = "Curso *",
                selectedLabel = course,
                options = courses.map { it to it },
                onOptionSelected = { course = it }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WifDropdownField(
                    label = "Semestre *",
                    selectedLabel = semestre,
                    options = semesters.map { it to it },
                    onOptionSelected = { semestre = it },
                    modifier = Modifier.weight(1f)
                )
                WifDropdownField(
                    label = "Turno *",
                    selectedLabel = turno,
                    options = turnos.map { it to it },
                    onOptionSelected = { turno = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LabeledTextField(
                    label = "Ano de ingresso *",
                    value = anoIngressoText,
                    onValueChange = { anoIngressoText = it.filter(Char::isDigit).take(4) },
                    placeholder = "2026",
                    modifier = Modifier.weight(1f)
                )
                LabeledTextField(
                    label = "Estudantes",
                    value = studentCountText,
                    onValueChange = { studentCountText = it.filter(Char::isDigit).take(3) },
                    placeholder = "35",
                    modifier = Modifier.weight(1f)
                )
            }

            WifDropdownField(
                label = "Situação *",
                selectedLabel = status.label,
                options = TurmaStatus.entries.map { it to it.label },
                onOptionSelected = { status = it }
            )

            Surface(
                color = WifColors.IfspGreenSoft,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, WifColors.IfspGreenBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = WifIcons.Group,
                        contentDescription = null,
                        tint = WifColors.IfspGreen,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${studentCountText.toIntOrNull() ?: 0} estudantes vinculados",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = WifColors.TextPrimary
                        )
                        Text(
                            text = "Vínculos acadêmicos sincronizados com o SUAP.",
                            fontSize = 12.sp,
                            color = WifColors.TextSecondary
                        )
                    }
                }
            }

            if (!formError.isNullOrBlank()) {
                Surface(
                    color = WifColors.DangerBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = formError!!,
                        color = WifColors.DangerText,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    val ano = anoIngressoText.toIntOrNull()
                    val count = studentCountText.toIntOrNull() ?: 0
                    when {
                        name.isBlank() -> formError = "Informe o nome da turma."
                        ano == null || ano < 2000 -> formError = "Informe um ano de ingresso válido."
                        else -> onSaveTurma(
                            Turma(
                                id = editingTurma?.id ?: 0L,
                                name = name.trim(),
                                course = course,
                                semestre = semestre,
                                turno = turno,
                                anoIngresso = ano,
                                status = status,
                                studentCount = count
                            )
                        )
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
                    text = if (editingTurma == null) "Criar turma" else "Salvar alterações",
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
