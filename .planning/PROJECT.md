# Project Overview: Multithreaded CSV/TXT Processing Engine (csv-challenge)

## Objective
A high-performance containerized application built with Java 21, Spring Boot 3.3+, Gradle, and React 18 + Vite to benchmark and compare 5 multithreaded processing strategies for ultra-large CSV/TXT datasets (1GB+ scale).

The application enforces Package-by-Feature Architecture, CQRS, Schema-Driven Development (SDD), Liquibase Database Migrations, Clean Code principles, Direct Preference Optimization (DPO) fine-tuning logging, Strict TypeScript, Pause/Resume/Cancel Controls, Execution History, Redpanda Event Stream Monitor, Alternative Techniques Section, Toast Notifications, and a Dark Mode UI.

---

## Processing Strategies and Feature Applicability Matrix

Not all capabilities (such as JVM thread checkpointing or live Redpanda producer monitoring) apply to every strategy. The table below outlines feature support per strategy:

| Capability | Strategy 1: `pg_copy` | Strategy 2: Virtual Threads | Strategy 3: Redpanda | Strategy 4: Unix Shell Script | Strategy 5: DuckDB Engine |
|---|---|---|---|---|---|
| **Category** | Core JVM | Core JVM | Core JVM | Alternative Technique | Alternative Technique |
| **Duration Tracking** | Yes | Yes | Yes | Yes | Yes |
| **Execution History Logging** | Yes | Yes | Yes | Yes | Yes |
| **Background Async Execution** | Yes | Yes | Yes | Yes (ProcessBuilder) | Yes |
| **Progress & Throughput Telemetry** | Yes | Yes | Yes | Yes (Script output) | Yes (Query stats) |
| **Interactive Pause/Resume** | Yes | Yes | Yes | No (OS Script limit) | No (Engine execution) |
| **Checkpoint Restart Resumption** | Yes | Yes | Yes | No | No |
| **PostgreSQL Ingestion** | Yes | Yes | Yes | Yes | No (DuckDB engine) |
| **Redpanda Stream Monitor** | No | No | Yes | No | No |

---

## Processing Strategies Breakdown

### Core JVM Benchmark Strategies (Main Benchmark Dashboard)
1. **Strategy 1: Concurrent Memory-Mapped pg_copy** (NIO + PostgreSQL COPY).
2. **Strategy 2: Virtual Thread Parallel Batching** (Project Loom + Spring JDBC).
3. **Strategy 3: Event Streaming Producer-Consumer** (Redpanda Kafka-compatible engine).

### Alternative Techniques Section (Dedicated UI Screen)
4. **Strategy 4: Unix Shell Parallel Pipeline** (awk, GNU parallel, native psql client).
5. **Strategy 5: DuckDB High-Speed Vectorized Engine** (Embedded C++ vectorized execution).

---

## UI Views, Monitoring, and Toast Notifications

### 1. Toast Notification System
- All frontend errors, network issues, and validation failures trigger toast notifications.

### 2. Redpanda / Kafka Producer & Consumer Live Stream Screen
- Real-time event monitoring screen displaying separate live streams for **Producer** events (CSV chunk publishers) and **Consumer** events (PostgreSQL ingestion workers) specific to Strategy 3.

### 3. Execution History Dashboard
- Historical log table storing all past execution runs in PostgreSQL via Liquibase.
- Metrics displayed per execution: Job ID, Strategy Used, Dataset File, Total Records, Success Count, Failed Count, Total Elapsed Time (Duration), Timestamp, and Final Status.

### 4. Duration Metrics and Completion Summary
- Every strategy tracks exact elapsed duration (start time, end time, total duration in seconds/minutes).
- On completion, displays a summary card detailing total elapsed time, average throughput (rows/sec, MB/sec), and memory utilization.

---

## Job Controls, Naming, and Log Management

### 1. Interactive Job Controls (Pause, Resume, Cancel)
- Supported for Core JVM Strategies (1, 2, and 3) and Generator/Deduplicator tasks.
- **Pause Button**: Temporarily halts active worker threads, preserving current offset index.
- **Resume Button**: Resumes processing or generation from the exact paused offset.
- **Cancel Button**: Stops execution immediately.

### 2. Descriptive File Naming Convention
- Naming format: `<dataset_prefix>_<STATUS>_<YYYYMMDD_HHMM>.<ext>`
- Examples: `dataset_1GB_COMPLETED_20260719_1707.csv`, `dataset_1GB_DEDUPLICATED_20260719_1707.csv`.

### 3. Database Schema Management (Liquibase)
- All PostgreSQL schema objects (records table, execution history, job checkpoints) managed via **Liquibase** change logs (`db/changelog/`).

---

## Background Processing, Resiliency and UI Controls

### 1. Asynchronous Background Execution and Tab Independence
- Processing and generation run as asynchronous background tasks on the server.
- Navigation across UI screens, refreshing the page, or closing the browser tab does not affect background execution.

### 2. Action Locking and UI Mutex Controls
- During an active processing or generation job, conflicting actions are locked in the UI to prevent resource collision.

### 3. Checkpointing and Restart Resumption (Core JVM Strategies)
- Applicable to Strategies 1, 2, and 3. Job execution state and file chunk offsets are continuously saved to PostgreSQL/Redis checkpoints via Liquibase-managed tables.
- Interrupted jobs resume from the last confirmed checkpoint offset without reprocessing completed records.

---

## Engineering Standards

- **Build Tool**: Gradle (Java 21 toolchain).
- **Code Coverage**: Minimum 85% code coverage target enforced via JaCoCo (backend) and Vitest/Istanbul (frontend).
- **No Emojis**: Emojis are forbidden in source code, logs, and system documentation.
- **Concise Method Comments**: Comments restricted strictly to concise method-level summaries.
- **Max File Length**: 600 lines maximum per class or component file.
