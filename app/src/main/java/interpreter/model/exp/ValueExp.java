package interpreter.model.exp;

import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;

public record ValueExp(IValue value) implements IExp {   // E1
    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) {
        return value;
    }

    @Override
    public IType typecheck(IDictionary<String, IType> typeEnv) {
        return value.getType();   // a constant has the type of its value: 5 -> int, true -> bool, "a" -> string
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
