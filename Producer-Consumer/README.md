# Producer–Consumer with `wait()` / `notifyAll()` in Java

## Overview

This project demonstrates the classic **Producer–Consumer** concurrency pattern in Java using **intrinsic locks** (`synchronized`) and inter-thread coordination via `wait()` and `notifyAll()`.

Two worker threads share a single `SharedResource` object:

- A **producer** thread flips a boolean flag to `true` (signaling an item is available).
- A **consumer** thread flips the flag back to `false` (signaling the item has been consumed).

The program is a teaching example of how threads block and wake each other up safely.

---

## Files / Classes

| Class | Responsibility |
|---|---|
| `ProducerThread` | `Runnable` that sleeps 3s, then calls `sharedResource.produce()` |
| `ConsumerThread` | `Runnable` that immediately calls `sharedResource.consumer()` |
| `SharedResource` | Holds the shared `Boolean itemAvailable` flag and the synchronized `produce()` / `consumer()` methods |
| `Main` | Creates the shared resource (initialized to `false`), starts both threads |

---

## How It Works

1. `Main` creates `SharedResource(false)` → **no item available**.
2. `consumerTask` starts first (effectively) and enters `consumer()`:
    - Since `!itemAvailable == true`, it prints a waiting message, sleeps 7s, and calls `wait()` — releasing the lock.
3. `producerTask` sleeps 3s, then enters `produce()`:
    - `itemAvailable` is `false`, so it skips the wait loop.
    - Sets `itemAvailable = true` and calls `notifyAll()`.
4. The consumer wakes up, re-checks the condition, sees the item is available, consumes it (`itemAvailable = false`), and calls `notifyAll()`.
5. Both threads finish.

### Key concurrency concepts shown

- **`synchronized` methods** — only one thread may execute `produce()` or `consumer()` at a time; the lock is on the `SharedResource` instance.
- **`wait()`** — releases the monitor and blocks the calling thread until notified.
- **`notifyAll()`** — wakes all threads waiting on this object's monitor.
- **`while` loop around `wait()`** — protects against **spurious wakeups** and re-checks the condition after waking (this is the correct idiom, not `if`).
- **`sleep()` vs `wait()`** — `sleep()` keeps the lock (here it's intentionally inside the synchronized block as a demo, though it's generally an anti-pattern); `wait()` releases it.

---

## How to Compile & Run

```bash
javac Main.java
java Main