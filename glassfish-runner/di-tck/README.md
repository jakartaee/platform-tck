# Jakarta Dependency Injection TCK

Use JDK 21 and run the following command from `glassfish-runner/di-tck`.

```sh
mvn clean verify
```

The installer downloads the Eclipse 2.0.2 distribution and installs the TCK
JAR, sources and `bin` ZIP in your local Maven repository. Run the installer
first on a fresh repository while 2.0.2 is unavailable from Maven Central.

The runner resolves the JAR and ZIP through Maven. It compiles the Weld SE
bootstrap from the ZIP and runs the tests from the JAR. Once both artifacts
are available locally or from a Maven repository, run the runner alone with

```sh
mvn -f runner/pom.xml clean verify
```

The HTML report is in `runner/target/reports/surefire.html`.
