/*
 * Copyright 2026 Couchbase, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

// tag::imports[]
import com.couchbase.client.core.error.DecodingFailureException
import com.couchbase.client.core.error.InvalidArgumentException
import com.couchbase.client.kotlin.Cluster
import com.couchbase.client.kotlin.Collection
import com.couchbase.client.kotlin.codec.Content
import com.couchbase.client.kotlin.codec.JacksonJsonSerializer
import com.couchbase.client.kotlin.codec.JsonTranscoder
import com.couchbase.client.kotlin.codec.RawBinaryTranscoder
import com.couchbase.client.kotlin.codec.RawJsonTranscoder
import com.couchbase.client.kotlin.codec.RawStringTranscoder
import com.couchbase.client.kotlin.codec.Transcoder
import com.couchbase.client.kotlin.codec.TypeRef
import com.couchbase.client.kotlin.kv.GetResult
import com.fasterxml.jackson.module.kotlin.jsonMapper
import com.fasterxml.jackson.module.kotlin.kotlinModule
// end::imports[]

private suspend fun clusterTranscoder() {
    // tag::clusterTranscoder[]
    val cluster = Cluster.connect("couchbase://127.0.0.1", "Administrator", "password") {
        transcoder = RawStringTranscoder
    }
    // end::clusterTranscoder[]
    cluster.disconnect()
}

private suspend fun jsonTranscoder(collection: Collection) {
    // tag::jsonTranscoder[]
    val jsonSerializer = JacksonJsonSerializer(jsonMapper { addModule(kotlinModule()) })
    val jsonTranscoder = JsonTranscoder(jsonSerializer)

    collection.upsert(
        id = "alice",
        content = mapOf("favoriteColor" to "blue"),
        transcoder = jsonTranscoder,
    )

    val result: GetResult = collection.get("alice")
    println(result.contentAs<Map<String, Any?>>(jsonTranscoder))
    // end::jsonTranscoder[]
}

private suspend fun rawJson(collection: Collection) {
    // tag::rawJson[]
    val json = """{"name":"Ada","age":36}"""

    collection.upsert(
        id = "raw-json",
        content = json,
        transcoder = RawJsonTranscoder,
    )

    val result: GetResult = collection.get("raw-json")
    println(result.contentAs<String>(RawJsonTranscoder))
    // end::rawJson[]
}

private suspend fun rawString(collection: Collection) {
    // tag::rawString[]
    collection.upsert(
        id = "raw-string",
        content = "Hello, World!",
        transcoder = RawStringTranscoder,
    )

    val result: GetResult = collection.get("raw-string")
    println(result.contentAs<String>(RawStringTranscoder))
    // end::rawString[]
}

private suspend fun rawBinary(collection: Collection) {
    // tag::rawBinary[]
    val bytes: ByteArray = byteArrayOf(1, 2, 3, 4)

    collection.upsert(
        id = "raw-binary",
        content = bytes,
        transcoder = RawBinaryTranscoder,
    )

    val result: GetResult = collection.get("raw-binary")
    val content = result.contentAs<ByteArray>(RawBinaryTranscoder)
    println("Read ${content.size} bytes")
    // end::rawBinary[]
}

private suspend fun content(collection: Collection) {
    // tag::content[]
    collection.upsert(id = "content-json", content = Content.json("""{"name":"Ada"}"""))
    collection.upsert(id = "content-string", content = Content.string("Hello, World!"))
    collection.upsert(id = "content-binary", content = Content.binary(byteArrayOf(1, 2, 3, 4)))
    // end::content[]
}

private suspend fun flags(collection: Collection) {
    // tag::flags[]
    val content: Content = collection.get("content-binary").content

    when (content.flags ushr 24) {
        2 -> println("JSON")
        3 -> println("Binary data: ${content.bytes.size} bytes")
        4 -> println("String: ${String(content.bytes)}")
        else -> println("Another format")
    }
    // end::flags[]
}

// tag::ledger[]
data class LedgerEntry(val date: String, val account: String, val amount: Int)

data class Ledger(val entries: List<LedgerEntry>)
// end::ledger[]

// tag::csvTranscoder[]
object CsvTranscoder : Transcoder {
    private const val HEADER = "Date,Account,Amount"

    override fun <T> doEncode(input: T, type: TypeRef<T>): Content {
        if (input !is Ledger) {
            throw InvalidArgumentException.fromMessage("CsvTranscoder can only encode a Ledger")
        }
        val rows = input.entries.map { "${it.date},${it.account},${it.amount}" }
        val csv = (listOf(HEADER) + rows).joinToString("\n")
        return Content.binary(csv.toByteArray())
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T> decode(content: Content, type: TypeRef<T>): T {
        if (type.type != Ledger::class.java) {
            throw DecodingFailureException("CsvTranscoder can only decode into Ledger")
        }
        val lines = String(content.bytes).lines()
        if (lines.first() != HEADER) {
            throw DecodingFailureException("CsvTranscoder expects a ledger header")
        }
        val entries = lines.drop(1).map { line ->
            val fields = line.split(",")
            val amount = fields.getOrNull(2)?.toIntOrNull()
                ?: throw DecodingFailureException("CsvTranscoder expects a whole number")
            LedgerEntry(date = fields[0], account = fields[1], amount = amount)
        }
        return Ledger(entries) as T
    }
}
// end::csvTranscoder[]

private suspend fun csv(collection: Collection) {
    // tag::csv[]
    val ledger = Ledger(
        listOf(
            LedgerEntry("2024-08-30", "Cash", 1500),
            LedgerEntry("2024-08-31", "Expenses", -1000),
        )
    )

    collection.upsert(
        id = "ledger",
        content = ledger,
        transcoder = CsvTranscoder,
    )

    val result: GetResult = collection.get("ledger")
    result.contentAs<Ledger>(CsvTranscoder).entries.forEach { println(it) }
    // end::csv[]
}
