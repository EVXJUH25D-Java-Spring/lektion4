// Detta är BUILD.GRADLE.KTS - vår "receptfil" för hur projektet ska byggas!
// Gradle är ett build tool (som Maven) som hanterar dependencies, kompilering, testning, etc.
// .kts betyder att det är skrivet i Kotlin (istället för Groovy), men syntaxen är lätt att läsa.

// PLUGINS - tillägg som ger Gradle extra funktionalitet
plugins {
	java  // Ger oss Java-kompilering
	id("org.springframework.boot") version "4.0.1"  // Spring Boot plugin - gör det enkelt att bygga Spring-appar
	id("io.spring.dependency-management") version "1.1.7"  // Hanterar versioner av Spring-bibliotek automatiskt
}

// Metadata om projektet
group = "se.deved"  // Maven group ID - typ "organisationen" som äger projektet
version = "0.0.1-SNAPSHOT"  // Versionsnummer - SNAPSHOT betyder "under utveckling"
description = "Demo project for Spring Boot"

// Java-konfiguration - vilken Java-version använder vi?
java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)  // Vi kör Java 25!
	}
}

// Konfigurerar hur olika dependency scopes fungerar
// Detta är lite advanced - gör så att Lombok fungerar både vid kompilering och i annotation processing
configurations {
	compileOnly {
		extendsFrom(configurations.annotationProcessor.get())
	}
}

// REPOSITORIES - var ska Gradle ladda ner dependencies från?
// Maven Central är det största Java-biblioteket på internet
repositories {
	mavenCentral()
}

// DEPENDENCIES - alla bibliotek som vårt projekt behöver!
// Varje rad är ett bibliotek. Gradle laddar automatiskt ner dem från Maven Central.
dependencies {
	// implementation = Behövs för att kompilera OCH köra appen

	// Spring Boot Data JPA - Ger oss JPA, Hibernate, och databas-integration
	// Detta är KÄRNAN i vårt projekt - utan detta ingen databas!
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")

	// Spring Boot Web MVC - Ger oss REST API-funktionalitet (@RestController, @GetMapping, etc.)
	// Inkluderar också en embedded Tomcat web server!
	implementation("org.springframework.boot:spring-boot-starter-webmvc")

	// compileOnly = Bara för kompilering, inte i den slutliga JAR:en
	// Lombok - Genererar getters, setters, constructors automatiskt
	// compileOnly eftersom Lombok bara behövs vid kompilering, inte runtime
	compileOnly("org.projectlombok:lombok")

	// runtimeOnly = Bara när vi kör appen, inte för kompilering
	// PostgreSQL driver - JDBC-drivrutinen för att prata med PostgreSQL
	// Vi behöver bara denna runtime (koden använder JDBC-interfacet, inte PostgreSQL-klasser direkt)
	runtimeOnly("org.postgresql:postgresql")

	// annotationProcessor = Processar annotations vid kompilering
	// Lombok måste vara både compileOnly OCH annotationProcessor för att fungera
	annotationProcessor("org.projectlombok:lombok")

	// testImplementation = Bara för test-kod (src/test/java)
	// Test-versioner av Spring Boot starters för att kunna skriva automatiska tester
	testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
	testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")

	// testRuntimeOnly = Bara runtime för tester
	// JUnit platform launcher - behövs för att köra JUnit 5 tester
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// TASKS - konfigurerar hur tasks (typ gradle test) ska köra
// Säger åt alla Test-tasks att använda JUnit Platform (JUnit 5)
tasks.withType<Test> {
	useJUnitPlatform()
}
