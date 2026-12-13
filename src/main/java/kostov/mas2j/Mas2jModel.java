package kostov.mas2j;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Mas2jModel {
    public final String systemName;
    public final String environment;
    public final List<Agent> agents = new ArrayList<>();

    public record Agent(String name, int offset) {
    }

    private Mas2jModel(String systemName, String environment) {
        this.systemName = systemName;
        this.environment = environment;
    }

    public static @NotNull Mas2jModel parse(@NotNull String text) {
        if (text.length() > 256 * 1024) {
            return new Mas2jModel("", "");
        }
        Matcher system = Pattern.compile("\\bMAS\\s+([A-Za-z_][\\w]*)").matcher(text);
        Matcher environment = Pattern.compile("\\benvironment\\s*:\\s*([A-Za-z_][\\w]*)").matcher(text);
        Mas2jModel model = new Mas2jModel(
                system.find() ? system.group(1) : "",
                environment.find() ? environment.group(1) : "");
        int agentsAt = indexOfWord(text, "agents");
        if (agentsAt >= 0) {
            int sectionEnd = text.indexOf('}', agentsAt);
            if (sectionEnd < 0) {
                sectionEnd = text.length();
            }
            String section = text.substring(agentsAt, sectionEnd);
            int cursor = 0;
            for (String statement : section.split(";", -1)) {
                Matcher name = Pattern.compile("\\b([A-Za-z_]\\w*)").matcher(statement);
                while (name.find()) {
                    if (Mas2jTokenTypes.KEYWORDS.contains(name.group(1))) {
                        continue;
                    }
                    model.agents.add(new Agent(name.group(1), agentsAt + cursor + name.start(1)));
                    break;
                }
                cursor += statement.length() + 1;
            }
        }
        return model;
    }

    private static int indexOfWord(String text, String word) {
        Matcher matcher = Pattern.compile("\\b" + word + "\\b").matcher(text);
        return matcher.find() ? matcher.start() : -1;
    }
}
