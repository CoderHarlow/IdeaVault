package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.SimpleTextItem
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class Converters {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val listType = Types.newParameterizedType(List::class.java, SimpleTextItem::class.java)
    private val adapter = moshi.adapter<List<SimpleTextItem>>(listType)

    @TypeConverter
    fun fromSimpleTextItemList(list: List<SimpleTextItem>?): String {
        return if (list == null) "[]" else adapter.toJson(list)
    }

    @TypeConverter
    fun toSimpleTextItemList(json: String?): List<SimpleTextItem> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            adapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
