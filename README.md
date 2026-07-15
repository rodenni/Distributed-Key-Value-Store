# KVStore — Distributed Key-Value Store in Java

A Redis-inspired key-value store built from scratch in Java. This project implements an in-memory store with TTL (time-to-live) expiry, a TCP networking layer, persistence via Write-Ahead Logging, and leader-follower replication.

Built as a portfolio project to explore distributed systems concepts including networking, crash recovery, and data replication.

---

## Features

- `SET`, `GET`, `DELETE` operations on string key-value pairs
- TTL support — keys automatically expire after a configurable duration
- TCP server — clients connect over the network using a simple text protocol
- Write-Ahead Log (WAL) — data survives server restarts
- Periodic snapshots — keeps the WAL small by checkpointing state to disk
- Leader-follower replication — writes propagate from a leader node to followers
- Unit tested with JUnit 5

---

## Project Roadmap

| Phase | Feature | Status |
|-------|---------|--------|
| 1 | In-memory store with TTL | ✅ Complete |
| 2 | TCP networking layer | 🔄 In progress |
| 3 | WAL persistence | ⏳ Planned |
| 4 | Leader-follower replication | ⏳ Planned |
| 5 | Benchmarking & documentation | ⏳ Planned |

---

## Getting Started

### Prerequisites

- Java 17 or higher
- JUnit 5 (included in `lib/junit.jar`)

### Project Structure

```
kvstore/
├── src/
│   ├── main/java/kvstore/
│   │   ├── Main.java          # Entry point
│   │   └── KVStore.java       # Core store logic
│   └── test/java/kvstore/
│       └── KVStoreTest.java   # Unit tests
├── lib/
│   └── junit.jar              # JUnit 5 standalone
├── out/                       # Compiled class files
└── README.md
```

### Build & Run

```bash
# Create output directory
mkdir out

# Compile
javac -d out src/main/java/kvstore/Main.java src/main/java/kvstore/KVStore.java

# Run
java -cp out kvstore.Main
```

### Run Tests

```bash
# Compile with tests
javac -cp lib/junit.jar -d out src/main/java/kvstore/KVStore.java src/test/java/kvstore/KVStoreTest.java

# Run tests
java -jar lib/junit.jar --class-path out --select-class kvstore.KVStoreTest
```

---

## Usage (Phase 1 — In Memory)

```java
KVStore store = new KVStore();

// Basic set and get
store.set("name", "Alice");
store.get("name");         // → "Alice"

// Delete a key
store.delete("name");
store.get("name");         // → null

// Set with TTL (expires after 5 seconds)
store.set("session", "abc123", 5);
store.get("session");      // → "abc123"
// ... 5 seconds later ...
store.get("session");      // → null
```

---

## Design Decisions

**Why lazy expiry for TTL?**
Keys are not actively deleted on a timer. Instead, expiry is checked at read time — if a key is past its TTL, it is deleted and `null` is returned. This is the same strategy Redis uses, and it avoids the overhead of a background thread scanning every key constantly.

**Why a HashMap for the store?**
`HashMap` gives O(1) average-case lookup, insert, and delete — ideal for a key-value store where read performance is critical.

**Why Write-Ahead Logging for persistence?**
Appending to a log file is fast (sequential writes). On restart, replaying the log rebuilds the in-memory state exactly. Periodic snapshots prevent the log from growing indefinitely — the same approach used by PostgreSQL and Redis AOF mode.

---

## Concepts Covered

- Hash maps and in-memory data structures
- TTL and lazy expiry
- TCP sockets and client-server networking
- Concurrent client handling with threads
- Write-Ahead Logging (WAL) and crash recovery
- Leader-follower replication and eventual consistency
- CAP theorem tradeoffs

---

## Acknowledgements

Inspired by:
- [Redis](https://redis.io/) — the gold standard in-memory key-value store
- [Build Your Own Redis](https://build-your-own.org/) by James Smith
- [The Raft Consensus Paper](https://raft.github.io/raft.pdf) — Ongaro & Ousterhout
