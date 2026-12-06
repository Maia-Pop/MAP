package interpreter.model;

import interpreter.TestSupport;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class PrgStateTest {
    @Test
    void ofCreatesAnEmptyHeap() {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(state.getHeap().getContent().isEmpty());
    }

    @Test
    void logStringEndsWithTheHeapSectionWithOneLinePerLocation() {
        PrgState state = PrgState.of(new NopStmt());
        state.getHeap().allocate(new IntValue(20));
        state.getHeap().allocate(new RefValue(1, new IntType()));

        assertTrue(state.toLogString().endsWith("Heap:\n1 --> 20\n2 --> (1, int)\n"));
    }

    @Test
    void idsAreDistinct() {
        assertNotEquals(PrgState.of(new NopStmt()).getId(), PrgState.of(new NopStmt()).getId());
    }

    @Test
    void idsAreDistinctWhenStatesAreCreatedConcurrently() {
        Set<Integer> ids = ConcurrentHashMap.newKeySet();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, 5_000).forEach(i ->
                    executor.submit(() -> ids.add(PrgState.of(new NopStmt()).getId())));
        }   // waits for all the tasks
        assertEquals(5_000, ids.size());
    }

    @Test
    void aStateWithAStatementOnTheStackIsNotCompleted() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(state.isNotCompleted());
        state.oneStep();
        assertFalse(state.isNotCompleted());
    }

    @Test
    void oneStepExecutesTheStatementOnTopOfTheStack() throws MyException {
        PrgState state = PrgState.of(new VarDeclStmt("v", new IntType()));
        state.oneStep();
        assertEquals(new IntValue(0), state.getSymTable().lookup("v"));
    }

    @Test
    void oneStepOnAnEmptyStackThrows() {
        PrgState state = TestSupport.emptyState();
        var ex = assertThrows(StatementException.class, state::oneStep);
        assertEquals("execution stack is empty", ex.getMessage());
    }

    @Test
    void toStringAndLogStringStartWithTheId() {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(state.toString().startsWith("Id: " + state.getId() + "\n"));
        assertTrue(state.toLogString().startsWith("Id: " + state.getId() + "\n"));
    }
}
