package com.a;

import java.util.concurrent.Executors;
//import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

public class VirtualThreads {
    public static void main(String[] args) {

        // Best way with Factory - for Best for Frameworks & Third-Party Pools
        // Create a reusable factory that builds named virtual threads. Gives you naming conventions for debugging,
        // thread-local configurations, and the ability to inject virtual threads into APIs that don't
        // natively support Loom yet.
        ThreadFactory factory = Thread.ofVirtual()
                .name("worker-", 0) // Prefixes threads with worker-0, worker-1...
                .factory();
        // Pass the factory to any Executor Service, including Scheduled pools
        try (var executor = Executors.newScheduledThreadPool(1, factory)) {
            executor.scheduleAtFixedRate(() -> System.out.println("Running on virtual thread with Factory"),
                    0, 1, TimeUnit.SECONDS);
        }

        // Better way - Built-in Waiting - Lifecycle Management
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            java.util.stream.IntStream.range(0, 2).forEach(i -> // 5 can be 10000
                    executor.submit(() -> System.out.println("Loom Task: " + i +
                            " with Executors.newVirtualThreadPerTaskExecutor()"))
            );
        }

        // Not good way - The "Fire-and-Forget" Way - No Built-in Waiting - Zero Lifecycle Management
        Thread.startVirtualThread(() -> {
            System.out.println("Hello from a virtual thread with Thread.startVirtualThread");
        });

        // StructuredTaskScope (Best for Parallel Task Orchestration)
        // StructuredTaskScope is still in the test phase Not Production Ready
//        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
//            // Fork independent virtual threads
//            StructuredTaskScope.Subtask<String> userDetails = scope.fork(() -> fetchUser(id));
//            StructuredTaskScope.Subtask<Integer> userScore   = scope.fork(() -> fetchScore(id));
//
//            scope.join();           // Wait for both to finish
//            scope.throwIfFailed();  // Propagate errors automatically if either failed
//
//            System.out.println(userDetails.get() + " has score: " + userScore.get());
//        }
    }

}
