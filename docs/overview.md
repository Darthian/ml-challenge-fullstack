# Project Overview

## Purpose

Marketplace Seller Command Center helps sellers manage buyer questions and review sales signals. Operations Leadership users can assess seller health and prioritize open questions across sellers.

## Components

- `backend/`: Spring Boot 3.2, Java 17, Gradle, Spring Data JPA, H2 development database, Spring Security, JWT, and Spring Data Redis.
- `frontend/`: Next.js 14 App Router, React 18, TypeScript, and Recharts.
- `docker-compose.yml`: Redis 7 plus the backend service.

## Key capabilities

- JWT login for Seller and Ops Leadership roles.
- Seller ownership checks for orders, questions, and sales metrics.
- Public buyer question creation with priority classification.
- Question-state updates that publish after database commit.
- Seller metric and question dashboards.
- Operations health and open-question dashboards.

## Domain terms

- **Seller**: owns products, orders, and questions.
- **Order**: a completed marketplace sale with a status and total value.
- **Question**: buyer communication associated with an order and optionally a product.
- **Priority**: `NORMAL`, `HIGH_PRIORITY`, or `CRITICAL`.
- **Question state**: `OPEN`, `RESOLVED`, or `BLOCKED`.