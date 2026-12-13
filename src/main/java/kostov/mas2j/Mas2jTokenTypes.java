package kostov.mas2j;

import com.intellij.psi.tree.IElementType;

import java.util.Set;

public final class Mas2jTokenTypes {
    public static final IElementType COMMENT = new IElementType("MAS2J_COMMENT", Mas2jLanguage.INSTANCE);
    public static final IElementType STRING = new IElementType("MAS2J_STRING", Mas2jLanguage.INSTANCE);
    public static final IElementType KEYWORD = new IElementType("MAS2J_KEYWORD", Mas2jLanguage.INSTANCE);
    public static final IElementType NUMBER = new IElementType("MAS2J_NUMBER", Mas2jLanguage.INSTANCE);
    public static final IElementType OTHER = new IElementType("MAS2J_OTHER", Mas2jLanguage.INSTANCE);

    public static final Set<String> KEYWORDS = Set.of(
            "MAS", "infrastructure", "agents", "environment", "executionControl", "classpath",
            "aslSourcePath", "discard", "verbose", "at", "agentClass", "agentArchClass",
            "beliefBaseClass", "goals", "beliefs", "Centralised");

    private Mas2jTokenTypes() {
    }
}
