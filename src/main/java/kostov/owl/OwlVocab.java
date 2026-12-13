package kostov.owl;

import kostov.i18n.L;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class OwlVocab {
    private record Entry(String title, String body, boolean onlyWithPrefix) {
    }

    private static final Map<String, Entry> TERMS = new HashMap<>();

    static {
        term("Class", "owl:Class", "Клас. Описва група индивиди. Пица, добавка и категория са класове. Подкласовете се вързват с rdfs:subClassOf или SubClassOf.");
        term("Ontology", "owl:Ontology", "Заглавната част на файла: адрес на онтологията, версия и кои други онтологии се внасят.");
        term("ObjectProperty", "owl:ObjectProperty", "Обектно свойство. Свързва индивид с друг индивид, например hasTopping сочи от пица към добавка.");
        term("DatatypeProperty", "owl:DatatypeProperty", "Свойство за данни. Дава на индивид число или текст, например hasPrice.");
        term("AnnotationProperty", "owl:AnnotationProperty", "Анотация. Не прави логически извод. Така са етикетите и коментарите, които човек чете.");
        term("NamedIndividual", "owl:NamedIndividual", "Именуван индивид. Конкретен обект, например една пица Маргарита в менюто.");
        term("Restriction", "owl:Restriction", "Ограничение върху свойство. Казва колко и какви стойности има свойството за този клас.");
        term("onProperty", "owl:onProperty", "Кое свойство ограничаваме. Стои вътре в Restriction и сочи например hasTopping.");
        term("someValuesFrom", "owl:someValuesFrom", "„Поне едно“. Класът има поне една стойност от посочения вид. hasTopping some MozarellaTopping значи пицата има моцарела.");
        term("allValuesFrom", "owl:allValuesFrom", "„Само такива“. Ако свойството има стойности, всичките са от посочения вид.");
        term("hasValue", "owl:hasValue", "Свойството сочи точно към този индивид или тази стойност.");
        term("minCardinality", "owl:minCardinality", "Най-малко толкова различни стойности има свойството.");
        term("maxCardinality", "owl:maxCardinality", "Най-много толкова различни стойности има свойството.");
        term("cardinality", "owl:cardinality", "Свойството има точно толкова стойности.");
        term("qualifiedCardinality", "owl:qualifiedCardinality", "Броят важи само за стойности от даден клас (onClass) или тип данни (onDataRange).");
        term("onClass", "owl:onClass", "За кой клас се брои ограничението по брой.");
        term("onDataRange", "owl:onDataRange", "За кой тип данни се брои ограничението.");
        term("intersectionOf", "owl:intersectionOf", "Сечение. Индивидът трябва да изпълни всяко от изброените условия.");
        term("unionOf", "owl:unionOf", "Обединение. Стига да изпълни едно от условията.");
        term("complementOf", "owl:complementOf", "Допълнение. Всичко, което не е в посочения клас.");
        term("oneOf", "owl:oneOf", "Класът има точно тези изброени индивиди и никакви други.");
        term("equivalentClass", "owl:equivalentClass", "Двата класа имат едни и същи индивиди. Често тук стои описанието на пицата чрез добавките.");
        term("disjointWith", "owl:disjointWith", "Класовете нямат общи индивиди. Нещо не може да е едновременно и двете.");
        term("disjointUnionOf", "owl:disjointUnionOf", "Класът се дели на тези части и частите не се припокриват.");
        term("inverseOf", "owl:inverseOf", "Обратното свойство. Ако hasTopping сочи от пица към добавка, обратното сочи от добавка към пица.");
        term("equivalentProperty", "owl:equivalentProperty", "Двете свойства винаги свързват едни и същи двойки.");
        term("propertyDisjointWith", "owl:propertyDisjointWith", "Двете свойства не могат да свържат една и съща двойка.");
        term("FunctionalProperty", "owl:FunctionalProperty", "Функционално свойство. За един индивид има най-много една стойност. Цената е такава.");
        term("InverseFunctionalProperty", "owl:InverseFunctionalProperty", "Обратно функционално. Една стойност сочи най-много един индивид.");
        term("TransitiveProperty", "owl:TransitiveProperty", "Транзитивно. Ако A е свързано с B и B с C, то A е свързано с C.");
        term("SymmetricProperty", "owl:SymmetricProperty", "Симетрично. Ако A е свързано с B, то и B е свързано с A.");
        term("AsymmetricProperty", "owl:AsymmetricProperty", "Асиметрично. Ако A е свързано с B, B не е свързано с A.");
        term("ReflexiveProperty", "owl:ReflexiveProperty", "Рефлексивно. Всеки индивид е свързан със себе си.");
        term("IrreflexiveProperty", "owl:IrreflexiveProperty", "Ирефлексивно. Никой индивид не е свързан със себе си.");
        term("Thing", "owl:Thing", "Най-общият клас. Всеки индивид е owl:Thing.");
        term("Nothing", "owl:Nothing", "Празният клас. Няма индивиди.");
        term("sameAs", "owl:sameAs", "Двете имена са един и същ индивид.");
        term("differentFrom", "owl:differentFrom", "Двете имена са различни индивиди.");
        term("AllDifferent", "owl:AllDifferent", "Всички изброени индивиди са различни един от друг.");
        term("distinctMembers", "owl:distinctMembers", "Списъкът индивиди в AllDifferent.");
        term("imports", "owl:imports", "Тази онтология ползва и друга. Адресът е на внесената онтология.");
        term("versionIRI", "owl:versionIRI", "Адрес на точно тази версия на онтологията.");
        term("versionInfo", "owl:versionInfo", "Текст за версията, написан за човек.");
        term("deprecated", "owl:deprecated", "Остаряло. По-добре да не се ползва в нови описания.");
        term("hasKey", "owl:hasKey", "Ключ. Индивидите в класа се различават по тези свойства.");
        term("propertyChainAxiom", "owl:propertyChainAxiom", "Верига от свойства. Две стъпки по веригата дават това свойство.");
        term("Axiom", "owl:Axiom", "Аксиома с пояснение, често откъде е дошла цената или етикетът.");
        term("annotatedSource", "owl:annotatedSource", "Кой индивид или клас е описан в пояснената аксиома.");
        term("annotatedProperty", "owl:annotatedProperty", "Кое свойство е описано в пояснената аксиома.");
        term("annotatedTarget", "owl:annotatedTarget", "Стойността в пояснената аксиома.");
        term("label", "rdfs:label", "Име за човек, често на български с xml:lang=\"bg\". Логиката ползва краткото име, екранът може да покаже етикета.");
        term("comment", "rdfs:comment", "Коментар какво означава класът или свойството. Не променя извода.");
        term("subClassOf", "rdfs:subClassOf", "Подклас. Всеки индивид от този клас е и от родителския. Маргарита е именувана пица.");
        term("subPropertyOf", "rdfs:subPropertyOf", "Подсвойство. Всяка двойка на това свойство е двойка и на по-общото.");
        term("domain", "rdfs:domain", "Домейн. Субектът на свойството е от този клас. При hasPrice субектът е храна.");
        term("range", "rdfs:range", "Диапазон. Стойността на свойството е от този клас или тип. При hasTopping стойността е добавка.");
        term("Datatype", "rdfs:Datatype", "Тип данни като низ или число, не клас индивиди.");
        term("seeAlso", "rdfs:seeAlso", "Препратка към свързано описание.");
        term("isDefinedBy", "rdfs:isDefinedBy", "Къде е дефиниран терминът.");
        term("Resource", "rdfs:Resource", "Всичко, което има адрес в RDF.");
        term("type", "rdf:type", "От кой клас е индивидът. Същото се пише и като a в Turtle.");
        term("about", "rdf:about", "Адресът на описвания клас, свойство или индивид.");
        term("resource", "rdf:resource", "Адрес на нещо, към което сочи свойството.");
        term("datatype", "rdf:datatype", "Типът на литерала, например xsd:decimal за цена.");
        term("ID", "rdf:ID", "Кратко име в текущия файл. От него се сглобява адресът.");
        term("Description", "rdf:Description", "Описание на ресурс, без да се казва предварително дали е клас или индивид.");
        term("RDF", "rdf:RDF", "Коренът на RDF/XML файла.");
        term("first", "rdf:first", "Първият елемент в RDF списък.");
        term("rest", "rdf:rest", "Останалата част от RDF списъка.");
        term("nil", "rdf:nil", "Празен списък. Край на rdf:rest.");
        term("parseType", "rdf:parseType", "Как да се чете вложеното съдържание. Collection прави списък.");
        term("nodeID", "rdf:nodeID", "Вътрешно име на анонимен възел, без глобален адрес.");
        term("lang", "xml:lang", "Език на текста. bg е български етикет.");
        xsd("string", "xsd:string", "Низ.");
        xsd("decimal", "xsd:decimal", "Десетично число. Цените в пицарията са такъв тип.");
        xsd("integer", "xsd:integer", "Цяло число.");
        xsd("int", "xsd:int", "Цяло число в обичайния целочислен диапазон.");
        xsd("boolean", "xsd:boolean", "Да или не: true или false.");
        xsd("float", "xsd:float", "Дробно число с плаваща запетая.");
        xsd("double", "xsd:double", "Дробно число с двойна точност.");
        xsd("date", "xsd:date", "Дата без час.");
        xsd("dateTime", "xsd:dateTime", "Дата и час.");
        xsd("nonNegativeInteger", "xsd:nonNegativeInteger", "Цяло число, нула или по-голямо.");
        xsd("anyURI", "xsd:anyURI", "Адрес.");
        term("Declaration", "Declaration", "В OWL/XML обявява име: клас, свойство или индивид.");
        term("SubClassOf", "SubClassOf", "В OWL/XML: този клас е подклас на друг или на ограничение.");
        term("EquivalentClasses", "EquivalentClasses", "В OWL/XML класовете означават едно и също.");
        term("DisjointClasses", "DisjointClasses", "В OWL/XML класовете нямат общи индивиди.");
        term("ObjectSomeValuesFrom", "ObjectSomeValuesFrom", "В OWL/XML същото като some: поне една стойност на обектното свойство.");
        term("ObjectAllValuesFrom", "ObjectAllValuesFrom", "В OWL/XML същото като all: всички стойности са от този клас.");
        term("ObjectHasValue", "ObjectHasValue", "В OWL/XML свойството сочи точно този индивид.");
        term("ObjectIntersectionOf", "ObjectIntersectionOf", "В OWL/XML сечение на класове.");
        term("ObjectUnionOf", "ObjectUnionOf", "В OWL/XML обединение на класове.");
        term("ObjectComplementOf", "ObjectComplementOf", "В OWL/XML допълнение на клас.");
        term("ObjectOneOf", "ObjectOneOf", "В OWL/XML клас от изброени индивиди.");
        term("DataSomeValuesFrom", "DataSomeValuesFrom", "Поне една стойност от даден тип данни.");
        term("DataAllValuesFrom", "DataAllValuesFrom", "Всички данни са от този тип.");
        term("ClassAssertion", "ClassAssertion", "Индивидът принадлежи на този клас.");
        term("ObjectPropertyAssertion", "ObjectPropertyAssertion", "Твърдение, че два индивида са свързани с обектно свойство.");
        term("DataPropertyAssertion", "DataPropertyAssertion", "Твърдение за стойност, например цена.");
        term("AnnotationAssertion", "AnnotationAssertion", "Етикет или коментар към име.");
        term("ObjectPropertyDomain", "ObjectPropertyDomain", "Домейн на обектно свойство.");
        term("ObjectPropertyRange", "ObjectPropertyRange", "Диапазон на обектно свойство.");
        term("DataPropertyDomain", "DataPropertyDomain", "Домейн на свойство за данни.");
        term("DataPropertyRange", "DataPropertyRange", "Диапазон на свойство за данни, обикновено xsd тип.");
        term("SubObjectPropertyOf", "SubObjectPropertyOf", "Това обектно свойство е по-конкретно от друго.");
        term("InverseObjectProperties", "InverseObjectProperties", "Двете свойства са обратни едно на друго.");
        term("FunctionalObjectProperty", "FunctionalObjectProperty", "Обектното свойство има най-много една стойност.");
        term("TransitiveObjectProperty", "TransitiveObjectProperty", "Обектното свойство е транзитивно.");
        term("IRI", "IRI", "Пълният адрес на името.");
        term("AbbreviatedIRI", "AbbreviatedIRI", "Кратко име с представка, например pizzas:Margerita.");
        term("Literal", "Literal", "Конкретна стойност: текст или число.");
        term("Prefix", "Prefix", "Съкращение за началото на адресите в OWL/XML.");
        term("Annotation", "Annotation", "Пояснение към аксиома или име.");
    }

    private OwlVocab() {
    }

    public static @Nullable String html(String prefix, String local, boolean construct) {
        Entry entry = TERMS.get(local);
        if (entry == null) {
            return null;
        }
        if (entry.onlyWithPrefix && !isSchemaPrefix(prefix)) {
            return null;
        }
        if (!entry.onlyWithPrefix && prefix.isBlank() && !construct && !isSchemaPrefix(prefix)) {
            return null;
        }
        String english = explain(local);
        String body = english.isEmpty() ? entry.body : L.t(english, entry.body);
        return "<b>" + escape(entry.title) + "</b><br>" + escape(body);
    }

    private static String explain(String key) {
        return switch (key) {
            case "Class" -> "Class. Describes a group of individuals. Pizza, topping, and category are classes. Subclasses are linked with rdfs:subClassOf or SubClassOf.";
            case "Ontology" -> "The header of the file: the ontology address, its version, and which other ontologies are imported.";
            case "ObjectProperty" -> "Object property. Links an individual to another individual. hasTopping points from a pizza to a topping.";
            case "DatatypeProperty" -> "Data property. Gives an individual a number or text, for example hasPrice.";
            case "AnnotationProperty" -> "Annotation. It does not affect reasoning. Labels and comments that a person reads are annotations.";
            case "NamedIndividual" -> "Named individual. A concrete object, for example one Margherita pizza on the menu.";
            case "Restriction" -> "A restriction on a property. It says how many values the property has, and of what kind, for this class.";
            case "onProperty" -> "Which property is restricted. It sits inside Restriction and points at, for example, hasTopping.";
            case "someValuesFrom" -> "At least one. The class has at least one value of the given kind. hasTopping some MozzarellaTopping means the pizza has mozzarella.";
            case "allValuesFrom" -> "Only these. If the property has values, every one of them is of the given kind.";
            case "hasValue" -> "The property points at exactly this individual or this value.";
            case "minCardinality" -> "The property has at least this many distinct values.";
            case "maxCardinality" -> "The property has at most this many distinct values.";
            case "cardinality" -> "The property has exactly this many values.";
            case "qualifiedCardinality" -> "The count applies only to values of a given class (onClass) or datatype (onDataRange).";
            case "onClass" -> "Which class the cardinality restriction counts.";
            case "onDataRange" -> "Which datatype the cardinality restriction counts.";
            case "intersectionOf" -> "Intersection. An individual must satisfy every listed condition.";
            case "unionOf" -> "Union. It is enough to satisfy one of the conditions.";
            case "complementOf" -> "Complement. Everything that is not in the named class.";
            case "oneOf" -> "The class contains exactly these listed individuals and no others.";
            case "equivalentClass" -> "The two classes have the same individuals. A pizza is often described here by its toppings.";
            case "disjointWith" -> "The classes share no individuals. Something cannot be both at once.";
            case "disjointUnionOf" -> "The class is split into these parts, and the parts do not overlap.";
            case "inverseOf" -> "The inverse property. If hasTopping points from a pizza to a topping, the inverse points from the topping back to the pizza.";
            case "equivalentProperty" -> "The two properties always relate the same pairs.";
            case "propertyDisjointWith" -> "The two properties cannot relate the same pair.";
            case "FunctionalProperty" -> "Functional property. An individual has at most one value. A price is like that.";
            case "InverseFunctionalProperty" -> "Inverse functional. One value points to at most one individual.";
            case "TransitiveProperty" -> "Transitive. If A is related to B and B to C, then A is related to C.";
            case "SymmetricProperty" -> "Symmetric. If A is related to B, then B is related to A.";
            case "AsymmetricProperty" -> "Asymmetric. If A is related to B, then B is not related to A.";
            case "ReflexiveProperty" -> "Reflexive. Every individual is related to itself.";
            case "IrreflexiveProperty" -> "Irreflexive. No individual is related to itself.";
            case "Thing" -> "The most general class. Every individual is owl:Thing.";
            case "Nothing" -> "The empty class. It has no individuals.";
            case "sameAs" -> "The two names are the same individual.";
            case "differentFrom" -> "The two names are different individuals.";
            case "AllDifferent" -> "All the listed individuals are different from each other.";
            case "distinctMembers" -> "The list of individuals inside AllDifferent.";
            case "imports" -> "This ontology also uses another one. The address is the imported ontology.";
            case "versionIRI" -> "The address of exactly this version of the ontology.";
            case "versionInfo" -> "A version note written for a person.";
            case "deprecated" -> "Deprecated. Prefer not to use it in new descriptions.";
            case "hasKey" -> "Key. Individuals in the class are distinguished by these properties.";
            case "propertyChainAxiom" -> "A property chain. Two steps along the chain produce this property.";
            case "Axiom" -> "An axiom with an annotation, often where a price or a label came from.";
            case "annotatedSource" -> "Which individual or class the annotated axiom describes.";
            case "annotatedProperty" -> "Which property the annotated axiom describes.";
            case "annotatedTarget" -> "The value in the annotated axiom.";
            case "label" -> "A name for a person, often with xml:lang. Reasoning uses the short name; the screen can show the label.";
            case "comment" -> "A comment about what the class or property means. It does not change reasoning.";
            case "subClassOf" -> "Subclass. Every individual of this class is also of the parent class. Margherita is a named pizza.";
            case "subPropertyOf" -> "Subproperty. Every pair of this property is also a pair of the more general one.";
            case "domain" -> "Domain. The subject of the property belongs to this class. For hasPrice the subject is food.";
            case "range" -> "Range. The value of the property belongs to this class or datatype. For hasTopping the value is a topping.";
            case "Datatype" -> "A datatype such as a string or a number, not a class of individuals.";
            case "seeAlso" -> "A link to a related description.";
            case "isDefinedBy" -> "Where the term is defined.";
            case "Resource" -> "Anything that has an address in RDF.";
            case "type" -> "Which class the individual belongs to. In Turtle the same fact is written with a.";
            case "about" -> "The address of the class, property, or individual being described.";
            case "resource" -> "The address of the thing the property points to.";
            case "datatype" -> "The type of a literal, for example xsd:decimal for a price.";
            case "ID" -> "A short name in the current file. The address is built from it.";
            case "Description" -> "A description of a resource, without saying in advance whether it is a class or an individual.";
            case "RDF" -> "The root of an RDF/XML file.";
            case "first" -> "The first element of an RDF list.";
            case "rest" -> "The remainder of an RDF list.";
            case "nil" -> "The empty list. The end of rdf:rest.";
            case "parseType" -> "How to read the nested content. Collection builds a list.";
            case "nodeID" -> "An internal name of a blank node, with no global address.";
            case "lang" -> "The language of the text. bg is a Bulgarian label.";
            case "string" -> "A string.";
            case "decimal" -> "A decimal number. Prices in the pizzeria use this type.";
            case "integer" -> "An integer.";
            case "int" -> "An integer in the usual int range.";
            case "boolean" -> "Yes or no: true or false.";
            case "float" -> "A floating-point number.";
            case "double" -> "A double-precision floating-point number.";
            case "date" -> "A date without a time.";
            case "dateTime" -> "A date and a time.";
            case "nonNegativeInteger" -> "An integer that is zero or greater.";
            case "anyURI" -> "An address.";
            case "Declaration" -> "In OWL/XML, declares a name: a class, a property, or an individual.";
            case "SubClassOf" -> "In OWL/XML: this class is a subclass of another class or of a restriction.";
            case "EquivalentClasses" -> "In OWL/XML the classes mean the same thing.";
            case "DisjointClasses" -> "In OWL/XML the classes share no individuals.";
            case "ObjectSomeValuesFrom" -> "In OWL/XML the same as some: at least one value of the object property.";
            case "ObjectAllValuesFrom" -> "In OWL/XML the same as all: every value is from this class.";
            case "ObjectHasValue" -> "In OWL/XML the property points at exactly this individual.";
            case "ObjectIntersectionOf" -> "In OWL/XML, an intersection of classes.";
            case "ObjectUnionOf" -> "In OWL/XML, a union of classes.";
            case "ObjectComplementOf" -> "In OWL/XML, the complement of a class.";
            case "ObjectOneOf" -> "In OWL/XML, a class of enumerated individuals.";
            case "DataSomeValuesFrom" -> "At least one value of a given datatype.";
            case "DataAllValuesFrom" -> "Every data value is of this type.";
            case "ClassAssertion" -> "The individual belongs to this class.";
            case "ObjectPropertyAssertion" -> "A statement that two individuals are linked by an object property.";
            case "DataPropertyAssertion" -> "A statement about a value, for example a price.";
            case "AnnotationAssertion" -> "A label or a comment on a name.";
            case "ObjectPropertyDomain" -> "The domain of an object property.";
            case "ObjectPropertyRange" -> "The range of an object property.";
            case "DataPropertyDomain" -> "The domain of a data property.";
            case "DataPropertyRange" -> "The range of a data property, usually an xsd type.";
            case "SubObjectPropertyOf" -> "This object property is more specific than another.";
            case "InverseObjectProperties" -> "The two properties are inverses of each other.";
            case "FunctionalObjectProperty" -> "The object property has at most one value.";
            case "TransitiveObjectProperty" -> "The object property is transitive.";
            case "IRI" -> "The full address of the name.";
            case "AbbreviatedIRI" -> "A short name with a prefix, for example pizzas:Margherita.";
            case "Literal" -> "A concrete value: text or a number.";
            case "Prefix" -> "An abbreviation for the start of addresses in OWL/XML.";
            case "Annotation" -> "A note on an axiom or a name.";
            default -> "";
        };
    }

    public static java.util.Set<String> names() {
        return java.util.Set.copyOf(TERMS.keySet());
    }

    public static @Nullable String title(String local) {
        Entry entry = TERMS.get(local);
        return entry == null ? null : entry.title;
    }

    public static boolean isSchemaPrefix(String prefix) {
        String value = prefix == null ? "" : prefix.toLowerCase(Locale.ROOT);
        return value.equals("owl") || value.equals("rdf") || value.equals("rdfs")
                || value.equals("xsd") || value.equals("xml");
    }

    private static void term(String key, String title, String body) {
        TERMS.put(key, new Entry(title, body, false));
    }

    private static void xsd(String key, String title, String body) {
        TERMS.put(key, new Entry(title, body, true));
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
