package interpreter.repository;

import interpreter.TestSupport;
import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryTest {
    @TempDir
    Path dir;

    private IRepository repoFor(PrgState mainProgram) {
        return new Repository(mainProgram, dir.resolve("log.txt").toString());
    }

    @Test
    void theRepositoryHoldsTheMainProgram() {
        PrgState state = TestSupport.emptyState();
        IRepository repo = repoFor(state);
        assertEquals(1, repo.getPrgList().size());
        assertSame(state, repo.getPrgList().getFirst());
    }

    @Test
    void getPrgListReturnsACopy() {
        IRepository repo = repoFor(TestSupport.emptyState());
        repo.getPrgList().clear();
        assertEquals(1, repo.getPrgList().size());
    }

    @Test
    void setPrgListReplacesTheListWithACopy() {
        IRepository repo = repoFor(TestSupport.emptyState());
        List<PrgState> two = new ArrayList<>(List.of(TestSupport.emptyState(), TestSupport.emptyState()));
        repo.setPrgList(two);
        two.clear();
        assertEquals(2, repo.getPrgList().size());
    }

    @Test
    void logPrgStateExecAppendsTheGivenStateToTheLogFile() throws Exception {
        Path log = dir.resolve("log.txt");
        PrgState main = TestSupport.emptyState();
        PrgState other = TestSupport.emptyState();
        IRepository repo = repoFor(main);
        repo.logPrgStateExec(main);
        repo.logPrgStateExec(other);

        String text = Files.readString(log);
        assertEquals(2, text.split("ExeStack:", -1).length - 1);
        assertTrue(text.contains("Id: " + other.getId()));
    }

    @Test
    void logToAnUnwritablePathThrows() {
        PrgState state = TestSupport.emptyState();
        IRepository repo = new Repository(state, dir.resolve("no/such/folder/log.txt").toString());
        assertThrows(RepositoryException.class, () -> repo.logPrgStateExec(state));
    }
}
