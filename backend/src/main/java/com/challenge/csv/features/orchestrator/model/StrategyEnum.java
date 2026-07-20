package com.challenge.csv.features.orchestrator.model;

/**
 * Enumeration of available processing strategies.
 */
public enum StrategyEnum {
    STRATEGY_1_PG_COPY,
    STRATEGY_2_VIRTUAL_THREADS,
    STRATEGY_3_REDPANDA,
    STRATEGY_4_UNIX_SHELL,
    STRATEGY_5_DUCKDB
}
