package edu.course.lab08;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ConcurrencyBasicsTest {

    @Test
    void testBasicCallableExecution() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Callable<Integer>> tasks = List.of(
                    () -> 10,
                    () -> 20,
                    () -> 30
            );
            
            List<Future<Integer>> futures = new ArrayList<>();
            for (Callable<Integer> task : tasks) {
                futures.add(executor.submit(task));
            }
            
            List<Integer> results = new ArrayList<>();
            for (Future<Integer> future : futures) {
                results.add(future.get());
            }
            
            assertEquals(List.of(10, 20, 30), results);
        } finally {
            // Владелец executor (в данном случае тест) гарантированно вызывает shutdown
            executor.shutdown();
        }
    }
}