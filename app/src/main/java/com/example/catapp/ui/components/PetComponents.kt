package com.example.catapp.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catapp.R
import com.example.catapp.data.Pet
import com.example.catapp.ui.theme.HomeBanner
import com.example.catapp.ui.theme.HomeCard
import com.example.catapp.ui.theme.HomeInk

/** Faixa laranja-clara de boas-vindas no topo da tela inicial, com o logo do app ao lado do nome. */
@Composable
fun WelcomeBanner(subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = HomeBanner),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.cat_logo),
                contentDescription = "Logo do CatApp",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Bem-vindo ao CatApp",
                    style = TextStyle(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = HomeInk,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF7A4A12)
                )
            }
        }
    }
}

/** Título de seção com um gatinho ao lado (por exemplo, "Pet Registrado"). */
@Composable
fun CatHeading(text: String, color: Color = HomeInk) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge,
            color = color
        )
        CatFaceBadge(tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
    }
}

/** Nome do pet em fonte serifada e itálica, com uma patinha de gato ao lado. */
@Composable
fun PetName(name: String, modifier: Modifier = Modifier, fontSize: TextUnit = 30.sp) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = name,
            modifier = Modifier.weight(1f, fill = false),
            style = TextStyle(
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                lineHeight = fontSize * 1.15f,
                letterSpacing = 0.4.sp
            ),
            color = HomeInk,
            maxLines = 2
        )
        PawIcon(color = MaterialTheme.colorScheme.primary, modifier = Modifier.size((fontSize.value * 0.72f).dp))
    }
}

/** Nome (grande, com a patinha), raça logo abaixo (menor) e, por último, sexo e idade. */
@Composable
fun PetHeadline(pet: Pet, modifier: Modifier = Modifier, nameSize: TextUnit = 30.sp) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        PetName(name = pet.name, fontSize = nameSize)
        Text(
            text = "Raça: ${pet.breed}",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "${pet.sex.label} • ${pet.ageLabel}",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

/**
 * Seção "Pet Registrado" da tela inicial: um card separado para cada pet cadastrado (o mais recente
 * primeiro). A foto (ou avatar) fica à esquerda e as informações um pouco mais à direita, com
 * espaço entre elas. Tocar no meio do card abre a tela daquele pet.
 */
@Composable
fun RegisteredPetsSection(pets: List<Pet>, onOpenPet: (Pet) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            CatHeading(text = "Pet Registrado")
            if (pets.isNotEmpty()) {
                Text(
                    text = "Toque no card do pet para abrir as opções dele.",
                    style = MaterialTheme.typography.bodySmall,
                    color = HomeInk
                )
            }
        }

        if (pets.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = HomeCard),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CatFaceBadge(tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(64.dp))
                    Text(
                        text = "Nenhum gatinho por aqui ainda.",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Toque em \"Registro do Pet\" para cadastrar o nome, o sexo, a idade, " +
                            "a raça e a foto (ou um avatar) do seu gato.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        pets.forEach { pet ->
            Card(
                onClick = { onOpenPet(pet) },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = HomeCard),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PetPicture(pet = pet, modifier = Modifier.size(96.dp))
                    PetHeadline(
                        pet = pet,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 28.dp, end = 4.dp)
                    )
                    Text(
                        text = "›",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

/** Nome (com patinha), sexo, idade e raça do pet (usado nos cartões do histórico). */
@Composable
fun PetDetails(pet: Pet, modifier: Modifier = Modifier, large: Boolean = false) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = pet.name,
                modifier = Modifier.weight(1f, fill = false),
                style = if (large) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            PawIcon(color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
        }
        Text(
            text = "${pet.sex.label} • ${pet.ageLabel}",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "Raça: ${pet.breed}",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
