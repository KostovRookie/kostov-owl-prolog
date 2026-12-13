package kostov.owl;

import com.intellij.lang.annotation.AnnotationHolder;
import com.intellij.lang.annotation.ExternalAnnotator;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.openapi.util.TextRange;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiFile;
import org.apache.jena.riot.Lang;
import org.apache.jena.riot.RDFParser;
import org.apache.jena.riot.RiotException;
import org.apache.jena.riot.system.ErrorHandler;
import org.apache.jena.riot.system.StreamRDFLib;
import kostov.i18n.L;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class OwlSyntaxAnnotator extends ExternalAnnotator<OwlSyntaxAnnotator.Input, List<OwlSyntaxAnnotator.Issue>> {
    public record Input(String text, String extension) {
    }

    public record Issue(int start, int end, String message) {
    }

    @Override
    public @Nullable Input collectInformation(@NotNull PsiFile file) {
        VirtualFile virtual = file.getVirtualFile();
        if (!OwlFiles.isOntology(virtual) || file.getTextLength() > 1_500_000) {
            return null;
        }
        String extension = virtual.getExtension() == null ? "" : virtual.getExtension().toLowerCase(Locale.ROOT);
        return new Input(file.getText(), extension);
    }

    @Override
    public @Nullable List<Issue> doAnnotate(Input collectedInfo) {
        Lang lang = language(collectedInfo);
        if (lang == null) {
            return null;
        }
        List<Issue> issues = new ArrayList<>();
        ErrorHandler handler = new ErrorHandler() {
            @Override
            public void warning(String message, long line, long col) {
                add(issues, collectedInfo.text, line, col, message);
            }

            @Override
            public void error(String message, long line, long col) {
                add(issues, collectedInfo.text, line, col, message);
            }

            @Override
            public void fatal(String message, long line, long col) {
                add(issues, collectedInfo.text, line, col, message);
            }
        };
        try {
            RDFParser.create()
                    .source(new StringReader(collectedInfo.text))
                    .lang(lang)
                    .errorHandler(handler)
                    .parse(StreamRDFLib.sinkNull());
        } catch (RiotException exception) {
            if (issues.isEmpty()) {
                issues.add(new Issue(0, 1, L.t("The file cannot be read: ", "Файлът не се чете: ") + clean(exception.getMessage())));
            }
        } catch (RuntimeException exception) {
            return issues.isEmpty() ? null : issues;
        }
        return issues.isEmpty() ? null : issues;
    }

    @Override
    public void apply(@NotNull PsiFile file, List<Issue> issues, @NotNull AnnotationHolder holder) {
        int length = file.getTextLength();
        for (Issue issue : issues) {
            int start = Math.max(0, Math.min(issue.start, length == 0 ? 0 : length - 1));
            int end = Math.min(length, Math.max(start + 1, issue.end));
            if (length == 0 || start >= length) {
                continue;
            }
            holder.newAnnotation(HighlightSeverity.ERROR, issue.message)
                    .range(TextRange.create(start, end))
                    .create();
        }
    }

    private static @Nullable Lang language(Input input) {
        String head = input.text.length() > 1500 ? input.text.substring(0, 1500) : input.text;
        String lower = head.toLowerCase(Locale.ROOT);
        if (lower.contains("<ontology") && !lower.contains("rdf:rdf")) {
            return null;
        }
        if (input.extension.equals("nt")) {
            return Lang.NTRIPLES;
        }
        if (input.extension.equals("n3")) {
            return Lang.N3;
        }
        if (lower.stripLeading().startsWith("<") || lower.contains("<rdf")) {
            return Lang.RDFXML;
        }
        return Lang.TURTLE;
    }

    private static void add(List<Issue> issues, String text, long line, long column, String message) {
        if (issues.size() >= 20) {
            return;
        }
        int at = offset(text, (int) line, (int) column);
        issues.add(new Issue(at, at + 1, L.t("Syntax error: ", "Синтактична грешка: ") + clean(message)));
    }

    private static String clean(String message) {
        if (message == null || message.isBlank()) {
            return L.t("the file is not valid RDF.", "файлът не е валиден RDF.");
        }
        String line = message.strip();
        int newline = line.indexOf('\n');
        if (newline > 0) {
            line = line.substring(0, newline);
        }
        return line.length() > 180 ? line.substring(0, 180) + "…" : line;
    }

    private static int offset(String text, int line, int column) {
        if (line <= 1 && column <= 1) {
            return 0;
        }
        int row = 1;
        int col = 1;
        for (int i = 0; i < text.length(); i++) {
            if (row == line && col == column) {
                return i;
            }
            if (text.charAt(i) == '\n') {
                row++;
                col = 1;
            } else {
                col++;
            }
        }
        return 0;
    }
}
