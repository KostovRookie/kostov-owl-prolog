package kostov.owl;

import com.intellij.lang.annotation.AnnotationHolder;
import com.intellij.lang.annotation.Annotator;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.util.TextRange;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlAttributeValue;
import kostov.i18n.L;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.Set;

public final class OwlXmlAnnotator implements Annotator {
    private static final Set<String> REFERENCES = Set.of("resource", "datatype", "IRI");
    private static OwlIndex cached;
    private static long cachedStamp = -1;
    private static String cachedPath = "";

    @Override
    public void annotate(@NotNull PsiElement element, @NotNull AnnotationHolder holder) {
        if (!(element instanceof XmlAttributeValue value)) {
            return;
        }
        VirtualFile file = element.getContainingFile().getVirtualFile();
        String extension = file.getExtension() == null ? "" : file.getExtension().toLowerCase(java.util.Locale.ROOT);
        if (!extension.equals("owl") && !extension.equals("rdf") && !extension.equals("owx")) {
            return;
        }
        if (!(value.getParent() instanceof XmlAttribute attribute) || attribute.isNamespaceDeclaration()) {
            return;
        }
        String raw = value.getValue();
        if (raw == null || raw.isBlank()) {
            return;
        }
        String localName = attribute.getLocalName();
        boolean reference = REFERENCES.contains(localName);
        boolean looksLikeAddress = raw.contains("://") || raw.startsWith("http") || raw.startsWith("www.")
                || "about".equals(localName) || "versionIRI".equals(localName) || "imports".equals(localName);
        if (!reference && !looksLikeAddress) {
            return;
        }
        String syntax = syntaxProblem(raw);
        String problem = syntax;
        if (problem == null && reference) {
            problem = missingTarget(raw, index(element));
        }
        if (problem == null) {
            return;
        }
        TextRange range = value.getValueTextRange();
        if (range == null || range.isEmpty()) {
            range = value.getTextRange();
        }
        holder.newAnnotation(HighlightSeverity.ERROR, problem).range(range).create();
    }

    private static @Nullable String syntaxProblem(String raw) {
        if (raw.chars().anyMatch(Character::isWhitespace)) {
            return L.t("The address contains a space and is not valid.",
                    "Адресът съдържа интервал и не е валиден.");
        }
        if ((raw.startsWith("http") || raw.startsWith("www.")) && !raw.contains("://")) {
            return L.t("The address is missing \"://\". Example: https://example.org/name",
                    "Липсва \"://\" в адреса. Пример: https://example.org/name");
        }
        try {
            URI uri = new URI(raw);
            String scheme = uri.getScheme();
            if (("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
                    && (uri.getHost() == null || uri.getHost().isBlank())) {
                return L.t("The address is incomplete: a host is required after http://.",
                        "Адресът е непълен: след http:// трябва да има хост.");
            }
        } catch (URISyntaxException exception) {
            String where = exception.getIndex() >= 0
                    ? L.t(" at position " + exception.getIndex(), " на позиция " + exception.getIndex())
                    : "";
            return L.t("Invalid address", "Невалиден адрес") + where + ": " + exception.getReason();
        }
        return null;
    }

    private static @Nullable String missingTarget(String raw, @Nullable OwlIndex index) {
        if (index == null || isStandard(raw) || index.knows(raw)) {
            return null;
        }
        if (index.namespace != null && !index.namespace.isBlank() && raw.startsWith(index.namespace)) {
            String local = raw.substring(index.namespace.length());
            return L.t("This ontology has no element \"" + local + "\". Check the name in the address.",
                    "В тази онтология няма елемент \"" + local + "\". Провери името в адреса.");
        }
        if (raw.startsWith("#") && !index.knows(raw.substring(1))) {
            return L.t("This ontology has no element \"" + raw.substring(1) + "\".",
                    "В тази онтология няма елемент \"" + raw.substring(1) + "\".");
        }
        return null;
    }

    private static boolean isStandard(String raw) {
        return raw.contains("www.w3.org")
                || raw.startsWith("http://purl.org/")
                || raw.startsWith("https://purl.org/")
                || raw.startsWith("http://xmlns.com/")
                || raw.startsWith("https://schema.org/");
    }

    private static @Nullable OwlIndex index(PsiElement element) {
        VirtualFile file = element.getContainingFile().getVirtualFile();
        Document document = PsiDocumentManager.getInstance(element.getProject()).getDocument(element.getContainingFile());
        if (file == null || document == null) {
            return null;
        }
        if (cached != null && cachedStamp == document.getModificationStamp() && cachedPath.equals(file.getPath())) {
            return cached;
        }
        try {
            OwlIndex parsed = OwlIndex.parse(document.getText().getBytes(StandardCharsets.UTF_8));
            cached = parsed;
            cachedStamp = document.getModificationStamp();
            cachedPath = file.getPath();
            return parsed;
        } catch (Exception exception) {
            return null;
        }
    }
}
