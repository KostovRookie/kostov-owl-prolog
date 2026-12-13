package kostov.owl;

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
        return "<b>" + escape(entry.title) + "</b><br>" + escape(entry.body);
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
