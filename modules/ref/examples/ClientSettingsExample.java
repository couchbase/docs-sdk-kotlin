/*
 * Copyright (c) 2020 Couchbase, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import com.couchbase.client.core.retry.BestEffortRetryStrategy;
import com.couchbase.client.java.Bucket;
import com.couchbase.client.java.Cluster;
import com.couchbase.client.java.ClusterOptions;
import com.couchbase.client.java.Collection;
import com.couchbase.client.java.Scope;
import com.couchbase.client.java.env.ClusterEnvironment;

public class ClientSettingsExample {

  String connectionString = "localhost";
  String username = "Administrator";
  String password = "password";
  String bucketName = "travel-sample";

  Cluster cluster;
  Bucket bucket;
  Scope scope;
  Collection collection;

  private void init() {
    ClusterEnvironment environment = ClusterEnvironment.builder().build();
    cluster = Cluster.connect(connectionString,
        ClusterOptions.clusterOptions(username, password).environment(environment));
    bucket = cluster.bucket(bucketName);
    scope = bucket.scope("inventory");
    collection = scope.collection("airport");
  }

  public void client_settings_1() throws Exception {
    // tag::client_settings_1[]
    ClusterEnvironment env = ClusterEnvironment.builder()
        // [Customize client settings here]
        .build();

    // Create a cluster using the custom client settings.
    Cluster cluster = Cluster.connect(connectionString, ClusterOptions
        .clusterOptions(username, password)
        .environment(env));

    // [Your code to interact with the cluster]

    // Shut down gracefully.
    cluster.disconnect();
    env.shutdown();
    // end::client_settings_1[]
  }

  public void client_settings_10() throws Exception {
    // tag::client_settings_10[]
    ClusterEnvironment env = ClusterEnvironment.builder()
        .retryStrategy(BestEffortRetryStrategy.INSTANCE)

        .build();
    // end::client_settings_10[]
  }

  public static void main(String[] args) throws Exception {
    ClientSettingsExample obj = new ClientSettingsExample();
    obj.init();
    obj.client_settings_1();
    obj.client_settings_10();
    System.out.println("Done.");
  }
}
