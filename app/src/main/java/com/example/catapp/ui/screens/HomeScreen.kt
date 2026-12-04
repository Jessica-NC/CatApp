package com.example.catapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.catapp.data.Pet
import com.example.catapp.ui.components.RegisteredPetsSection
import com.example.catapp.ui.components.WelcomeBanner


/**
 * Tela 1 – Início: boas-vindas, a seção "Pet Registrado"
 * (um card por pet; tocar no card abre a tela do pet) e o botão de novo registro.
 * O fundo laranja da tela é aplicado pelo Scaffold em CatAppNavigation.
 */
@Composable
fun HomeScreen(
    pets: List<Pet>,
    onNewPet: () -> Unit,
    onOpenPet: (Pet) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        WelcomeBanner(subtitle = "Tudo para cuidar de quem ronrona")

        RegisteredPetsSection(pets = pets, onOpenPet = onOpenPet)

        Button(
            onClick = onNewPet,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Registro do Pet")
        }
    }
}
