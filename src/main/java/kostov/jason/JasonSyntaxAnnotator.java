package kostov.jason;

import com.intellij.lang.annotation.AnnotationHolder;
import com.intellij.lang.annotation.ExternalAnnotator;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class JasonSyntaxAnnotator extends ExternalAnnotator<String, List<JasonCompiler.Issue>> {
    @Override
    public @Nullable String collectInformation(@NotNull PsiFile file) {
        if (file.getTextLength() > 256 * 1024) {
            return null;
        }
        return file.getText();
    }

    @Override
    public @Nullable List<JasonCompiler.Issue> doAnnotate(String collectedInfo) {
        try {
            List<JasonCompiler.Issue> issues = JasonCompiler.check(collectedInfo);
            return issues.isEmpty() ? null : issues;
        } catch (RuntimeException exception) {
            return null;
        }
    }

    @Override
    public void apply(@NotNull PsiFile file, List<JasonCompiler.Issue> issues, @NotNull AnnotationHolder holder) {
        int length = file.getTextLength();
        for (JasonCompiler.Issue issue : issues) {
            int start = Math.max(0, Math.min(issue.start(), length));
            int end = Math.max(start + 1, Math.min(issue.end(), length));
            if (start >= length) {
                continue;
            }
            holder.newAnnotation(issue.error() ? HighlightSeverity.ERROR : HighlightSeverity.WARNING, issue.message())
                    .range(TextRange.create(start, Math.min(end, length)))
                    .create();
        }
    }
}
