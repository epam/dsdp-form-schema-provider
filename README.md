# form-schema-provider

This service provides API for storing and retrieving form schemas using Redis storage/

## Local development:

### Installation

#### Prerequisites

1. Installed [Java OpenJDK 21](https://openjdk.org/install/), [Maven](https://maven.apache.org/)
   and [Docker](https://www.docker.com/).
2. Maven is configured to use Nexus repository with all needed dependencies.

#### Configuring

* Configuration can be changed
  here [application-local.yml](src/main/resources/application-local.yml).
* Any jvm attributes can be added to JAVA_OPTS environment variable in
  form-schema-provider in [docker-compose.yml](docker-compose.yml).

#### Quick installation

1. Build the service
    ```shell
    mvn package
    ```
2. Run Docker-compose
    ```shell
    docker-compose up -d
    ```
3. Go to http://localhost:7070/openapi to open services Swagger, or connect to localhost:5005 with
   remote debug.
4. In case if you need to rebuild the service you also need to remove service docker image:
   ```shell
   docker rmi form-schema-provider -f
   ```
5. Go to http://localhost:8002 to open Redis Commander and login with:
  * `username: admin`
  * `password: qwerty`
   > **_NOTE:_**  Redis Commander doesn't work if **redis-master** is down.
   **redis-sentinel** configuration can be changed here [sentinel.conf](docker-local/redis/sentinel.conf).

### Test execution

* Tests could be run via maven command:
    * `mvn verify` OR using appropriate functions of your IDE. To avoid `The filename or extension is too long` error on Windows, please uncomment `<fork>false</fork>` in `spring-boot-maven-plugin` configuration.

### License

The form-schema-provider is Open Source software released under
the [Apache 2.0 license](https://www.apache.org/licenses/LICENSE-2.0).
