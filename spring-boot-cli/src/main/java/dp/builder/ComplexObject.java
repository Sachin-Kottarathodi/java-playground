package dp.builder;

import java.net.URI;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public record ComplexObject(
        String jobId,
        URI endpoint,
        Priority priority,
        int concurrency,
        Duration requestTimeout,
        Duration maxExecutionWindow,
        RetryPolicy retryPolicy,
        List<String> payloadPartitions,
        Set<String> tags,
        Map<String, String> headers,
        String deadLetterQueue
) {
    public enum Priority { LOW, NORMAL, CRITICAL }

    public record RetryPolicy(int maxAttempts, Duration initialBackoff, double backoffMultiplier) {
        public static final RetryPolicy NONE = new RetryPolicy(1, Duration.ZERO, 1.0);

        public RetryPolicy {
            if (maxAttempts < 1 || maxAttempts > 10) {
                throw new IllegalArgumentException("maxAttempts must be in [1, 10]");
            }
            Objects.requireNonNull(initialBackoff, "initialBackoff is required");
            if (initialBackoff.isNegative()) {
                throw new IllegalArgumentException("initialBackoff cannot be negative");
            }
            if (maxAttempts > 1 && initialBackoff.isZero()) {
                throw new IllegalArgumentException("initialBackoff must be > 0 when retrying");
            }
            if (Double.isNaN(backoffMultiplier) || backoffMultiplier < 1.0) {
                throw new IllegalArgumentException("backoffMultiplier must be >= 1.0");
            }
        }
    }

    /**
     * Compact constructor enforces invariants and immutability even if a caller
     * invokes `new JobConfig(...)` directly and bypasses the Builder.
     */
    public ComplexObject {
        if (jobId == null || jobId.isBlank()) {
            throw new IllegalArgumentException("jobId must not be blank");
        }
        Objects.requireNonNull(endpoint, "endpoint is required");
        if (!"https".equalsIgnoreCase(endpoint.getScheme())) {
            throw new IllegalArgumentException("endpoint must use https: " + endpoint);
        }
        Objects.requireNonNull(priority, "priority is required");
        if (concurrency < 1 || concurrency > 256) {
            throw new IllegalArgumentException("concurrency must be in [1, 256]");
        }
        Objects.requireNonNull(requestTimeout, "requestTimeout is required");
        Objects.requireNonNull(maxExecutionWindow, "maxExecutionWindow is required");
        if (requestTimeout.isNegative() || requestTimeout.isZero()) {
            throw new IllegalArgumentException("requestTimeout must be positive");
        }
        if (requestTimeout.compareTo(maxExecutionWindow) > 0) {
            throw new IllegalArgumentException("requestTimeout cannot exceed maxExecutionWindow");
        }
        Objects.requireNonNull(retryPolicy, "retryPolicy is required");

        // Cross-field invariant
        if (priority == Priority.CRITICAL && (deadLetterQueue == null || deadLetterQueue.isBlank())) {
            throw new IllegalArgumentException("CRITICAL jobs must specify a deadLetterQueue");
        }

        // Defensive immutable copies (also reject null elements/keys/values)
        payloadPartitions = List.copyOf(Objects.requireNonNull(payloadPartitions, "payloadPartitions is required"));
        if (payloadPartitions.isEmpty()) {
            throw new IllegalArgumentException("payloadPartitions must not be empty");
        }
        tags = Set.copyOf(Objects.requireNonNull(tags, "tags is required"));
        headers = Map.copyOf(Objects.requireNonNull(headers, "headers is required"));
    }

    public static Builder builder(String jobId, URI endpoint) {
        return new Builder(jobId, endpoint);
    }

    /** Copy-with-changes entry point (preferred over Object.clone()). */
    public Builder toBuilder() {
        return new Builder(this);
    }

    public static final class Builder {
        private final String jobId;
        private final URI endpoint;

        // Defaults live in one place
        private Priority priority = Priority.NORMAL;
        private int concurrency = 4;
        private Duration requestTimeout = Duration.ofSeconds(5);
        private Duration maxExecutionWindow = Duration.ofMinutes(2);
        private RetryPolicy retryPolicy = new RetryPolicy(3, Duration.ofMillis(200), 2.0);
        private List<String> payloadPartitions = List.of();
        private Set<String> tags = new LinkedHashSet<>();
        private Map<String, String> headers = new LinkedHashMap<>();
        private String deadLetterQueue;

        private Builder(String jobId, URI endpoint) {
            this.jobId = jobId;
            this.endpoint = endpoint;
        }

        private Builder(ComplexObject source) {
            this.jobId = source.jobId;
            this.endpoint = source.endpoint;
            this.priority = source.priority;
            this.concurrency = source.concurrency;
            this.requestTimeout = source.requestTimeout;
            this.maxExecutionWindow = source.maxExecutionWindow;
            this.retryPolicy = source.retryPolicy;
            this.payloadPartitions = List.copyOf(source.payloadPartitions);
            this.tags = new LinkedHashSet<>(source.tags);
            this.headers = new LinkedHashMap<>(source.headers);
            this.deadLetterQueue = source.deadLetterQueue;
        }

        public Builder priority(Priority priority) {
            this.priority = priority;
            return this;
        }

        public Builder concurrency(int concurrency) {
            this.concurrency = concurrency;
            return this;
        }

        public Builder requestTimeout(Duration requestTimeout) {
            this.requestTimeout = requestTimeout;
            return this;
        }

        public Builder maxExecutionWindow(Duration maxExecutionWindow) {
            this.maxExecutionWindow = maxExecutionWindow;
            return this;
        }

        public Builder retryPolicy(RetryPolicy retryPolicy) {
            this.retryPolicy = retryPolicy;
            return this;
        }

        public Builder payloadPartitions(List<String> payloadPartitions) {
            this.payloadPartitions = List.copyOf(payloadPartitions);
            return this;
        }

        public Builder addTag(String tag) {
            this.tags.add(tag);
            return this;
        }

        public Builder addHeader(String key, String value) {
            this.headers.put(key, value);
            return this;
        }

        public Builder deadLetterQueue(String deadLetterQueue) {
            this.deadLetterQueue = deadLetterQueue;
            return this;
        }

        public ComplexObject build() {
            return new ComplexObject(
                    jobId,
                    endpoint,
                    priority,
                    concurrency,
                    requestTimeout,
                    maxExecutionWindow,
                    retryPolicy,
                    payloadPartitions,
                    tags,
                    headers,
                    deadLetterQueue
            );
        }
    }
}