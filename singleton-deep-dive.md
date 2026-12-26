# Singleton in Java: A Principal Engineer Deep Dive

Most developers think **Singleton** is the easiest pattern in the Gang of Four book. In Java interviews at the Staff/Principal bar, it's actually a **Java Memory Model (JMM)**, **JVM classloading**, and **production failure-mode** question wearing a design-pattern mask.

Here's every variant, how each one breaks, and what to actually use in real backend code.

---

## 1. Eager Initialization (Simple, Not Lazy)

```java
public final class EagerSingleton {
    private static final EagerSingleton INSTANCE = new EagerSingleton();

    private EagerSingleton() {}

    public static EagerSingleton getInstance() {
        return INSTANCE;
    }
}
```

- **Thread-safe?** Yes — guaranteed by **JLS §12.4.2** (the JVM's internal class initialization lock).
- **Lazy?** No — created as soon as *anything* initializes `EagerSingleton` (even calling an unrelated static method).
- **How it breaks:**
  - Wastes startup time/memory if `getInstance()` is never called.
  - Reflection (`setAccessible(true)`) can still invoke the private constructor.
  - Java deserialization creates a second instance unless `readResolve()` is implemented.
  - If the constructor throws an exception, the class is permanently marked **erroneous** — every future call fails forever with `NoClassDefFoundError`.

---

## 2. Naive Lazy (Broken Race Condition)

```java
public final class NaiveLazySingleton {
    private static NaiveLazySingleton instance;

    private NaiveLazySingleton() {}

    public static NaiveLazySingleton getInstance() {
        if (instance == null) {                // Thread A & B both pass this check
            instance = new NaiveLazySingleton();
        }
        return instance;
    }
}
```

- **Thread-safe?** No — classic check-then-act race. Under concurrent startup, two threads construct two separate instances.

---

## 3. Synchronized Method (Correct, Slow Hot Path)

```java
public final class SynchronizedSingleton {
    private static SynchronizedSingleton instance;

    private SynchronizedSingleton() {}

    public static synchronized SynchronizedSingleton getInstance() {
        if (instance == null) {
            instance = new SynchronizedSingleton();
        }
        return instance;
    }
}
```

- **Thread-safe?** Yes.
- **Lazy?** Yes.
- **Trade-off:** You pay monitor lock acquisition on **every single call forever**, even though initialization only happens once.

---

## 4. Double-Checked Locking (DCL) — *Without* `volatile` (Subtle JMM Bug)

```java
public final class BrokenDclSingleton {
    private static BrokenDclSingleton instance; // MISSING volatile!
    final int port;

    private BrokenDclSingleton() {
        this.port = 8080;
    }

    public static BrokenDclSingleton getInstance() {
        if (instance == null) {
            synchronized (BrokenDclSingleton.class) {
                if (instance == null) {
                    instance = new BrokenDclSingleton(); // Reordering hazard!
                }
            }
        }
        return instance;
    }
}
```

### Why this silently breaks
`instance = new BrokenDclSingleton()` is actually three low-level steps:
1. Allocate memory
2. Run constructor (`this.port = 8080`)
3. Assign the memory reference to `instance`

Without `volatile`, the JIT compiler or CPU is allowed to **reorder steps 2 and 3**:

```text
Thread A: (1) allocate  ->  (3) instance = ref  ->  [paused before (2)]
Thread B: sees (instance != null), skips synchronized, returns object
          with port == 0 (half-initialized!)
```

Because Thread B never enters the `synchronized` block, there is **no *happens-before* edge** between Thread A's constructor writes and Thread B's reads.

---

## 5. DCL — *With* `volatile` (Unoptimized)

```java
public final class UnoptimizedDclSingleton {
    private static volatile UnoptimizedDclSingleton instance;

    private UnoptimizedDclSingleton() {}

    public static UnoptimizedDclSingleton getInstance() {
        if (instance == null) {                                // volatile read #1
            synchronized (UnoptimizedDclSingleton.class) {
                if (instance == null) {                        // volatile read #2 (init only)
                    instance = new UnoptimizedDclSingleton();  // volatile write
                }
            }
        }
        return instance;                                       // volatile read #2 (every call!)
    }
}
```

- **What `volatile` fixes:**
  1. Prevents reordering constructor writes past publishing `instance`.
  2. Establishes a **happens-before** edge from the `volatile` write (Thread A) to every subsequent `volatile` read (Thread B).
- **Minor cost:** The `synchronized` block runs once, **but** after initialization every single hot-path call still performs **2 volatile reads** (`if (instance == null)` and `return instance`).

---

## 6. DCL — *With* `volatile` (Optimized, JDK Standard Idiom)

```java
import java.io.ObjectStreamException;
import java.io.Serial;
import java.io.Serializable;

public final class OptimizedDclSingleton implements Serializable {
    private static volatile OptimizedDclSingleton instance;

    private OptimizedDclSingleton() {
        // Optional guard against reflection attacks
        if (instance != null) {
            throw new IllegalStateException("Use getInstance()");
        }
    }

    public static OptimizedDclSingleton getInstance() {
        OptimizedDclSingleton local = instance; // single volatile read on hot path
        if (local == null) {
            synchronized (OptimizedDclSingleton.class) {
                local = instance;
                if (local == null) {
                    local = new OptimizedDclSingleton();
                    instance = local; // volatile write (release barrier)
                }
            }
        }
        return local;
    }

    @Serial
    private Object readResolve() throws ObjectStreamException {
        return getInstance();
    }
}
```

- Storing `instance` in a `local` variable cuts every hot-path call from **2 volatile reads down to 1** with identical thread safety.

---

## 7. Bill Pugh / Static Holder Idiom (Cleanest Lazy Class-Based Singleton)

```java
public final class HolderSingleton {
    private HolderSingleton() {}

    private static final class Holder {
        static final HolderSingleton INSTANCE = new HolderSingleton();
    }

    public static HolderSingleton getInstance() {
        return Holder.INSTANCE;
    }
}
```

- **No `volatile`, no `synchronized`, and genuinely lazy.**
- **Why it works:** **JLS §12.4.2** applies to *every* class and interface in Java. Nesting `Holder` simply delays initialization until `getInstance()` accesses `Holder.INSTANCE`.
- **The catch:** If `new HolderSingleton()` throws on the first attempt, `Holder` is permanently marked **erroneous** and every later call throws `NoClassDefFoundError` — unlike DCL, you cannot retry transient startup failures.

---

## 8. `enum` Singleton (*Effective Java*, Item 3)

```java
public enum EnumSingleton {
    INSTANCE;

    public String env() {
        return "prod";
    }
}
```

- Lazy on first reference to `EnumSingleton.INSTANCE`.
- Thread-safe via JLS §12.4.2.
- Immune to all three classic Singleton attacks out of the box:

| Attack | Normal Class Singleton | `enum` Singleton |
|---|---|---|
| **Reflection** (`setAccessible(true)`) | Can create a 2nd instance unless ctor throws | Blocked by JVM (`IllegalArgumentException`) |
| **Serialization** (`readObject()`) | Creates a 2nd instance unless `readResolve()` is added | Guaranteed same instance by spec |
| **Cloning** (`clone()`) | Possible if `Cloneable` is inherited/implemented | `Enum.clone()` is `final` and throws |

- **Trade-off:** Cannot extend another class (all enums extend `java.lang.Enum`), and static access makes unit testing / swapping harder.

---

## Summary Matrix

| Variant | Lazy? | Thread-Safe? | Hot-Path Cost | Key Gotcha |
|---|:---:|:---:|---|---|
| Eager `static final` | ❌ | ✅ | Free (plain read) | Inits even if unused; `NoClassDefFoundError` if ctor throws |
| Naive lazy | ✅ | ❌ | Free | Race condition creates multiple instances |
| `synchronized` method | ✅ | ✅ | Lock on every call | Unnecessary contention after init |
| DCL *without* `volatile` | ✅ | ❌ | Fast | Reordering exposes half-initialized object |
| DCL *with* `volatile` (unopt) | ✅ | ✅ | 2 volatile reads | Minor extra read per call |
| DCL *with* `volatile` (opt) | ✅ | ✅ | 1 volatile read | Verbose; needs reflection/serialization guards |
| Bill Pugh `Holder` | ✅ | ✅ | Free (plain read) | Permanent `NoClassDefFoundError` on init failure |
| `enum` Singleton | ✅ | ✅ | Free (plain read) | Cannot extend a superclass; hard to mock |

---

## The Principal Engineer Takeaway

1. **Thread-safe creation ≠ thread-safe state.** Every variant above only guarantees the `INSTANCE` reference is safely published. If it holds a mutable `HashMap`, `ArrayList`, or counter, concurrent threads will still corrupt it — keep fields immutable or use concurrent structures (`ConcurrentHashMap`, `AtomicInteger`, etc.).
2. **Know the actual blast radius of "one":**
   - Static Singleton = **one per `ClassLoader`** (not necessarily one per JVM).
   - Spring Singleton = **one per `ApplicationContext`**.
   - Microservice cluster = **one per pod** (never put distributed locks or global counters in an in-memory Singleton).
3. **Prefer Dependency Injection over hand-rolled Singletons.** In 99% of backend services, let Spring/DI manage singleton scope — it's testable, swappable, and gives you lifecycle hooks (`@PreDestroy`) for clean shutdown. Save DCL / `Holder` for lazy fields inside beans or framework/library code with no DI container.
