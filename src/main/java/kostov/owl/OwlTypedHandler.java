package kostov.owl;

import com.intellij.codeInsight.AutoPopupController;
import com.intellij.codeInsight.editorActions.TypedHandlerDelegate;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;

public final class OwlTypedHandler extends TypedHandlerDelegate {
    @Override
    public @NotNull Result checkAutoPopup(char charTyped, @NotNull Project project, @NotNull Editor editor, @NotNull PsiFile file) {
        if (OwlFiles.isOntology(file.getVirtualFile()) && (Character.isLetter(charTyped) || charTyped == ':')) {
            AutoPopupController.getInstance(project).autoPopupMemberLookup(editor, null);
        }
        return Result.CONTINUE;
    }
}
