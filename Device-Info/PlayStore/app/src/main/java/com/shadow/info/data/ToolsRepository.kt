package com.shadow.info.data

import android.content.Context
import com.shadow.info.model.ToolResource
import org.json.JSONArray

class ToolsRepository(private val context: Context) {

    fun loadResources(): List<ToolResource> {
        return try {
            val jsonString = context.assets.open("apps.json").bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)
            val list = mutableListOf<ToolResource>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    ToolResource(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        source = obj.getString("source"),
                        category = obj.getString("category"),
                        url = obj.getString("url")
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }
}
