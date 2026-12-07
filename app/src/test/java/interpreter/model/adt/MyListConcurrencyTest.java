package interpreter.model.adt;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class MyListConcurrencyTest {
    @Test
    void concurrentAddsLoseNoElement() {
        int threads = 8, perThread = 100_000;
        IList<Integer> list = new MyList<>();
        CountDownLatch start = new CountDownLatch(1);   // all the threads start together

        try (var executor = Executors.newFixedThreadPool(threads)) {
            IntStream.range(0, threads).forEach(t -> executor.submit(() -> {
                start.await();
                for (int i = 0; i < perThread; i++) {
                    list.add(i);
                }
                return null;
            }));
            start.countDown();
        }   // waits for all the tasks

        assertEquals(threads * perThread, list.size());
    }
}
