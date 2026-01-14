package se.deved.lektion4;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Detta är STARTPUNKTEN för hela vår Spring Boot-applikation!
// Tänk på den som "main()"-metoden i en vanlig Java-app, fast för Spring.
//
// @SpringBootApplication är en MEGA-annotation som gör tre saker på en gång:
// 1. @Configuration - Säger att denna klass innehåller konfiguration
// 2. @EnableAutoConfiguration - Spring konfigurerar massa saker automatiskt (databas, web server, etc)
// 3. @ComponentScan - Spring letar efter alla dina @Component, @Service, @Controller, @Repository etc. i detta package
//
// När du kör denna fil startar Spring upp en hel web server (Tomcat) och skapar alla dina beans!
@SpringBootApplication
public class Lektion4Application {

	public static void main(String[] args) {
		// Denna rad STARTAR Spring Boot! Den läser @SpringBootApplication och börjar scanna efter klasser.
		// Efter några sekunder har du en igång web server på http://localhost:8080
		SpringApplication.run(Lektion4Application.class, args);
	}

}
