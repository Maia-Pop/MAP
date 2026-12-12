package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;

public record LogicExp(LogicOp op, IExp left, IExp right) implements IExp {   // E4
    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException {
        if (!(left.eval(symTable, heap) instanceof BoolValue(boolean b1))) {
            throw new ExpressionException("first operand is not a boolean");
        }
        if (!(right.eval(symTable, heap) instanceof BoolValue(boolean b2))) {
            throw new ExpressionException("second operand is not a boolean");
        }
        return switch (op) {
            case AND -> new BoolValue(b1 && b2);
            case OR -> new BoolValue(b1 || b2);
        };
    }

    @Override
    public IType typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        IType t1 = left.typecheck(typeEnv);     // the type of the left operand
        IType t2 = right.typecheck(typeEnv);    // the type of the right operand
        if (!t1.equals(new BoolType())) {       // "and" / "or" work on booleans only, so the left operand must be a bool
            throw new TypeCheckException("first operand of " + this + " is not a boolean");
        }
        if (!t2.equals(new BoolType())) {       // the same for the right operand
            throw new TypeCheckException("second operand of " + this + " is not a boolean");
        }
        return new BoolType();                  // the result of "and" / "or" is a bool
    }

    @Override
    public String toString() {
        return "(" + left + " " + op + " " + right + ")";
    }
}
