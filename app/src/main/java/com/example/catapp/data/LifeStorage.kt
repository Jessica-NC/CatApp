package com.example.catapp.data

import android.content.Context

/**
 * Persistência de "Gerenciar vida do pet" (alimentação, caixa de areia, consultas e vacinas)
 * no banco SQLite: gravada a cada alteração e lida ao abrir o app.
 */
object LifeStorage {
    fun save(context: Context, data: LifeData) = CatDatabase.get(context).saveLife(data)

    fun load(context: Context): LifeData = CatDatabase.get(context).loadLife()
}
