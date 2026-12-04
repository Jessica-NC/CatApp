package com.example.catapp.data

import android.content.Context

/**
 * Persistência dos pets no banco SQLite (tabela "pets"), o que mantém os dados salvos mesmo
 * depois de fechar e reabrir o aplicativo. As fotos ficam em arquivos na pasta do app; no banco
 * só guardamos o endereço delas.
 */
object PetStorage {
    fun save(context: Context, pets: List<Pet>) = CatDatabase.get(context).savePets(pets)

    fun load(context: Context): List<Pet> = CatDatabase.get(context).loadPets()
}
