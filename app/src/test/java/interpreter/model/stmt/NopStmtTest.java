package interpreter.model.stmt;

import interpreter.TestSupport;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NopStmtTest {
    @Test
    void doesNotChangeTheState() throws MyException {
        PrgState state = TestSupport.emptyState();
        var result = new NopStmt().execute(state);

        assertTrue(result.isEmpty());
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(0, state.getOut().size());
        assertEquals("{}", state.getSymTable().toString());
    }
}
