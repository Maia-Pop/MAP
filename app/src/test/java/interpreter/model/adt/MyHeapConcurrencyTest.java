package interpreter.model.adt;

import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

// gets the accessible addresses to work with threads

class MyHeapConcurrencyTest {
    @Test
    void concurrentAllocationsGetDistinctAddresses() {
        int threads = 8, perThread = 100_000;
        IHeap heap = new MyHeap();
        Set<Integer> addresses = ConcurrentHashMap.newKeySet();
        CountDownLatch start = new CountDownLatch(1);   // all the threads start together

        try (var executor = Executors.newFixedThreadPool(threads)) {
            IntStream.range(0, threads).forEach(t -> executor.submit(() -> {
                start.await();
                for (int i = 0; i < perThread; i++) {
                    addresses.add(heap.allocate(new IntValue(i)));
                }
                return null;
            }));
            start.countDown();
        }   // waits for all the tasks

        assertEquals(threads * perThread, addresses.size());            // no address is given twice
        assertEquals(threads * perThread, heap.getContent().size());    // no allocation is lost
    }
}
