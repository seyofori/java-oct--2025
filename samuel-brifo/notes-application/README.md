# Notes 5.0

Manage notes with this application.

## Description

This application makes you creates notes, read notes, search notes, list and delete notes.

## Getting Started

Before we start,
8088 is backend port for Notes SpringBoot application.
5432 is database port for postgres
5173 is Vite/React port for the UI

Docker containers acknowledges these ports. :)

Application is started with docker-compose.

Backend application is in Java SpringBoot
<br>

Frontend application is in React/Vite

APIs are documented with Swagger for your development purposes.

Load documentation at  ```http://localhost:8088/swagger-ui.html```


### Dependencies

Maven,Docker, Java, Postgres

### Installing

stable versions of Maven, Docker, Java, Postgres, nodejs

### Executing program

Service is started as a single instance as docker compose.
```docker-compose up --build```

Service can also be started decoupled as individual docker containers i.e db, backend, frontend using with their corresponding Dockerfile as well.

With regards to maven, backend Dockerfile handles build process, don't worry about that :)

Tests are included in the build process. 

### Issues executing on single instance

## Database
Run this command to decouple database from single instance run.
```docker-compose up -d```

If encountering issues with the database, Dockerfile for development db exists in src/main/resources/db/docker.
This will have to be created as a container. 


## API
Run this command to start the backend service to the database
```docker run -d -p 8088:8088 <docker_container_image_for_backend_service>```

## UI
Run this command to start the front-end service to the backend service
```docker run -d -p 5173:5173 <docker_container_image_for_frontend_application>```

Still having issues? docker-compose.yml has docker enteries for all services. 

### Author

Samuel Brifo

