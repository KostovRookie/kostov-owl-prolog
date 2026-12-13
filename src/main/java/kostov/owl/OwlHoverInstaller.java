package kostov.owl;

import com.intellij.codeInsight.hint.HintManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.event.EditorFactoryEvent;
import com.intellij.openapi.editor.event.EditorFactoryListener;
import com.intellij.openapi.editor.event.EditorMouseEvent;
import com.intellij.openapi.editor.event.EditorMouseMotionListener;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.concurrency.AppExecutorUtil;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.NotNull;

import javax.swing.Timer;

public final class OwlHoverInstaller implements EditorFactoryListener {
    private static final Object HOVER = new Object();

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
            if (project == null || editor.isDisposed() || project.isDisposed()) {
                return;
            }
            ReadAction.nonBlocking(() -> hoverHtml(project, editor, caret))
                    .expireWhen(() -> editor.isDisposed() || project.isDisposed() || offset != caret)
                    .coalesceBy(HOVER, editor)
                    .finishOnUiThread(ModalityState.any(), html -> {
                        if (html == null || editor.isDisposed() || offset != caret) {
                            return;
                        }
                        JBLabel label = new JBLabel(html);
                        label.setBorder(JBUI.Borders.empty(8));
                        HintManager.getInstance().showInformationHint(editor, label);
                    })
                    .submit(AppExecutorUtil.getAppExecutorService());
        }

        private static String hoverHtml(Project project, Editor editor, int caret) {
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
        }
    }
}
