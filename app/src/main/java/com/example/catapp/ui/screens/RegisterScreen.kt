package com.example.catapp.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.catapp.data.AgeUnit
import com.example.catapp.data.CatBreeds
import com.example.catapp.data.Pet
import com.example.catapp.data.PetSex
import com.example.catapp.data.PhotoStore
import com.example.catapp.ui.components.CatAvatar
import com.example.catapp.ui.components.CatAvatars
import com.example.catapp.ui.components.CatFaceBadge
import com.example.catapp.ui.components.PetPicture
import com.example.catapp.validation.PetValidation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Tela de registro do pet: formulário para cadastrar um pet novo ou, quando [editingPet] é
 * informado ("Cadastro do Pet"), alterar nome, sexo, idade, raça e a foto ou o avatar.
 * Os campos são validados antes de salvar e mostram o erro junto ao próprio campo.
 */
@Composable
fun RegisterScreen(
    editingPet: Pet?,
    onSave: (Pet) -> Unit,
    onCancel: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val formKey = editingPet?.id

    var name by rememberSaveable(formKey) { mutableStateOf(editingPet?.name ?: "") }
    // O sexo começa sem escolha no cadastro novo; a validação exige que o usuário escolha.
    var sex by rememberSaveable(formKey) { mutableStateOf(editingPet?.sex?.name) }
    var ageText by rememberSaveable(formKey) {
        mutableStateOf(editingPet?.ageValue?.toString() ?: "")
    }
    var ageUnit by rememberSaveable(formKey) {
        mutableStateOf((editingPet?.ageUnit ?: AgeUnit.YEARS).name)
    }
    var breed by rememberSaveable(formKey) { mutableStateOf(editingPet?.breed ?: "") }
    var photoUri by rememberSaveable(formKey) { mutableStateOf(editingPet?.photoUri ?: "") }
    var avatarId by rememberSaveable(formKey) { mutableStateOf(editingPet?.avatarId ?: 0) }

    var nameError by rememberSaveable { mutableStateOf<String?>(null) }
    var sexError by rememberSaveable { mutableStateOf<String?>(null) }
    var ageError by rememberSaveable { mutableStateOf<String?>(null) }
    var breedError by rememberSaveable { mutableStateOf<String?>(null) }

    var importing by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    // Confirmação antes de excluir o pet (só aparece no "Cadastro do Pet", ao alterar um pet existente).
    if (confirmDelete && onDelete != null && editingPet != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Excluir registro do pet?") },
            text = {
                Text(
                    "O registro de ${editingPet.name} e tudo o que foi cadastrado para ele " +
                        "(alimentação, caixa de areia e saúde) serão removidos. " +
                        "Essa ação não pode ser desfeita."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDelete()
                    }
                ) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // A foto escolhida é copiada (e endireitada) para a pasta do app, fora da tela principal.
    fun importPhoto(uri: Uri?) {
        if (uri == null) return
        scope.launch {
            importing = true
            photoError = null
            val path = withContext(Dispatchers.IO) { PhotoStore.import(context, uri) }
            importing = false
            if (path != null) {
                photoUri = path
            } else {
                photoError = "Não consegui usar essa imagem. Tente outra foto."
            }
        }
    }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { importPhoto(it) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { importPhoto(it) }

    fun submit() {
        val chosenSex = sex?.let { PetSex.valueOf(it) }
        val unit = AgeUnit.valueOf(ageUnit)

        val result = PetValidation.validate(name, chosenSex, ageText, unit, breed)
        nameError = result.nameError
        sexError = result.sexError
        ageError = result.ageError
        breedError = result.breedError
        if (!result.isValid) return

        val now = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        onSave(
            Pet(
                id = editingPet?.id ?: UUID.randomUUID().toString(),
                name = name.trim(),
                sex = requireNotNull(chosenSex),
                ageValue = ageText.trim().toInt(),
                ageUnit = unit,
                breed = breed.trim(),
                photoUri = photoUri,
                avatarId = avatarId,
                updatedAt = now
            )
        )
    }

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
            CatFaceBadge(tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
            Text(
                text = if (editingPet == null) "Registro do Pet" else "Cadastro do Pet",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // 1. Nome
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                nameError = null
            },
            label = { Text("Nome do pet") },
            singleLine = true,
            isError = nameError != null,
            supportingText = {
                Text(nameError ?: "${name.trim().length}/${PetValidation.NAME_MAX}")
            },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth()
        )

        // 2. Sexo
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Sexo",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PetSex.entries.forEach { option ->
                    FilterChip(
                        selected = sex == option.name,
                        onClick = {
                            sex = option.name
                            sexError = null
                        },
                        label = { Text(option.label) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (sexError != null) {
                Text(
                    text = sexError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        // 3. Idade (número + meses ou anos)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = ageText,
                onValueChange = { typed ->
                    ageText = typed.filter { it.isDigit() }.take(2)
                    ageError = null
                },
                label = { Text("Idade") },
                singleLine = true,
                isError = ageError != null,
                supportingText = { Text(ageError ?: "Escolha Meses ou Anos") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AgeUnit.entries.forEach { unit ->
                    FilterChip(
                        selected = ageUnit == unit.name,
                        onClick = {
                            ageUnit = unit.name
                            ageError = null
                        },
                        label = { Text(unit.label) }
                    )
                }
            }
        }

        // 4. Raça
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = breed,
                onValueChange = {
                    breed = it
                    breedError = null
                },
                label = { Text("Raça") },
                singleLine = true,
                isError = breedError != null,
                supportingText = {
                    Text(breedError ?: "Digite ou escolha uma sugestão (SRD = sem raça definida)")
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CatBreeds.suggestions.forEach { suggestion ->
                    FilterChip(
                        selected = breed.trim().equals(suggestion, ignoreCase = true),
                        onClick = {
                            breed = suggestion
                            breedError = null
                        },
                        label = { Text(suggestion) }
                    )
                }
            }
        }

        // 5. Foto de verdade (galeria ou arquivos) ou avatar
        Card(
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Foto ou avatar",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    PetPicture(
                        photoUri = photoUri,
                        avatarId = avatarId,
                        modifier = Modifier.size(96.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = when {
                                importing -> "Carregando a foto..."
                                photoUri.isBlank() -> "Avatar escolhido: ${CatAvatars.label(avatarId)}"
                                else -> "Usando a foto escolhida"
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        OutlinedButton(
                            onClick = {
                                galleryPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !importing,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Escolher da galeria")
                        }
                        OutlinedButton(
                            onClick = { filePicker.launch(arrayOf("image/*")) },
                            enabled = !importing,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Escolher dos arquivos")
                        }
                        if (photoUri.isNotBlank()) {
                            TextButton(onClick = { photoUri = "" }) {
                                Text("Remover foto")
                            }
                        }
                    }
                }

                if (photoError != null) {
                    Text(
                        text = photoError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Text(
                    text = "Foto do computador? Copie para o celular e escolha em \"Arquivos\".",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = "Ou escolha um avatar:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                (0 until CatAvatars.count).chunked(4).forEach { rowIds ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        rowIds.forEach { id ->
                            val selected = photoUri.isBlank() && avatarId == id
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(CircleShape)
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant
                                            },
                                            shape = CircleShape
                                        )
                                        .selectable(
                                            selected = selected,
                                            role = Role.RadioButton,
                                            onClick = {
                                                avatarId = id
                                                photoUri = ""
                                            }
                                        )
                                ) {
                                    CatAvatar(
                                        avatarId = id,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(3.dp)
                                    )
                                }
                            }
                        }
                        // Completa a última linha para os avatares manterem o mesmo tamanho.
                        repeat(4 - rowIds.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Cancelar")
            }

            Button(
                onClick = { submit() },
                enabled = !importing,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Salvar")
            }
        }

        // Só no "Cadastro do Pet" (pet já registrado): excluir o registro do pet.
        if (onDelete != null) {
            OutlinedButton(
                onClick = { confirmDelete = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Excluir registro do pet")
            }
        }
    }
}
