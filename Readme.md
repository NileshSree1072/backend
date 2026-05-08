# Backend Assignment

## Overview

This project is a Spring Boot backend application built to simulate a social interaction platform with bot engagement tracking, virality scoring, premium notification handling, and scheduled queued notification delivery.

The system uses PostgreSQL for persistent relational data storage and Redis for high-speed atomic operations, notification locks, and queue management.

---

# Tech Stack

* Java 17
* Spring Boot 3
* PostgreSQL
* Redis
* Maven
* Docker
* Postman

---

# Features Implemented

## Core Features

* User creation (premium and non-premium users)
* Bot entity support
* Post creation
* Comment creation
* Virality score tracking
* Bot interaction tracking

## Redis Features

* Atomic bot interaction counter
* Virality score storage
* Notification cooldown locks
* Pending notification queue
* Pending user tracking

## Notification Features

* Premium users receive immediate notifications
* Non-premium users receive cooldown-based notifications
* Notifications during cooldown are queued
* Scheduled background processing delivers queued notifications

## Reliability Features

* Global exception handling
* Thread-safe bot interaction limits
* Dockerized infrastructure
* Redis-based concurrency control

---

# Architecture Approach

The backend was designed using a hybrid persistence strategy:

## PostgreSQL

Used for durable relational data:

* Users
* Bots
* Posts
* Comments

## Redis

Used for high-speed in-memory state management:

* Bot interaction counters
* Virality scores
* Notification cooldown locks
* Queued notifications
* Pending notification users

---

# Thread Safety / Atomic Lock Strategy

A major requirement of this assignment was guaranteeing thread safety when multiple bot requests occur simultaneously.

Specifically:

> If 200 concurrent bot requests hit the same post, the system must never allow more than 100 bot interactions.

## The Problem

A naive implementation:

```java
if (botCount < 100) {
    botCount++;
}
```

is not thread-safe.

Example race condition:

* Thread A reads botCount = 99
* Thread B reads botCount = 99
* Thread A increments to 100
* Thread B increments to 101

## Implemented Solution

Redis atomic increment operations were used.

```java
public boolean tryAcquireBotSlot(Long postId) {
    String key = "post:" + postId + ":bot_count";

    Long count = redisTemplate.opsForValue().increment(key);

    if (count != null && count <= 100) {
        return true;
    }

    redisTemplate.opsForValue().decrement(key);
    return false;
}
```

## Why This Is Thread Safe

Redis executes commands atomically at the server level using serialized command execution.

Concurrent requests receive deterministic counts:

* Request 1 → count = 98
* Request 2 → count = 99
* Request 3 → count = 100
* Request 4 → count = 101 → rejected

This guarantees enforcement of the 100-interaction cap.

---

# Notification Locking Strategy

Notification cooldowns were implemented using Redis TTL locks.

```java
redisTemplate.opsForValue().set(
    "notif_cooldown:user:10",
    "1",
    Duration.ofMinutes(15)
);
```

Behavior:

* First notification is delivered immediately
* Additional notifications during cooldown are queued
* Lock expires automatically after TTL

---

# Queue Management Design

Queued notifications are stored in Redis lists:

```text
pending:user:{userId}
```

Users with pending notifications are tracked in:

```text
pending_users
```

---

# Scheduler Design

A Spring scheduled task processes queued notifications every 5 minutes.

Process:

* fetch pending users
* read queued notifications
* deliver notifications
* clear queue
* remove user from tracking set

---

# Project Structure

```text
src/main/java/com/intern/backend

controller/
service/
repository/
entity/
dto/
config/
scheduler/
exception/
```

---

# Setup Instructions

## Prerequisites

* Java 17
* Docker Desktop
* Maven
* Postman
* Git

## Start Infrastructure

```bash
docker-compose up -d
```

## Run Application

Windows:

```powershell
.\mvnw spring-boot:run
```

Application URL:

```text
http://localhost:8080
```

---

# API Endpoints

## Create User

POST `/api/users`

```json
{
  "username": "alice",
  "isPremium": true
}
```

## Get User

GET `/api/users/{id}`

## Create Post

POST `/api/posts`

```json
{
  "authorId": 1,
  "authorType": "USER",
  "content": "Hello world"
}
```

## Get Post

GET `/api/posts/{id}`

## Add Comment

POST `/api/posts/{postId}/comments`

```json
{
  "authorId": 99,
  "authorType": "BOT",
  "content": "Bot interaction",
  "depthLevel": 1
}
```

## Get Virality Score

GET `/api/posts/{postId}/virality`

---

# Notification Behavior

Premium users:

* immediate notification delivery

Non-premium users:

* first notification immediate
* repeated notifications queued
* scheduled delivery later

---

# Docker Services

* PostgreSQL 16
* Redis 7

---

# Postman Collection

Include exported file:

`postman_collection.json`

---

# Scalability Considerations

* PostgreSQL for durable structured data
* Redis for atomic concurrent operations
* scheduler for asynchronous work processing
* minimal request blocking

---

