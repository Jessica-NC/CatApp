package com.example.catapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catapp.data.LifeData
import com.example.catapp.data.LifeTab
import com.example.catapp.data.Pet
import com.example.catapp.ui.components.CatFaceBadge
import com.example.catapp.ui.components.FeedingOverview
import com.example.catapp.ui.components.HealthOverview
import com.example.catapp.ui.components.LitterOverview
import com.example.catapp.ui.components.PawIcon
import com.example.catapp.ui.components.PetHeadline
import com.example.catapp.ui.components.PetPicture

/**
 * Tela do pet: aberta ao tocar no card do pet na tela inicial. Mostra tudo o que foi cadastrado
 * (alimentação, caixa de areia e saúde) na mesma tela, e tem o botão
 * "Cadastro do pet" (dados do cadastro, onde também dá para excluir o pet). Tocar no título de uma
 * seção abre "Gerenciar vida do pet" na aba dela.
 */
@Composable
fun PetScreen(
    pet: Pet,
    life: LifeData,
    onOpenLife: (LifeTab) -> Unit,
    onEditRegistration: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PetPicture(pet = pet, modifier = Modifier.size(104.dp))
            PetHeadline(
                pet = pet,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 20.dp),
                nameSize = 32.sp
            )
        }

        ActionTile(title = "Cadastro do pet", onClick = onEditRegistration) {
            CatFaceBadge(tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
        }

        FeedingOverview(
            plans = life.feedingOf(pet.id),
            onOpen = { onOpenLife(LifeTab.FEEDING) }
        )

        LitterOverview(
            plans = life.litterOf(pet.id),
            onOpen = { onOpenLife(LifeTab.LITTER) }
        )

        HealthOverview(
            consultations = life.consultationsOf(pet.id),
            vaccines = life.vaccinesOf(pet.id),
            onOpen = { onOpenLife(LifeTab.HEALTH) }
        )
    }
}

/** Botão quadradinho com desenho e nome, para as duas funcionalidades da tela do pet. */
@Composable
private fun ActionTile(
    title: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            icon()
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
        }
    }
}
