# ⚡ Modularization, Virtualization, and Docker Workshop

> Final delivery of a custom Java IoC web framework (no Spring in production runtime), containerized with Docker, published to Docker Hub, and deployed on AWS EC2.

![Java](https://img.shields.io/badge/Java-17-red?logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9+-blue?logo=apachemaven&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?logo=docker&logoColor=white)
![AWS](https://img.shields.io/badge/AWS-EC2-orange?logo=amazonaws&logoColor=white)
![Tests](https://img.shields.io/badge/Tests-7_Passing-brightgreen)

---

## 🎯 Project Scope

This project implements the workshop requirements end-to-end:

- Maven Java project (Java 17) with clean structure.
- Custom IoC annotations and reflection-based route dispatch.
- Concurrent request handling with a fixed thread pool.
- Graceful shutdown using a JVM shutdown hook.
- Docker image build and multi-container execution.
- Docker Compose setup (web + Mongo service).
- Docker Hub image publishing.
- AWS EC2 deployment evidence.

What makes this delivery different from a basic workshop submission:

- A custom mini-framework was built instead of relying on Spring runtime.
- The server lifecycle was designed as a production-style flow: start, serve concurrently, stop gracefully.
- Documentation is evidence-driven: every key phase (build, test, Docker, Docker Hub, AWS) is backed by screenshots and video.

---

## ✅ Rubric Checklist

### Deliverables

- [x] Code hosted in GitHub repository.
- [x] Complete `.gitignore` file included.
- [x] Complete `README.md` in English.
- [x] Valid Maven structure: `pom.xml`, `src/main/java`, `src/test/java`.
- [x] No `target/` artifacts committed.
- [x] Docker and AWS deployment guides included.

### Design and Architecture

- [x] Framework supports concurrent requests.
- [x] Graceful shutdown implemented with runtime hook.
- [x] Architecture and class responsibilities documented.
- [x] Functional requirements implemented (`/hello`, `/greeting`).
- [x] Deployed in Docker and AWS EC2.
- [x] Installation/usage/deployment documented.
- [x] Automated tests included with evidence.

---

## 🏗️ Architecture Summary

### Core Components

- `MicroServer`:
  - Accept loop over `ServerSocket`.
  - Concurrent processing with `ExecutorService` (`newFixedThreadPool(16)`).
  - Graceful stop via `Runtime.getRuntime().addShutdownHook(...)` + `stop()`.
- `RouteRegistry`:
  - Stores path -> handler mapping.
- `RequestHandler`:
  - Resolves `@RequestParam` values.
  - Invokes controller methods via reflection.
- Annotations:
  - `@RestController`, `@GetMapping`, `@RequestParam`.
- Controller:
  - `HelloController` exposes `/hello` and `/greeting?name=...`.

### Concurrency and Shutdown

- Concurrency model: fixed thread pool (16 workers).
- Graceful shutdown:
  - Stops accept loop.
  - Closes socket safely.
  - Shuts down executor.

### Request Lifecycle (Inside the Framework)

1. Client sends `GET /greeting?name=World`.
2. `MicroServer` accepts the socket connection.
3. `HttpRequest` parses method, path, and query params.
4. `RouteRegistry` resolves the handler for the path.
5. `RequestHandler` injects `@RequestParam` values and invokes the method via reflection.
6. `HttpResponse` builds status line, headers, and body.
7. Response is written back to the socket.

### Architecture Diagrams (Mermaid)

#### 1) Runtime Architecture

```mermaid
flowchart LR
  %% Client and edge
  C[Browser or HTTP Client]:::client -->|GET /greeting?name=World| N[Host Network Port 6000]:::edge

  %% Server runtime
  subgraph S[Java Runtime - MicroServerApplication]
    direction LR
    M[MicroServer]:::core --> A[Accept Loop\nServerSocket.accept]:::core
    A --> P[ExecutorService\nFixed Thread Pool 16]:::core
    P --> H[handleClient]:::core
    H --> RQ[HttpRequest Parser]:::http
    H --> RH[RequestHandler]:::route
    RH --> RR[RouteRegistry]:::route
    RH --> CT[HelloController]:::app
    RH --> AN[Annotation Layer\nRequestParam\nGetMapping\nRestController]:::anno
    H --> RS[HttpResponse Builder]:::http
  end

  N --> M
  RS -->|HTTP 200 JSON| C

  %% Deployment context
  subgraph D[Deployment]
    direction TB
    DK[Docker Container\nPort 6000]:::deploy
    HUB[Docker Hub\nandereci/modularize-docker-intro]:::deploy
    EC2[AWS EC2 Instance\nDocker Engine]:::deploy
  end

  M -. packaged as image .-> DK
  DK -. push/pull .-> HUB
  HUB -. deploy .-> EC2

  classDef client fill:#f7f3e8,stroke:#b08968,color:#3b2f2f,stroke-width:1.5px;
  classDef edge fill:#e8f3ff,stroke:#3a86ff,color:#1b263b,stroke-width:1.5px;
  classDef core fill:#fff7d6,stroke:#f4a261,color:#2d3142,stroke-width:1.5px;
  classDef http fill:#e3fcef,stroke:#2a9d8f,color:#1b4332,stroke-width:1.5px;
  classDef route fill:#fde2e4,stroke:#e76f51,color:#4a1c1c,stroke-width:1.5px;
  classDef app fill:#efe9ff,stroke:#6a4c93,color:#3c1361,stroke-width:1.5px;
  classDef anno fill:#f1f5f9,stroke:#64748b,color:#0f172a,stroke-width:1.5px,stroke-dasharray: 5 3;
  classDef deploy fill:#e6f7ff,stroke:#0ea5e9,color:#0c4a6e,stroke-width:1.5px;
```

#### 2) Request Sequence

```mermaid
sequenceDiagram
  autonumber
  participant U as User
  participant B as Browser
  participant S as MicroServer
  participant T as Worker Thread
  participant Q as HttpRequest
  participant RH as RequestHandler
  participant RR as RouteRegistry
  participant HC as HelloController
  participant P as HttpResponse

  U->>B: Open /greeting?name=World
  B->>S: TCP + HTTP GET
  S->>T: submit(handleClient)
  T->>Q: parse raw HTTP request
  Q-->>T: method/path/query
  T->>RH: handle(request)
  RH->>RR: resolve handler by path
  RR-->>RH: method + controller
  RH->>HC: invoke greeting(name)
  HC-->>RH: JSON payload
  RH->>P: build 200 OK response
  P-->>T: bytes
  T-->>B: HTTP response
  B-->>U: Render JSON result

  Note over S,T: Concurrency guaranteed by fixed thread pool
  Note over S: ShutdownHook triggers stop() and closes socket gracefully
```

#### 3) Server Lifecycle and Graceful Shutdown

```mermaid
stateDiagram-v2
  [*] --> Boot
  Boot --> BindSocket: create ServerSocket(port)
  BindSocket --> Running: register ShutdownHook

  state Running {
    [*] --> Accepting
    Accepting --> Dispatching: accept client socket
    Dispatching --> Handling: submit to executor
    Handling --> Accepting: write response and close client socket
  }

  Running --> Stopping: SIGINT/SIGTERM or stop()
  Stopping --> ClosingSocket: running=false
  ClosingSocket --> ExecutorShutdown: serverSocket.close()
  ExecutorShutdown --> Stopped: executor.shutdown()
  Stopped --> [*]
```

### Design Decisions and Quality Attributes

- Performance: thread pool avoids creating a new thread per request under load.
- Reliability: unknown routes return explicit `404` responses.
- Maintainability: routing, request parsing, and execution are separated into focused classes.
- Portability: Docker image runs the same build output locally and in EC2.
- Operability: graceful stop avoids abrupt socket termination and orphan worker threads.

### Key Files and Responsibilities

- `src/main/java/co/edu/escuelaing/modularizedocker/framework/server/MicroServer.java`: socket loop, concurrency, shutdown.
- `src/main/java/co/edu/escuelaing/modularizedocker/framework/http/HttpRequest.java`: low-level HTTP request parsing.
- `src/main/java/co/edu/escuelaing/modularizedocker/framework/http/HttpResponse.java`: HTTP response serialization.
- `src/main/java/co/edu/escuelaing/modularizedocker/framework/routing/RouteRegistry.java`: path-to-handler map.
- `src/main/java/co/edu/escuelaing/modularizedocker/framework/routing/RequestHandler.java`: reflection dispatch + parameter binding.
- `src/main/java/co/edu/escuelaing/modularizedocker/app/controllers/HelloController.java`: demo endpoints for validation.

---

## 📁 Repository Structure

```text
modularize-docker-intro/
├── README.md
├── LICENSE
├── .gitignore
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── DOCKER_DEPLOYMENT_GUIDE.md
├── AWS_DEPLOYMENT_GUIDE.md
├── deployment_demo.mp4
├── images/
│   ├── mvn_build_success.png
│   ├── local_greeting.png
│   ├── test_results.png
│   ├── docker_images.png
│   ├── docker_ps.png
│   ├── greeting_ports.png
│   ├── docker_dashboard.png
│   ├── docker_compose_services.png
│   ├── dockerhub_repo_terminal.png
│   ├── dockerhub_instance.png
│   ├── aws_ec2_list.png
│   ├── aws_security_group.png
│   ├── aws_ssh_connect.png
│   ├── aws_docker_ps.png
│   └── aws_remote_greeting.png
└── src/
    ├── main/java/co/edu/escuelaing/modularizedocker/
    │   ├── MicroServerApplication.java
    │   ├── app/controllers/HelloController.java
    │   └── framework/
    │       ├── annotations/
    │       │   ├── RestController.java
    │       │   ├── GetMapping.java
    │       │   └── RequestParam.java
    │       ├── http/
    │       │   ├── HttpRequest.java
    │       │   └── HttpResponse.java
    │       ├── routing/
    │       │   ├── RouteRegistry.java
    │       │   └── RequestHandler.java
    │       └── server/MicroServer.java
    └── test/java/co/edu/escuelaing/modularizedocker/
        ├── HttpRequestTest.java
        ├── RouteRegistryTest.java
        ├── RequestHandlerTest.java
        └── MicroServerIntegrationTest.java
```

### Structure Explanation

- Root config files:
  - `pom.xml`: Java 17 build, test plugins, and dependency copy to `target/dependency`.
  - `Dockerfile`: container runtime based on `eclipse-temurin:17-jre-jammy`.
  - `docker-compose.yml`: multi-service setup (`web` + `db`).
- Deployment guides:
  - `DOCKER_DEPLOYMENT_GUIDE.md`: local container build/run/push workflow.
  - `AWS_DEPLOYMENT_GUIDE.md`: EC2 deployment procedure and verification.
- Application code (`src/main/...`):
  - `framework/annotations`: custom IoC annotations.
  - `framework/http`: low-level request/response abstractions.
  - `framework/routing`: route registry and reflection-based dispatcher.
  - `framework/server`: concurrent socket server + graceful shutdown logic.
  - `app/controllers`: endpoint implementations used to validate the framework.
- Tests (`src/test/...`):
  - Unit tests for parsing, routing, and request handling.
  - Integration test validating startup, socket request handling, and graceful stop.
- Evidence assets:
  - `images/`: screenshots used as proof for build, testing, Docker, Docker Hub, and AWS phases.
  - `deployment_demo.mp4`: complete end-to-end demo video.

---

## 🚀 Run Locally

### Prerequisites

- Java 17+
- Maven 3.9+

### Build and Test

```bash
mvn clean test
mvn clean install
```

### Start Application

Windows:

```bash
java -cp "target/classes;target/dependency/*" co.edu.escuelaing.modularizedocker.MicroServerApplication
```

Linux/macOS:

```bash
java -cp "target/classes:target/dependency/*" co.edu.escuelaing.modularizedocker.MicroServerApplication
```

### Endpoints

- `http://127.0.0.1:6000/hello`
- `http://127.0.0.1:6000/greeting?name=World`

---

## 🐳 Docker

### Build Image

```bash
docker build --tag spring-docker-primer .
```

### Run 3 Container Instances

```bash
docker run -d -p 34000:6000 --name springdocker1 spring-docker-primer
docker run -d -p 34001:6000 --name springdocker2 spring-docker-primer
docker run -d -p 34002:6000 --name springdocker3 spring-docker-primer
```

Access:

- `http://127.0.0.1:34000/greeting?name=World`
- `http://127.0.0.1:34001/greeting?name=World`
- `http://127.0.0.1:34002/greeting?name=World`

### Docker Compose (Web + Mongo)

```bash
docker-compose up -d
docker ps
```

Service URL:

- `http://127.0.0.1:8087/greeting?name=World`

---

## 🐙 Docker Hub

Published image reference used in this workshop:

```bash
docker tag spring-docker-primer:latest andereci/modularize-docker-intro:latest
docker login
docker push andereci/modularize-docker-intro:latest
```

---

## ☁️ AWS EC2 Deployment

High-level flow completed:

1. EC2 instance launched.
2. Security group configured (SSH + app port).
3. Docker installed and started.
4. Docker image pulled from Docker Hub.
5. Container started and endpoint tested remotely.

Detailed step-by-step instructions are in:

- `DOCKER_DEPLOYMENT_GUIDE.md`
- `AWS_DEPLOYMENT_GUIDE.md`

---

## 🧪 Automated Testing

Current automated suite covers:

- HTTP request parsing.
- Route registration and lookup.
- Request handling with default params.
- 404 behavior.
- Integration test for startup, request serving, and graceful stop.

Run tests:

```bash
mvn test
```

Test classes in this repository:

- `HttpRequestTest`: verifies parsing and URL-decoding behavior.
- `RouteRegistryTest`: validates registration and lookup contract.
- `RequestHandlerTest`: validates personalized greeting, default parameter handling, and `404` behavior.
- `MicroServerIntegrationTest`: verifies startup, real socket request handling, and graceful stop.

---

## 📸 Evidence

### Local and Tests

![Maven Build Success](images/mvn_build_success.png)
Build pipeline verification. This screenshot proves Maven compiles, executes tests, and generates artifacts required for containerization.

![Local Greeting Endpoint](images/local_greeting.png)
Functional local execution proof. It shows the custom server answering `/greeting` on the expected port and response format.

![Test Results](images/test_results.png)
Quality evidence. It confirms automated tests run successfully and support the reliability claims in the rubric.

### Docker Evidence

![Docker Images](images/docker_images.png)
Image creation evidence. It confirms the project is successfully containerized and tagged in the local Docker engine.

![Docker PS](images/docker_ps.png)
Runtime container evidence. It proves multiple independent instances are running concurrently with port mapping.

![Greeting Through Mapped Ports](images/greeting_ports.png)
Scalability behavior evidence. It shows the same service reachable through different mapped ports, validating replicated container instances.

![Docker Dashboard](images/docker_dashboard.png)
Visual orchestration evidence from Docker Desktop, confirming container status and health at a glance.

![Docker Compose Services](images/docker_compose_services.png)
Compose evidence. It shows the web service running together with MongoDB as a multi-service setup.

### Docker Hub Evidence

![Docker Hub Repo from Terminal](images/dockerhub_repo_terminal.png)
Publishing evidence from CLI. It proves the image was retagged and pushed to the remote registry.

![Docker Hub Instance](images/dockerhub_instance.png)
Registry-side evidence. It validates that the repository and pushed tag are visible in Docker Hub.

### AWS Evidence

![AWS EC2 List](images/aws_ec2_list.png)
Infrastructure evidence. It confirms the EC2 instance used for deployment exists and is running.

![AWS Security Group](images/aws_security_group.png)
Network access evidence. It shows inbound rules configured to allow SSH and application traffic.

![AWS SSH Connection](images/aws_ssh_connect.png)
Operational evidence. It proves direct shell access to the cloud instance where deployment commands were executed.

![AWS Docker PS](images/aws_docker_ps.png)
Cloud runtime evidence. It confirms the application container is running inside EC2.

![AWS Remote Greeting](images/aws_remote_greeting.png)
End-to-end deployment proof. It demonstrates external access to the cloud-hosted container endpoint.

### Video Evidence

- `deployment_demo.mp4`

Narrated full-flow evidence. The video shows local build/test, Docker build and run, Docker Hub push, and AWS EC2 execution in one continuous demonstration.

---

## 🌈 What Was Implemented Creatively

- Built a mini-framework with annotation-based routing to mirror core IoC concepts in a lightweight way.
- Added reflection-driven parameter injection (`@RequestParam`) instead of hardcoded endpoint parsing.
- Introduced a graceful lifecycle API (`start`/`stop`) to support both runtime shutdown hooks and integration tests.
- Validated behavior at multiple levels: unit tests for components plus integration test over real sockets.
- Produced a complete deployment narrative with technical evidence, not just commands.

---

## 🛠️ Tech Stack

| Technology | Use |
| --- | --- |
| Java 17 | Main language |
| Maven | Build and dependency management |
| JUnit 5 | Automated tests |
| Docker | Containerization |
| Docker Compose | Multi-service orchestration |
| Docker Hub | Image registry |
| AWS EC2 | Cloud deployment |

---

## 👤 Author

Andersson David Sanchez Mendez

GitHub: [AnderssonProgramming](https://github.com/AnderssonProgramming)

---

## 📄 License

Licensed under MIT. See `LICENSE`.
