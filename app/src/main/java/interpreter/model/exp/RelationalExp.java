package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;

public record RelationalExp(RelOp op, IExp left, IExp right) implements IExp {   // E5
    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException {
        if (!(left.eval(symTable, heap) instanceof IntValue(int n1))) {
            throw new ExpressionException("first operand is not an integer");
        }
        if (!(right.eval(symTable, heap) instanceof IntValue(int n2))) {
            throw new ExpressionException("second operand is not an integer");
        }
        return new BoolValue(switch (op) {
            case LT -> n1 < n2;
            case LE -> n1 <= n2;
            case EQ -> n1 == n2;
            case NE -> n1 != n2;
            case GT -> n1 > n2;
            case GE -> n1 >= n2;
        });
    }

    @Override
    public IType typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        IType t1 = left.typecheck(typeEnv);     // the type of the left operand
        IType t2 = right.typecheck(typeEnv);    // the type of the right operand
        if (!t1.equals(new IntType())) {        // < <= == != > >= compare integers, so the left operand must be an int
            throw new TypeCheckException("first operand of " + this + " is not an integer");
        }
        if (!t2.equals(new IntType())) {        // the same for the right operand
            throw new TypeCheckException("second operand of " + this + " is not an integer");
        }
        return new BoolType();                  // the result of a comparison is a bool (so it can be an if / while condition)
    }

    @Override
    public String toString() {
        return "(" + left + " " + op + " " + right + ")";
    }
}
