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

### Student API practice

The controller calls `StudentBao` for validation and filtering. The BAO calls
`StudentDao`, whose in-memory implementation stores students until the app stops.
Spring injects both dependencies through their constructors.

Create a student using a JSON request body.

```sh
curl -i -X POST http://localhost:8080/students \
  -H 'Content-Type: application/json' -d '{"name":"Asha"}'
```

Fetch students with an optional query parameter, or fetch one by its path ID.

```sh
curl 'http://localhost:8080/students?name=ash'
curl 'http://localhost:8080/students/1'
```

`POST /addSomething` also accepts a plain-text name and saves it through the same
layers. Blank names return HTTP 400 and unknown IDs return HTTP 404.

### Advice examples

Try the binding and model attribute example with

```sh
curl 'http://localhost:8080/students/greeting?name=%20%20Asha%20%20'
```

`StudentExceptionHandler` trims string request parameters with `@InitBinder` and
adds `studentApiName` to the MVC model with `@ModelAttribute`. The greeting
endpoint reads that model attribute. JSON request bodies are deserialized
separately and are not trimmed by this binder.

The student advice has `@Order(1)` and applies to `StudentController`.
`GlobalExceptionHandler` has lowest precedence. Both can handle
`IllegalArgumentException`, so a blank student name demonstrates which handler
wins. The global handler supplies a generic response for other controllers.

### Profile-based settings

`StudentSettingsConfiguration` binds two `StudentSettings` beans using the
`playground.students.primary` and `playground.students.secondary` prefixes.
`StudentSettingsController` injects them with `@Qualifier` and exposes them at
`GET /students/settings`.

Defaults live in `application.properties`. The `dev` and `prod` profiles
override them in `application-dev.properties` and `application-prod.properties`.
Both beans exist in every profile.

Run with the development profile

```sh
mvn -pl spring-boot-app spring-boot:run -Dspring-boot.run.profiles=dev
```

In another terminal, run `curl http://localhost:8080/students/settings`.
In IntelliJ, set **Program arguments** to `--spring.profiles.active=prod` to
try the production values. Omit the profile argument to use the defaults.

## Command-line module

Run the command-line application with an optional name. It prints a greeting and exits.

```sh
mvn -pl spring-boot-cli spring-boot:run -Dspring-boot.run.arguments=Name
```

After `mvn package`, the executable JARs are in each module's `target/` directory. For example

```sh
java -jar spring-boot-cli/target/spring-boot-cli-0.0.1-SNAPSHOT.jar Name
```

To add another module, create its directory and `pom.xml`, set its parent to `com.javaplayground:java-playground:0.0.1-SNAPSHOT`, and add its directory name to the root POM's `<modules>` list.
