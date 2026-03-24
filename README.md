# Smart Token Management System

A Java desktop application for automated queue management in service centres (banks, hospitals, government offices).

## Features

- **Token Generation** — Unique auto-increment IDs (T-101, T-102, …) with Regular / Emergency types
- **Priority Queues** — Emergency tokens always served before regular ones (FIFO within each)
- **Multi-Counter Service** — 4 concurrent counters running via multithreading
- **Real-time Display Board** — Dark-themed Swing GUI showing counter status, waiting queue, and statistics

## OOP Concepts Demonstrated

| Principle | Implementation |
|---|---|
| Encapsulation | All fields `private`; accessed via getters/setters |
| Inheritance | `ServiceCounter extends Thread` |
| Polymorphism | Overloaded `addToken()` in QueueManager; overridden `run()` in ServiceCounter |
| Abstraction | `CounterListener` interface; `QueueManager` hides internal queues |
| Composition | QueueManager HAS-A LinkedList; DisplayBoard HAS-A QueueManager |

## Build & Run

```bash
# Compile
javac -d out $(find src -name "*.java")

# Run
java -cp "out" Main
```

## Project Structure

```
src/
├── model/        TokenType.java, Token.java, Customer.java
├── service/      QueueManager.java, ServiceCounter.java
├── ui/           DisplayBoard.java, TokenPanel.java
├── exception/    QueueException.java
└── Main.java
```
