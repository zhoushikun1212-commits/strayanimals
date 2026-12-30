# Stray Animal Rescue and Adoption System

A web application for a fictional campus animal-care group. Users report stray animals, volunteers rescue them, and administrators match them with adopters. Every adoption is followed up for three months.

Group project for CCS3402 Database Application Development, Universiti Putra Malaysia, Semester 1, 2026/2027. Group 6 (Naiwa).

## Technology

Java 17, Spring Boot 4.2.1, Spring Data JPA (Hibernate), Thymeleaf, Spring Security, Flyway, MySQL and Bootstrap 5.

## How to run

You need JDK 17 or later and MySQL 8.0.16 or later. Maven is included.

1. Create an empty database:

   ```sql
   CREATE DATABASE stray_animals;
   ```

2. Set your MySQL password as an environment variable. The user name is `root` unless you also set `DB_USER`.

   | Terminal | Command |
   | --- | --- |
   | macOS, Linux | `export DB_PASSWORD='your password'` |
   | Windows PowerShell | `$env:DB_PASSWORD='your password'` |

3. Start the application in the same terminal:

   | Terminal | Command |
   | --- | --- |
   | macOS, Linux | `sh mvnw spring-boot:run` |
   | Windows PowerShell | `.\mvnw.cmd spring-boot:run` |

4. Open <http://localhost:8080>. Flyway creates the tables and the sample data at the first start.

## Demo accounts

All accounts use the password `Demo#2026`. They exist only in the sample data of your own database.

| Email | Role |
| --- | --- |
| admin@example.com | Administrator |
| volunteer@example.com | Volunteer |
| aina@example.com | Adopter |
| daniel@example.com | Adopter |
| weiming@example.com | Adopter with an earlier adoption |
| suspended@example.com | Adopter who is not allowed to apply |

## Modules

| Module | Main functions | Developed by |
| --- | --- | --- |
| Animals | Animal records, treatments, traits, search | XU HENGNING |
| Rescue cases and follow-ups | Report, take and close a case; check on adopted animals; monthly summary | ZHOU SHIKUN |
| Adoption | Apply, edit, withdraw, approve or reject; statistics | JIANG MINGHANG |
| Users and reports | Registration, login, roles, suspension; reports about an adoption | HUANG TIANYI |

## Project structure

| Folder | Contents |
| --- | --- |
| `src/main/java/.../model` | Entity classes and status types |
| `src/main/java/.../repository` | Queries (Spring Data JPA) |
| `src/main/java/.../service` | Business rules and transactions |
| `src/main/java/.../controller` and `form` | Routes and input validation |
| `src/main/resources/templates` | Thymeleaf pages |
| `src/main/resources/db/migration` | SQL scripts for the tables and the sample data |
| `src/test/java` | Unit tests and the comparison of ORM and JDBC |
| `docs` | Test plan with 16 functional and security test cases |

## Tests

`sh mvnw test` runs all tests. They need the same database and the same environment variable. The comparison of ORM and JDBC is saved in `target/orm-evaluation.txt`.

## Third-party material

Bootstrap 5.3.9 (MIT) and the fonts Gabarito and Figtree (SIL Open Font License 1.1) are stored in the project. The animal drawings were generated with ChatGPT for this project. All people and animals in the sample data are fictional.
