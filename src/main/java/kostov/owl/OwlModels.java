package kostov.owl;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Property;
import org.apache.jena.rdf.model.RDFNode;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.rdf.model.Statement;
import org.apache.jena.rdf.model.StmtIterator;
import org.apache.jena.vocabulary.OWL;
import org.apache.jena.vocabulary.RDF;
import org.apache.jena.vocabulary.RDFS;
import kostov.i18n.L;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class OwlModels {
    private static final String OWL_NS = "http://www.w3.org/2002/07/owl#";
    private static final String NAMED_INDIVIDUAL = OWL_NS + "NamedIndividual";
    private static final Set<String> CHARACTERISTICS = Set.of(
            "FunctionalProperty", "InverseFunctionalProperty", "TransitiveProperty", "SymmetricProperty",
            "AsymmetricProperty", "ReflexiveProperty", "IrreflexiveProperty");

    private OwlModels() {
    }

    public static @NotNull Model read(byte[] bytes) {
        String text = new String(bytes, StandardCharsets.UTF_8);
        String sample = text.stripLeading().toLowerCase(Locale.ROOT);
        sample = sample.substring(0, Math.min(sample.length(), 1200));
        if (isOwlXml(sample)) {
            return readOwlXml(bytes);
        }
        if (isTurtle(sample)) {
            return readRdf(bytes, "TTL");
        }
        try {
            return readRdf(bytes, "RDF/XML");
        } catch (RuntimeException xmlError) {
            try {
                return readRdf(bytes, "TTL");
            } catch (RuntimeException turtleError) {
                return readOwlXml(bytes);
            }
        }
    }

    public static void fill(@NotNull OwlIndex index, @NotNull Model model) {
        readOntology(index, model);
        Set<Resource> classes = new HashSet<>();
        collectTyped(model, OWL.Class, classes);
        collectLinked(model, RDFS.subClassOf, classes);
        Set<Resource> objectProperties = new HashSet<>();
        collectTyped(model, OWL.ObjectProperty, objectProperties);
        Set<Resource> dataProperties = new HashSet<>();
        collectTyped(model, OWL.DatatypeProperty, dataProperties);

        for (Resource resource : sorted(classes)) {
            if (!resource.isURIResource() || isBuiltIn(resource.getURI())) {
                continue;
            }
            OwlIndex.Entity entity = index.classes.computeIfAbsent(OwlIndex.shortName(resource.getURI()), key -> new OwlIndex.Entity(resource.getURI()));
            entity.label = prefer(entity.label, label(resource));
            comments(resource, entity.comments);
            for (Statement statement : resource.listProperties(RDFS.subClassOf).toList()) {
                index.logicalAxioms++;
                RDFNode value = statement.getObject();
                if (value.isURIResource() && !isRestriction(value.asResource())) {
                    String name = OwlIndex.shortName(value.asResource().getURI());
                    if (!"Thing".equals(name)) {
                        entity.parents.add(name);
                    }
                } else if (value.isResource()) {
                    entity.restrictions.add(render(value.asResource()));
                }
            }
            addExpressions(index, entity.equivalents, resource, OWL.equivalentClass);
            addExpressions(index, entity.restrictions, resource, OWL.disjointWith);
        }
        for (Resource resource : sorted(objectProperties)) {
            readProperty(index, index.objectProperties, resource);
        }
        for (Resource resource : sorted(dataProperties)) {
            readProperty(index, index.dataProperties, resource);
        }
        for (Resource resource : sorted(individuals(model, index))) {
            readIndividual(index, resource);
        }
        index.annotations += model.listStatements(null, RDFS.label, (RDFNode) null).toList().size();
        index.annotations += model.listStatements(null, RDFS.comment, (RDFNode) null).toList().size();
    }

    private static boolean isOwlXml(String sample) {
        boolean rdfXml = sample.contains("rdf:rdf") || sample.contains("www.w3.org/1999/02/22-rdf-syntax-ns");
        return !rdfXml && sample.contains("www.w3.org/2002/07/owl#")
                && (sample.contains("<declaration") || sample.contains("ontologyiri") || sample.contains("<subclassof"));
    }

    private static boolean isTurtle(String sample) {
        return sample.startsWith("@prefix") || sample.startsWith("@base") || sample.startsWith("prefix ")
                || sample.startsWith("base ");
    }

    private static Model readRdf(byte[] bytes, String lang) {
        Model model = ModelFactory.createDefaultModel();
        model.read(new ByteArrayInputStream(bytes), null, lang);
        return model;
    }

    private static Model readOwlXml(byte[] bytes) {
        try {
            var factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            var document = factory.newDocumentBuilder().parse(new ByteArrayInputStream(bytes));
            Element root = document.getDocumentElement();
            String base = first(root.getAttribute("ontologyIRI"), root.getAttribute("xml:base"), root.getAttributeNS("http://www.w3.org/XML/1998/namespace", "base"));
            Model model = ModelFactory.createDefaultModel();
            if (!base.isBlank()) {
                Resource ontology = model.createResource(base);
                ontology.addProperty(RDF.type, OWL.Ontology);
            }
            for (Element child : elements(root)) {
                addOwlXml(child, model, base);
            }
            return model;
        } catch (Exception exception) {
            throw new IllegalArgumentException(L.t(
                    "The file is not RDF/XML, Turtle, or OWL/XML: ",
                    "Файлът не е RDF/XML, Turtle или OWL/XML: ") + exception.getMessage(), exception);
        }
    }

    private static void addOwlXml(Element element, Model model, String base) {
        switch (element.getLocalName()) {
            case "Declaration" -> declare(element, model, base);
            case "SubClassOf" -> addBinary(element, model, base, RDFS.subClassOf);
            case "EquivalentClasses" -> addAllPairs(element, model, base, OWL.equivalentClass);
            case "DisjointClasses" -> addAllPairs(element, model, base, OWL.disjointWith);
            case "SubObjectPropertyOf", "SubDataPropertyOf" -> addBinary(element, model, base, RDFS.subPropertyOf);
            case "ObjectPropertyDomain", "DataPropertyDomain" -> addBinary(element, model, base, RDFS.domain);
            case "ObjectPropertyRange", "DataPropertyRange" -> addBinary(element, model, base, RDFS.range);
            case "InverseObjectProperties" -> addBinary(element, model, base, OWL.inverseOf);
            case "ClassAssertion" -> classAssertion(element, model, base);
            case "ObjectPropertyAssertion" -> objectAssertion(element, model, base);
            case "DataPropertyAssertion" -> dataAssertion(element, model, base);
            case "AnnotationAssertion" -> annotationAssertion(element, model, base);
            default -> {
            }
        }
    }

    private static void declare(Element element, Model model, String base) {
        for (Element child : elements(element)) {
            Resource entity = entity(child, model, base);
            Resource type = switch (child.getLocalName()) {
                case "Class" -> OWL.Class;
                case "ObjectProperty" -> OWL.ObjectProperty;
                case "DataProperty" -> OWL.DatatypeProperty;
                case "NamedIndividual" -> namedIndividual(model);
                case "AnnotationProperty" -> OWL.AnnotationProperty;
                default -> null;
            };
            if (entity != null && type != null) {
                entity.addProperty(RDF.type, type);
            }
        }
    }

    private static void addBinary(Element element, Model model, String base, Property predicate) {
        List<Element> children = elements(element);
        if (children.size() >= 2) {
            Resource left = expression(children.get(0), model, base);
            Resource right = expression(children.get(1), model, base);
            if (left != null && right != null) {
                left.addProperty(predicate, right);
            }
        }
    }

    private static void addAllPairs(Element element, Model model, String base, Property predicate) {
        List<Resource> resources = new ArrayList<>();
        for (Element child : elements(element)) {
            Resource resource = expression(child, model, base);
            if (resource != null) {
                resources.add(resource);
            }
        }
        if (resources.size() >= 2) {
            for (int i = 1; i < resources.size(); i++) {
                resources.get(0).addProperty(predicate, resources.get(i));
            }
        }
    }

    private static void classAssertion(Element element, Model model, String base) {
        List<Element> children = elements(element);
        if (children.size() >= 2) {
            Resource type = expression(children.get(0), model, base);
            Resource individual = expression(children.get(1), model, base);
            if (type != null && individual != null) {
                individual.addProperty(RDF.type, type);
                individual.addProperty(RDF.type, namedIndividual(model));
            }
        }
    }

    private static void objectAssertion(Element element, Model model, String base) {
        List<Element> children = elements(element);
        if (children.size() >= 3) {
            Resource property = expression(children.get(0), model, base);
            Resource source = expression(children.get(1), model, base);
            Resource target = expression(children.get(2), model, base);
            if (property != null && source != null && target != null && property.isURIResource()) {
                source.addProperty(model.createProperty(property.getURI()), target);
            }
        }
    }

    private static void dataAssertion(Element element, Model model, String base) {
        List<Element> children = elements(element);
        if (children.size() >= 3) {
            Resource property = expression(children.get(0), model, base);
            Resource source = expression(children.get(1), model, base);
            Element literal = children.get(2);
            if (property != null && source != null && property.isURIResource()) {
                String datatype = literal.getAttribute("datatypeIRI");
                String text = literal.getTextContent() == null ? "" : literal.getTextContent().trim();
                if (datatype.isBlank()) {
                    source.addProperty(model.createProperty(property.getURI()), text);
                } else {
                    source.addProperty(model.createProperty(property.getURI()), model.createTypedLiteral(text, datatype));
                }
            }
        }
    }

    private static void annotationAssertion(Element element, Model model, String base) {
        List<Element> children = elements(element);
        if (children.size() < 3) {
            return;
        }
        Resource property = expression(children.get(0), model, base);
        String subjectIri = iriOf(children.get(1), base);
        String text = children.get(2).getTextContent() == null ? "" : children.get(2).getTextContent().trim();
        String lang = first(children.get(2).getAttribute("xml:lang"), children.get(2).getAttributeNS("http://www.w3.org/XML/1998/namespace", "lang"));
        if (property != null && subjectIri != null && property.isURIResource()) {
            Resource subject = model.createResource(subjectIri);
            if (lang.isBlank()) {
                subject.addProperty(model.createProperty(property.getURI()), text);
            } else {
                subject.addProperty(model.createProperty(property.getURI()), text, lang);
            }
        }
    }

    private static Resource expression(Element element, Model model, String base) {
        String local = element.getLocalName();
        if (Set.of("Class", "ObjectProperty", "DataProperty", "NamedIndividual", "Datatype", "AnnotationProperty").contains(local)) {
            return entity(element, model, base);
        }
        if ("ObjectSomeValuesFrom".equals(local) || "ObjectAllValuesFrom".equals(local)
                || "DataSomeValuesFrom".equals(local) || "DataAllValuesFrom".equals(local)) {
            List<Element> children = elements(element);
            Resource blank = model.createResource();
            blank.addProperty(RDF.type, OWL.Restriction);
            if (!children.isEmpty()) {
                Resource property = expression(children.get(0), model, base);
                if (property != null) {
                    blank.addProperty(OWL.onProperty, property);
                }
            }
            if (children.size() > 1) {
                Resource filler = expression(children.get(1), model, base);
                Property kind = local.contains("All") ? OWL.allValuesFrom : OWL.someValuesFrom;
                if (filler != null) {
                    blank.addProperty(kind, filler);
                }
            }
            return blank;
        }
        if ("ObjectIntersectionOf".equals(local) || "ObjectUnionOf".equals(local)) {
            List<RDFNode> items = new ArrayList<>();
            for (Element child : elements(element)) {
                Resource item = expression(child, model, base);
                if (item != null) {
                    items.add(item);
                }
            }
            Resource blank = model.createResource();
            blank.addProperty("ObjectUnionOf".equals(local) ? OWL.unionOf : OWL.intersectionOf, model.createList(items.toArray(RDFNode[]::new)));
            return blank;
        }
        if ("ObjectComplementOf".equals(local)) {
            List<Element> children = elements(element);
            Resource blank = model.createResource();
            if (!children.isEmpty()) {
                Resource inner = expression(children.get(0), model, base);
                if (inner != null) {
                    blank.addProperty(model.createProperty(OWL_NS + "complementOf"), inner);
                }
            }
            return blank;
        }
        return entity(element, model, base);
    }

    private static Resource entity(Element element, Model model, String base) {
        String iri = iriOf(element, base);
        return iri == null ? null : model.createResource(iri);
    }

    private static String iriOf(Element element, String base) {
        String iri = first(element.getAttribute("IRI"), element.getAttribute("abbreviatedIRI"), element.getTextContent());
        if (iri.isBlank()) {
            return null;
        }
        iri = iri.trim();
        if (iri.startsWith("<") && iri.endsWith(">")) {
            iri = iri.substring(1, iri.length() - 1);
        }
        try {
            if (base == null || base.isBlank() || iri.contains(":")) {
                return iri;
            }
            return URI.create(base).resolve(iri).toString();
        } catch (IllegalArgumentException exception) {
            return iri;
        }
    }

    private static Resource namedIndividual(Model model) {
        return model.createResource(NAMED_INDIVIDUAL);
    }

    private static void collectTyped(Model model, Resource type, Set<Resource> into) {
        model.listSubjectsWithProperty(RDF.type, type).forEachRemaining(resource -> {
            if (resource.isURIResource()) {
                into.add(resource);
            }
        });
    }

    private static void collectLinked(Model model, Property property, Set<Resource> into) {
        model.listStatements(null, property, (RDFNode) null).forEachRemaining(statement -> {
            if (statement.getSubject().isURIResource()) {
                into.add(statement.getSubject());
            }
            if (statement.getObject().isURIResource()) {
                into.add(statement.getObject().asResource());
            }
        });
    }

    private static void readOntology(OwlIndex index, Model model) {
        StmtIterator iterator = model.listStatements(null, RDF.type, OWL.Ontology);
        if (!iterator.hasNext()) {
            return;
        }
        Resource ontology = iterator.next().getSubject();
        index.ontologyLabel = label(ontology);
        if (ontology.hasProperty(OWL.versionInfo)) {
            index.version = ontology.getProperty(OWL.versionInfo).getString();
        }
    }

    private static void readProperty(OwlIndex index, java.util.Map<String, OwlIndex.Entity> target, Resource resource) {
        if (!resource.isURIResource()) {
            return;
        }
        OwlIndex.Entity entity = target.computeIfAbsent(OwlIndex.shortName(resource.getURI()), key -> new OwlIndex.Entity(resource.getURI()));
        entity.label = prefer(entity.label, label(resource));
        addNames(index, entity.parents, resource, RDFS.subPropertyOf);
        addNames(index, entity.inverses, resource, OWL.inverseOf);
        addNames(index, entity.domains, resource, RDFS.domain);
        addNames(index, entity.ranges, resource, RDFS.range);
        for (Statement statement : resource.listProperties(RDF.type).toList()) {
            if (statement.getObject().isURIResource()) {
                String name = OwlIndex.shortName(statement.getObject().asResource().getURI());
                if (CHARACTERISTICS.contains(name)) {
                    entity.characteristics.add(name);
                }
            }
        }
    }

    private static Set<Resource> individuals(Model model, OwlIndex index) {
        Set<Resource> result = new HashSet<>();
        collectTyped(model, model.createResource(NAMED_INDIVIDUAL), result);
        for (OwlIndex.Entity clazz : index.classes.values()) {
            model.listSubjectsWithProperty(RDF.type, model.createResource(clazz.iri)).forEachRemaining(resource -> {
                if (resource.isURIResource() && !index.classes.containsKey(OwlIndex.shortName(resource.getURI()))) {
                    result.add(resource);
                }
            });
        }
        result.removeIf(resource -> !resource.isURIResource() || isBuiltIn(resource.getURI())
                || index.classes.containsKey(OwlIndex.shortName(resource.getURI()))
                || index.objectProperties.containsKey(OwlIndex.shortName(resource.getURI()))
                || index.dataProperties.containsKey(OwlIndex.shortName(resource.getURI())));
        return result;
    }

    private static void readIndividual(OwlIndex index, Resource resource) {
        OwlIndex.Entity entity = index.individuals.computeIfAbsent(OwlIndex.shortName(resource.getURI()), key -> new OwlIndex.Entity(resource.getURI()));
        entity.label = prefer(entity.label, label(resource));
        comments(resource, entity.comments);
        for (Statement statement : resource.listProperties().toList()) {
            String predicate = statement.getPredicate().getURI();
            if (RDF.type.getURI().equals(predicate)) {
                if (statement.getObject().isURIResource()) {
                    String type = OwlIndex.shortName(statement.getObject().asResource().getURI());
                    if (!"NamedIndividual".equals(type) && !CHARACTERISTICS.contains(type) && !isBuiltIn(statement.getObject().asResource().getURI())) {
                        entity.types.add(type);
                        index.logicalAxioms++;
                    }
                }
            } else if (RDFS.label.getURI().equals(predicate) || RDFS.comment.getURI().equals(predicate)) {
                continue;
            } else if (predicate.startsWith(OWL_NS) || predicate.startsWith(RDF.getURI()) || predicate.startsWith(RDFS.getURI())) {
                continue;
            } else if (statement.getObject().isLiteral()) {
                entity.attributes.add(OwlIndex.shortName(predicate) + " = " + statement.getString());
                index.logicalAxioms++;
            } else if (statement.getObject().isURIResource()) {
                entity.links.add(OwlIndex.shortName(predicate) + " → " + OwlIndex.shortName(statement.getResource().getURI()));
                index.logicalAxioms++;
            }
        }
    }

    private static void addNames(OwlIndex index, List<String> target, Resource resource, Property property) {
        for (Statement statement : resource.listProperties(property).toList()) {
            index.logicalAxioms++;
            target.add(statement.getObject().isResource() ? render(statement.getObject().asResource()) : statement.getObject().toString());
        }
    }

    private static void addExpressions(OwlIndex index, List<String> target, Resource resource, Property property) {
        for (Statement statement : resource.listProperties(property).toList()) {
            index.logicalAxioms++;
            if (statement.getObject().isResource()) {
                target.add(render(statement.getObject().asResource()));
            }
        }
    }

    private static String render(Resource resource) {
        if (resource.isURIResource()) {
            return OwlIndex.shortName(resource.getURI());
        }
        if (resource.hasProperty(OWL.onProperty)) {
            String property = render(resource.getPropertyResourceValue(OWL.onProperty));
            if (resource.hasProperty(OWL.someValuesFrom)) {
                return property + " some " + render(resource.getPropertyResourceValue(OWL.someValuesFrom));
            }
            if (resource.hasProperty(OWL.allValuesFrom)) {
                return property + " only " + render(resource.getPropertyResourceValue(OWL.allValuesFrom));
            }
            if (resource.hasProperty(OWL.hasValue)) {
                return property + " value " + text(resource.getProperty(OWL.hasValue).getObject());
            }
        }
        if (resource.hasProperty(OWL.unionOf)) {
            return list(resource.getPropertyResourceValue(OWL.unionOf), " or ");
        }
        if (resource.hasProperty(OWL.intersectionOf)) {
            return list(resource.getPropertyResourceValue(OWL.intersectionOf), " and ");
        }
        if (resource.hasProperty(modelProperty(resource, "complementOf"))) {
            return "not " + render(resource.getPropertyResourceValue(modelProperty(resource, "complementOf")));
        }
        return resource.toString();
    }

    private static Property modelProperty(Resource resource, String local) {
        return resource.getModel().createProperty(OWL_NS + local);
    }

    private static String list(Resource list, String separator) {
        List<String> parts = new ArrayList<>();
        Resource current = list;
        int guard = 0;
        while (current != null && !RDF.nil.equals(current) && guard++ < 30) {
            Resource first = current.getPropertyResourceValue(RDF.first);
            if (first != null) {
                parts.add(render(first));
            }
            current = current.getPropertyResourceValue(RDF.rest);
        }
        return String.join(separator, parts);
    }

    private static boolean isRestriction(Resource resource) {
        return resource.hasProperty(OWL.onProperty) || resource.hasProperty(RDF.type, OWL.Restriction);
    }

    private static boolean isBuiltIn(String iri) {
        return iri.startsWith("http://www.w3.org/") || iri.startsWith("http://purl.org/") || iri.startsWith("https://schema.org/");
    }

    private static String label(Resource resource) {
        String bulgarian = "";
        String any = "";
        for (Statement statement : resource.listProperties(RDFS.label).toList()) {
            if (!statement.getObject().isLiteral()) {
                continue;
            }
            if ("bg".equals(statement.getLanguage())) {
                bulgarian = statement.getString();
            } else if (any.isBlank()) {
                any = statement.getString();
            }
        }
        return bulgarian.isBlank() ? any : bulgarian;
    }

    private static void comments(Resource resource, List<String> comments) {
        for (Statement statement : resource.listProperties(RDFS.comment).toList()) {
            if (statement.getObject().isLiteral() && !statement.getString().isBlank()) {
                comments.add(statement.getString().trim());
            }
        }
    }

    private static String text(RDFNode node) {
        if (node == null) {
            return "";
        }
        if (node.isLiteral()) {
            return node.asLiteral().getLexicalForm();
        }
        if (node.isURIResource()) {
            return OwlIndex.shortName(node.asResource().getURI());
        }
        return render(node.asResource());
    }

    private static String prefer(String current, String next) {
        return current == null || current.isBlank() ? next : current;
    }

    private static List<Resource> sorted(Set<Resource> resources) {
        List<Resource> list = new ArrayList<>(resources);
        list.sort(Comparator.comparing(resource -> resource.isURIResource() ? resource.getURI() : resource.toString()));
        return list;
    }

    private static List<Element> elements(Element element) {
        List<Element> children = new ArrayList<>();
        var nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            if (nodes.item(i) instanceof Element child) {
                children.add(child);
            }
        }
        return children;
    }

    private static String first(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return "";
    }
}
