package interpreter.model.exp;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.type.StringType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExpTypeCheckTest {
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

    // ---------- values and variables ----------

    @Test
    void aValueHasTheTypeOfItsValue() throws MyException {
        assertEquals(new IntType(), num(1).typecheck(typeEnv));
        assertEquals(new BoolType(), bool(true).typecheck(typeEnv));
        assertEquals(new StringType(), new ValueExp(new StringValue("a")).typecheck(typeEnv));
        assertEquals(new RefType(new IntType()),
                new ValueExp(new RefValue(1, new IntType())).typecheck(typeEnv));
    }

    @Test
    void aVariableHasItsDeclaredType() throws MyException {
        typeEnv.put("v", new IntType());                        // pretend "int v" was declared
        assertEquals(new IntType(), new VarExp("v").typecheck(typeEnv));
    }

    @Test
    void anUndeclaredVariableIsRejected() {
        var ex = assertThrows(TypeCheckException.class, () -> new VarExp("v").typecheck(typeEnv));
        assertEquals("variable v is not declared", ex.getMessage());
    }

    // ---------- arithmetic ----------

    @Test
    void arithmeticOnTwoIntegersIsAnInteger() throws MyException {
        assertEquals(new IntType(), new ArithExp(ArithOp.ADD, num(1), num(2)).typecheck(typeEnv));
        assertEquals(new IntType(), new ArithExp(ArithOp.DIV, num(8), num(2)).typecheck(typeEnv));
    }

    @Test
    void arithmeticWithABooleanFirstOperandIsRejected() {
        IExp e = new ArithExp(ArithOp.ADD, bool(true), num(1));
        assertThrows(TypeCheckException.class, () -> e.typecheck(typeEnv));
    }

    @Test
    void arithmeticWithABooleanSecondOperandIsRejected() {
        IExp e = new ArithExp(ArithOp.ADD, num(1), bool(true));
        assertThrows(TypeCheckException.class, () -> e.typecheck(typeEnv));
    }

    @Test
    void theOperandsAreCheckedRecursively() {
        // 1 + (true * 2): the error is inside the right operand
        IExp e = new ArithExp(ArithOp.ADD, num(1), new ArithExp(ArithOp.MUL, bool(true), num(2)));
        assertThrows(TypeCheckException.class, () -> e.typecheck(typeEnv));
    }

    @Test
    void arithmeticWithAnUndeclaredVariableIsRejected() {
        IExp e = new ArithExp(ArithOp.ADD, new VarExp("x"), num(1));
        assertThrows(TypeCheckException.class, () -> e.typecheck(typeEnv));
    }

    // ---------- logic ----------

    @Test
    void logicOnTwoBooleansIsABoolean() throws MyException {
        assertEquals(new BoolType(), new LogicExp(LogicOp.AND, bool(true), bool(false)).typecheck(typeEnv));
        assertEquals(new BoolType(), new LogicExp(LogicOp.OR, bool(true), bool(false)).typecheck(typeEnv));
    }

    @Test
    void logicWithAnIntegerFirstOperandIsRejected() {
        IExp e = new LogicExp(LogicOp.AND, num(1), bool(true));
        assertThrows(TypeCheckException.class, () -> e.typecheck(typeEnv));
    }

    @Test
    void logicWithAnIntegerSecondOperandIsRejected() {
        IExp e = new LogicExp(LogicOp.OR, bool(true), num(1));
        assertThrows(TypeCheckException.class, () -> e.typecheck(typeEnv));
    }

    // ---------- comparisons ----------

    @Test
    void everyComparisonOfTwoIntegersIsABoolean() throws MyException {
        for (RelOp op : RelOp.values()) {                      // all six operators
            assertEquals(new BoolType(), new RelationalExp(op, num(1), num(2)).typecheck(typeEnv));
        }
    }

    @Test
    void aComparisonWithABooleanOperandIsRejected() {
        assertThrows(TypeCheckException.class,
                () -> new RelationalExp(RelOp.LT, bool(true), num(1)).typecheck(typeEnv));
        assertThrows(TypeCheckException.class,
                () -> new RelationalExp(RelOp.LT, num(1), bool(true)).typecheck(typeEnv));
    }

    // ---------- reading the heap ----------

    @Test
    void readHeapGivesTheTypeStoredBehindTheReference() throws MyException {
        typeEnv.put("v", new RefType(new IntType()));          // Ref int v
        assertEquals(new IntType(), new ReadHeapExp(new VarExp("v")).typecheck(typeEnv));
    }

    @Test
    void readHeapWorksThroughTwoLevelsOfReferences() throws MyException {
        typeEnv.put("a", new RefType(new RefType(new IntType())));   // Ref Ref int a
        assertEquals(new RefType(new IntType()), new ReadHeapExp(new VarExp("a")).typecheck(typeEnv));
        assertEquals(new IntType(), new ReadHeapExp(new ReadHeapExp(new VarExp("a"))).typecheck(typeEnv));
    }

    @Test
    void readHeapOfANonReferenceIsRejected() {
        typeEnv.put("v", new IntType());
        var ex = assertThrows(TypeCheckException.class,
                () -> new ReadHeapExp(new VarExp("v")).typecheck(typeEnv));
        assertTrue(ex.getMessage().contains("is not a reference"));
    }
}
