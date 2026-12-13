package kostov.mas2j;

import com.intellij.lang.annotation.AnnotationHolder;
import com.intellij.lang.annotation.Annotator;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.openapi.util.TextRange;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;

public final class Mas2jAnnotator implements Annotator {
    @Override
    public void annotate(@NotNull PsiElement element, @NotNull AnnotationHolder holder) {
        if (!(element instanceof PsiFile file) || file.getVirtualFile() == null) {
            return;
        }
        VirtualFile directory = file.getVirtualFile().getParent();
        if (directory == null) {
            return;
        }
        Mas2jModel model = Mas2jModel.parse(file.getText());
        for (Mas2jModel.Agent agent : model.agents) {
            if (directory.findChild(agent.name() + ".asl") != null) {
                continue;
            }
            int start = agent.offset();
            int end = start + agent.name().length();
            if (start < 0 || end > file.getTextLength()) {
                continue;
            }
            holder.newAnnotation(HighlightSeverity.WARNING,
                            "Няма файл " + agent.name() + ".asl до този .mas2j")
                    .range(TextRange.create(start, end))
                    .create();
        }
    }
}
