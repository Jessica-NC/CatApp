package com.example.catapp.ui.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.catapp.data.Pet
import com.example.catapp.data.PhotoStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Imagem redonda do pet: a foto escolhida ou, se não houver foto, o avatar de gato. */
@Composable
fun PetPicture(pet: Pet, modifier: Modifier = Modifier) {
    PetPicture(photoUri = pet.photoUri, avatarId = pet.avatarId, modifier = modifier)
}

@Composable
fun PetPicture(photoUri: String, avatarId: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (photoUri.isBlank()) {
            CatAvatar(avatarId = avatarId, modifier = Modifier.fillMaxSize())
        } else {
            PhotoOrAvatar(photoUri = photoUri, avatarId = avatarId)
        }
    }
}

private sealed interface PhotoState {
    data object Loading : PhotoState
    data object Failed : PhotoState
    data class Loaded(val bitmap: Bitmap) : PhotoState
}

@Composable
private fun PhotoOrAvatar(photoUri: String, avatarId: Int) {
    val context = LocalContext.current
    val uri = remember(photoUri) { Uri.parse(photoUri) }

    // A foto é lida fora da thread principal e reduzida para não pesar nas listas.
    val state by produceState<PhotoState>(initialValue = PhotoState.Loading, photoUri) {
        val bitmap = withContext(Dispatchers.IO) { PhotoStore.decodeUpright(context, uri, 720) }
        value = if (bitmap != null) PhotoState.Loaded(bitmap) else PhotoState.Failed
    }

    when (val current = state) {
        is PhotoState.Loaded -> Image(
            bitmap = current.bitmap.asImageBitmap(),
            contentDescription = "Foto do pet",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Se a foto não puder ser lida (arquivo apagado, por exemplo), mostra o avatar escolhido.
        PhotoState.Failed -> CatAvatar(avatarId = avatarId, modifier = Modifier.fillMaxSize())
        PhotoState.Loading -> Unit
    }
}
