package dp.singleton;

import java.io.ObjectStreamException;
import java.io.Serial;
import java.io.Serializable;

public class Singleton {

    // 1. EAGER (Not lazy) — Thread-safe via JLS §12.4.2 class init lock
    //    When it breaks:
    //    - Initializes even if getInstance() is never called (wasted startup/memory).
    //    - Reflection (setAccessible(true)) can still invoke the private constructor.
    //    - Deserialization creates a 2nd instance unless readResolve() is defined.
    //    - If constructor throws, class is permanently marked erroneous (NoClassDefFoundError).
    static final class EagerSingleton {
        private static final EagerSingleton INSTANCE = new EagerSingleton();

        private EagerSingleton() {}

        public static EagerSingleton getInstance() {
            return INSTANCE;
        }
    }

    // 2. NAIVE LAZY — NOT thread-safe
    //    When it breaks:
    //    - Two threads both see `instance == null` and construct TWO separate instances.
    static final class NaiveLazySingleton {
        private static NaiveLazySingleton instance;

        private NaiveLazySingleton() {}

        public static NaiveLazySingleton getInstance() {
            if (instance == null) {                // race condition!
                instance = new NaiveLazySingleton();
            }
            return instance;
        }
    }

    // 3. SYNCHRONIZED METHOD (Lazy) — Thread-safe, SLOW hot path
    //    When it breaks (performance, not correctness):
    //    - Acquires monitor lock on EVERY getInstance() call forever,
    //      even though init only happens once.
    static final class SynchronizedSingleton {
        private static SynchronizedSingleton instance;

        private SynchronizedSingleton() {}

        public static synchronized SynchronizedSingleton getInstance() {
            if (instance == null) {
                instance = new SynchronizedSingleton();
            }
            return instance;
        }
    }

    // 4. DCL WITHOUT volatile (Lazy) — BROKEN (subtle JMM bug!)
    //    When it breaks:
    //    - `instance = new ...()` is (1) allocate, (2) run ctor, (3) assign ref.
    //    - JIT/CPU can reorder (2) and (3). Thread B skips `synchronized`,
    //      sees non-null `instance`, and reads HALF-INITIALIZED fields (0 / null).
    static final class BrokenDclSingleton {
        private static BrokenDclSingleton instance; // MISSING volatile!
        final int port;

        private BrokenDclSingleton() {
            this.port = 8080;
        }

        public static BrokenDclSingleton getInstance() {
            if (instance == null) {
                synchronized (BrokenDclSingleton.class) {
                    if (instance == null) {
                        instance = new BrokenDclSingleton(); // reordering hazard!
                    }
                }
            }
            return instance;
        }
    }

    // 5. DCL WITH volatile — UNOPTIMIZED (Lazy) — Thread-safe
    //    Trade-off:
    //    - Correct: `volatile` prevents reordering + creates happens-before edge.
    //    - Minor perf cost: 2 volatile reads on EVERY hot-path call
    //      (once in `if (instance == null)`, once in `return instance`).
    //    - Still vulnerable to reflection & serialization without extra guards.
    static final class UnoptimizedDclSingleton {
        private static volatile UnoptimizedDclSingleton instance;

        private UnoptimizedDclSingleton() {}

        public static UnoptimizedDclSingleton getInstance() {
            if (instance == null) {                          // volatile read #1
                synchronized (UnoptimizedDclSingleton.class) {
                    if (instance == null) {                  // volatile read #2 (init only)
                        instance = new UnoptimizedDclSingleton(); // volatile write
                    }
                }
            }
            return instance;                                 // volatile read #2 (EVERY call!)
        }
    }

    // 6. DCL WITH volatile — OPTIMIZED (Lazy) — Thread-safe (JDK standard idiom)
    //    Improvement over #5:
    //    - Local variable cuts hot-path cost to ONE volatile read per call.
    //    - Still vulnerable to reflection & serialization unless guarded.
    static final class OptimizedDclSingleton implements Serializable {
        private static volatile OptimizedDclSingleton instance;

        private OptimizedDclSingleton() {
            // Optional guard against reflection attack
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

        // Guard against Java deserialization creating a 2nd instance
        @Serial
        private Object readResolve() throws ObjectStreamException {
            return getInstance();
        }
    }

    // 7. BILL PUGH / STATIC HOLDER (Lazy) — Thread-safe via JLS §12.4.2
    //    Pros: No `volatile`, no `synchronized`, truly lazy until getInstance() is called.
    //    When it breaks:
    //    - If constructor throws on first call, Holder is permanently marked erroneous
    //      -> every future call throws NoClassDefFoundError (cannot retry transient failures).
    //    - Still vulnerable to reflection & serialization without guards.
    static final class HolderSingleton {
        private HolderSingleton() {}

        private static final class Holder {
            static final HolderSingleton INSTANCE = new HolderSingleton();
        }

        public static HolderSingleton getInstance() {
            return Holder.INSTANCE;
        }
    }

    // 8. ENUM SINGLETON (Lazy on first reference) — Effective Java #3
    //    Pros: Thread-safe (JLS §12.4.2) + immune to reflection, serialization, and cloning.
    //    When it breaks / trade-offs:
    //    - Cannot extend another class (enums already extend java.lang.Enum).
    //    - Hard to swap/mock in unit tests (prefer Spring/DI singleton in app code).
    //    - Like all static singletons, still 1 per ClassLoader (NOT 1 per cluster!).
    enum EnumSingleton {
        INSTANCE;

        public String env() {
            return "prod";
        }
    }

    // Reminder applying to ALL 8 variants:
    // Thread-safe CREATION != thread-safe STATE. Keep internal fields immutable
    // (final + List.copyOf / Map.copyOf) or use ConcurrentHashMap / Atomic*.
}