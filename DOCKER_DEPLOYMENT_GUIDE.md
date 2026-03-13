# 🐳 Docker Deployment Guide

This guide walks you step by step from a compiled Java application to a running set of Docker containers (including a multi‑container setup with MongoDB). The commands apply both to the warm‑up **Spring Boot** application and to your **custom IoC framework** — just update the package and main class names when needed.

> Tip: keep this file open during the workshop and check off each step as you go.

---

## 1️⃣ Prepare the Maven Build

From the root of your project (where `pom.xml` lives):

```bash
mvn clean install
```

You should see `BUILD SUCCESS` and, inside `target/`, both:

- `target/classes` – compiled `.class` files
- `target/dependency/` – all runtime dependencies (`.jar` files) copied by the `maven-dependency-plugin`

If `target/dependency/` is missing, revisit the plugin configuration in `pom.xml`.

---

## 2️⃣ Write the Dockerfile

Create a file named `Dockerfile` in the project root:

```dockerfile
FROM eclipse-temurin:17-jre-jammy

WORKDIR /usrapp/bin

# Port consumed by the Java app inside the container
ENV PORT=6000

# Copy compiled classes and dependency jars from the host into the image
COPY target/classes /usrapp/bin/classes
COPY target/dependency /usrapp/bin/dependency

# Replace this main class with your own framework or Spring app main
CMD ["java", "-cp", "./classes:./dependency/*", "co.edu.escuelaing.dockerworkshop.RestServiceApplication"]
```

For your final framework, adjust the main class, for example:

```dockerfile
CMD ["java", "-cp", "./classes:./dependency/*", "co.edu.escuelaing.myframework.MicroServer"]
```

---

## 3️⃣ Build the Docker Image

From the project root:

```bash
docker build --tag spring-docker-primer .
```

List images to confirm:

```bash
docker images
```

You should see something like:

```text
REPOSITORY             TAG       IMAGE ID       CREATED          SIZE
spring-docker-primer   latest    0c5dd4c040f2   49 seconds ago   514MB
eclipse-temurin        17-jre-jammy  db530b5a3ccf   39 hours ago    511MB
```

Capture a screenshot and save it as `images/docker_images.png`.

---

## 4️⃣ Run Multiple Containers

Start three containers from the same image, mapping the internal port `6000` to three different host ports:

```bash
docker run -d -p 34000:6000 --name springdocker1 spring-docker-primer
docker run -d -p 34001:6000 --name springdocker2 spring-docker-primer
docker run -d -p 34002:6000 --name springdocker3 spring-docker-primer
```

Check that they are running:

```bash
docker ps
```

Example output:

```text
CONTAINER ID   IMAGE                 COMMAND                  STATUS   PORTS                     NAMES
4e44267d49c0   spring-docker-primer  "java -cp ./classes:…"   Up      0.0.0.0:34002->6000/tcp   springdocker3
dd96c59d9798   spring-docker-primer  "java -cp ./classes:…"   Up      0.0.0.0:34001->6000/tcp   springdocker2
45f9b2769633   spring-docker-primer  "java -cp ./classes:…"   Up      0.0.0.0:34000->6000/tcp   springdocker1
```

Capture this as `images/docker_ps.png`.

Test each instance from your browser:

- `http://localhost:34000/greeting`
- `http://localhost:34001/greeting`
- `http://localhost:34002/greeting`

For your own framework, replace `/greeting` with one of your endpoints (e.g., `/hello`).

---

## 5️⃣ Use Docker Compose (Web + MongoDB)

Create a `docker-compose.yml` file in the project root:

```yaml
version: '2'

services:
  web:
    build:
      context: .
      dockerfile: Dockerfile
    container_name: web
    ports:
      - "8087:6000"

  db:
    image: mongo:3.6.1
    container_name: db
    volumes:
      - mongodb:/data/db
      - mongodb_config:/data/configdb
    ports:
      - "27017:27017"
    command: mongod

volumes:
  mongodb:
  mongodb_config:
```

Bring the composition up in the background:

```bash
docker-compose up -d
```

Verify:

```bash
docker ps
```

You should see at least two containers: `web` and `db`. Capture a screenshot (`images/docker_compose_services.png`).

You can now point your browser to:

- `http://localhost:8087/greeting` (Spring example)
- or the appropriate path for your framework.

---

## 6️⃣ Cleaning Up

To stop and remove the containers created with `docker-compose`:

```bash
docker-compose down
```

To stop and remove the standalone containers:

```bash
docker stop springdocker1 springdocker2 springdocker3
docker rm springdocker1 springdocker2 springdocker3
```

Remove the image (optional):

```bash
docker rmi spring-docker-primer
```

---

## 7️⃣ Tagging and Pushing to Docker Hub (Preview)

You will push this same image to Docker Hub before deploying to AWS.

```bash
# After creating a repo like youruser/firstspringwebapprepo
docker tag spring-docker-primer youruser/firstspringwebapprepo:latest

docker login

docker push youruser/firstspringwebapprepo:latest
```

For full details, see the **Docker Hub** section in the main `README.md`.

When this guide works end‑to‑end on your machine, you are ready to move on to the AWS deployment.
