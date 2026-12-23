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

@file:Suppress("UNUSED_VARIABLE", "unused")

import com.couchbase.client.core.env.NetworkResolution
import com.couchbase.client.kotlin.Cluster
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val username = "Administrator"
private const val password = "password"
private const val connectionString = "127.0.0.1"

fun configBlock() {
// tag::client_settings_2[]
    val cluster = Cluster.connect(connectionString, username, password) {
        timeout {
            kvTimeout = 5.seconds
            queryTimeout = 10.seconds
        }
    }
// end::client_settings_2[]
}

fun systemProperties() {
// tag::client_settings_4[]
    System.setProperty("com.couchbase.env.timeout.kvTimeout", "10s") // <1>
    System.setProperty("com.couchbase.env.timeout.queryTimeout", "15s")

    val cluster = Cluster.connect(connectionString, username, password) {
        timeout {
            kvTimeout = 5.seconds // <2>
        }
    }
// end::client_settings_4[]
}

fun securitySettings() {
// tag::client_settings_5[]
    val cluster = Cluster.connect(connectionString, username, password) {
        security {
            enableTls = true
        }
    }
// end::client_settings_5[]
}

fun ioSettings() {
// tag::client_settings_6[]
    val cluster = Cluster.connect(connectionString, username, password) {
        io {
            networkResolution = NetworkResolution.AUTO
        }
    }
// end::client_settings_6[]
}

fun circuitBreakerSettings() {
// tag::client_settings_7[]
    val cluster = Cluster.connect(connectionString, username, password) {
        io {
            kvCircuitBreaker {
                enabled = true
                volumeThreshold = 45
                errorThresholdPercentage = 25
                sleepWindow = 1.seconds
                rollingWindow = 2.minutes
            }
        }
    }
// end::client_settings_7[]
}

fun timeoutSettings() {
// tag::client_settings_8[]
    val cluster = Cluster.connect(connectionString, username, password) {
        timeout {
            kvTimeout = 2500.milliseconds
        }
    }
// end::client_settings_8[]
}

fun compressionSettings() {
// tag::client_settings_9[]
    val cluster = Cluster.connect(connectionString, username, password) {
        compression {
            enable = true
        }
    }
// end::client_settings_9[]
}
