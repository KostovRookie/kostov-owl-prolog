package kostov.jason;

import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.extapi.psi.PsiFileBase;
import com.intellij.lang.ASTNode;
import com.intellij.lang.ParserDefinition;
import com.intellij.lang.PsiParser;
import com.intellij.lexer.Lexer;
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.fileTypes.FileType;
import com.intellij.openapi.fileTypes.SyntaxHighlighter;
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase;
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.FileViewProvider;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.tree.IElementType;
import com.intellij.psi.tree.IFileElementType;
import com.intellij.psi.tree.TokenSet;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class JasonParserDefinition implements ParserDefinition {
    public static final IFileElementType FILE = new IFileElementType(JasonLanguage.INSTANCE);

    @Override
    public @NotNull Lexer createLexer(Project project) {
        return new JasonLexer();
    }

    @Override
    public @NotNull PsiParser createParser(Project project) {
        return (root, builder) -> {
            var file = builder.mark();
            while (!builder.eof()) {
                builder.advanceLexer();
            }
            file.done(root);
            return builder.getTreeBuilt();
        };
    }

    @Override
    public @NotNull IFileElementType getFileNodeType() {
        return FILE;
    }

    @Override
    public @NotNull TokenSet getCommentTokens() {
        return TokenSet.create(JasonLexer.COMMENT);
    }

    @Override
    public @NotNull TokenSet getStringLiteralElements() {
        return TokenSet.create(JasonLexer.STRING);
    }

    @Override
    public @NotNull PsiElement createElement(ASTNode node) {
        return new ASTWrapperPsiElement(node);
    }

    @Override
    public @NotNull PsiFile createFile(@NotNull FileViewProvider viewProvider) {
        return new JasonFile(viewProvider);
    }

    public static final class JasonFile extends PsiFileBase {
        public JasonFile(@NotNull FileViewProvider viewProvider) {
            super(viewProvider, JasonLanguage.INSTANCE);
        }

        @Override
        public @NotNull FileType getFileType() {
            return JasonFileType.INSTANCE;
        }
    }

    public static final class HighlighterFactory extends SyntaxHighlighterFactory {
        @Override
        public @NotNull SyntaxHighlighter getSyntaxHighlighter(@Nullable Project project, @Nullable VirtualFile virtualFile) {
            return new Highlighter();
        }
    }

    private static final class Highlighter extends SyntaxHighlighterBase {
        private static final TextAttributesKey COMMENT =
                TextAttributesKey.createTextAttributesKey("JASON_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT);
        private static final TextAttributesKey STRING =
                TextAttributesKey.createTextAttributesKey("JASON_STRING", DefaultLanguageHighlighterColors.STRING);
        private static final TextAttributesKey KEYWORD =
                TextAttributesKey.createTextAttributesKey("JASON_KEYWORD", DefaultLanguageHighlighterColors.KEYWORD);
        private static final TextAttributesKey VARIABLE =
                TextAttributesKey.createTextAttributesKey("JASON_VARIABLE", DefaultLanguageHighlighterColors.INSTANCE_FIELD);
        private static final TextAttributesKey ACTION =
                TextAttributesKey.createTextAttributesKey("JASON_ACTION", DefaultLanguageHighlighterColors.STATIC_METHOD);
        private static final TextAttributesKey NUMBER =
                TextAttributesKey.createTextAttributesKey("JASON_NUMBER", DefaultLanguageHighlighterColors.NUMBER);

        @Override
        public @NotNull Lexer getHighlightingLexer() {
            return new JasonLexer();
        }

        @Override
        public TextAttributesKey @NotNull [] getTokenHighlights(IElementType tokenType) {
            if (tokenType == JasonLexer.COMMENT) {
                return pack(COMMENT);
            }
            if (tokenType == JasonLexer.STRING) {
                return pack(STRING);
            }
            if (tokenType == JasonLexer.KEYWORD) {
                return pack(KEYWORD);
            }
            if (tokenType == JasonLexer.VARIABLE) {
                return pack(VARIABLE);
            }
            if (tokenType == JasonLexer.ACTION) {
                return pack(ACTION);
            }
            if (tokenType == JasonLexer.NUMBER) {
                return pack(NUMBER);
            }
            return TextAttributesKey.EMPTY_ARRAY;
        }
    }
}
