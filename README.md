# Java Playground

A Maven multi-module project using Java 25 and Spring Boot 3.5.

## Structure

```text
pom.xml                 Parent and module aggregator
spring-boot-app/        Web application with GET /hello
  pom.xml               Web and test dependencies
spring-boot-cli/        Command-line application using CommandLineRunner
  pom.xml               Core and test dependencies
```

The root POM defines the Java version and lists both modules. It inherits Spring Boot's dependency management. Each child POM inherits the root POM and declares its own dependencies and the Spring Boot Maven plugin.

## Run locally

Install JDK 25 and Maven 3.6.3 or later. From the project root, run

```sh
mvn clean verify
```

Start the web application and visit [http://localhost:8080/hello](http://localhost:8080/hello).

```sh
mvn -pl spring-boot-app spring-boot:run
```

Run the command-line application with an optional name. It prints a greeting and exits.

```sh
mvn -pl spring-boot-cli spring-boot:run -Dspring-boot.run.arguments=Sachin
```

After `mvn package`, the executable JARs are in each module's `target/` directory. For example

```sh
java -jar spring-boot-cli/target/spring-boot-cli-0.0.1-SNAPSHOT.jar Sachin
```

To add another module, create its directory and `pom.xml`, set its parent to `com.example.javaplayground:java-playground:0.0.1-SNAPSHOT`, and add its directory name to the root POM's `<modules>` list.
