package interpreter.model.stmt;

import interpreter.TestSupport;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StatementResultTest {
    @TempDir
    Path dir;

    @Test
    void noStatementOfA2ToA4CreatesAThread() throws Exception {
        Path numbers = dir.resolve("numbers.in");
        Files.writeString(numbers, "7\n");
        var file = new ValueExp(new StringValue(numbers.toString()));
        PrgState state = TestSupport.emptyState();

        List<IStmt> statements = List.of(
                new VarDeclStmt("v", new IntType()),
                new AssignStmt("v", new ValueExp(new IntValue(1))),
                new PrintStmt(new VarExp("v")),
                new NopStmt(),
                new CompStmt(new NopStmt(), new NopStmt()),
                new IfStmt(new ValueExp(new BoolValue(true)), new NopStmt(), new NopStmt()),
                new WhileStmt(new ValueExp(new BoolValue(false)), new NopStmt()),
                new VarDeclStmt("r", new RefType(new IntType())),
                new NewStmt("r", new ValueExp(new IntValue(5))),
                new WriteHeapStmt("r", new ValueExp(new IntValue(6))),
                new OpenRFileStmt(file),
                new ReadFileStmt(file, "v"),
                new CloseRFileStmt(file));

        for (IStmt statement : statements) {
            assertTrue(statement.execute(state).isEmpty(),
                    () -> statement + " must not create a thread");
        }
    }
}
