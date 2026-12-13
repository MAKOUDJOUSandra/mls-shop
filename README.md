# MLS Shop

Clothing e-commerce web application, built step by step for the PPAW course
(Web Application Design Paradigms, 3iL Ingenieurs - ??tefan cel Mare? University of Suceava, 2026-2027).

## Stack

- Back end: Java 21, Spring Boot, Spring Data JPA / Hibernate (ORM code first),
  Flyway migrations, REST API, Thymeleaf (MVC admin pages), MapStruct,
  Caffeine cache, SLF4J / Logback
- Front end: React (Vite) with React Router
- Database: PostgreSQL 17

## Repository layout

| Folder | Content |
|---|---|
| `mls-shop-codefirst/` | Spring Boot application (API, services, ORM, MVC admin pages) |
| `mls-shop-frontend/` | React application (shop for customers, screens for the administrator) |
| `deploy/` | IIS reverse proxy configuration used to publish the application |

## Quick start (development)

1. Create an empty PostgreSQL database named `mls_shop_codefirst`:
   `CREATE DATABASE mls_shop_codefirst;`
   The tables and the demo data are created by the Flyway migrations at the first start.
2. Give the database password to the application through an environment variable
   (the repository only contains the placeholder `CHANGE_ME`):
   `$env:DB_PASSWORD="your_password"` (PowerShell).
3. Start the API (port 8090), from IntelliJ (`MlsShopCodefirstApplication`) or with
   `cd mls-shop-codefirst` then `.\mvnw.cmd spring-boot:run` (JAVA_HOME must point to a JDK 21).
4. Start the front end:
   `cd mls-shop-frontend`, `npm install`, `npm run dev`, then open http://localhost:5173

## Demo sign-in

The sign-in is a demonstration: an e-mail address is enough, there is no password.
It is NOT real security: the API is not protected and the roles are only checked in the
React application. Customers and an administrator are created by the migrations
(for example `lucas.dupont@example.com` is a customer, and `admin@mlsshop.test` is the administrator).

## Documentation

The full project documentation (design, implementation, use) is in the [`docs/`](docs/) folder:

- [Documentation (French, PDF)](docs/documentation_projet_MLS_Shop_FR.pdf)
- [Documentation (English, PDF)](docs/project_documentation_MLS_Shop_EN.pdf)

## Notes

- The lab test harnesses (`console` package) and the object lifetime demo (`demo` package)
  are disabled by default. Each one is enabled with a property such as `app.cart-test=true`.
