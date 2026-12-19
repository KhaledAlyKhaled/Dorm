# Dorm API

Project source for project 05-dorm. The database schema is in `schema.sql`; run it once against the `dorm` PostgreSQL database before starting the application.

The application uses Java 21, Spring WebMVC, Spring Data JPA, Bean Validation, and PostgreSQL. It maps the existing `buildings`, `rooms`, and `students` tables with `ddl-auto=validate`.

Open this directory in IntelliJ and run `src/main/java/com/dorm/DormApplication.java`.

Endpoints:

- `/api/buildings`: CRUD and `GET /{id}/rooms`
- `/api/rooms`: CRUD, `GET ?free=true`, and `GET /{id}/students`
- `/api/students`: CRUD and `PUT /{id}/room`

Import `Dorm.postman_collection.json` into Postman. Connection settings are in `src/main/resources/application.properties`.
