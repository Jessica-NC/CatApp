package com.example.catapp.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import com.example.catapp.data.LifeData
import com.example.catapp.data.LifeStorage
import com.example.catapp.data.Pet
import com.example.catapp.data.PetStorage
import com.example.catapp.data.PhotoStore
import com.example.catapp.ui.components.BackBar
import com.example.catapp.ui.components.HomeBottomBar
import com.example.catapp.ui.screens.HomeScreen
import com.example.catapp.ui.screens.LifeScreen
import com.example.catapp.ui.screens.PetScreen
import com.example.catapp.ui.screens.RegisterScreen
import com.example.catapp.ui.theme.HomeBackground
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Telas do aplicativo. */
private enum class Route { HOME, PET, FORM, LIFE }

/**
 * Controla qual tela está visível, guarda os pets e tudo o que foi cadastrado para eles
 * (alimentação, caixa de areia, consultas e vacinas) em memória e sincroniza toda mudança com o
 * armazenamento persistente (SharedPreferences). As fotos dos pets ficam em arquivos do app.
 *
 * Fluxo: Início (pesquisa + cards dos pets) → toque no card → tela do pet, com duas opções:
 * "Gerenciar vida do pet" (abas Alimentação, Caixa de Areia e Saúde) e "Cadastro do pet" (alterar
 * os dados do cadastro). Tocar no título de uma seção da tela do pet abre direto a aba dela.
 * A barra de baixo (casinha) leva de volta ao Início e as demais telas têm a seta de voltar no topo.
 */
@Composable
fun CatAppNavigation() {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var route by rememberSaveable { mutableStateOf(Route.HOME) }
    var returnRoute by rememberSaveable { mutableStateOf(Route.HOME) }
    var lifeBackRoute by rememberSaveable { mutableStateOf(Route.HOME) }
    var lifeInitialTab by rememberSaveable { mutableStateOf(0) }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var currentPetId by rememberSaveable { mutableStateOf<String?>(null) }
    var pets by remember { mutableStateOf(PetStorage.load(context)) }
    var life by remember { mutableStateOf(LifeStorage.load(context)) }

    // Ao abrir o app, apaga as cópias de fotos que nenhum pet usa (de cadastros que não foram salvos).
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) { PhotoStore.deleteUnused(context, pets.map { it.photoUri }) }
    }

    val currentPet = pets.firstOrNull { it.id == currentPetId }
    val editingPet = pets.firstOrNull { it.id == editingId }
    // A tela do pet e "Gerenciar vida do pet" só existem para um pet que ainda está registrado.
    val needsPet = route == Route.PET || route == Route.LIFE
    val screen = if (needsPet && currentPet == null) Route.HOME else route

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    fun persistPets(newList: List<Pet>) {
        pets = newList
        PetStorage.save(context, newList)
    }

    fun persistLife(newData: LifeData) {
        life = newData
        LifeStorage.save(context, newData)
    }

    // Exclui o pet de vez: a foto, o cadastro e tudo o que foi cadastrado em "Gerenciar vida do pet".
    fun deletePet(target: Pet) {
        PhotoStore.delete(context, target.photoUri)
        persistPets(pets.filterNot { it.id == target.id })
        persistLife(life.withoutPet(target.id))
        showMessage("Registro de ${target.name} excluído.")
    }

    fun openForm(pet: Pet?, from: Route) {
        editingId = pet?.id
        returnRoute = from
        route = Route.FORM
    }

    fun openPet(pet: Pet) {
        currentPetId = pet.id
        route = Route.PET
    }

    fun openLife(pet: Pet, backTo: Route, tab: Int = 0) {
        currentPetId = pet.id
        lifeBackRoute = backTo
        lifeInitialTab = tab
        route = Route.LIFE
    }

    // O botão "voltar" do Android leva à tela anterior em vez de fechar o app.
    fun goBack() {
        route = when (screen) {
            Route.FORM -> returnRoute
            Route.LIFE -> lifeBackRoute
            else -> Route.HOME
        }
    }
    BackHandler(enabled = screen != Route.HOME) { goBack() }

    // Com o teclado aberto, a barra de baixo sai da frente para sobrar espaço na tela.
    val keyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val isHome = screen == Route.HOME

    Scaffold(
        // A tela inicial tem o fundo laranja (cor do fundo do logo); as demais são brancas.
        containerColor = if (isHome) HomeBackground else MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { if (!isHome) BackBar(onBack = { goBack() }) },
        bottomBar = {
            if (!keyboardOpen) {
                HomeBottomBar(onHome = { route = Route.HOME })
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
        ) {
            when (screen) {
                Route.HOME -> HomeScreen(
                    pets = pets,
                    onNewPet = { openForm(pet = null, from = Route.HOME) },
                    onOpenPet = { openPet(it) }
                )

                Route.PET -> if (currentPet != null) {
                    PetScreen(
                        pet = currentPet,
                        life = life,
                        onOpenLife = { tab -> openLife(currentPet, backTo = Route.PET, tab = tab.ordinal) },
                        onEditRegistration = { openForm(pet = currentPet, from = Route.PET) }
                    )
                }

                Route.FORM -> RegisterScreen(
                    editingPet = editingPet,
                    onSave = { saved ->
                        val old = pets.firstOrNull { it.id == saved.id }
                        val isEdit = old != null
                        // Se a foto foi trocada ou removida, apaga a cópia da foto antiga.
                        if (old != null && old.photoUri.isNotBlank() && old.photoUri != saved.photoUri) {
                            PhotoStore.delete(context, old.photoUri)
                        }
                        persistPets(
                            if (isEdit) {
                                pets.map { if (it.id == saved.id) saved else it }
                            } else {
                                listOf(saved) + pets
                            }
                        )
                        // Depois de salvar, volta à tela de origem; um pet novo aparece na seção
                        // "Pet Registrado" da tela inicial.
                        route = returnRoute
                        showMessage(
                            if (isEdit) "Registro de ${saved.name} atualizado!"
                            else "Registro de ${saved.name} salvo com sucesso!"
                        )
                    },
                    onCancel = { route = returnRoute },
                    onDelete = editingPet?.let { target ->
                        {
                            deletePet(target)
                            // O pet não existe mais: volta ao início.
                            route = Route.HOME
                        }
                    }
                )

                Route.LIFE -> if (currentPet != null) {
                    LifeScreen(
                        pet = currentPet,
                        life = life,
                        initialTab = lifeInitialTab,
                        onLifeChange = { persistLife(it) },
                        onMessage = { showMessage(it) }
                    )
                }
            }
        }
    }
}
