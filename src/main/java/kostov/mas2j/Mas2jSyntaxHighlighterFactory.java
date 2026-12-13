package kostov.mas2j;

import com.intellij.lexer.Lexer;
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.fileTypes.SyntaxHighlighter;
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase;
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.tree.IElementType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class Mas2jSyntaxHighlighterFactory extends SyntaxHighlighterFactory {
    @Override
    public @NotNull SyntaxHighlighter getSyntaxHighlighter(@Nullable Project project, @Nullable VirtualFile virtualFile) {
        return new Highlighter();
    }

    private static final class Highlighter extends SyntaxHighlighterBase {
        private static final TextAttributesKey COMMENT =
                TextAttributesKey.createTextAttributesKey("MAS2J_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT);
        private static final TextAttributesKey STRING =
                TextAttributesKey.createTextAttributesKey("MAS2J_STRING", DefaultLanguageHighlighterColors.STRING);
        private static final TextAttributesKey KEYWORD =
                TextAttributesKey.createTextAttributesKey("MAS2J_KEYWORD", DefaultLanguageHighlighterColors.KEYWORD);
        private static final TextAttributesKey NUMBER =
                TextAttributesKey.createTextAttributesKey("MAS2J_NUMBER", DefaultLanguageHighlighterColors.NUMBER);

        @Override
        public @NotNull Lexer getHighlightingLexer() {
            return new Mas2jLexer();
        }

        @Override
        public TextAttributesKey @NotNull [] getTokenHighlights(IElementType tokenType) {
            if (tokenType == Mas2jTokenTypes.COMMENT) {
                return pack(COMMENT);
            }
            if (tokenType == Mas2jTokenTypes.STRING) {
                return pack(STRING);
            }
            if (tokenType == Mas2jTokenTypes.KEYWORD) {
                return pack(KEYWORD);
            }
            if (tokenType == Mas2jTokenTypes.NUMBER) {
                return pack(NUMBER);
            }
            return TextAttributesKey.EMPTY_ARRAY;
        }
    }
}
