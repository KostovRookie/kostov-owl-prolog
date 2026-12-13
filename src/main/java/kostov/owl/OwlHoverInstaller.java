package kostov.owl;

import com.intellij.codeInsight.hint.HintManager;
import com.intellij.openapi.application.WriteIntentReadAction;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.util.Computable;
import com.intellij.openapi.editor.event.EditorFactoryEvent;
import com.intellij.openapi.editor.event.EditorFactoryListener;
import com.intellij.openapi.editor.event.EditorMouseEvent;
import com.intellij.openapi.editor.event.EditorMouseMotionListener;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.NotNull;

import javax.swing.Timer;

public final class OwlHoverInstaller implements EditorFactoryListener {
    @Override
    public void editorCreated(@NotNull EditorFactoryEvent event) {
        event.getEditor().addEditorMouseMotionListener(new Hover());
    }

    private static final class Hover implements EditorMouseMotionListener {
        private Timer timer;
        private int offset = -1;

        @Override
        public void mouseMoved(@NotNull EditorMouseEvent event) {
            int next = event.getOffset();
            if (next == offset) {
                return;
            }
            offset = next;
            if (timer != null) {
                timer.stop();
            }
            Editor editor = event.getEditor();
            timer = new Timer(450, ignored -> show(editor, next));
            timer.setRepeats(false);
            timer.start();
        }

        private void show(Editor editor, int caret) {
            Project project = editor.getProject();
            if (project == null || editor.isDisposed()) {
                return;
            }
            try {
                String html = WriteIntentReadAction.compute((Computable<String>) () -> {
                    PsiFile file = PsiDocumentManager.getInstance(project).getPsiFile(editor.getDocument());
                    if (file == null) {
                        return null;
                    }
                    String agents = kostov.jason.AgentSpeakDocs.hover(file, caret);
                    if (agents != null) {
                        return agents;
                    }
                    String ontology = OwlCatalog.hoverAt(project, file, caret);
                    if (ontology != null) {
                        return ontology;
                    }
                    PsiElement element = file.findElementAt(caret);
                    if (element == null) {
                        return null;
                    }
                    return OwlCatalog.hoverHtml(project, file, element);
                });
                if (html == null) {
                    return;
                }
                JBLabel label = new JBLabel(html);
                label.setBorder(JBUI.Borders.empty(8));
                HintManager.getInstance().showInformationHint(editor, label);
            } catch (RuntimeException ignored) {
                // Hover must not take down the IDE if the file is not ready.
            }
        }
    }
}
