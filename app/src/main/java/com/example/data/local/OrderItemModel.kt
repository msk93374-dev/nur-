package com.example.data.local

import org.json.JSONArray
import org.json.JSONObject

data class OrderItemLine(
    val productId: Long,
    val nameEn: String,
    val nameBn: String,
    val qty: Int,
    val unitPrice: Long
) {
    val lineTotal: Long get() = unitPrice * qty
}

object OrderItemsCodec {
    fun encode(items: List<OrderItemLine>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(JSONObject().apply {
                put("productId", item.productId)
                put("nameEn", item.nameEn)
                put("nameBn", item.nameBn)
                put("qty", item.qty)
                put("unitPrice", item.unitPrice)
            })
        }
        return arr.toString()
    }

    fun decode(json: String): List<OrderItemLine> {
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        OrderItemLine(
                            productId = obj.optLong("productId", 0L),
                            nameEn = obj.optString("nameEn", ""),
                            nameBn = obj.optString("nameBn", ""),
                            qty = obj.optInt("qty", 1),
                            unitPrice = obj.optLong("unitPrice", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
