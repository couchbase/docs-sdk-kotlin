import com.couchbase.client.kotlin.Cluster
import kotlin.time.Duration.Companion.minutes

private const val connectionString = "127.0.0.1"
private const val username = "Administrator"
private const val password = "password"

fun wanDevelopmentProfile() {
// tag::wan-development[]
    val cluster = Cluster.connect(connectionString, username, password) {
        applyProfile("wan-development")
        timeout {
            queryTimeout = 3.minutes
        }
    }
// end::wan-development[]
}
