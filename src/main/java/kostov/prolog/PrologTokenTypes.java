package kostov.prolog;

import com.intellij.psi.tree.IElementType;
import com.intellij.psi.tree.TokenSet;

public final class PrologTokenTypes {
    public static final IElementType COMMENT = new IElementType("COMMENT", PrologLanguage.INSTANCE);
    public static final IElementType DOUBLE_STRING = new IElementType("DOUBLE_STRING", PrologLanguage.INSTANCE);
    public static final IElementType SINGLE_STRING = new IElementType("SINGLE_STRING", PrologLanguage.INSTANCE);
    public static final IElementType OTHER = new IElementType("OTHER", PrologLanguage.INSTANCE);

    public static final IElementType STRING_LITERAL = new IElementType("STRING_LITERAL", PrologLanguage.INSTANCE);

    public static final TokenSet STRING_TOKENS = TokenSet.create(DOUBLE_STRING, SINGLE_STRING);

    private PrologTokenTypes() {
    }
}
