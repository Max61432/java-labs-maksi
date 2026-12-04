package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(List<T> inputs, TaskFunction<T, R> function) {
        List<TaskResult<R>> results = new ArrayList<>();
        for (int i = 0; i < inputs.size(); i++) {
            try {
                R value = function.apply(inputs.get(i));
                results.add(TaskResult.success(i, value));
            } catch (Exception e) {
                results.add(TaskResult.failure(i, e));
            }
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs, 
            TaskFunction<T, R> function, 
            ExecutorService executor) throws InterruptedException {
        
        List<Future<TaskResult<R>>> futures = new ArrayList<>();

        // 1. Создаем задачи (Callable) и отправляем их в executor
        for (int i = 0; i < inputs.size(); i++) {
            final int index = i;
            final T input = inputs.get(i);
            
            Callable<TaskResult<R>> task = () -> {
                try {
                    R value = function.apply(input);
                    return TaskResult.success(index, value);
                } catch (Exception e) {
                    return TaskResult.failure(index, e);
                }
            };
            futures.add(executor.submit(task));
        }

        // 2. Собираем результаты в том же порядке, в котором они были отправлены
        List<TaskResult<R>> results = new ArrayList<>();
        for (Future<TaskResult<R>> future : futures) {
            try {
                // get() блокирует поток, пока конкретная задача не выполнится.
                // Это гарантирует сохранение порядка.
                results.add(future.get());
            } catch (ExecutionException e) {
                // Это не должно случиться, так как мы ловим Exception внутри Callable,
                // но на всякий случай оборачиваем в RuntimeException.
                throw new RuntimeException("Неожиданная ошибка при выполнении задачи", e.getCause());
            } catch (InterruptedException e) {
                // Если поток прервали, отменяем все оставшиеся задачи
                for (Future<TaskResult<R>> f : futures) {
                    f.cancel(true);
                }
                throw e; // Пробрасываем исключение дальше, как требует контракт
            }
        }

        return results;
    }
}