package kostov.mas2j;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service(Service.Level.PROJECT)
public final class JasonRunMarks {
    public record Mark(int line, int column, String message) {
    }

    private final ConcurrentHashMap<String, CopyOnWriteArrayList<Mark>> marks = new ConcurrentHashMap<>();

    public static JasonRunMarks get(Project project) {
        return project.getService(JasonRunMarks.class);
    }

    public void clear() {
        marks.clear();
    }

    public void add(String path, Mark mark) {
        marks.computeIfAbsent(key(path), ignored -> new CopyOnWriteArrayList<>()).add(mark);
    }

    public List<Mark> marks(String path) {
        CopyOnWriteArrayList<Mark> found = marks.get(key(path));
        return found == null ? List.of() : found;
    }

    public static String key(String path) {
        return path.replace('\\', '/');
    }
}
