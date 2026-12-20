/*
 * Copyright 2022 Expedia, Inc
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.expediagroup.graphql.generator.internal.extensions

import com.expediagroup.graphql.generator.internal.types.utils.validGraphQLNameRegex

// GraphQL Java validates builder names as ASCII. Escape the prefix itself
// to keep user-supplied ASCII identifiers distinct from encoded names.
private const val PREFIX = "DQLx_"

internal fun String.domainName(): String {
    if (!startsWith(PREFIX) && all { it.code < 128 }) return this
    if (!matches(validGraphQLNameRegex)) return this
    require(!startsWith("__")) { "Reserved type system name: $this" }
    return PREFIX + toCharArray().joinToString("_") { it.code.toString(16) }
}

// Only decode whole SDL tokens. Descriptions, defaults and comments are data.
private val sdlToken = Regex("\"\"\"(?:\\\\\"\"\"|(?!\"\"\")[\\s\\S])*+\"\"\"|\"(?:\\\\.|[^\"\\\\])*+\"|#[^\\r\\n]*|[_A-Za-z][_0-9A-Za-z]*")
private val encodedName = Regex("DQLx_[0-9a-f]{1,4}(?:_[0-9a-f]{1,4})*+")

internal fun String.restoreDomainNames(): String {
    if (!contains(PREFIX)) return this
    return sdlToken.replace(this) { token ->
        val name = token.value
        if (!name.matches(encodedName)) return@replace name
        val decoded = name.removePrefix(PREFIX).split('_').map { it.toInt(16).toChar() }.joinToString("")
        if (decoded.matches(validGraphQLNameRegex) && !decoded.startsWith("__") && decoded.domainName() == name) decoded else name
    }
}
