import com.couchbase.client.kotlin.Cluster
import kotlinx.coroutines.runBlocking

private const val connectionString = "couchbase://127.0.0.1"
private const val username = "username"
private const val password = "password"
private const val newPassword = "new-password"

fun main() = runBlocking {
// tag::change-password[]
    var cluster = Cluster.connect(connectionString, username, password)

    cluster.users.changePassword(newPassword)
    cluster.disconnect()

    // Connect again with the new password.
    cluster = Cluster.connect(connectionString, username, newPassword)
// end::change-password[]
    cluster.disconnect()
}
