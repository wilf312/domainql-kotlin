/*
 * Copyright 2025 Expedia, Inc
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

package com.expediagroup.graphql.generator.extensions

import com.expediagroup.graphql.generator.TopLevelObject
import com.expediagroup.graphql.generator.annotations.GraphQLName
import com.expediagroup.graphql.generator.internal.extensions.restoreDomainNames
import com.expediagroup.graphql.generator.internal.types.utils.validGraphQLNameRegex
import com.expediagroup.graphql.generator.testSchemaConfig
import com.expediagroup.graphql.generator.toSchema
import org.junit.jupiter.api.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DomainQLTest {
    enum class 状態 { 発送済 }
    data class 受注(val 客户: String, val 상태: 状態)
    data class 条件(val 名前: String)
    class Queries {
        fun 検索(条件: 条件) = 条件.名前

        fun 注文(番号: String) = 受注(番号, 状態.発送済)

        @GraphQLName("𠮷２")
        fun supplementary() = "ok"

        fun DQLx_53d7() = true
    }

    @Test
    fun names() {
        val schema = toSchema(queries = listOf(TopLevelObject(Queries())), config = testSchemaConfig())
        val sdl = schema.print(includeDirectives = false)
        listOf("input 条件Input", "検索(条件: 条件Input!): String!", "注文(番号: String!): 受注!", "type 受注", "客户: String!", "상태: 状態!", "発送済", "𠮷２", "DQLx_53d7").forEach {
            assertContains(sdl, it)
        }
    }

    @Test
    fun boundaries() {
        listOf("が", "か\u3099", "ー", "𠮷", "番号２").forEach { assertTrue(validGraphQLNameRegex.matches(it)) }
        listOf("２件", "\u3099", "名\u200B前", "😀").forEach { assertFalse(validGraphQLNameRegex.matches(it)) }
        val longText = "\"" + "a".repeat(20000) + "DQLx_53d7\""
        assertEquals(longText, longText.restoreDomainNames())
        val description = "\"\"\"DQLx_53d7\"\"\" # DQLx_53d7"
        assertEquals(description, description.restoreDomainNames())
    }
}
