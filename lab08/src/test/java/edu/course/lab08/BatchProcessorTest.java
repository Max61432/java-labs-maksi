package edu.course.lab08;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {

    private final BatchProcessor<double[], double[]> processor = new BatchProcessor<>();
    private final DataProcessor aiFunction = new DataProcessor();

    @Test
    void processSequentiallyWorksAndHandlesErrors() {
        List<double[]> inputs = List.of(
                new double[]{1.0, 2.0, 3.0}, // sum=6, avg=2
                new double[]{},             // Ошибка
                new double[]{4.0, 5.0}      // sum=9, avg=4.5
        );

        List<TaskResult<double[]>> results = processor.processSequentially(inputs, aiFunction);

        assertEquals(3, results.size());
        
        assertTrue(results.get(0).isSuccess());
        assertEquals(6.0, results.get(0).value()[0]);
        
        assertFalse(results.get(1).isSuccess());
        assertTrue(results.get(1).error() instanceof IllegalArgumentException);
        
        assertTrue(results.get(2).isSuccess());
        assertEquals(9.0, results.get(2).value()[0]);
    }

    @Test
    void processConcurrentlyWorksAndPreservesOrder() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<double[]> inputs = List.of(
                    new double[]{1.0, 2.0, 3.0}, // sum=6
                    new double[]{},             // Ошибка
                    new double[]{4.0, 5.0}      // sum=9
            );

            List<TaskResult<double[]>> results = processor.processConcurrently(inputs, aiFunction, executor);

            assertEquals(3, results.size());
            // Проверяем, что порядок сохранен (0, 1, 2), несмотря на то, что задачи выполнялись параллельно
            assertEquals(0, results.get(0).index());
            assertEquals(1, results.get(1).index());
            assertEquals(2, results.get(2).index());

            assertTrue(results.get(0).isSuccess());
            assertFalse(results.get(1).isSuccess());
            assertTrue(results.get(2).isSuccess());
        } finally {
            executor.shutdown(); // Владелец (тест) выключает executor
        }
    }

    @Test
    void emptyListReturnsEmptyResult() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<double[]>> seq = processor.processSequentially(new ArrayList<>(), aiFunction);
            assertTrue(seq.isEmpty());
            
            List<TaskResult<double[]>> conc = processor.processConcurrently(new ArrayList<>(), aiFunction, executor);
            assertTrue(conc.isEmpty());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void doesNotModifyInputList() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<double[]> inputs = new ArrayList<>(List.of(new double[]{1.0, 2.0}));
            List<double[]> copy = new ArrayList<>(inputs);

            processor.processConcurrently(inputs, aiFunction, executor);

            assertEquals(copy, inputs); // Исходный список не изменился
        } finally {
            executor.shutdown();
        }
    }
}