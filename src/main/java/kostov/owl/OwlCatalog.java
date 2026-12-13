package kostov.owl;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Computable;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiLanguageInjectionHost;
import com.intellij.psi.ElementManipulators;
import com.intellij.psi.search.FilenameIndex;
import com.intellij.psi.search.GlobalSearchScope;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import kostov.i18n.L;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class OwlCatalog {
    private static final Map<String, Cached> CACHE = new HashMap<>();

    private record Cached(long stamp, OwlIndex index) {
    }

    private OwlCatalog() {
    }

    public static @Nullable String hoverHtml(@NotNull Project project, @NotNull PsiFile file, @NotNull PsiElement element) {
        return inRead(() -> {
            String name = stringValue(element);
            if (name == null || name.length() < 2 || name.length() > 120 || name.contains(" ")) {
                return null;
            }
            return describe(project, file, name);
        });
    }

    public static @Nullable String hoverAt(@NotNull Project project, @NotNull PsiFile file, int offset) {
        return inRead(() -> hoverInOntology(project, file, offset));
    }

    private static @Nullable String describe(Project project, PsiFile file, String name) {
            for (VirtualFile owl : ontologyFiles(project)) {
                OwlIndex index = index(owl);
                if (index == null) {
                    continue;
                }
                OwlIndex.Entity entity = find(index, name);
            if (entity == null) {
                continue;
            }
            return html(index, entity, owl.getName(), linesIn(file, name));
        }
        return null;
    }

    private static @Nullable String hoverInOntology(Project project, PsiFile file, int offset) {
        com.intellij.openapi.vfs.VirtualFile virtual = file.getVirtualFile();
        if (!OwlFiles.isOntology(virtual) || offset < 0 || offset >= file.getTextLength() || file.getTextLength() > 8_000_000) {
            return null;
        }
        String text = file.getText();
        int[] bounds = wordBounds(text, offset);
        if (bounds == null) {
            return null;
        }
        String token = text.substring(bounds[0], bounds[1]);
        boolean construct = tagBefore(text, bounds[0]);
        String prefix = "";
        String local = token;
        if (token.contains("#") || token.contains("/")) {
            local = OwlIndex.shortName(token);
            if (token.contains("rdf-schema")) {
                prefix = "rdfs";
            } else if (token.contains("22-rdf-syntax-ns")) {
                prefix = "rdf";
            } else if (token.contains("XMLSchema")) {
                prefix = "xsd";
            } else if (token.contains("/owl")) {
                prefix = "owl";
            }
        } else {
            int colon = token.lastIndexOf(':');
            if (colon > 0 && colon < token.length() - 1) {
                prefix = token.substring(0, colon);
                local = token.substring(colon + 1);
            }
        }
        if (local.isBlank() || local.length() > 120) {
            return null;
        }
        boolean standard = OwlVocab.isSchemaPrefix(prefix);
        String vocab = "a".equals(token)
                ? OwlVocab.html("rdf", "type", true)
                : OwlVocab.html(prefix, local, construct || standard);
        Hit hit = standard ? null : locate(project, virtual, local);
        if (vocab == null && hit == null) {
            return null;
        }
        StringBuilder html = new StringBuilder("<html><body style='width:420px'>");
        if (vocab != null) {
            html.append(vocab);
        }
        if (hit != null) {
            if (vocab != null) {
                html.append("<br><hr>");
            }
            appendEntity(html, hit.index, hit.entity, hit.fileName, null);
        }
        return html.append("</body></html>").toString();
    }

    private record Hit(OwlIndex index, OwlIndex.Entity entity, String fileName) {
    }

    private static @Nullable Hit locate(Project project, com.intellij.openapi.vfs.VirtualFile current, String local) {
        OwlIndex here = index(current);
        OwlIndex.Entity entity = here == null ? null : find(here, local);
        if (entity != null) {
            return new Hit(here, entity, current.getName());
        }
        for (com.intellij.openapi.vfs.VirtualFile owl : ontologyFiles(project)) {
            if (owl.getPath().equals(current.getPath())) {
                continue;
            }
            OwlIndex index = index(owl);
            entity = index == null ? null : find(index, local);
            if (entity != null) {
                return new Hit(index, entity, owl.getName());
            }
        }
        return null;
    }

    private static int @Nullable [] wordBounds(String text, int offset) {
        if (offset < 0 || offset >= text.length() || Character.isWhitespace(text.charAt(offset))) {
            return null;
        }
        int start = offset;
        int end = offset + 1;
        while (start > 0 && nameChar(text.charAt(start - 1))) {
            start--;
        }
        while (end < text.length() && nameChar(text.charAt(end))) {
            end++;
        }
        if (end - start > 300) {
            return null;
        }
        return new int[]{start, end};
    }

    private static boolean nameChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_' || c == '-' || c == ':' || c == '#' || c == '/' || c == '.';
    }

    private static boolean tagBefore(String text, int start) {
        int i = start - 1;
        while (i >= 0 && (text.charAt(i) == '/' || Character.isWhitespace(text.charAt(i)))) {
            i--;
        }
        return i >= 0 && text.charAt(i) == '<';
    }

    public static @NotNull List<OwlIndex.Entity> entities(@NotNull Project project) {
        return inRead(() -> {
            List<OwlIndex.Entity> all = new ArrayList<>();
            for (VirtualFile owl : ontologyFiles(project)) {
                OwlIndex index = index(owl);
                if (index == null) {
                    continue;
                }
                all.addAll(index.classes.values());
                all.addAll(index.objectProperties.values());
                all.addAll(index.dataProperties.values());
                all.addAll(index.individuals.values());
            }
            return all;
        });
    }

    public static @NotNull String kind(@NotNull OwlIndex.Entity entity, @NotNull Project project) {
        return inRead(() -> {
            for (VirtualFile owl : ontologyFiles(project)) {
                OwlIndex index = index(owl);
                if (index == null) {
                    continue;
                }
                if (index.classes.containsValue(entity)) {
                    return L.t("class", "клас");
                }
                if (index.objectProperties.containsValue(entity)) {
                    return L.t("object property", "обектно свойство");
                }
                if (index.dataProperties.containsValue(entity)) {
                    return L.t("data property", "свойство за данни");
                }
                if (index.individuals.containsValue(entity)) {
                    return L.t("individual", "индивид");
                }
            }
            return "OWL";
        });
    }

    private static <T> T inRead(Computable<T> action) {
        if (ApplicationManager.getApplication().isReadAccessAllowed()) {
            return action.compute();
        }
        return ReadAction.compute(action::compute);
    }

    private static @NotNull List<VirtualFile> ontologyFiles(Project project) {
        List<VirtualFile> files = new ArrayList<>();
        for (String extension : OwlFiles.EXTENSIONS) {
            files.addAll(FilenameIndex.getAllFilesByExt(project, extension, GlobalSearchScope.projectScope(project)));
        }
        return files;
    }

    private static @Nullable OwlIndex index(VirtualFile file) {
        try {
            if (file.getLength() > 8_000_000) {
                return null;
            }
            Cached cached = CACHE.get(file.getPath());
            if (cached != null && cached.stamp == file.getModificationStamp()) {
                return cached.index;
            }
            OwlIndex parsed = OwlIndex.parse(file);
            CACHE.put(file.getPath(), new Cached(file.getModificationStamp(), parsed));
            return parsed;
        } catch (Exception exception) {
            return null;
        }
    }

    private static @Nullable OwlIndex.Entity find(OwlIndex index, String name) {
        OwlIndex.Entity entity = exact(index.classes, name);
        if (entity != null) {
            return entity;
        }
        entity = exact(index.objectProperties, name);
        if (entity != null) {
            return entity;
        }
        entity = exact(index.dataProperties, name);
        if (entity != null) {
            return entity;
        }
        for (OwlIndex.Entity candidate : index.individuals.values()) {
            if (candidate.name.equals(name) || candidate.iri.equals(name)) {
                return candidate;
            }
        }
        return null;
    }

    private static @Nullable OwlIndex.Entity exact(Map<String, OwlIndex.Entity> map, String name) {
        for (OwlIndex.Entity entity : map.values()) {
            if (entity.name.equals(name) || entity.iri.equals(name)) {
                return entity;
            }
        }
        return null;
    }

    private static @NotNull String html(OwlIndex index, OwlIndex.Entity entity, String fileName, List<Integer> codeLines) {
        StringBuilder html = new StringBuilder("<html><body style='width:420px'>");
        appendEntity(html, index, entity, fileName, codeLines);
        return html.append("</body></html>").toString();
    }

    private static void appendEntity(StringBuilder html, OwlIndex index, OwlIndex.Entity entity, String fileName, @Nullable List<Integer> codeLines) {
        String kind = kind(index, entity);
        html.append("<b>").append(escape(kind)).append("</b> ").append(escape(entity.name));
        if (!entity.label.isBlank()) {
            html.append("<br>").append(escape(entity.label));
        }
        html.append("<br>").append(escape(explains(kind, entity)));
        section(html, L.t("Comment", "Коментар"), entity.comments);
        section(html, L.t("Characteristics", "Характеристики"), entity.characteristics);
        section(html, L.t("Inverse property", "Обратно свойство"), entity.inverses);
        section(html, L.t("Superclasses", "Суперкласове"), entity.parents);
        section(html, L.t("Restrictions", "Ограничения"), entity.restrictions);
        section(html, L.t("Equivalent", "Еквивалентни"), entity.equivalents);
        section(html, L.t("Instances", "Инстанции"), entity.instances);
        section(html, L.t("Domain", "Домейн"), entity.domains);
        section(html, L.t("Range", "Диапазон"), entity.ranges);
        section(html, L.t("Types", "Типове"), entity.types);
        section(html, L.t("Links", "Връзки"), entity.links);
        section(html, L.t("Attributes", "Атрибути"), entity.attributes);
        section(html, L.t("Where it is used in the ontology", "Къде се използва в онтологията"), mentionedIn(index, entity));
        if (codeLines != null && codeLines.isEmpty()) {
            html.append("<br><i>")
                    .append(escape(L.t("This file has no other string \"" + entity.name + "\"",
                            "В този файл няма друг низ \"" + entity.name + "\"")))
                    .append("</i>");
        } else if (codeLines != null) {
            html.append("<br><b>")
                    .append(escape(L.t("In this file, lines:", "В този файл, редове:")))
                    .append("</b> ").append(escape(codeLines.toString()));
        }
        html.append("<br><i>").append(escape(fileName)).append("</i>");
    }

    private static @NotNull String explains(String kind, OwlIndex.Entity entity) {
        StringBuilder text = new StringBuilder();
        if (L.t("Class", "Клас").equals(kind)) {
            text.append(L.t("Class. Groups individuals that share properties.",
                    "Клас. Групира индивиди с общи свойства."));
            if (!entity.parents.isEmpty()) {
                text.append(L.t(" Subclass of ", " Подклас е на ")).append(brief(entity.parents)).append('.');
            }
            if (!entity.restrictions.isEmpty()) {
                text.append(L.t(" Condition: ", " Условие: ")).append(brief(entity.restrictions)).append('.');
            }
        } else if (L.t("Object property", "Обектно свойство").equals(kind)) {
            text.append(L.t("Object property. Links one individual to another.",
                    "Обектно свойство. Свързва индивид с друг индивид."));
            if (!entity.domains.isEmpty()) {
                text.append(L.t(" The subject is ", " Субектът е ")).append(brief(entity.domains)).append('.');
            }
            if (!entity.ranges.isEmpty()) {
                text.append(L.t(" The value is ", " Стойността е ")).append(brief(entity.ranges)).append('.');
            }
        } else if (L.t("Data property", "Свойство за данни").equals(kind)) {
            text.append(L.t("Data property. Gives an individual a number or text.",
                    "Свойство за данни. Дава на индивид число или текст."));
            if (!entity.ranges.isEmpty()) {
                text.append(L.t(" The type is ", " Типът е ")).append(brief(entity.ranges)).append('.');
            }
        } else {
            text.append(L.t("Individual. A concrete object from the ontology.",
                    "Индивид. Конкретен обект от онтологията."));
            if (!entity.types.isEmpty()) {
                text.append(L.t(" Kind: ", " Вид: ")).append(brief(entity.types)).append('.');
            }
        }
        return text.toString();
    }

    private static @NotNull String brief(List<String> lines) {
        if (lines.size() <= 3) {
            return String.join(", ", lines);
        }
        return String.join(", ", lines.subList(0, 3)) + "…";
    }

    private static @NotNull List<String> mentionedIn(OwlIndex index, OwlIndex.Entity entity) {
        List<String> lines = new ArrayList<>();
        for (OwlIndex.Entity clazz : index.classes.values()) {
            if (clazz == entity) {
                continue;
            }
            if (clazz.parents.contains(entity.name)) {
                lines.add(clazz.name + L.t(" is a subclass", " е подклас"));
            }
            for (String restriction : clazz.restrictions) {
                if (restriction.contains(entity.name)) {
                    lines.add(clazz.name + ": " + restriction);
                }
            }
        }
        for (OwlIndex.Entity individual : index.individuals.values()) {
            if (individual.types.contains(entity.name)) {
                lines.add(L.t("individual ", "индивид ") + individual.name);
            }
            for (String link : individual.links) {
                if (link.contains(entity.name)) {
                    lines.add(individual.name + " " + link);
                }
            }
            for (String attribute : individual.attributes) {
                if (attribute.startsWith(entity.name + " ")) {
                    lines.add(individual.name + " " + attribute);
                }
            }
        }
        if (lines.size() > 8) {
            return lines.subList(0, 8);
        }
        return lines;
    }

    private static @NotNull String kind(OwlIndex index, OwlIndex.Entity entity) {
        if (index.classes.containsValue(entity)) {
            return L.t("Class", "Клас");
        }
        if (index.objectProperties.containsValue(entity)) {
            return L.t("Object property", "Обектно свойство");
        }
        if (index.dataProperties.containsValue(entity)) {
            return L.t("Data property", "Свойство за данни");
        }
        return L.t("Individual", "Индивид");
    }

    private static @NotNull List<Integer> linesIn(PsiFile file, String name) {
        List<Integer> lines = new ArrayList<>();
        var document = PsiDocumentManager.getInstance(file.getProject()).getDocument(file);
        if (document == null) {
            return lines;
        }
        String text = document.getText();
        String needle = "\"" + name + "\"";
        int from = 0;
        while (lines.size() < 8) {
            int at = text.indexOf(needle, from);
            if (at < 0) {
                break;
            }
            lines.add(document.getLineNumber(at) + 1);
            from = at + needle.length();
        }
        return lines;
    }

    private static @Nullable String stringValue(PsiElement element) {
        PsiElement current = element;
        for (int i = 0; i < 8 && current != null; i++) {
            if (current instanceof PsiLanguageInjectionHost host) {
                String text = ElementManipulators.getValueText(host);
                if (text != null && !text.isBlank()) {
                    return text.trim();
                }
            }
            current = current.getParent();
        }
        return null;
    }

    private static void section(StringBuilder html, String title, List<String> lines) {
        if (lines.isEmpty()) {
            return;
        }
        html.append("<br><b>").append(escape(title)).append("</b><br>");
        int shown = 0;
        for (String line : lines) {
            if (shown++ == 6) {
                html.append("…<br>");
                break;
            }
            html.append(escape(line)).append("<br>");
        }
    }

    private static @NotNull String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
