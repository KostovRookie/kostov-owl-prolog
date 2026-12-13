package kostov.owl;

import com.intellij.codeInsight.completion.CompletionContributor;
import com.intellij.codeInsight.completion.CompletionParameters;
import com.intellij.codeInsight.completion.CompletionProvider;
import com.intellij.codeInsight.completion.CompletionResultSet;
import com.intellij.codeInsight.completion.CompletionType;
import com.intellij.codeInsight.completion.CompletionUtilCore;
import com.intellij.codeInsight.lookup.LookupElementBuilder;
import com.intellij.patterns.PlatformPatterns;
import com.intellij.util.ProcessingContext;
import org.jetbrains.annotations.NotNull;

public final class OwlNameCompletion extends CompletionContributor {
    public OwlNameCompletion() {
        Provider provider = new Provider();
        extend(CompletionType.BASIC, PlatformPatterns.psiElement(), provider);
        extend(CompletionType.SMART, PlatformPatterns.psiElement(), provider);
    }

    private static final class Provider extends CompletionProvider<CompletionParameters> {
        @Override
        protected void addCompletions(@NotNull CompletionParameters parameters,
                                      @NotNull ProcessingContext context,
                                      @NotNull CompletionResultSet result) {
            if (!OwlFiles.isOntology(parameters.getOriginalFile().getVirtualFile())) {
                return;
            }
            try {
                String text = parameters.getEditor().getDocument().getText();
                int offset = parameters.getOffset();
                String dummy = CompletionUtilCore.DUMMY_IDENTIFIER_TRIMMED;
                int dummyAt = text.lastIndexOf(dummy, offset);
                int end = dummyAt >= 0 ? dummyAt : offset;
                int start = end;
                while (start > 0 && nameChar(text.charAt(start - 1))) {
                    start--;
                }
                if (start >= end) {
                    return;
                }
                String prefix = text.substring(start, end);
                int colon = prefix.lastIndexOf(':');
                String local = colon >= 0 ? prefix.substring(colon + 1) : prefix;
                if (local.isBlank()) {
                    return;
                }
                CompletionResultSet matched = result.withPrefixMatcher(local);
                var project = parameters.getPosition().getProject();
                for (OwlIndex.Entity entity : OwlCatalog.entities(project)) {
                    matched.addElement(LookupElementBuilder.create(entity.name)
                            .withTypeText("OWL")
                            .withTailText(entity.label.isBlank() ? "" : "  " + entity.label, true));
                }
                for (String name : OwlVocab.names()) {
                    String title = OwlVocab.title(name);
                    matched.addElement(LookupElementBuilder.create(name)
                            .withTypeText(title == null ? "OWL" : title));
                }
            } catch (RuntimeException ignored) {
                // Completion must not break the editor popup.
            }
        }
    }

    private static boolean nameChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_' || c == '-' || c == ':';
    }
}
