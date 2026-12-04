package com.example.catapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.catapp.data.LifeData
import com.example.catapp.data.Pet
import com.example.catapp.ui.components.CatFoodCareArt
import com.example.catapp.ui.components.CatHealthCareArt
import com.example.catapp.ui.components.DynamicSandBoxArt
import com.example.catapp.ui.components.PawIcon
import com.example.catapp.ui.components.PetPicture

private val tabTitles = listOf("Alimentação", "Caixa de Areia", "Saúde")

/** Desenhinho de cada aba: a tigela de ração, a caixa de areia e a cruz da saúde. */
@Composable
private fun TabIcon(index: Int) {
    when (index) {
        0 -> CatFoodCareArt(modifier = Modifier.size(28.dp))
        1 -> DynamicSandBoxArt(fillFraction = 0.6f, modifier = Modifier.size(width = 34.dp, height = 24.dp))
        else -> CatHealthCareArt(modifier = Modifier.size(26.dp))
    }
}

/**
 * Tela "Gerenciar vida do pet": aberta pela tela do pet (ou pela pesquisa da tela inicial). Tem três
 * abas (Alimentação, Caixa de Areia e Saúde); a de Alimentação abre por padrão (ou a aba pedida em
 * [initialTab]) e tocar em outra aba troca o que aparece na tela.
 */
@Composable
fun LifeScreen(
    pet: Pet,
    life: LifeData,
    initialTab: Int,
    onLifeChange: (LifeData) -> Unit,
    onMessage: (String) -> Unit
) {
    var tab by rememberSaveable(pet.id, initialTab) { mutableStateOf(initialTab.coerceIn(0, tabTitles.lastIndex)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Gerenciar vida do pet",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f, fill = false)
            )
            PawIcon(color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PetPicture(pet = pet, modifier = Modifier.size(56.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = pet.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    PawIcon(color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                }
                Text(
                    text = "${pet.sex.label} • ${pet.ageLabel} • ${pet.breed}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        PrimaryTabRow(selectedTabIndex = tab) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = tab == index,
                    onClick = { tab = index },
                    icon = { TabIcon(index) },
                    text = {
                        Text(
                            text = title,
                            maxLines = 1,
                            fontWeight = if (tab == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        when (tab) {
            0 -> FeedingTab(
                petId = pet.id,
                petName = pet.name,
                plans = life.feedingOf(pet.id),
                onChange = { onLifeChange(life.withFeeding(pet.id, it)) },
                onMessage = onMessage
            )

            1 -> LitterTab(
                petId = pet.id,
                petName = pet.name,
                plans = life.litterOf(pet.id),
                onChange = { onLifeChange(life.withLitter(pet.id, it)) },
                onMessage = onMessage
            )

            else -> HealthTab(
                petId = pet.id,
                petName = pet.name,
                consultations = life.consultationsOf(pet.id),
                vaccines = life.vaccinesOf(pet.id),
                onChange = { consultations, vaccines ->
                    onLifeChange(
                        life.withConsultations(pet.id, consultations).withVaccines(pet.id, vaccines)
                    )
                },
                onMessage = onMessage
            )
        }
    }
}
