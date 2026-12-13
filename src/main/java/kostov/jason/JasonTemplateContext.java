package kostov.jason;

import com.intellij.codeInsight.template.TemplateActionContext;
import com.intellij.codeInsight.template.TemplateContextType;
import org.jetbrains.annotations.NotNull;

public final class JasonTemplateContext extends TemplateContextType {
    public JasonTemplateContext() {
        super("JASON", "Jason");
    }

    @Override
    public boolean isInContext(@NotNull TemplateActionContext context) {
        return context.getFile().getLanguage().isKindOf(JasonLanguage.INSTANCE);
    }
}
