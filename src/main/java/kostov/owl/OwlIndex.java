package kostov.owl;

import com.intellij.openapi.vfs.VirtualFile;
import kostov.i18n.L;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.w3c.dom.Element;

import javax.swing.tree.DefaultMutableTreeNode;
import javax.xml.parsers.DocumentBuilderFactory;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public final class OwlIndex {
    public static final String RDF = "http://www.w3.org/1999/02/22-rdf-syntax-ns#";
    public static final String XML = "http://www.w3.org/XML/1998/namespace";

    private static final Set<String> LOGICAL = Set.of(
            "subClassOf", "equivalentClass", "disjointWith", "disjointUnionOf",
            "subPropertyOf", "inverseOf", "equivalentProperty", "propertyDisjointWith",
            "domain", "range", "propertyChainAxiom", "hasKey",
            "sameAs", "differentFrom", "type");
    private static final Set<String> SKIP_ON_INDIVIDUAL = Set.of("type", "label", "comment");

    public String ontologyLabel = "";
    public String version = "";
    public String namespace = "";
    public int declarations;
    public int logicalAxioms;
    public int annotations;

    public final Map<String, Entity> classes = new LinkedHashMap<>();
    public final Map<String, Entity> objectProperties = new LinkedHashMap<>();
    public final Map<String, Entity> dataProperties = new LinkedHashMap<>();
    public final Map<String, Entity> individuals = new LinkedHashMap<>();

    public static final class Entity {
        public final String iri;
        public final String name;
        public String label = "";
        public final List<String> comments = new ArrayList<>();
        public final List<String> parents = new ArrayList<>();
        public final List<String> restrictions = new ArrayList<>();
        public final List<String> equivalents = new ArrayList<>();
        public final List<String> characteristics = new ArrayList<>();
        public final List<String> domains = new ArrayList<>();
        public final List<String> ranges = new ArrayList<>();
        public final List<String> inverses = new ArrayList<>();
        public final List<String> types = new ArrayList<>();
        public final List<String> links = new ArrayList<>();
        public final List<String> attributes = new ArrayList<>();
        public final List<String> instances = new ArrayList<>();
        public final List<String> usages = new ArrayList<>();
        public int offset = -1;

        Entity(String iri) {
            this.iri = iri;
            this.name = shortName(iri);
        }

        public @NotNull String display() {
            return label.isBlank() ? name : name + " — " + label;
        }
    }

    public static final class Ref {
        public final String text;
        public final Entity entity;

        public Ref(String text, Entity entity) {
            this.text = text;
            this.entity = entity;
        }

        @Override
        public String toString() {
            return text;
        }
    }

    public static @NotNull OwlIndex parse(@NotNull VirtualFile file) throws Exception {
        return parse(file.contentsToByteArray());
    }

    public static @NotNull OwlIndex parse(byte[] bytes) throws Exception {
        if (bytes.length > 8_000_000) {
            throw new IllegalArgumentException("Ontology file is larger than 8 MB, so it was not loaded.");
        }
        String text = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
        var index = new OwlIndex();
        OwlModels.fill(index, OwlModels.read(bytes));
        index.linkInstancesAndUsages();
        index.detectNamespace();
        index.declarations = index.classes.size() + index.objectProperties.size()
                + index.dataProperties.size() + index.individuals.size();
        index.indexSources(text);
        return index;
    }

    public boolean knows(@NotNull String iriOrName) {
        return exact(classes, iriOrName) || exact(objectProperties, iriOrName)
                || exact(dataProperties, iriOrName) || exact(individuals, iriOrName);
    }

    private static boolean exact(java.util.Map<String, Entity> map, String name) {
        for (Entity entity : map.values()) {
            if (entity.iri.equals(name) || entity.name.equals(name)) {
                return true;
            }
            int hash = name.lastIndexOf('#');
            int slash = name.lastIndexOf('/');
            int cut = Math.max(hash, slash);
            if (cut >= 0 && cut + 1 < name.length() && entity.name.equals(name.substring(cut + 1))) {
                return entity.iri.equals(name) || name.endsWith("#" + entity.name) || name.endsWith("/" + entity.name);
            }
        }
        return false;
    }

    private void detectNamespace() {
        java.util.Map<String, Integer> counts = new java.util.HashMap<>();
        for (Entity entity : all()) {
            int hash = entity.iri.lastIndexOf('#');
            int cut = hash >= 0 ? hash + 1 : entity.iri.lastIndexOf('/') + 1;
            if (cut <= 0) {
                continue;
            }
            String ns = entity.iri.substring(0, cut);
            if (ns.contains("www.w3.org")) {
                continue;
            }
            counts.merge(ns, 1, Integer::sum);
        }
        namespace = counts.entrySet().stream()
                .max(java.util.Map.Entry.comparingByValue())
                .map(java.util.Map.Entry::getKey)
                .orElse("");
    }

    public void indexSources(@NotNull String text) {
        for (Entity entity : all()) {
            int at = text.indexOf("rdf:about=\"" + entity.iri + "\"");
            if (at < 0) {
                at = text.indexOf("rdf:about='" + entity.iri + "'");
            }
            if (at < 0) {
                at = text.indexOf("IRI=\"#" + entity.name + "\"");
            }
            if (at < 0) {
                at = text.indexOf("IRI=\"" + entity.iri + "\"");
            }
            if (at < 0) {
                at = text.indexOf("<" + entity.iri + ">");
            }
            if (at < 0) {
                at = text.indexOf(":" + entity.name);
            }
            entity.offset = at;
        }
    }

    public @NotNull List<Ref> query(@NotNull String raw) {
        String q = raw.trim();
        if (q.isEmpty()) {
            return List.of();
        }
        String lower = q.toLowerCase(java.util.Locale.ROOT);
        String[] parts = q.split("\\s+", 2);
        String key = parts[0].toLowerCase(java.util.Locale.ROOT);
        String arg = parts.length > 1 ? parts[1].trim() : "";
        return switch (key) {
            case "клас", "class" -> one(find(classes, arg));
            case "подкласове", "subclasses" -> childrenOf(arg);
            case "инстанции", "instances" -> instancesOf(arg);
            case "свойство", "property" -> one(findProperty(arg));
            case "индивид", "individual" -> one(find(individuals, arg));
            case "ограничение", "restriction" -> restrictions(arg);
            case "аксиоми", "axioms" -> List.of(new Ref(summaryLine(), null));
            case "търси", "search" -> search(arg.isEmpty() ? q : arg);
            default -> search(lower.startsWith("търси ") || lower.startsWith("search ")
                    ? q.substring(q.indexOf(' ') + 1) : q);
        };
    }

    private @NotNull String summaryLine() {
        return L.t("Declarations ", "Декларации ") + declarations
                + L.t(", logical axioms ", ", логически аксиоми ") + logicalAxioms
                + L.t(", annotations ", ", анотации ") + annotations
                + L.t(", classes ", ", класове ") + classes.size()
                + L.t(", individuals ", ", индивиди ") + individuals.size();
    }

    private @NotNull List<Ref> one(@Nullable Entity entity) {
        if (entity == null) {
            return List.of(new Ref(L.t("No such element", "Няма такъв елемент"), null));
        }
        List<Ref> lines = new ArrayList<>();
        lines.add(new Ref(entity.display(), entity));
        entity.parents.forEach(line -> lines.add(new Ref(L.t("super: ", "супер: ") + line, entity)));
        entity.restrictions.forEach(line -> lines.add(new Ref(L.t("restriction: ", "ограничение: ") + line, entity)));
        entity.equivalents.forEach(line -> lines.add(new Ref(L.t("equivalent: ", "еквивалент: ") + line, entity)));
        entity.types.forEach(line -> lines.add(new Ref(L.t("type: ", "тип: ") + line, entity)));
        entity.links.forEach(line -> lines.add(new Ref(L.t("link: ", "връзка: ") + line, entity)));
        entity.attributes.forEach(line -> lines.add(new Ref(L.t("attribute: ", "атрибут: ") + line, entity)));
        entity.instances.forEach(line -> lines.add(new Ref(L.t("instance: ", "инстанция: ") + line, find(individuals, line))));
        entity.usages.forEach(line -> lines.add(new Ref(L.t("usage: ", "употреба: ") + line, entity)));
        return lines;
    }

    private @NotNull List<Ref> childrenOf(String name) {
        Entity parent = find(classes, name);
        if (parent == null) {
            return List.of(new Ref(L.t("No such class", "Няма такъв клас"), null));
        }
        List<Ref> lines = new ArrayList<>();
        classes.values().stream()
                .filter(entity -> entity.parents.contains(parent.name))
                .sorted(Comparator.comparing(entity -> entity.name))
                .forEach(entity -> lines.add(new Ref(entity.display(), entity)));
        if (lines.isEmpty()) {
            lines.add(new Ref(L.t("No direct subclasses", "Няма директни подкласове"), parent));
        }
        return lines;
    }

    private @NotNull List<Ref> instancesOf(String name) {
        Entity clazz = find(classes, name);
        if (clazz == null) {
            return List.of(new Ref(L.t("No such class", "Няма такъв клас"), null));
        }
        if (clazz.instances.isEmpty()) {
            return List.of(new Ref(L.t("No instances", "Няма инстанции"), clazz));
        }
        List<Ref> lines = new ArrayList<>();
        for (String instance : clazz.instances) {
            lines.add(new Ref(instance, find(individuals, instance)));
        }
        return lines;
    }

    private @NotNull List<Ref> restrictions(String name) {
        String needle = name.toLowerCase(java.util.Locale.ROOT);
        List<Ref> lines = new ArrayList<>();
        for (Entity entity : classes.values()) {
            for (String restriction : entity.restrictions) {
                if (restriction.toLowerCase(java.util.Locale.ROOT).contains(needle)) {
                    lines.add(new Ref(entity.name + ": " + restriction, entity));
                }
            }
        }
        if (lines.isEmpty()) {
            lines.add(new Ref(L.t("No restriction with that name", "Няма ограничение с това име"), null));
        }
        return lines;
    }

    private @NotNull List<Ref> search(String text) {
        String needle = text.toLowerCase(java.util.Locale.ROOT);
        List<Ref> lines = new ArrayList<>();
        for (Entity entity : all()) {
            String hay = (entity.name + " " + entity.label).toLowerCase(java.util.Locale.ROOT);
            if (hay.contains(needle)) {
                lines.add(new Ref(entity.display(), entity));
            }
        }
        if (lines.isEmpty()) {
            lines.add(new Ref(L.t("No result", "Няма резултат"), null));
        }
        return lines;
    }

    private @Nullable Entity find(Map<String, Entity> map, String text) {
        String needle = text.toLowerCase(java.util.Locale.ROOT);
        Entity exact = null;
        Entity partial = null;
        for (Entity entity : map.values()) {
            if (entity.name.equalsIgnoreCase(text) || entity.display().equalsIgnoreCase(text)) {
                exact = entity;
                break;
            }
            String hay = (entity.name + " " + entity.label + " " + entity.display()).toLowerCase(java.util.Locale.ROOT);
            if (partial == null && hay.contains(needle)) {
                partial = entity;
            }
        }
        return exact != null ? exact : partial;
    }

    private @Nullable Entity findProperty(String text) {
        Entity found = find(objectProperties, text);
        return found != null ? found : find(dataProperties, text);
    }

    private @NotNull List<Entity> all() {
        List<Entity> all = new ArrayList<>();
        all.addAll(classes.values());
        all.addAll(objectProperties.values());
        all.addAll(dataProperties.values());
        all.addAll(individuals.values());
        return all;
    }

    public @NotNull DefaultMutableTreeNode toTree(@NotNull String fileName) {
        var root = new DefaultMutableTreeNode(fileName);
        root.add(overview());
        root.add(classHierarchy());
        root.add(propertyTree(L.t("Object properties", "Обектни свойства"), objectProperties, true));
        root.add(propertyTree(L.t("Data properties", "Свойства за данни"), dataProperties, false));
        root.add(individualTree());
        return root;
    }

    private DefaultMutableTreeNode overview() {
        var node = new DefaultMutableTreeNode(L.t("Overview", "Обзор"));
        if (!ontologyLabel.isBlank()) {
            node.add(new DefaultMutableTreeNode(L.t("Name: ", "Име: ") + ontologyLabel));
        }
        if (!version.isBlank()) {
            node.add(new DefaultMutableTreeNode(L.t("Version: ", "Версия: ") + version));
        }
        node.add(new DefaultMutableTreeNode(L.t("Declarations: ", "Декларации: ") + declarations));
        node.add(new DefaultMutableTreeNode(L.t("Logical axioms: ", "Логически аксиоми: ") + logicalAxioms));
        node.add(new DefaultMutableTreeNode(L.t("Annotations: ", "Анотации: ") + annotations));
        node.add(new DefaultMutableTreeNode(L.t("Classes: ", "Класове: ") + classes.size()));
        node.add(new DefaultMutableTreeNode(L.t("Object properties: ", "Обектни свойства: ") + objectProperties.size()));
        node.add(new DefaultMutableTreeNode(L.t("Data properties: ", "Свойства за данни: ") + dataProperties.size()));
        node.add(new DefaultMutableTreeNode(L.t("Individuals: ", "Индивиди: ") + individuals.size()));
        return node;
    }

    private DefaultMutableTreeNode classHierarchy() {
        var node = new DefaultMutableTreeNode(L.t("Class hierarchy (", "Йерархия на класовете (") + classes.size() + ")");
        Set<String> child = new TreeSet<>();
        for (Entity entity : classes.values()) {
            for (String parent : entity.parents) {
                if (classes.containsKey(parent)) {
                    child.add(entity.name);
                }
            }
        }
        List<Entity> roots = classes.values().stream()
                .filter(entity -> !child.contains(entity.name))
                .sorted(Comparator.comparing(entity -> entity.name))
                .toList();
        for (Entity rootClass : roots) {
            node.add(classNode(rootClass, new TreeSet<>()));
        }
        return node;
    }

    private DefaultMutableTreeNode classNode(Entity entity, Set<String> seen) {
        var node = new DefaultMutableTreeNode(new Ref(entity.display(), entity));
        if (!seen.add(entity.name)) {
            return node;
        }
        addLines(node, L.t("Superclasses", "Суперкласове"), entity.parents);
        addLines(node, L.t("Restrictions", "Ограничения"), entity.restrictions);
        addLines(node, L.t("Equivalent", "Еквивалентни"), entity.equivalents);
        addLines(node, L.t("Instances", "Инстанции"), entity.instances);
        addLines(node, L.t("Comments", "Коментари"), entity.comments);
        classes.values().stream()
                .filter(other -> other.parents.contains(entity.name))
                .sorted(Comparator.comparing(other -> other.name))
                .forEach(other -> node.add(classNode(other, seen)));
        return node;
    }

    private DefaultMutableTreeNode propertyTree(String title, Map<String, Entity> properties, boolean withLinks) {
        var node = new DefaultMutableTreeNode(title + " (" + properties.size() + ")");
        properties.values().stream()
                .sorted(Comparator.comparing(entity -> entity.name))
                .forEach(entity -> node.add(propertyNode(entity, withLinks)));
        return node;
    }

    private static DefaultMutableTreeNode propertyNode(Entity entity, boolean withLinks) {
        var node = new DefaultMutableTreeNode(new Ref(entity.display(), entity));
        addLines(node, L.t("Superproperties", "Суперсвойства"), entity.parents);
        addLines(node, L.t("Inverses", "Обратни"), entity.inverses);
        addLines(node, L.t("Characteristics", "Характеристики"), entity.characteristics);
        addLines(node, L.t("Domain", "Домейн"), entity.domains);
        addLines(node, L.t("Range", "Диапазон"), entity.ranges);
        if (withLinks) {
            addLines(node, L.t("Links", "Връзки"), entity.usages);
        } else {
            addLines(node, L.t("Values", "Стойности"), entity.usages);
        }
        return node;
    }

    private DefaultMutableTreeNode individualTree() {
        var node = new DefaultMutableTreeNode(L.t("Individuals (", "Индивиди (") + individuals.size() + ")");
        individuals.values().stream()
                .sorted(Comparator.comparing(entity -> entity.name))
                .forEach(entity -> {
                    var item = new DefaultMutableTreeNode(new Ref(entity.display(), entity));
                    addLines(item, L.t("Types", "Типове"), entity.types);
                    addLines(item, L.t("Links", "Връзки"), entity.links);
                    addLines(item, L.t("Attributes", "Атрибути"), entity.attributes);
                    addLines(item, L.t("Comments", "Коментари"), entity.comments);
                    node.add(item);
                });
        return node;
    }

    private void readOntology(Element element) {
        ontologyLabel = labelOf(element);
        var children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            if (children.item(i) instanceof Element child && "versionInfo".equals(child.getLocalName())) {
                version = child.getTextContent().trim();
            }
        }
        if (version.isBlank()) {
            version = shortName(element.getAttributeNS(OWL, "versionIRI"));
        }
    }

    private static final String OWL = "http://www.w3.org/2002/07/owl#";

    private void readClass(Element element, String iri) {
        Entity entity = classes.computeIfAbsent(shortName(iri), key -> new Entity(iri));
        entity.label = prefer(entity.label, labelOf(element));
        comments(element, entity.comments);
        for (Element child : elements(element)) {
            switch (child.getLocalName()) {
                case "subClassOf" -> readSuper(child, entity);
                case "equivalentClass" -> entity.equivalents.add(target(child));
                case "disjointWith" -> entity.restrictions.add("disjoint " + target(child));
                default -> {
                }
            }
        }
    }

    private void readProperty(Map<String, Entity> target, Element element, String iri) {
        Entity entity = target.computeIfAbsent(shortName(iri), key -> new Entity(iri));
        entity.label = prefer(entity.label, labelOf(element));
        for (Element child : elements(element)) {
            switch (child.getLocalName()) {
                case "subPropertyOf" -> entity.parents.add(target(child));
                case "inverseOf" -> entity.inverses.add(target(child));
                case "domain" -> entity.domains.add(target(child));
                case "range" -> entity.ranges.add(target(child));
                case "type" -> entity.characteristics.add(resourceName(child));
                default -> {
                }
            }
        }
    }

    private void readIndividual(Element element, String iri) {
        Entity entity = individuals.computeIfAbsent(shortName(iri), key -> new Entity(iri));
        entity.label = prefer(entity.label, labelOf(element));
        comments(element, entity.comments);
        for (Element child : elements(element)) {
            String local = child.getLocalName();
            if ("type".equals(local)) {
                entity.types.add(resourceName(child));
            } else if ("label".equals(local) || "comment".equals(local)) {
                continue;
            } else if (resource(child) != null) {
                entity.links.add(local + " → " + shortName(resource(child)));
                logicalAxioms++;
            } else if (!child.getTextContent().isBlank()) {
                entity.attributes.add(local + " = " + child.getTextContent().trim());
                logicalAxioms++;
            }
        }
    }

    private void linkInstancesAndUsages() {
        for (Entity individual : individuals.values()) {
            for (String type : individual.types) {
                Entity clazz = classes.get(type);
                if (clazz != null) {
                    clazz.instances.add(individual.display());
                }
            }
            for (String link : individual.links) {
                int arrow = link.indexOf(" → ");
                if (arrow < 0) {
                    continue;
                }
                String property = link.substring(0, arrow);
                Entity objectProperty = objectProperties.get(property);
                if (objectProperty != null) {
                    objectProperty.usages.add(individual.name + " → " + link.substring(arrow + 3));
                }
            }
            for (String attribute : individual.attributes) {
                int eq = attribute.indexOf(" = ");
                if (eq < 0) {
                    continue;
                }
                Entity dataProperty = dataProperties.get(attribute.substring(0, eq));
                if (dataProperty != null) {
                    dataProperty.usages.add(individual.name + " = " + attribute.substring(eq + 3));
                }
            }
        }
    }

    private static void readSuper(Element element, Entity entity) {
        if (resource(element) != null) {
            String name = shortName(resource(element));
            if (!"Thing".equals(name)) {
                entity.parents.add(name);
            }
        } else {
            for (Element child : elements(element)) {
                entity.restrictions.add(render(child));
            }
        }
    }

    private static @NotNull String target(Element element) {
        if (resource(element) != null) {
            return shortName(resource(element));
        }
        StringBuilder text = new StringBuilder();
        for (Element child : elements(element)) {
            if (!text.isEmpty()) {
                text.append(" and ");
            }
            text.append(render(child));
        }
        return text.isEmpty() ? element.getLocalName() : text.toString();
    }

    private static @NotNull String render(Element element) {
        if (resource(element) != null && !"Restriction".equals(element.getLocalName())) {
            return shortName(resource(element));
        }
        return switch (element.getLocalName()) {
            case "Restriction" -> renderRestriction(element);
            case "unionOf" -> join(element, " or ");
            case "intersectionOf" -> join(element, " and ");
            case "complementOf" -> "not " + target(element);
            default -> target(element);
        };
    }

    private static @NotNull String renderRestriction(Element element) {
        String property = "?";
        String kind = "";
        String filler = "";
        for (Element child : elements(element)) {
            switch (child.getLocalName()) {
                case "onProperty" -> property = resourceName(child);
                case "someValuesFrom" -> {
                    kind = "some";
                    filler = target(child);
                }
                case "allValuesFrom" -> {
                    kind = "only";
                    filler = target(child);
                }
                case "hasValue" -> {
                    kind = "value";
                    filler = resource(child) != null ? shortName(resource(child)) : child.getTextContent().trim();
                }
                case "minCardinality", "maxCardinality", "cardinality",
                     "minQualifiedCardinality", "maxQualifiedCardinality", "qualifiedCardinality" -> {
                    kind = child.getLocalName();
                    filler = child.getTextContent().trim();
                }
                default -> {
                }
            }
        }
        return (property + " " + kind + " " + filler).trim();
    }

    private static @NotNull String join(Element element, String separator) {
        List<String> parts = new ArrayList<>();
        for (Element child : elements(element)) {
            parts.add(render(child));
        }
        return String.join(separator, parts);
    }

    private static void addLines(DefaultMutableTreeNode node, String title, List<String> lines) {
        if (lines.isEmpty()) {
            return;
        }
        var group = new DefaultMutableTreeNode(title + " (" + lines.size() + ")");
        lines.stream().distinct().sorted().forEach(line -> group.add(new DefaultMutableTreeNode(line)));
        node.add(group);
    }

    private static void comments(Element element, List<String> comments) {
        for (Element child : elements(element)) {
            if ("comment".equals(child.getLocalName()) && !child.getTextContent().isBlank()) {
                comments.add(child.getTextContent().trim());
            }
        }
    }

    private static @NotNull List<Element> elements(Element element) {
        List<Element> children = new ArrayList<>();
        var nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            if (nodes.item(i) instanceof Element child) {
                children.add(child);
            }
        }
        return children;
    }

    private static @Nullable String about(Element element) {
        String namespaced = element.getAttributeNS(RDF, "about");
        if (namespaced != null && !namespaced.isBlank()) {
            return namespaced;
        }
        String plain = element.getAttribute("rdf:about");
        return plain == null || plain.isBlank() ? null : plain;
    }

    private static @Nullable String resource(Element element) {
        String namespaced = element.getAttributeNS(RDF, "resource");
        if (namespaced != null && !namespaced.isBlank()) {
            return namespaced;
        }
        String plain = element.getAttribute("rdf:resource");
        return plain == null || plain.isBlank() ? null : plain;
    }

    private static @NotNull String resourceName(Element element) {
        String value = resource(element);
        return value == null ? target(element) : shortName(value);
    }

    static @NotNull String shortName(String iri) {
        if (iri == null || iri.isBlank()) {
            return "";
        }
        int hash = iri.lastIndexOf('#');
        int slash = iri.lastIndexOf('/');
        int cut = Math.max(hash, slash);
        return cut >= 0 && cut + 1 < iri.length() ? iri.substring(cut + 1) : iri;
    }

    private static @NotNull String labelOf(Element element) {
        String bulgarian = "";
        String fallback = "";
        for (Element child : elements(element)) {
            if (!"label".equals(child.getLocalName()) || child.getTextContent().isBlank()) {
                continue;
            }
            String lang = child.getAttributeNS(XML, "lang");
            if (lang == null || lang.isBlank()) {
                lang = child.getAttribute("xml:lang");
            }
            if ("bg".equals(lang)) {
                bulgarian = child.getTextContent().trim();
            } else if (fallback.isBlank()) {
                fallback = child.getTextContent().trim();
            }
        }
        return !bulgarian.isBlank() ? bulgarian : fallback;
    }

    private static @NotNull String prefer(String current, String next) {
        return current == null || current.isBlank() ? next : current;
    }
}
