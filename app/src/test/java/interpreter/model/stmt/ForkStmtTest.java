package interpreter.model.stmt;

import interpreter.TestSupport;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {
    private PrgState parent;

    @BeforeEach
    void setUp() throws MyException {
        parent = TestSupport.emptyState();
        new VarDeclStmt("v", new IntType()).execute(parent);                    // int v
        new VarDeclStmt("r", new RefType(new IntType())).execute(parent);       // Ref int r
    }

    private static ValueExp num(int n) {
        return new ValueExp(new IntValue(n));
    }

    @Test
    void forkCreatesAChildWithACopyOfTheSymTableAndTheSharedStructures() throws MyException {
        var body = new AssignStmt("v", num(32));
        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();

        assertNotEquals(parent.getId(), child.getId());
        assertSame(parent.getHeap(), child.getHeap());               // shared
        assertSame(parent.getOut(), child.getOut());                 // shared
        assertSame(parent.getFileTable(), child.getFileTable());     // shared
        assertNotSame(parent.getSymTable(), child.getSymTable());    // a copy

        child.oneStep();                                             // v = 32 in the child
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(0), parent.getSymTable().lookup("v"));
    }

    @Test
    void theChildStartsWithTheBodyAsTheOnlyStatementOnItsOwnStack() throws MyException {
        var body = new NopStmt();
        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();

        assertSame(body, child.getExeStack().pop());
        assertTrue(child.getExeStack().isEmpty());
        assertNotSame(parent.getExeStack(), child.getExeStack());
    }

    @Test
    void theChildStartsWithTheVariablesThatTheParentHadAtTheFork() throws MyException {
        new AssignStmt("v", num(7)).execute(parent);
        PrgState child = new ForkStmt(new NopStmt()).execute(parent).orElseThrow();
        assertEquals(new IntValue(7), child.getSymTable().lookup("v"));
    }

    @Test
    void aChangeInTheParentAfterTheForkIsNotSeenByTheChild() throws MyException {
        PrgState child = new ForkStmt(new NopStmt()).execute(parent).orElseThrow();
        new AssignStmt("v", num(99)).execute(parent);
        assertEquals(new IntValue(0), child.getSymTable().lookup("v"));
    }

    @Test
    void aLocationAllocatedByTheChildIsInTheSharedHeapButNotInTheParentsVariable() throws MyException {
        PrgState child = new ForkStmt(new NewStmt("r", num(5))).execute(parent).orElseThrow();
        child.oneStep();                                             // new(r, 5) in the child

        assertEquals(new IntValue(5), parent.getHeap().get(1));      // the heap is shared
        assertEquals(new RefValue(1, new IntType()), child.getSymTable().lookup("r"));
        assertEquals(new RefValue(0, new IntType()), parent.getSymTable().lookup("r"));
    }

    @Test
    void forkDoesNotChangeTheParent() throws MyException {
        new ForkStmt(new NopStmt()).execute(parent);
        assertTrue(parent.getExeStack().isEmpty());
        assertEquals(0, parent.getOut().size());
    }

    @Test
    void toStringShowsTheForkedStatement() {
        assertEquals("fork(v = 32)", new ForkStmt(new AssignStmt("v", num(32))).toString());
    }
}
