package kostov.jcm;

import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.extapi.psi.PsiFileBase;
import com.intellij.lang.ASTNode;
import com.intellij.lang.ParserDefinition;
import com.intellij.lang.PsiParser;
import com.intellij.lexer.Lexer;
import com.intellij.lexer.LexerBase;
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

import java.util.Set;

public final class JcmSupport {
    public static final IElementType COMMENT = new IElementType("JCM_COMMENT", JcmLanguage.INSTANCE);
    public static final IElementType STRING = new IElementType("JCM_STRING", JcmLanguage.INSTANCE);
    public static final IElementType KEYWORD = new IElementType("JCM_KEYWORD", JcmLanguage.INSTANCE);
    public static final IElementType OTHER = new IElementType("JCM_OTHER", JcmLanguage.INSTANCE);

    private static final Set<String> KEYWORDS = Set.of(
            "mas", "platform", "agent", "workspace", "artifact", "organisation", "group", "scheme",
            "uses", "class-path", "asl-path", "org-path", "java-path", "responsible-for", "players",
            "instances", "ag-arch", "ag-class", "ag-bb-class", "goals", "beliefs", "focus",
            "focuse-by", "agents", "join", "roles", "in", "debug", "verbose", "true", "false");

    private JcmSupport() {
    }

    public static final class LexerImpl extends LexerBase {
        private CharSequence text = "";
        private int endOffset;
        private int tokenStart;
        private int tokenEnd;
        private IElementType type;

        @Override
        public void start(@NotNull CharSequence buffer, int startOffset, int endOffset, int initialState) {
            text = buffer;
            this.endOffset = endOffset;
            tokenStart = startOffset;
            tokenEnd = startOffset;
            advance();
        }

        @Override
        public int getState() {
            return 0;
        }

        @Override
        public @Nullable IElementType getTokenType() {
            return type;
        }

        @Override
        public int getTokenStart() {
            return tokenStart;
        }

        @Override
        public int getTokenEnd() {
            return tokenEnd;
        }

        @Override
        public void advance() {
            tokenStart = tokenEnd;
            if (tokenStart >= endOffset) {
                type = null;
                return;
            }
            char current = text.charAt(tokenStart);
            if (current == '/' && tokenStart + 1 < endOffset && text.charAt(tokenStart + 1) == '/') {
                tokenEnd = tokenStart + 2;
                while (tokenEnd < endOffset && text.charAt(tokenEnd) != '\n') {
                    tokenEnd++;
                }
                type = COMMENT;
            } else if (current == '/' && tokenStart + 1 < endOffset && text.charAt(tokenStart + 1) == '*') {
                tokenEnd = tokenStart + 2;
                while (tokenEnd + 1 < endOffset && !(text.charAt(tokenEnd) == '*' && text.charAt(tokenEnd + 1) == '/')) {
                    tokenEnd++;
                }
                tokenEnd = tokenEnd + 1 < endOffset ? tokenEnd + 2 : endOffset;
                type = COMMENT;
            } else if (current == '"') {
                tokenEnd = tokenStart + 1;
                while (tokenEnd < endOffset && text.charAt(tokenEnd) != '"' && text.charAt(tokenEnd) != '\n') {
                    tokenEnd++;
                }
                if (tokenEnd < endOffset && text.charAt(tokenEnd) == '"') {
                    tokenEnd++;
                }
                type = STRING;
            } else if (Character.isLetter(current) || current == '_') {
                tokenEnd = tokenStart + 1;
                while (tokenEnd < endOffset) {
                    char next = text.charAt(tokenEnd);
                    if (Character.isLetterOrDigit(next) || next == '_' || next == '-') {
                        tokenEnd++;
                    } else {
                        break;
                    }
                }
                String word = text.subSequence(tokenStart, tokenEnd).toString();
                type = KEYWORDS.contains(word) ? KEYWORD : OTHER;
            } else {
                tokenEnd = tokenStart + 1;
                type = OTHER;
            }
        }

        @Override
        public @NotNull CharSequence getBufferSequence() {
            return text;
        }

        @Override
        public int getBufferEnd() {
            return endOffset;
        }
    }

    public static final class Parser implements ParserDefinition {
        public static final IFileElementType FILE = new IFileElementType(JcmLanguage.INSTANCE);

        @Override
        public @NotNull Lexer createLexer(Project project) {
            return new LexerImpl();
        }

        @Override
        public @NotNull PsiParser createParser(Project project) {
            return (root, builder) -> {
                var mark = builder.mark();
                while (!builder.eof()) {
                    builder.advanceLexer();
                }
                mark.done(root);
                return builder.getTreeBuilt();
            };
        }

        @Override
        public @NotNull IFileElementType getFileNodeType() {
            return FILE;
        }

        @Override
        public @NotNull TokenSet getCommentTokens() {
            return TokenSet.create(COMMENT);
        }

        @Override
        public @NotNull TokenSet getStringLiteralElements() {
            return TokenSet.create(STRING);
        }

        @Override
        public @NotNull PsiElement createElement(ASTNode node) {
            return new ASTWrapperPsiElement(node);
        }

        @Override
        public @NotNull PsiFile createFile(@NotNull FileViewProvider viewProvider) {
            return new File(viewProvider);
        }
    }

    public static final class File extends PsiFileBase {
        public File(@NotNull FileViewProvider viewProvider) {
            super(viewProvider, JcmLanguage.INSTANCE);
        }

        @Override
        public @NotNull FileType getFileType() {
            return JcmFileType.INSTANCE;
        }
    }

    public static final class HighlighterFactory extends SyntaxHighlighterFactory {
        @Override
        public @NotNull SyntaxHighlighter getSyntaxHighlighter(@Nullable Project project, @Nullable VirtualFile virtualFile) {
            return new Highlighter();
        }
    }

    private static final class Highlighter extends SyntaxHighlighterBase {
        private static final TextAttributesKey COMMENT_KEY =
                TextAttributesKey.createTextAttributesKey("JCM_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT);
        private static final TextAttributesKey STRING_KEY =
                TextAttributesKey.createTextAttributesKey("JCM_STRING", DefaultLanguageHighlighterColors.STRING);
        private static final TextAttributesKey KEYWORD_KEY =
                TextAttributesKey.createTextAttributesKey("JCM_KEYWORD", DefaultLanguageHighlighterColors.KEYWORD);

        @Override
        public @NotNull Lexer getHighlightingLexer() {
            return new LexerImpl();
        }

        @Override
        public TextAttributesKey @NotNull [] getTokenHighlights(IElementType tokenType) {
            if (tokenType == COMMENT) {
                return pack(COMMENT_KEY);
            }
            if (tokenType == STRING) {
                return pack(STRING_KEY);
            }
            if (tokenType == KEYWORD) {
                return pack(KEYWORD_KEY);
            }
            return TextAttributesKey.EMPTY_ARRAY;
        }
    }
}
