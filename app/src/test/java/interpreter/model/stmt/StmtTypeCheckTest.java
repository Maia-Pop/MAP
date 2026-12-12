package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.ArithExp;
import interpreter.model.exp.ArithOp;
import interpreter.model.exp.IExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StmtTypeCheckTest {
    private IDictionary<String, IType> typeEnv;   // the type environment: variable name -> declared type

    @BeforeEach
    void setUp() {
        typeEnv = new MyDictionary<>();           // every test starts with no declared variable
    }

    private static IExp num(int n) {
        return new ValueExp(new IntValue(n));
    }

    private static IExp bool(boolean b) {
        return new ValueExp(new BoolValue(b));
    }

    // ---------- declaration ----------

    @Test
    void aDeclarationAddsTheVariableToTheEnvironment() throws MyException {
        var after = new VarDeclStmt("v", new IntType()).typecheck(typeEnv);
        assertEquals(new IntType(), after.lookup("v"));          // the new environment knows v : int
    }

    @Test
    void aSecondDeclarationOfTheSameVariableIsRejected() {
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new VarDeclStmt("v", new BoolType()));            // even with another type
        var ex = assertThrows(TypeCheckException.class, () -> program.typecheck(typeEnv));
        assertEquals("variable v is already declared", ex.getMessage());
    }

    // ---------- assignment ----------

    @Test
    void anAssignmentOfTheRightTypeIsAccepted() throws MyException {
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new AssignStmt("v", num(1)));
        program.typecheck(typeEnv);                               // must not throw
    }

    @Test
    void anAssignmentOfTheWrongTypeIsRejected() {
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new AssignStmt("v", bool(true)));                 // int v; v = true
        var ex = assertThrows(TypeCheckException.class, () -> program.typecheck(typeEnv));
        assertEquals("assignment v = true: the variable has type int, the expression has type bool",
                ex.getMessage());
    }

    @Test
    void anAssignmentToAnUndeclaredVariableIsRejected() {
        assertThrows(TypeCheckException.class, () -> new AssignStmt("v", num(1)).typecheck(typeEnv));
    }

    // ---------- print ----------

    @Test
    void printAcceptsAValueOfAnyType() throws MyException {
        new PrintStmt(num(1)).typecheck(typeEnv);
        new PrintStmt(bool(true)).typecheck(typeEnv);
    }

    @Test
    void printOfAnIllTypedExpressionIsRejected() {
        IStmt print = new PrintStmt(new ArithExp(ArithOp.ADD, bool(true), num(1)));   // print(true + 1)
        assertThrows(TypeCheckException.class, () -> print.typecheck(typeEnv));
    }

    // ---------- compound and nop ----------

    @Test
    void aCompoundStatementChecksTheSecondInTheEnvironmentLeftByTheFirst() {
        // declaration first, then use: fine
        IStmt good = new CompStmt(new VarDeclStmt("v", new IntType()), new PrintStmt(new VarExp("v")));
        assertDoesNotThrow(() -> good.typecheck(typeEnv));
        // use first, then declaration: v is not known yet
        IStmt bad = new CompStmt(new PrintStmt(new VarExp("w")), new VarDeclStmt("w", new IntType()));
        assertThrows(TypeCheckException.class, () -> bad.typecheck(new MyDictionary<>()));
    }

    @Test
    void nopChangesNothing() throws MyException {
        var after = new NopStmt().typecheck(typeEnv);
        assertSame(typeEnv, after);
        assertTrue(after.toMap().isEmpty());
    }
}
