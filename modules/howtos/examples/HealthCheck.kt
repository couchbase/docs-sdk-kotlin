/*
 * Copyright 2022 Couchbase, Inc.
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
import com.couchbase.client.core.diagnostics.ClusterState
import com.couchbase.client.core.diagnostics.PingState
import com.couchbase.client.core.service.ServiceType
import com.couchbase.client.kotlin.Bucket
import com.couchbase.client.kotlin.Cluster
import com.couchbase.client.kotlin.CommonOptions
import com.couchbase.client.kotlin.diagnostics.DiagnosticsResult
import com.couchbase.client.kotlin.diagnostics.PingResult
import kotlin.time.Duration.Companion.seconds
// end::imports[]

private suspend fun connect() {
// tag::connect[]
    val cluster = Cluster.connect("couchbase://127.0.0.1", "Administrator", "password")
        .waitUntilReady(10.seconds)
// end::connect[]
}

private suspend fun pingBasic(cluster: Cluster) {
// tag::ping-basic[]
    val report: PingResult = cluster.ping()

    report.endpoints.forEach { (service, endpoints) ->
        endpoints.forEach { endpoint ->
            println("$service ${endpoint.remote} ${endpoint.state} ${endpoint.latency}")
        }
    }
// end::ping-basic[]
}

private suspend fun pingOptions(cluster: Cluster) {
// tag::ping-options[]
    val report: PingResult = cluster.ping(
        common = CommonOptions(timeout = 5.seconds),
        services = setOf(ServiceType.QUERY),
        reportId = "web-1",
    )

    println(report.exportToJson())
// end::ping-options[]
}

private suspend fun pingBucket(cluster: Cluster) {
// tag::ping-bucket[]
    val bucket: Bucket = cluster.bucket("travel-sample")
        .waitUntilReady(10.seconds)

    val report: PingResult = bucket.ping(services = setOf(ServiceType.KV))

    println(report.exportToJson())
// end::ping-bucket[]
}

private suspend fun pingCheck(cluster: Cluster, bucket: Bucket) {
// tag::ping-check[]
    fun allOk(report: PingResult, service: ServiceType): Boolean {
        val endpoints = report.endpoints[service].orEmpty()
        return endpoints.isNotEmpty() && endpoints.all { it.state == PingState.OK }
    }

    val options = CommonOptions(timeout = 5.seconds)
    val dataReport = bucket.ping(options, services = setOf(ServiceType.KV))
    val queryReport = cluster.ping(options, services = setOf(ServiceType.QUERY))

    val healthy = allOk(dataReport, ServiceType.KV) && allOk(queryReport, ServiceType.QUERY)
    println(if (healthy) "healthy" else "unhealthy")
// end::ping-check[]
}

private fun diagnosticsBasic(cluster: Cluster) {
// tag::diagnostics-basic[]
    val report: DiagnosticsResult = cluster.diagnostics()

    println("Cluster state: ${report.state}")
    report.endpoints.forEach { (service, endpoints) ->
        endpoints.forEach { endpoint ->
            println("$service ${endpoint.remote} ${endpoint.state} ${endpoint.lastActivity}")
        }
    }
// end::diagnostics-basic[]
}

private fun diagnosticsState(cluster: Cluster) {
// tag::diagnostics-state[]
    val state: ClusterState = cluster.diagnostics().state

    when (state) {
        ClusterState.ONLINE -> println("Every connection is ready to use.")
        ClusterState.DEGRADED -> println("At least 1 connection is ready to use.")
        ClusterState.OFFLINE -> println("The SDK is waiting for a connection.")
    }
// end::diagnostics-state[]
}

private fun diagnosticsJson(cluster: Cluster) {
// tag::diagnostics-json[]
    val report: DiagnosticsResult = cluster.diagnostics(reportId = "web-1")

    println(report.exportToJson())
// end::diagnostics-json[]
}
