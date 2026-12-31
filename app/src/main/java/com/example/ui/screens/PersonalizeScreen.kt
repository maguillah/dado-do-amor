package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SurpriseConfig
import com.example.ui.components.CouplePhotoImage
import com.example.ui.components.GoldenActionButton
import com.example.ui.components.SubtleSecondaryButton
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.ErrorSoftRose

@Composable
fun PersonalizeScreen(
    config: SurpriseConfig,
    isSavingPhoto: Boolean,
    onBack: () -> Unit,
    onSave: (SurpriseConfig) -> Unit,
    onPickPhoto: (android.net.Uri) -> Unit,
    onClearPhoto: () -> Unit,
    onRestartGameOnly: () -> Unit,
    onWipeEverything: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var draft by remember { mutableStateOf(config) }

    var showRestartDialog by remember { mutableStateOf(false) }
    var showWipeDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickPhoto(uri)
        }
    }

    val cdBack = stringResource(R.string.cd_back)
    val cdCouple = stringResource(R.string.cd_couple_photo)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Cabeçalho discreto
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("personalize_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = cdBack,
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Área de Personalização",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGoldBright
                )
                Text(
                    text = "Prepare a surpresa antes de entregar",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Aviso de privacidade local
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = ChampagneGoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Tudo fica salvo somente neste celular. Sem servidor, sem login e totalmente gratuito.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                // 1. Nome e Foto do Casal
                EditorSectionCard(title = "Identidade & Foto do Casal") {
                    EditorTextField(
                        label = "Nome dela (como o app vai chamá-la)",
                        value = draft.wifeName,
                        onValueChange = { draft = draft.copy(wifeName = it) },
                        testTag = "edit_wife_name"
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, ChampagneGold.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        CouplePhotoImage(
                            photoPath = config.couplePhotoPath,
                            contentDescription = cdCouple,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (isSavingPhoto) {
                            CircularProgressIndicator(color = ChampagneGoldBright)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    GoldenActionButton(
                        text = "Escolher foto do casal",
                        icon = Icons.Rounded.PhotoLibrary,
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("pick_couple_photo_button")
                    )
                    if (!config.couplePhotoPath.isNullOrBlank()) {
                        TextButton(
                            onClick = onClearPhoto,
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .testTag("clear_couple_photo_button")
                        ) {
                            Text(
                                text = "Usar ilustração padrão",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 2. Declaração final
                EditorSectionCard(title = "Declaração Final") {
                    EditorTextField(
                        label = "Texto que aparece palavra por palavra",
                        value = draft.finalDeclaration,
                        onValueChange = { draft = draft.copy(finalDeclaration = it) },
                        singleLine = false,
                        minLines = 5,
                        testTag = "edit_final_declaration"
                    )
                }

                // 3. Lado 1 — Data em que se conheceram
                EditorSectionCard(title = "Lado 1 — Pergunta da Memória") {
                    EditorTextField(
                        label = "Pergunta",
                        value = draft.side1Question,
                        onValueChange = { draft = draft.copy(side1Question = it) }
                    )
                    EditorTextField(
                        label = "Data verdadeira (resposta certa)",
                        value = draft.side1CorrectDate,
                        onValueChange = { draft = draft.copy(side1CorrectDate = it) },
                        testTag = "edit_side1_correct"
                    )
                    EditorTextField(
                        label = "Data falsa 1",
                        value = draft.side1WrongDate1,
                        onValueChange = { draft = draft.copy(side1WrongDate1 = it) }
                    )
                    EditorTextField(
                        label = "Data falsa 2",
                        value = draft.side1WrongDate2,
                        onValueChange = { draft = draft.copy(side1WrongDate2 = it) }
                    )
                    EditorTextField(
                        label = "Data falsa 3",
                        value = draft.side1WrongDate3,
                        onValueChange = { draft = draft.copy(side1WrongDate3 = it) }
                    )
                    EditorTextField(
                        label = "Dica fofa se errar",
                        value = draft.side1Hint,
                        onValueChange = { draft = draft.copy(side1Hint = it) }
                    )
                    EditorTextField(
                        label = "Frase ao acertar",
                        value = draft.side1SuccessMessage,
                        onValueChange = { draft = draft.copy(side1SuccessMessage = it) }
                    )
                }

                // 4. Lado 2 — Foto certa
                EditorSectionCard(title = "Lado 2 — A Foto Certa") {
                    EditorTextField(
                        label = "Instrução do desafio",
                        value = draft.side2Prompt,
                        onValueChange = { draft = draft.copy(side2Prompt = it) }
                    )
                    EditorTextField(
                        label = "Dica fofa se errar",
                        value = draft.side2Hint,
                        onValueChange = { draft = draft.copy(side2Hint = it) }
                    )
                    EditorTextField(
                        label = "Frase ao encontrar a foto",
                        value = draft.side2SuccessMessage,
                        onValueChange = { draft = draft.copy(side2SuccessMessage = it) }
                    )
                    EditorTextField(
                        label = "Pista para o próximo lado",
                        value = draft.side2NextClue,
                        onValueChange = { draft = draft.copy(side2NextClue = it) }
                    )
                }

                // 5. Lado 3 — Complete a frase
                EditorSectionCard(title = "Lado 3 — O Que Eu Mais Amo") {
                    EditorTextField(
                        label = "Início da frase",
                        value = draft.side3Prompt,
                        onValueChange = { draft = draft.copy(side3Prompt = it) }
                    )
                    EditorTextField(
                        label = "Resposta verdadeira",
                        value = draft.side3CorrectAnswer,
                        onValueChange = { draft = draft.copy(side3CorrectAnswer = it) },
                        singleLine = false,
                        minLines = 2
                    )
                    EditorTextField(
                        label = "Opção engraçada 1",
                        value = draft.side3FunnyOption1,
                        onValueChange = { draft = draft.copy(side3FunnyOption1 = it) }
                    )
                    EditorTextField(
                        label = "Opção engraçada 2",
                        value = draft.side3FunnyOption2,
                        onValueChange = { draft = draft.copy(side3FunnyOption2 = it) }
                    )
                    EditorTextField(
                        label = "Opção engraçada 3",
                        value = draft.side3FunnyOption3,
                        onValueChange = { draft = draft.copy(side3FunnyOption3 = it) }
                    )
                    EditorTextField(
                        label = "Frase ao acertar",
                        value = draft.side3SuccessMessage,
                        onValueChange = { draft = draft.copy(side3SuccessMessage = it) }
                    )
                }

                // 6. Lado 4 — Desafio fora do celular
                EditorSectionCard(title = "Lado 4 — Abraço de Verdade") {
                    EditorTextField(
                        label = "Pedido do dado",
                        value = draft.side4Instruction,
                        onValueChange = { draft = draft.copy(side4Instruction = it) }
                    )
                    EditorTextField(
                        label = "Frase ao confirmar o abraço",
                        value = draft.side4SuccessMessage,
                        onValueChange = { draft = draft.copy(side4SuccessMessage = it) }
                    )
                }

                // 7. Lado 5 — A Pista / Charada
                EditorSectionCard(title = "Lado 5 — A Pista (Charada)") {
                    EditorTextField(
                        label = "Charada sobre um momento de vocês",
                        value = draft.side5Riddle,
                        onValueChange = { draft = draft.copy(side5Riddle = it) },
                        singleLine = false,
                        minLines = 3
                    )
                    EditorTextField(
                        label = "Resposta esperada (ignora acentos/maiúsculas)",
                        value = draft.side5Answer,
                        onValueChange = { draft = draft.copy(side5Answer = it) }
                    )
                    EditorTextField(
                        label = "Dica extra",
                        value = draft.side5Hint,
                        onValueChange = { draft = draft.copy(side5Hint = it) }
                    )
                    EditorTextField(
                        label = "Frase ao acertar a pista",
                        value = draft.side5SuccessMessage,
                        onValueChange = { draft = draft.copy(side5SuccessMessage = it) }
                    )
                }

                // Salvar e ações de controle
                GoldenActionButton(
                    text = "Salvar personalização",
                    icon = Icons.Rounded.Save,
                    onClick = {
                        onSave(draft.copy(couplePhotoPath = config.couplePhotoPath))
                    },
                    modifier = Modifier.testTag("save_customization_button")
                )

                SubtleSecondaryButton(
                    text = "Reiniciar jogo (manter preenchimento)",
                    icon = Icons.Rounded.Replay,
                    onClick = { showRestartDialog = true },
                    modifier = Modifier.testTag("restart_keep_config_button")
                )

                OutlinedButton(
                    onClick = { showWipeDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("wipe_all_button"),
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.dp, ErrorSoftRose.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorSoftRose)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteForever,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Apagar tudo e restaurar padrão",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }

    if (showRestartDialog) {
        AlertDialog(
            onDismissRequest = { showRestartDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Reiniciar do zero?", color = ChampagneGoldBright) },
            text = {
                Text(
                    "O progresso volta para a tela inicial com os 6 lados apagados, mas a foto e todas as suas respostas continuam salvas.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRestartDialog = false
                        onRestartGameOnly()
                    }
                ) {
                    Text("Reiniciar jogo", color = ChampagneGoldBright)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestartDialog = false }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    if (showWipeDialog) {
        AlertDialog(
            onDismissRequest = { showWipeDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Apagar tudo mesmo?", color = ErrorSoftRose) },
            text = {
                Text(
                    "Isso remove a foto do casal salva no aplicativo, apaga todas as mensagens personalizadas e reinicia o jogo do zero.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showWipeDialog = false
                        onWipeEverything()
                    }
                ) {
                    Text("Sim, apagar tudo", color = ErrorSoftRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWipeDialog = false }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun EditorSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = ChampagneGold
            )
            content()
        }
    }
}

@Composable
private fun EditorTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    singleLine: Boolean = true,
    minLines: Int = 1,
    testTag: String? = null
) {
    val mod = if (testTag != null) Modifier.fillMaxWidth().testTag(testTag) else Modifier.fillMaxWidth()
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        minLines = minLines,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ChampagneGold,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
            focusedLabelColor = ChampagneGoldBright,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            cursorColor = ChampagneGoldBright,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = mod
    )
}
