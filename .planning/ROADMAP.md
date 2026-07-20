# Project Roadmap: Multithreaded CSV/TXT Engine (csv-challenge)

## Phase 1: Foundation, Liquibase, Multi-Agent Architecture, CQRS & SDD Contract
- Initialize Java 21 / Spring Boot 3 Gradle project (build.gradle.kts, JaCoCo 85% coverage threshold, CQRS structure, max 600 lines per file).
- Setup **Liquibase** database migrations (`db/changelog/`) for PostgreSQL schema management (records, execution history, checkpoints).
- Configure local log directory `.temp_storage/logs/` and GitHub Actions pipeline log purge step.
- Setup Spring Security with CORS configuration and parameter sanitization.
- Define OpenAPI 3.0 (SDD) contracts for Command, Query, Job Controls, Execution History, Log Streaming, and Telemetry.
- Configure Constants classes, RestControllerAdvice, and application.yml properties.
- Configure multi-stage Dockerfile and docker-compose.yml (PostgreSQL 16, Redpanda Kafka, Redis, DuckDB).
- Setup Terraform scripts for environment orchestration.
- Setup strict TypeScript React frontend project with Vite, Tailwind CSS, Toast notifications, separate stylesheets, utility classes, and enums.

## Phase 2: Parametric Generator, Resilient Ingestion & Deduplicator (ID DESC)
- **Generator Agent (Command)**: Background job execution with target size (MB/GB) and invalid record percentage (0-50%) saved in .temp_storage/ using descriptive naming format (`prefix_STATUS_YYYYMMDD_HHMM.ext`).
- **Validator Agent**: Chain of Responsibility stream validation with Parameterized Unit Tests.
- **Deduplication Agent (Command)**: ConcurrentHashMap/Caffeine/Redis hash deduplication + sorting output by id DESCENDING + CSV<->TXT converter.
- **Job Control Engine**: Pause, Resume, and Cancel job control handlers for Core JVM strategies.

## Phase 3: Strategy Orchestration Engine & DPO AI Assistant
- **Core Strategy Engines (Strategies 1-3)**:
  - Strategy 1: Concurrent Memory-Mapped pg_copy.
  - Strategy 2: Virtual Threads Parallel Batch JDBC.
  - Strategy 3: Redpanda Event Streaming Producer-Consumer.
- **Alternative Techniques Engines (Strategies 4-5)**:
  - Strategy 4: Unix Shell Parallel Script Execution (ProcessBuilder execution, duration tracking).
  - Strategy 5: DuckDB Vectorized Engine (DuckDB C++ engine execution, query duration tracking).
- **Execution History Tracker**: Records execution duration, row counts, success/failure metrics into PostgreSQL history table for ALL 5 strategies.
- **AI Assistant Agent (Query)**: Bilingual (English/Spanish) database Q&A bot with DPO dataset logger (dpo_dataset.jsonl).

## Phase 4: Feature-Driven UI with Execution History, Redpanda Monitor & Toast System (COMPLETED)
- Feature-driven directory structure (src/features/*, strict TS, max 600 lines per file).
- Dark Mode / Light Mode theme toggle & Toast notification system.
- **Alternative Techniques Screen**: Separate screen for Unix Shell Script and DuckDB execution and duration comparison.
- **Execution History Dashboard Screen**: Table of past runs with duration, record counts, and status across all strategies.
- **Redpanda Stream Monitor Screen**: Real-time live view of Producer events and Consumer worker events (Strategy 3).
- **Interactive Job Controls**: Pause, Resume, and Cancel buttons on active job dashboard (Core Strategies 1-3).
- **Real-Time Logs Screen**: Live SSE/WebSocket log stream viewer with INFO/WARN/ERROR filters.
- **Job Progress Dashboard**: Interactive progress bar (percentage), live counters (Total, Processed, Failed, Pending, Rows/sec, MB/sec, Duration).
- **Database Explorer View**: Paginated records table, search, filters, and empty state prompt.
- **Interactive README & Diagrams View**: Bilingual documentation (EN/ES) with Mermaid.js architecture diagrams.
- Benchmark Visualizer & Standalone Deduplicator (ID DESC CSV/TXT export).

## Phase 5: Testing Suite, CI/CD Pipeline & Code Coverage Audit (COMPLETED)
- Implement Unit Tests, Parameterized Tests, and Contract Tests across backend and frontend.
- Enforce JaCoCo 85% minimum code coverage gate in Gradle build.
- Finalize GitHub Actions workflow with log purge step, test suite execution, and benchmark report generation on push/PR.
