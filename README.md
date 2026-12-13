# Sanctions Screening Engine

[![Java 17](https://img.shields.io/badge/Java-17-blue.svg)](https://openjdk.org/projects/jdk/17/)
[![Maven](https://img.shields.io/badge/Maven-3.9+-orange.svg)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-Apache%202.0-green.svg)](LICENSE)

## Overview

Real-time sanctions list screening engine for trade compliance. Screens importer/exporter names against OFAC SDN, EU sanctions, and UN consolidated lists using fuzzy matching. Designed for import clearance and trade finance KYC/AML workflows.

## Features

- **Multi-list screening** -- Screen against OFAC SDN, EU consolidated sanctions, and UN sanctions lists simultaneously
- **Phonetic matching** -- Soundex and Double Metaphone algorithms for robust name matching across transliterations and spelling variations
- **Levenshtein fuzzy match** -- Edit-distance-based matching to catch typos and minor name variations
- **Jaro-Winkler similarity** -- Weighted string similarity optimized for short strings and person names
- **Batch API** -- Screen multiple entities in a single request for high-throughput workflows
- **Configurable thresholds** -- Tune match sensitivity per algorithm and define risk classification boundaries
- **REST API** -- Simple JSON endpoints for integration with trade compliance and trade finance systems

## Architecture

```
ScreeningController (REST API)
    |
    v
ScreeningEngine (orchestration + scoring)
    |
    +-- PhoneticMatcher (Soundex / Double Metaphone)
    +-- SanctionListLoader (JSON list ingestion)
    +-- Levenshtein / Jaro-Winkler (commons-text)
```

## Endpoints

| Method | Path            | Description                          |
|--------|-----------------|--------------------------------------|
| POST   | /screen         | Screen a single entity               |
| POST   | /screen/batch   | Screen multiple entities              |
| GET    | /lists          | List loaded sanctions lists           |
| GET    | /health         | Health check                          |

## Quick Start

```bash
# Build
make build

# Run
make run

# Test
make test
```

Or with Maven directly:

```bash
mvn clean package
java -jar target/sanctions-screening-engine-1.0.0.jar
```

## Docker

```bash
docker build -t sanctions-screening-engine .
docker run -p 8080:8080 sanctions-screening-engine
```

## Example Request

```bash
curl -X POST http://localhost:8080/screen \
  -H "Content-Type: application/json" \
  -d '{
    "entityName": "Viktor Petrov Trading",
    "entityType": "ORGANIZATION",
    "country": "RU"
  }'
```

## Configuration

Key properties in `application.yml`:

| Property                              | Default | Description                        |
|---------------------------------------|---------|------------------------------------|
| screening.threshold.high-risk         | 0.90    | Score above which entity is HIGH   |
| screening.threshold.medium-risk       | 0.75    | Score above which entity is MEDIUM |
| screening.threshold.low-risk          | 0.60    | Score above which entity is LOW    |
| screening.weights.exact               | 1.0     | Weight for exact match algorithm   |
| screening.weights.levenshtein         | 0.8     | Weight for Levenshtein similarity  |
| screening.weights.jaro-winkler        | 0.85    | Weight for Jaro-Winkler similarity |
| screening.weights.phonetic            | 0.7     | Weight for phonetic matching       |

## License

This project is licensed under the Apache License 2.0. See [LICENSE](LICENSE) for details.
