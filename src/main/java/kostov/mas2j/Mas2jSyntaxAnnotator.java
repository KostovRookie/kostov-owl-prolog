package kostov.mas2j;

import com.intellij.lang.annotation.AnnotationHolder;
import com.intellij.lang.annotation.ExternalAnnotator;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiFile;
import jason.mas2j.parser.ParseException;
import jason.mas2j.parser.TokenMgrError;
import jason.mas2j.parser.mas2j;
import kostov.i18n.L;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.StringReader;

public final class Mas2jSyntaxAnnotator extends ExternalAnnotator<String, Mas2jSyntaxAnnotator.Issue> {
    public record Issue(int start, int end, String message) {
    }

    @Override
    public @Nullable String collectInformation(@NotNull PsiFile file) {
        if (file.getTextLength() > 256 * 1024) {
            return null;
        }
        return file.getText();
    }

    @Override
    public @Nullable Issue doAnnotate(String collectedInfo) {
        if (collectedInfo.isBlank()) {
            return null;
        }
        try {
            new mas2j(new StringReader(collectedInfo)).mas();
            return null;
        } catch (ParseException exception) {
            jason.mas2j.parser.Token token = exception.currentToken == null ? null : exception.currentToken.next;
            if (token == null) {
                token = exception.currentToken;
            }
            int at = token == null ? 0 : offset(collectedInfo, token.beginLine, token.beginColumn);
            int length = token == null || token.image == null || token.image.isEmpty() ? 1 : token.image.length();
            String image = token == null || token.image == null ? "" : token.image;
            String message = image.isBlank()
                    ? L.t("The .mas2j file is unfinished. A name, colon, or semicolon is expected.",
                    "Файлът .mas2j не е завършен. Очаква се име, двоеточие или точка и запетая.")
                    : L.t("Syntax error around \"" + image + "\".",
                    "Синтактична грешка около \"" + image + "\".");
            return new Issue(at, at + length, message);
        } catch (TokenMgrError error) {
            return new Issue(0, 1, L.t("A word or string in the .mas2j file is unfinished.",
                    "Думата или низът в .mas2j не са завършени."));
        } catch (RuntimeException exception) {
            return null;
        }
    }

    @Override
    public void apply(@NotNull PsiFile file, Issue issue, @NotNull AnnotationHolder holder) {
        int length = file.getTextLength();
        int start = Math.max(0, Math.min(issue.start, length == 0 ? 0 : length - 1));
        int end = Math.min(length, Math.max(start + 1, issue.end));
        if (length == 0 || start >= length) {
            return;
        }
        holder.newAnnotation(HighlightSeverity.ERROR, issue.message)
                .range(TextRange.create(start, end))
                .create();
    }

    private static int offset(String text, int line, int column) {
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
