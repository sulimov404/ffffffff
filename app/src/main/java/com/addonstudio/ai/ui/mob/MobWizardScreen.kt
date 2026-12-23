package com.addonstudio.ai.ui.mob

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.addonstudio.ai.domain.model.AiSource
import com.addonstudio.ai.preview.VoxelPreviewView
import com.addonstudio.ai.ui.AddonStudioUiState
import com.addonstudio.ai.ui.components.AddonCard
import com.addonstudio.ai.ui.theme.AccentGreen
import com.addonstudio.ai.ui.theme.CardBackground
import com.addonstudio.ai.ui.theme.SecondaryText
import com.addonstudio.ai.ui.theme.WarningAmber

@Composable
fun MobWizardScreen(
    state: AddonStudioUiState,
    onCreatePlan: (String) -> Unit,
    onApply: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var description by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf(state.blueprint == null) }
    val mob = state.blueprint?.mobs?.firstOrNull()
    val secondStep = !editing && mob != null
    val isLocalPlan = state.blueprintSource == AiSource.LOCAL_FALLBACK
    val planColor = if (isLocalPlan) WarningAmber else AccentGreen

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .padding(bottom = if (secondStep) 176.dp else 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (secondStep) {
                    "2 из 2 · Проверьте изменения перед применением плана."
                } else {
                    "1 из 2 · Опишите моба и его поведение."
                },
                textAlign = TextAlign.Center,
                color = SecondaryText,
                modifier = Modifier.fillMaxWidth()
            )

            if (!secondStep) {
                AddonCard {
                    Text(
                        "Опишите форму, цвета и движения моба — нейросеть составит план, а генератор создаст 3D-модель с текстурой и анимациями. " +
                            "Для нечеловеческих мобов (мимик, слизень, паук, дракон, зверь, птица) строится своя анатомия, а не шаблонный гуманоид.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                AddonCard {
                    Text(
                        "Нейросеть: ${state.aiConfig.model} · ${state.aiConfig.endpoint} · " +
                            "${if (state.aiConfig.apiKey.isBlank()) "без ключа" else "свой ключ"} · " +
                            "до ${state.aiConfig.timeoutSeconds} с на задачу · изменить",
                        color = AccentGreen,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= 800) description = it },
                    label = { Text("Описание моба") },
                    placeholder = { Text("Например: Овоа") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 5,
                    shape = RoundedCornerShape(24.dp),
                    supportingText = { Text("${description.length}/800") }
                )
                Text("Попробуйте идею", style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Боевой моб", "Улучшить моба", "Скелет")) { idea ->
                        FilterChip(
                            selected = false,
                            onClick = { description = idea },
                            label = { Text(idea) }
                        )
                    }
                }
                if (state.isArchitecting) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
                Text(
                    "Стандарт · 2 кредита / Про · 5 кредитов",
                    textAlign = TextAlign.Center,
                    color = SecondaryText,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                AddonCard {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    ) {
                        Text(
                            "▶ В игре",
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(16.dp),
                            style = MaterialTheme.typography.titleMedium
                        )
                        VoxelPreviewView(
                            mob = mob,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 32.dp)
                        )
                    }
                }
                Text(
                    if (isLocalPlan) "План готов · локальный планировщик" else "План готов · ответ нейросети",
                    color = planColor,
                    style = MaterialTheme.typography.titleMedium
                )
                HorizontalDivider(color = planColor)
                AddonCard(
                    containerColor = if (isLocalPlan) Color(0xFF3B2416) else CardBackground
                ) {
                    Text(
                        state.architectWarning ?: "План составила нейросеть «${state.aiConfig.model}». " +
                            "Проверьте изменения и нажмите «Применить план». Генератор соберёт по этому плану 3D-модель, текстуру и анимации моба.",
                        color = if (isLocalPlan) WarningAmber else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                PlanDetail("Имя моба", mob!!.name)
                PlanDetail("ID", mob!!.id)
                PlanDetail(
                    "Источник плана",
                    if (isLocalPlan) {
                        "Локальный планировщик (ответ нейросети не использован)"
                    } else {
                        state.architectWarning ?: "Нейросеть «${state.aiConfig.model}» ответила"
                    }
                )
                PlanDetail("Поведение", mob!!.behavior)
                PlanDetail("Здоровье", mob!!.health.toString())
            }
            state.message?.let { message ->
                AddonCard {
                    Text(message, modifier = Modifier.padding(16.dp))
                }
            }
        }

        if (secondStep) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onApply,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentGreen, contentColor = Color.White)
                ) {
                    Text("Применить план")
                }
                OutlinedButton(
                    onClick = {
                        editing = true
                        onEdit()
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("Изменить описание")
                }
            }
        } else {
            Button(
                onClick = { onCreatePlan(description) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(56.dp),
                enabled = description.isNotBlank() && !state.isArchitecting,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentGreen, contentColor = Color.White)
            ) {
                Text("Создать план")
            }
        }
    }
}

@Composable
private fun PlanDetail(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, color = SecondaryText, style = MaterialTheme.typography.bodySmall)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}
