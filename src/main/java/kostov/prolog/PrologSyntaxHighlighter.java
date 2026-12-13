package kostov.prolog;

import com.intellij.lexer.Lexer;
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase;
import com.intellij.psi.tree.IElementType;
import org.jetbrains.annotations.NotNull;

public final class PrologSyntaxHighlighter extends SyntaxHighlighterBase {
    private static final TextAttributesKey COMMENT =
            TextAttributesKey.createTextAttributesKey("PROLOG_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT);
    private static final TextAttributesKey STRING =
            TextAttributesKey.createTextAttributesKey("PROLOG_STRING", DefaultLanguageHighlighterColors.STRING);

    @Override
    public @NotNull Lexer getHighlightingLexer() {
        return new PrologLexer();
    }

    @Override
    public TextAttributesKey @NotNull [] getTokenHighlights(IElementType tokenType) {
        if (tokenType == PrologTokenTypes.COMMENT) {
            return pack(COMMENT);
        }
        if (tokenType == PrologTokenTypes.DOUBLE_STRING || tokenType == PrologTokenTypes.SINGLE_STRING) {
            return pack(STRING);
        }
        return TextAttributesKey.EMPTY_ARRAY;
    }
}
