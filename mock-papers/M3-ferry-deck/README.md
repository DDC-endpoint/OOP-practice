# Ferry Deck Loader API — Mock Starter (M3)

* **JDK 25; Spring Boot 4.1.1**; Maven wrapper; port **8080**. This is the same stack as the real exam.
* Packages: `controller`, `exception`, `model`, `repository`, `service`, as in the module's mock. No `dto` package, and no records.
* Open the folder containing `pom.xml` in IntelliJ IDEA as a Maven project, and keep only this project open. Set the project SDK to a JDK 25 (File → Project Structure → Project).
* Wait for dependencies to resolve (internet or a pre-populated Maven cache is required the first time).
* Run `FerryApplication.main()` or `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`). If your default JDK isn't 25, set `JAVA_HOME` to a JDK 25 first.
* Test in **Swagger UI**: http://localhost:8080/swagger-ui.html (Try it out → Execute → read Server response → Code).
* Complete the `// TODO m3-…` sections and create the one new class specified in `PAPER.md` (`Lorry`).
* Package the **entire** project (including `pom.xml` and `src`) in the last 10 minutes.
* Mark it from the repo root: `java marking/Mark.java m3 mock-papers/M3-ferry-deck`.
* This is a fictional mock paper written for practice. It is not the real examination and does not predict it.
