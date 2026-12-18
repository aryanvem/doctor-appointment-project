# SlotGuard

A Java scheduling engine for resource calendars. It rejects overlapping bookings while allowing appointments to share an endpoint.

[Interactive demo](https://slotguard-portfolio.vercel.app/) · [Java implementation](portfolio-slotguard/SlotGuard.java) · [Test harness](portfolio-slotguard/SlotGuardTest.java)

## Implementation

Java 17 · Data structures and algorithms · Object-oriented programming · Concurrency

- HashMap indexes requests by ID; TreeMap maintains ordered bookings by resource and date.
- Neighbor lookup detects interval conflicts in O(log n) time for a calendar of n bookings.
- Validates booking intervals and supports cancellation and idempotent retries.
- Synchronizes booking and cancellation operations to avoid double booking inside a single JVM.

## Tests

The test harness covers invalid intervals, overlapping and adjacent appointments, independent resources, cancellation and conflicting request IDs. It also submits 32 competing tasks for one slot and asserts that exactly one succeeds.

## Run locally

Requires JDK 17 or later. No external dependencies.

```sh
cd portfolio-slotguard
javac SlotGuard.java SlotGuardTest.java
java SlotGuardTest
```

## Project structure

```text
README.md
.gitignore
portfolio-slotguard/
  SlotGuard.java
  SlotGuardTest.java
```

## Design boundaries

The Java engine is in-memory and thread-safe within one JVM. Shared database persistence, authentication and distributed locking are not implemented. The interactive Vercel demo is a separate Node.js implementation with browser-local state, not a deployment of the Java engine. The portfolio implementation was developed with AI assistance and is intended for learning and further development.
