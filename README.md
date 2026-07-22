# Multithreaded CSV/TXT Processing Engine (csv-challenge)

[![Continuous Integration Pipeline](https://github.com/LeobasCordero/csv-challenge/actions/workflows/ci.yml/badge.svg)](https://github.com/LeobasCordero/csv-challenge/actions/workflows/ci.yml)
[![Java 21](https://img.shields.io/badge/Java-21-orange.svg)](https://oracle.com/java/)
[![Spring Boot 3.3](https://img.shields.io/badge/Spring%20Boot-3.3.0-green.svg)](https://spring.io/projects/spring-boot)
[![Vite + React](https://img.shields.io/badge/Frontend-React%2018%20%2B%20Vite-blue.svg)](https://vitejs.dev/)
[![Coverage](https://img.shields.io/badge/JaCoCo%20Coverage-85%25-brightgreen.svg)](backend/build/reports/jacoco/test/html/index.html)

A high-performance containerized engine built with **Java 21**, **Spring Boot 3**, **PostgreSQL 16**, **Redpanda Kafka**, **DuckDB**, and **React 18 + Vite** to process, validate, deduplicate, and ingest ultra-large CSV/TXT datasets (1GB+ scale) across **5 multithreaded strategies**.

---

## 🌐 Language Navigation / Navegación de Idioma
- [English Documentation](#-english-documentation)
- [Documentación en Español](#-documentación-en-español)

---

# 🇬🇧 English Documentation

## 🚀 Architectural Overview & 5 Processing Strategies

The application benchmarks 5 distinct data processing strategies categorized into **Core JVM Strategies** (Main Benchmark Engine) and **Alternative Techniques** (Dedicated Analytics Engine).

```mermaid
flowchart TD
    Dataset[("Raw CSV/TXT Dataset (1GB+)")] --> Orchestrator["Strategy Orchestrator Engine"]
    
    subgraph CoreJVM ["Core JVM Ingestion Strategies"]
        Orchestrator --> S1["Strategy 1: Concurrent pg_copy (NIO Buffer)"]
        Orchestrator --> S2["Strategy 2: Virtual Threads (Project Loom JDBC)"]
        Orchestrator --> S3["Strategy 3: Redpanda Event Streaming (Producer-Consumer)"]
    end
    
    subgraph AltTech ["Alternative Techniques Engines"]
        Orchestrator --> S4["Strategy 4: Unix Shell Parallel Pipeline (awk + psql)"]
        Orchestrator --> S5["Strategy 5: DuckDB Vectorized Engine (SIMD Execution)"]
    end
    
    S1 --> PG[("PostgreSQL 16 Database")]
    S2 --> PG
    S3 --> Redpanda["Redpanda Kafka Cluster"] --> PG
    S4 --> PG
    S5 --> DuckDB["DuckDB In-Memory Engine"]
```

---

### 1. Strategy 1: Concurrent Memory-Mapped `pg_copy` (NIO + PostgreSQL COPY)
* **Category**: Core JVM Ingestion
* **Mechanism**: Uses Java NIO (`FileChannel`, `ByteBuffer`) to slice large files into binary memory chunks. Streams data directly into PostgreSQL using the native `CopyManager` / `CopyIn` protocol over high-speed STDIN channels, bypassing SQL statement parsing overhead.
* **Key Features**: Direct byte-stream transfer, lowest CPU overhead per row, thread-safe checkpoint offsets.

```mermaid
sequenceDiagram
    participant File as NIO FileChannel
    participant Buffer as ByteBuffer Pool
    participant Worker as Worker Thread
    participant CopyMgr as PostgreSQL CopyManager
    participant DB as PostgreSQL 16
    
    File->>Buffer: Memory-mapped chunk read
    Buffer->>Worker: Parse row delimiters (\n)
    Worker->>CopyMgr: writeToCopy(byte[] buffer)
    CopyMgr->>DB: Direct STDIN Binary Copy Protocol
```

---

### 2. Strategy 2: Virtual Threads Parallel Batching (Project Loom + Spring JDBC)
* **Category**: Core JVM Ingestion
* **Mechanism**: Leverages **Java 21 Project Loom** lightweight Virtual Threads (`Executors.newVirtualThreadPerTaskExecutor()`). Hundreds of virtual threads concurrently process dataset partitions and execute batch INSERT statements using Spring `JdbcTemplate.batchUpdate`.
* **Key Features**: High concurrency without OS thread context switching, automatic thread parking on I/O wait, adaptive batch sizing.

```mermaid
flowchart LR
    File[CSV Dataset] --> Partitioner[File Partitioner]
    Partitioner --> VT1[Virtual Thread 1]
    Partitioner --> VT2[Virtual Thread 2]
    Partitioner --> VTN[Virtual Thread N]
    
    VT1 --> Pool[HikariCP Connection Pool]
    VT2 --> Pool
    VTN --> Pool
    
    Pool --> DB[(PostgreSQL 16)]
```

---

### 3. Strategy 3: Event Streaming Producer-Consumer (Redpanda Kafka)
* **Category**: Core JVM Ingestion
* **Mechanism**: Event-driven decoupling using Redpanda (Kafka-compatible). The **Producer Agent** reads CSV chunks and emits record events to a Redpanda topic (`csv-records-topic`). Concurrent **Consumer Workers** poll records in batch, execute validation, and write to PostgreSQL.
* **Key Features**: Real-time event stream monitoring, live Producer/Consumer metrics, resilient backpressure handling.

```mermaid
flowchart TD
    File[CSV File] --> Producer[Producer Agent]
    Producer --> Topic[("Redpanda Topic: csv-records-topic")]
    
    subgraph Workers ["Consumer Worker Group"]
        Topic --> C1[Consumer Worker 1]
        Topic --> C2[Consumer Worker 2]
        Topic --> C3[Consumer Worker 3]
    end
    
    C1 --> DB[(PostgreSQL 16)]
    C2 --> DB
    C3 --> DB
```

---

### 4. Strategy 4: Unix Shell Parallel Pipeline (Alternative Technique)
* **Category**: Alternative Technique
* **Mechanism**: Invoked via Java `ProcessBuilder`. Combines native Unix tools (`awk`, `split`, `GNU parallel`) and the native `psql` command-line client to perform multi-core parallel ingestion directly at the OS kernel level.
* **Key Features**: Zero JVM memory allocation overhead, OS-level thread scheduling, native client execution.

```mermaid
flowchart LR
    PB[ProcessBuilder] --> Shell[Unix Shell Process]
    Shell --> Split[split / awk chunking]
    Split --> Parallel[GNU parallel]
    Parallel --> PSQL[Native psql COPY]
    PSQL --> DB[(PostgreSQL 16)]
```

---

### 5. Strategy 5: DuckDB High-Speed Vectorized Engine (Alternative Technique)
* **Category**: Alternative Technique
* **Mechanism**: Uses the embedded DuckDB C++ vectorized query engine via JDBC. Queries CSV/TXT files directly in-memory using SIMD vector instructions without preliminary SQL database ingestion.
* **Key Features**: Vectorized SIMD execution, zero-copy CSV reading, ultra-fast analytical aggregation queries.

```mermaid
flowchart LR
    CSV[Raw CSV/TXT File] --> DuckDB["DuckDB Vectorized Engine (C++)"]
    DuckDB --> Vector[SIMD Vector Execution]
    Vector --> Result[Analytics / Query Result]
```

---

## 📊 Feature & Strategy Matrix

| Capability | Strategy 1: `pg_copy` | Strategy 2: Virtual Threads | Strategy 3: Redpanda | Strategy 4: Unix Shell Script | Strategy 5: DuckDB Engine |
|---|---|---|---|---|---|
| **Category** | Core JVM | Core JVM | Core JVM | Alternative Technique | Alternative Technique |
| **Duration Tracking** | Yes | Yes | Yes | Yes | Yes |
| **Execution History Logging** | Yes | Yes | Yes | Yes | Yes |
| **Interactive Pause/Resume** | Yes | Yes | Yes | No (OS Script limit) | No (Engine execution) |
| **Checkpoint Resumption** | Yes | Yes | Yes | No | No |
| **PostgreSQL Ingestion** | Direct STDIN | Spring JDBC Batch | Consumer Workers | Native `psql` | No (In-Memory Engine) |
| **Live Telemetry Stream** | Yes | Yes | Yes (Redpanda Monitor) | Yes | Yes |

---

## 🛠️ Technology Stack & Requirements

* **Backend**: Java 21, Spring Boot 3.3.0, Gradle, PostgreSQL 16, Redpanda Kafka, DuckDB 0.10.2, Liquibase.
* **Frontend**: React 18, Vite, TypeScript, Lucide React, Recharts, Vitest.
* **DevOps**: Docker, Docker Compose, GitHub Actions CI/CD.

---

## 💻 Getting Started (Local Development)

### 1. Prerequisites
- **Docker Desktop** (version 24+)
- **Java 21 JDK**
- **Node.js 20+**

### 2. Launch Infrastructure Services
```bash
# Start PostgreSQL, Redpanda, and Redis containers
docker-compose up -d
```

### 3. Start Backend Application
```bash
cd backend
./gradlew bootRun
```
*Backend runs on `http://localhost:8080`*

### 4. Start Frontend Web Application
```bash
cd frontend
npm install
npm run dev
```
*Frontend UI runs on `http://localhost:5173`*

### 5. AI Assistant & Gemini Tool Calling Setup (Optional)
The AI Assistant includes support for **Tool Calling** using **LangChain4j** and **Google Gemini (gemini-1.5-flash)**.
- To activate it, set the `GEMINI_API_KEY` environment variable on your system:
  ```bash
  # Windows PowerShell
  $env:GEMINI_API_KEY="your-gemini-api-key-here"

  # Linux/macOS
  export GEMINI_API_KEY="your-gemini-api-key-here"
  ```
- Alternatively, you can specify `GEMINI_API_KEY` inside a Spring configuration properties file or environment.
- **Fallback**: If `GEMINI_API_KEY` is not present, the system automatically falls back to deterministic rule-based (regex) agents, allowing the application to build and run completely offline without external credentials.

---

# 🇪🇸 Documentación en Español

## 🚀 Visión General y Explicación de las 5 Estrategias

La aplicación evalúa y compara 5 estrategias de procesamiento multihilo clasificadas en **Estrategias Principales JVM** (Motor Principal de Benchmark) y **Técnicas Alternativas** (Motor Analítico Dedicado).

```mermaid
flowchart TD
    Dataset[("Dataset CSV/TXT (1GB+)")] --> Orchestrator["Orquestador de Estrategias"]
    
    subgraph CoreJVM ["Estrategias Principales JVM"]
        Orchestrator --> S1["Estrategia 1: pg_copy Concurrente (NIO Buffer)"]
        Orchestrator --> S2["Estrategia 2: Virtual Threads (Project Loom JDBC)"]
        Orchestrator --> S3["Estrategia 3: Redpanda Event Streaming (Productor-Consumidor)"]
    end
    
    subgraph AltTech ["Técnicas Alternativas"]
        Orchestrator --> S4["Estrategia 4: Pipeline Unix Shell (awk + psql)"]
        Orchestrator --> S5["Estrategia 5: DuckDB Vectorizado (Ejecución SIMD)"]
    end
    
    S1 --> PG[("Base de Datos PostgreSQL 16")]
    S2 --> PG
    S3 --> Redpanda["Cluster Redpanda Kafka"] --> PG
    S4 --> PG
    S5 --> DuckDB["Motor In-Memory DuckDB"]
```

---

### 1. Estrategia 1: `pg_copy` Concurrente Mapeado en Memoria (NIO + PostgreSQL COPY)
* **Categoría**: Ingesta Principal JVM
* **Mecanismo**: Utiliza canales NIO de Java (`FileChannel`, `ByteBuffer`) para dividir archivos gigantescos en bloques de memoria binaria. Transfiere datos directamente hacia PostgreSQL utilizando el protocolo nativo `CopyManager` / `CopyIn` sobre canales STDIN, omitiendo el costo de análisis de sentencias SQL.
* **Características Clave**: Transferencia directa por flujo de bytes, mínimo consumo de CPU por fila, puntos de control (*checkpoints*) seguros entre hilos.

---

### 2. Estrategia 2: Paralelismo con Hilos Virtuales (Project Loom + Spring JDBC)
* **Categoría**: Ingesta Principal JVM
* **Mecanismo**: Aprovecha los hilos livianos de **Java 21 Project Loom** (`Executors.newVirtualThreadPerTaskExecutor()`). Cientos de hilos virtuales procesan particiones del dataset de manera concurrente ejecutando inserciones por lotes mediante Spring `JdbcTemplate.batchUpdate`.
* **Características Clave**: Alta concurrencia sin el costo de cambio de contexto de hilos del SO, pausa automática en espera de I/O, lotes adaptativos.

---

### 3. Estrategia 3: Streaming de Eventos Productor-Consumidor (Redpanda Kafka)
* **Categoría**: Ingesta Principal JVM
* **Mecanismo**: Desacoplamiento guiado por eventos utilizando Redpanda (compatible con Kafka). El **Agente Productor** lee bloques CSV y emite eventos a un tópico de Redpanda (`csv-records-topic`). **Trabajadores Consumidores** concurrentes consumen eventos en lote, ejecutan validaciones y persisten en PostgreSQL.
* **Características Clave**: Monitoreo de streaming en tiempo real, métricas en vivo de Productor/Consumidor, control de contrapresión (*backpressure*).

---

### 4. Estrategia 4: Pipeline Paralelo Unix Shell (Técnica Alternativa)
* **Categoría**: Técnica Alternativa
* **Mecanismo**: Invocado mediante `ProcessBuilder` de Java. Combina herramientas nativas de Unix (`awk`, `split`, `GNU parallel`) y el cliente nativo por línea de comandos `psql` para realizar ingesta paralela directamente en el kernel del sistema operativo.
* **Características Clave**: Cero consumo de memoria JVM, planificación de hilos a nivel de SO, ejecución nativa por cliente psql.

---

### 5. Estrategia 5: Motor Vectorizado de Alta Velocidad DuckDB (Técnica Alternativa)
* **Categoría**: Técnica Alternativa
* **Mecanismo**: Utiliza el motor vectorial de consultas C++ integrado de DuckDB mediante JDBC. Consulta archivos CSV/TXT directamente en memoria usando instrucciones vectoriales SIMD sin necesidad de ingesta previa a una base de datos SQL.
* **Características Clave**: Ejecución vectorial SIMD, lectura de CSV sin copias adicionales, consultas analíticas de agregación ultra rápidas.

---

## 🤖 Configuración del Asistente de IA y Gemini Tool Calling (Opcional)

El Asistente de IA cuenta con soporte para **Tool Calling** utilizando **LangChain4j** y el modelo **Google Gemini (gemini-1.5-flash)**.
- Para habilitarlo, define la variable de entorno `GEMINI_API_KEY` en tu sistema:
  ```bash
  # Windows PowerShell
  $env:GEMINI_API_KEY="tu-api-key-de-gemini-aqui"

  # Linux/macOS
  export GEMINI_API_KEY="tu-api-key-de-gemini-aqui"
  ```
- También puedes configurarla directamente en tu archivo de propiedades de Spring.
- **Resiliencia (Fallback)**: Si no se detecta la clave de API, el backend utilizará automáticamente agentes basados en reglas (regex), lo que permite que el proyecto se compile y ejecute localmente o en pipelines de CI/CD sin configuraciones externas requeridas.

---

## 📌 Licencia y Estándares de Ingeniería

- **Cobertura de Código**: Cobertura mínima del 85% auditada por **JaCoCo** y **Vitest**.
- **Arquitectura**: Clean Code, CQRS, Package-by-Feature, Migraciones Liquibase.
