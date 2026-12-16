package com.inwrist.app.data

import java.net.URL

class UrlQuery(baseUrl: String) {

    private val base = baseUrl.trimEnd('/')
    private val segments = mutableListOf<String>()
    private val query = QueryStringBuilder()

    fun path(path: String): UrlQuery {
        segments += path.trim('/')
        return this
    }

    fun param(name: String, value: String): UrlQuery {
        query.add(name, value)
        return this
    }

    fun build(): String {
        val path = segments.filter { it.isNotEmpty() }.joinToString("/")
        val url = if (path.isEmpty()) base else "$base/$path"
        val params = query.build()
        return if (params.isEmpty()) url else "$url?$params"
    }

    fun toURL(): URL = URL(build())

    override fun toString(): String = build()
}
