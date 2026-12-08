package interpreter.controller;

import interpreter.TestSupport;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.stmt.AssignStmt;
import interpreter.model.stmt.CompStmt;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.NewStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.stmt.WriteHeapStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {
    @TempDir
    Path dir;

    private Controller controllerFor(PrgState state) {
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        return new Controller(repo, false);   // display off
    }

    private PrgState run(IStmt program) throws Exception {
        PrgState state = PrgState.of(program);
        controllerFor(state).allStep();
        return state;
    }

    @Test
    void example1PrintsTwo() throws Exception {
        PrgState state = run(Examples.EX1);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(2), state.getOut().get(0));
        assertEquals(new IntValue(2), state.getSymTable().lookup("v"));
    }

    @Test
    void example2PrintsEighteen() throws Exception {
        PrgState state = run(Examples.EX2);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(18), state.getOut().get(0));
        assertEquals(new IntValue(17), state.getSymTable().lookup("a"));
        assertEquals(new IntValue(18), state.getSymTable().lookup("b"));
    }

    @Test
    void example3PrintsTwo() throws Exception {
        PrgState state = run(Examples.EX3);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void example1FollowsTheTraceFromTheLabDocument() throws Exception {
        PrgState state = PrgState.of(Examples.EX1);
        state.oneStep();   // S1: split int v; (...)
        assertEquals("{}", state.getSymTable().toString());

        state.oneStep();   // S3: int v
        assertEquals("{v -> 0}", state.getSymTable().toString());

        state.oneStep();   // S1: split v = 2; print(v)
        state.oneStep();   // S2: v = 2
        assertEquals("{v -> 2}", state.getSymTable().toString());
        assertEquals("{}", state.getOut().toString());

        state.oneStep();   // S4: print(v)
        assertEquals("{2}", state.getOut().toString());
        assertTrue(state.getExeStack().isEmpty());
    }

    @Test
    void errorInTheProgramStopsTheExecution() {
        IStmt bad = new AssignStmt("x", new ValueExp(new IntValue(1)));   // x never declared
        assertThrows(StatementException.class, () -> run(bad));
    }

    @Test
    void logFileContainsTheFiveSectionsInOrder() throws Exception {
        run(Examples.EX1);
        String log = Files.readString(dir.resolve("log.txt"));
        int a = log.indexOf("ExeStack:"), b = log.indexOf("SymTable:"),
                c = log.indexOf("Out:"), d = log.indexOf("FileTable:"),
                e = log.indexOf("Heap:");
        assertTrue(0 <= a && a < b && b < c && c < d && d < e);
    }

    @Test
    void logFileHoldsTheStateBeforeAndAfterEveryStep() throws Exception {
        run(Examples.EX1);   // 5 steps
        String log = Files.readString(dir.resolve("log.txt"));
        assertEquals(10, log.split("ExeStack:", -1).length - 1);
    }

    @Test
    void theGarbageCollectorRemovesTheLocationsThatNobodyReaches() throws Exception {
        // Ref int v; new(v, 20); new(v, 30); nop: location 1 is lost when v points to location 2;
        // the collector runs before every round, so a statement has to follow the second new
        PrgState state = run(new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
                        new CompStmt(new NewStmt("v", new ValueExp(new IntValue(30))),
                                new NopStmt()))));
        assertEquals(1, state.getHeap().getContent().size());
        assertFalse(state.getHeap().isDefined(1));
        assertEquals(new IntValue(30), state.getHeap().get(2));
    }

    @Test
    void fileExamplePrintsBothNumbersAndEndsWithAnEmptyFileTable() throws Exception {
        Path in = dir.resolve("test.in");
        Files.writeString(in, "15\n50\n");
        PrgState state = run(Examples.fileExample(in.toString()));
        assertEquals(2, state.getOut().size());
        assertEquals(new IntValue(15), state.getOut().get(0));
        assertEquals(new IntValue(50), state.getOut().get(1));
        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    @Test
    void fileExampleWithAnEmptyFilePrintsTwoZeros() throws Exception {
        Path in = dir.resolve("empty.in");
        Files.writeString(in, "");
        PrgState state = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(0), state.getOut().get(0));
        assertEquals(new IntValue(0), state.getOut().get(1));
    }

    @Test
    void fileExampleWithAMissingFileStopsWithAnError() {
        String missing = dir.resolve("missing.in").toString();
        assertThrows(StatementException.class, () -> run(Examples.fileExample(missing)));
    }

    @Test
    void example5PrintsFive() throws Exception {
        PrgState state = run(Examples.EX5);
        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(5), state.getOut().get(0));
    }

    @Test
    void example6PrintsTheTwoReferencesAndLeavesTwoLocationsOnTheHeap() throws Exception {
        PrgState state = run(Examples.EX6);
        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
        assertEquals(new RefValue(2, new RefType(new IntType())), state.getSymTable().lookup("a"));
        assertEquals("{(1, int), (2, Ref(int))}", state.getOut().toString());
        assertEquals("{1 -> 20, 2 -> (1, int)}", state.getHeap().toString());
    }

    @Test
    void example7Prints20And25() throws Exception {
        PrgState state = run(Examples.EX7);
        assertEquals("{20, 25}", state.getOut().toString());
        assertEquals("{1 -> 20, 2 -> (1, int)}", state.getHeap().toString());
    }

    @Test
    void example8Prints20And35AndWritesTheHeap() throws Exception {
        PrgState state = run(Examples.EX8);
        assertEquals("{20, 35}", state.getOut().toString());
        assertEquals("{1 -> 30}", state.getHeap().toString());
    }

    @Test
    void example9Prints20BecauseTheCollectorIsSafe() throws Exception {
        PrgState state = run(Examples.EX9);
        assertEquals("{20}", state.getOut().toString());
    }

    @Test
    void example10CountsDownFromFourToZero() throws Exception {
        PrgState state = run(Examples.EX10);
        assertEquals("{4, 3, 2, 1, 0}", state.getOut().toString());
    }

    private static ValueExp num(int n) {
        return new ValueExp(new IntValue(n));
    }

    @Test
    void removeCompletedPrgKeepsOnlyTheRunningStates() {
        PrgState running = PrgState.of(new NopStmt());
        PrgState completed = TestSupport.emptyState();
        Controller controller = controllerFor(running);

        List<PrgState> result = controller.removeCompletedPrg(List.of(running, completed));

        assertEquals(1, result.size());
        assertSame(running, result.getFirst());
        result.add(completed);   // the result is a mutable list
    }

    @Test
    void aLocationReachableOnlyFromTheSymTableOfAChildThreadIsKept() {
        PrgState parent = TestSupport.emptyState();
        PrgState child = new ForkStmt(new NopStmt()).execute(parent).orElseThrow();   // shares the heap
        parent.getHeap().allocate(new IntValue(10));   // 1: used by the parent
        parent.getHeap().allocate(new IntValue(20));   // 2: used only by the child
        parent.getHeap().allocate(new IntValue(30));   // 3: garbage
        parent.getSymTable().put("p", new RefValue(1, new IntType()));
        child.getSymTable().put("c", new RefValue(2, new IntType()));

        controllerFor(parent).collectGarbage(List.of(parent, child));

        assertTrue(parent.getHeap().isDefined(1));
        assertTrue(parent.getHeap().isDefined(2));
        assertFalse(parent.getHeap().isDefined(3));
    }

    @Test
    void aForkedThreadRunsToTheEndAndSharesTheHeap() throws Exception {
        // Ref int a; new(a, 1); fork(wH(a, 2)); nop
        PrgState state = run(new CompStmt(new VarDeclStmt("a", new RefType(new IntType())),
                new CompStmt(new NewStmt("a", num(1)),
                        new CompStmt(new ForkStmt(new WriteHeapStmt("a", num(2))),
                                new NopStmt()))));
        assertEquals(new IntValue(2), state.getHeap().get(1));
    }

    @Test
    void anErrorInAChildThreadStopsTheExecutionWithAnInterpreterException() {
        // fork(x = 1): x is never declared, so the child fails in a worker thread
        IStmt program = new ForkStmt(new AssignStmt("x", num(1)));
        assertThrows(StatementException.class, () -> run(program));
    }

    @Test
    void theLogContainsTheStatesOfAllTheThreads() throws Exception {
        run(new CompStmt(new ForkStmt(new NopStmt()), new NopStmt()));
        String log = Files.readString(dir.resolve("log.txt"));

        Set<String> ids = log.lines()
                .filter(line -> line.startsWith("Id: "))
                .collect(Collectors.toSet());
        assertEquals(2, ids.size());   // the main thread and the child
    }

    @Test
    void example11GivesTheResultOfTheLabDocument() throws Exception {
        PrgState main = PrgState.of(Examples.EX11);
        var repo = new Repository(main, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();

        assertTrue(repo.getPrgList().stream().noneMatch(PrgState::isNotCompleted));
        assertEquals(new IntValue(10), main.getSymTable().lookup("v"));       // the child's v is separate
        assertEquals(new RefValue(1, new IntType()), main.getSymTable().lookup("a"));
        assertEquals("{1 -> 30}", main.getHeap().toString());
        // the order of the printed values may vary between runs: compare them sorted
        assertEquals(List.of("10", "30", "30", "32"),
                main.getOut().toList().stream().map(Object::toString).sorted().toList());
    }
}
