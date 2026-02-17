# Vacancy Bot Tracker

Russian version: [README.ru.md](README.ru.md)

A Telegram bot that automatically tracks new job vacancies based on user-defined filters and sends daily notifications.

## Project Goal

To create a minimalist yet powerful tool that simplifies job searching by automatically collecting and delivering relevant job vacancies directly in Telegram.

The bot:

- Analyzes user preferences (region, experience, salary, keywords)
- Fetches vacancies daily from an external API
- Sends notifications at a scheduled time
- Persists user settings and results in file storage
- Restores scheduled tasks after restart

## Architecture

The project follows a three-layer architecture:

### Presentation Layer
- Telegram bot entry point
- Command dispatcher
- Separate command handlers
- DTO transformation of incoming updates

### Business Logic Layer
- Services encapsulating business logic
- Vacancy search and filtering
- Salary post-filtering
- Notification scheduling
- Validation and error handling

### Data Access Layer
- File-based persistence
- Repository interfaces
- JSON serialization (Jackson)
- Storage per Telegram user ID

This separation ensures modularity, scalability, and clear boundaries between layers.

## Scheduling

Uses `ScheduledExecutorService` to:

- Execute daily vacancy searches
- Send notifications at a user-defined time
- Cancel and reschedule tasks dynamically
- Restore scheduled jobs after application restart

## Vacancy API

The bot integrates with the public API:

https://opendata.trudvsem.ru/api/v1/vacancies

Supported features:

- Region filtering
- Experience filtering
- Keyword search
- Offset & limit pagination
- Post-response salary filtering

JSON responses are mapped to Java objects using Jackson.

## Tech Stack

- Java 17
- Gradle
- Telegram Bots API
- Jackson (JSON)
- ScheduledExecutorService
- File-based storage (JSON)
- JUnit (≥80% test coverage)

## Run

Build:

```bash
./gradlew build

Testing

Unit tests for services

Business logic validation

Custom exception handling

Minimum 80% test coverage

Features

/start — start interaction

/region

/experience

/salary

/keyword

/notify

/stop

Virtual keyboard navigation

Pagination (Next 10 / Previous 10)

User data cleanup on stop

Designed as a modular and extensible system, ready for future integration with databases or additional job platforms.
