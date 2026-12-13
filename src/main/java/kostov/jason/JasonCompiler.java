package kostov.jason;

import jason.asSyntax.ASSyntax;
import jason.asSyntax.parser.ParseException;
import jason.asSyntax.parser.TokenMgrError;
import kostov.i18n.L;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class JasonCompiler {
    public record Issue(int start, int end, String message, boolean error) {
    }

    private static final Set<String> ACTIONS = new HashSet<>();
    private static final Pattern CUSTOM_ACTION = Pattern.compile("(?<![A-Za-z0-9_])\\.([A-Za-z_]\\w*)");

    static {
        for (AgentSpeakDocs.Tip tip : AgentSpeakDocs.actions()) {
            ACTIONS.add(tip.lookup().toLowerCase(Locale.ROOT));
        }
    }

    private JasonCompiler() {
    }

    public static @NotNull List<Issue> check(@NotNull String original) {
        List<Issue> issues = new ArrayList<>();
        if (original.length() > 256 * 1024) {
            return issues;
        }
        String text = blankComments(original);
        int start = 0;
        boolean quote = false;
        int brace = 0;
        for (int i = 0; i <= text.length() && issues.size() < 20; i++) {
            boolean end = i == text.length();
            char current = end ? 0 : text.charAt(i);
            if (!end && current == '"') {
                quote = !quote;
                continue;
            }
            if (quote) {
                continue;
            }
            if (!end && current == '{') {
                brace++;
            } else if (!end && current == '}' && brace > 0) {
                brace--;
            }
            boolean closed = end || (brace == 0 && current == '.'
                    && (i + 1 >= text.length() || !Character.isLetter(text.charAt(i + 1))));
            if (!closed) {
                continue;
            }
            int stop = end ? text.length() : i + 1;
            checkClause(text, start, stop, end, issues);
            start = stop;
        }
        return issues;
    }

    private static void checkClause(String text, int start, int end, boolean unfinished, List<Issue> issues) {
        int body = start;
        while (body < end && Character.isWhitespace(text.charAt(body))) {
            body++;
        }
        if (body >= end) {
            return;
        }
        String piece = text.substring(body, end).stripTrailing();
        if (piece.isBlank()) {
            return;
        }
        if (piece.startsWith("{")) {
            if (count(piece, '{') != count(piece, '}')) {
                issues.add(new Issue(body, Math.min(text.length(), body + 1),
                        L.t("The directive has no closing }.", "Директивата няма затваряща скоба }."), true));
            }
            return;
        }
        try {
            parse(piece);
            warnUnknownActions(text, body, end, issues);
        } catch (ParseException exception) {
            jason.asSyntax.parser.Token token = exception.currentToken == null ? null : exception.currentToken.next;
            if (token == null) {
                token = exception.currentToken;
            }
            int at = body;
            int length = 1;
            if (token != null) {
                at = body + offsetIn(piece, token.beginLine, token.beginColumn);
                length = token.image == null || token.image.isEmpty() ? 1 : token.image.length();
            }
            String image = token == null || token.image == null ? "" : token.image;
            issues.add(new Issue(at, at + length, message(image, unfinished), true));
        } catch (TokenMgrError error) {
            issues.add(new Issue(body, Math.min(text.length(), body + 1),
                    L.t("A word or string is unfinished.", "Думата или низът не са завършени."), true));
        } catch (RuntimeException exception) {
            issues.add(new Issue(body, Math.min(text.length(), body + 1),
                    L.t("The clause cannot be read as Jason code.", "Клазата не се чете като Jason код."), true));
        }
    }

    private static void parse(String piece) throws ParseException {
        String trimmed = piece.strip();
        if (trimmed.contains(":-")) {
            ASSyntax.parseRule(trimmed.endsWith(".") ? trimmed : trimmed + ".");
            return;
        }
        if (trimmed.startsWith("+") || trimmed.startsWith("-")) {
            ASSyntax.parsePlan(trimmed.endsWith(".") ? trimmed : trimmed + ".");
            return;
        }
        if (trimmed.startsWith("!") || trimmed.startsWith("?")) {
            String goal = trimmed.substring(1).strip();
            if (goal.endsWith(".")) {
                goal = goal.substring(0, goal.length() - 1).strip();
            }
            ASSyntax.parseLiteral(goal);
            return;
        }
        String belief = trimmed.endsWith(".") ? trimmed.substring(0, trimmed.length() - 1).strip() : trimmed;
        ASSyntax.parseLiteral(belief);
    }

    private static void warnUnknownActions(String text, int start, int end, List<Issue> issues) {
        Matcher matcher = CUSTOM_ACTION.matcher(text).region(start, end);
        while (matcher.find() && issues.size() < 20) {
            if (inString(text, matcher.start())) {
                continue;
            }
            String name = "." + matcher.group(1).toLowerCase(Locale.ROOT);
            if (ACTIONS.contains(name)) {
                continue;
            }
            issues.add(new Issue(matcher.start(), matcher.end(),
                    L.t(name + " is not a standard Jason action. If it is your own Java action, the warning can stay.",
                            name + " не е стандартно действие на Jason. Ако е твоё Java действие, предупреждението може да остане."),
                    false));
        }
    }

    private static boolean inString(String text, int index) {
        boolean quote = false;
        for (int i = 0; i < index && i < text.length(); i++) {
            if (text.charAt(i) == '"' && (i == 0 || text.charAt(i - 1) != '\\')) {
                quote = !quote;
            }
        }
        return quote;
    }

    private static String message(String image, boolean unfinished) {
        if (unfinished || image.isBlank()) {
            return L.t("The clause is unfinished. A plan, rule, or belief ends with a period.",
                    "Клазата не е завършена. Планът, правилото или вярването свършват с точка.");
        }
        return L.t("Syntax error around \"" + image + "\".",
                "Синтактична грешка около \"" + image + "\".");
    }

    private static int offsetIn(String piece, int line, int column) {
        int row = 1;
        int col = 1;
        for (int i = 0; i < piece.length(); i++) {
            if (row == line && col == column) {
                return i;
            }
            if (piece.charAt(i) == '\n') {
                row++;
                col = 1;
            } else {
                col++;
            }
        }
        return Math.max(0, Math.min(piece.length() - 1, column - 1));
    }

    private static int count(String text, char target) {
        int total = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == target) {
                total++;
            }
        }
        return total;
    }

    private static String blankComments(String text) {
        char[] chars = text.toCharArray();
        boolean quote = false;
        for (int i = 0; i < chars.length; i++) {
            if (chars[i] == '"' && (i == 0 || chars[i - 1] != '\\')) {
                quote = !quote;
            }
            if (quote) {
                continue;
            }
            boolean line = chars[i] == '%' || (chars[i] == '/' && i + 1 < chars.length && chars[i + 1] == '/');
            if (line) {
                if (chars[i] == '/') {
                    chars[i + 1] = ' ';
                }
                while (i < chars.length && chars[i] != '\n') {
                    chars[i] = ' ';
                    i++;
                }
                i--;
                continue;
            }
            if (chars[i] == '/' && i + 1 < chars.length && chars[i + 1] == '*') {
                chars[i] = ' ';
                chars[++i] = ' ';
                while (i + 1 < chars.length && !(chars[i] == '*' && chars[i + 1] == '/')) {
                    if (chars[i] != '\n') {
                        chars[i] = ' ';
                    }
                    i++;
                }
                if (i < chars.length && chars[i] != '\n') {
                    chars[i] = ' ';
                }
                if (i + 1 < chars.length) {
                    chars[i + 1] = ' ';
                }
            }
        }
        return new String(chars);
    }
}
