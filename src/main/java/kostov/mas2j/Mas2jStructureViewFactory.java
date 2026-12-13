package kostov.mas2j;

import com.intellij.ide.structureView.StructureViewBuilder;
import com.intellij.ide.structureView.StructureViewModel;
import com.intellij.ide.structureView.StructureViewTreeElement;
import com.intellij.ide.structureView.TreeBasedStructureViewBuilder;
import com.intellij.ide.util.treeView.smartTree.TreeElement;
import com.intellij.lang.PsiStructureViewFactory;
import com.intellij.navigation.ItemPresentation;
import com.intellij.openapi.editor.Editor;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.Icon;

public final class Mas2jStructureViewFactory implements PsiStructureViewFactory {
    @Override
    public @NotNull StructureViewBuilder getStructureViewBuilder(@NotNull PsiFile psiFile) {
        return new TreeBasedStructureViewBuilder() {
            @Override
            public @NotNull StructureViewModel createStructureViewModel(@Nullable Editor editor) {
                return new com.intellij.ide.structureView.StructureViewModelBase(psiFile, editor, new Root(psiFile));
            }
        };
    }

    private static final class Root implements StructureViewTreeElement {
        private final PsiFile file;

        private Root(PsiFile file) {
            this.file = file;
        }

        @Override
        public Object getValue() {
            return file;
        }

        @Override
        public @NotNull ItemPresentation getPresentation() {
            Mas2jModel model = Mas2jModel.parse(file.getText());
            String name = model.systemName.isBlank() ? file.getName() : model.systemName;
            return presentation(name);
        }

        @Override
        public TreeElement @NotNull [] getChildren() {
            Mas2jModel model = Mas2jModel.parse(file.getText());
            java.util.List<TreeElement> children = new java.util.ArrayList<>();
            if (!model.environment.isBlank()) {
                children.add(new Leaf("environment: " + model.environment));
            }
            for (Mas2jModel.Agent agent : model.agents) {
                children.add(new Leaf("agent: " + agent.name()));
            }
            return children.toArray(TreeElement[]::new);
        }

        @Override
        public void navigate(boolean requestFocus) {
            file.navigate(requestFocus);
        }

        @Override
        public boolean canNavigate() {
            return true;
        }

        @Override
        public boolean canNavigateToSource() {
            return true;
        }
    }

    private static final class Leaf implements StructureViewTreeElement {
        private final String text;

        private Leaf(String text) {
            this.text = text;
        }

        @Override
        public Object getValue() {
            return text;
        }

        @Override
        public @NotNull ItemPresentation getPresentation() {
            return presentation(text);
        }

        @Override
        public TreeElement @NotNull [] getChildren() {
            return TreeElement.EMPTY_ARRAY;
        }

        @Override
        public void navigate(boolean requestFocus) {
        }

        @Override
        public boolean canNavigate() {
            return false;
        }

        @Override
        public boolean canNavigateToSource() {
            return false;
        }
    }

    private static ItemPresentation presentation(String text) {
        return new ItemPresentation() {
            @Override
            public String getPresentableText() {
                return text;
            }

            @Override
            public Icon getIcon(boolean unused) {
                return null;
            }
        };
    }
}
