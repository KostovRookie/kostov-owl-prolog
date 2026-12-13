package kostov.jason;

import com.intellij.lang.annotation.AnnotationHolder;
import com.intellij.lang.annotation.Annotator;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.util.TextRange;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import kostov.mas2j.JasonRunMarks;
import org.jetbrains.annotations.NotNull;

public final class JasonRunErrorAnnotator implements Annotator {
    @Override
    public void annotate(@NotNull PsiElement element, @NotNull AnnotationHolder holder) {
        if (!(element instanceof PsiFile file) || file.getVirtualFile() == null) {
            return;
        }
        VirtualFile virtual = file.getVirtualFile();
        Document document = PsiDocumentManager.getInstance(file.getProject()).getDocument(file);
        if (document == null) {
            return;
        }
        for (JasonRunMarks.Mark mark : JasonRunMarks.get(file.getProject()).marks(virtual.getPath())) {
            int line = mark.line() - 1;
            if (line < 0 || line >= document.getLineCount()) {
                continue;
            }
            int start = document.getLineStartOffset(line);
            int lineEnd = document.getLineEndOffset(line);
            int column = Math.max(0, mark.column() - 1);
            if (start + column < lineEnd) {
                start = start + column;
            }
            int end = Math.min(lineEnd, start + 2);
            if (end <= start) {
                end = Math.min(file.getTextLength(), start + 1);
            }
            if (start >= file.getTextLength()) {
                continue;
            }
            holder.newAnnotation(HighlightSeverity.ERROR, mark.message())
                    .range(TextRange.create(start, end))
                    .create();
        }
    }
}
