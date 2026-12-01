package com.inwrist.app.data

import java.net.URLEncoder

class QueryStringBuilder {

    private val params = mutableListOf<Pair<String, String>>()

    fun add(name: String, value: String): QueryStringBuilder {
        params += name to value
        return this
    }

    fun build(): String = params.joinToString("&") { (name, value) ->
        "${encode(name)}=${encode(value)}"
    }

    override fun toString(): String = build()

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")
}
