package kostov.jason;

import com.intellij.psi.PsiFile;
import kostov.i18n.L;
import kostov.jcm.JcmLanguage;
import kostov.mas2j.Mas2jLanguage;
import kostov.mas2j.Mas2jTokenTypes;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AgentSpeakDocs {
    public record Tip(String lookup, String summary) {
    }

    private record Entry(String signature, String body) {
    }

    private static final Map<String, Entry> ACTIONS = new LinkedHashMap<>();
    private static final Map<String, Entry> KEYWORDS = new LinkedHashMap<>();
    private static final Map<String, Entry> PROJECT = new LinkedHashMap<>();

    static {
        action(".print", ".print(Аргумент, ...)",
                "Печата в конзолата. Няколко аргумента се извеждат един след друг. Пример: .print(\"Искам пица с \", Topping).");
        action(".println", ".println(Аргумент, ...)",
                "Като .print, но след текста минава на нов ред.");
        action(".printf", ".printf(Формат, Аргументи)",
                "Печата по шаблон. Мястото за стойност в низа се запълва от следващите аргументи.");
        action(".send", ".send(Получател, Перформатив, Съдържание)",
                "Праща съобщение на друг агент. Перформативът казва какво да направи получателят: tell добавя вярване, untell го маха, achieve пуска цел, unachieve я спира, askOne пита за един отговор, askAll пита за всички, tellHow праща план, untellHow маха план. Пример: .send(pizzeria, achieve, offers(Topping)).");
        action(".broadcast", ".broadcast(Перформатив, Съдържание)",
                "Праща същото съобщение на всички известни агенти. Перформативът е като при .send.");
        action(".my_name", ".my_name(Име)",
                "Връща името на текущия агент в променливата.");
        action(".all_names", ".all_names(Списък)",
                "Списък с имената на агентите, които този агент вижда.");
        action(".shuffle", ".shuffle(Списък, Разбъркан)",
                "Първият аргумент е списък. Вторият се унифицира с разбъркана негова подредба. Пример: .shuffle(L, [Topping|_]) взима една случайна добавка.");
        action(".member", ".member(Елемент, Списък)",
                "Истина, ако елементът е в списъка. Ако елементът е свободна променлива, връща елементите един по един.");
        action(".length", ".length(Списък, Брой)",
                "Броят елементи в списъка.");
        action(".nth", ".nth(Индекс, Списък, Елемент)",
                "Елемент на позиция. Индексът започва от 0.");
        action(".concat", ".concat(Първо, Второ, Резултат)",
                "Събира два списъка или два низа в третия аргумент.");
        action(".reverse", ".reverse(Списък, Обърнат)",
                "Обръща реда на елементите.");
        action(".sort", ".sort(Списък, Подреден)",
                "Подрежда списъка.");
        action(".delete", ".delete(Елемент, Списък, Остатък)",
                "Маха елемента от списъка.");
        action(".prefix", ".prefix(Начало, ЦялСписък)",
                "Първият списък е началото на втория.");
        action(".suffix", ".suffix(Край, ЦялСписък)",
                "Първият списък е краят на втория.");
        action(".sublist", ".sublist(Част, Списък)",
                "Частта се среща като непрекъснат къс в списъка.");
        action(".substring", ".substring(Част, Низ)",
                "Частта се среща в низа.");
        action(".lower_case", ".lower_case(Текст, МалкиБукви)",
                "Прави буквите малки.");
        action(".upper_case", ".upper_case(Текст, ГлавниБукви)",
                "Прави буквите главни.");
        action(".empty", ".empty(Списък)",
                "Истина, когато списъкът е празен.");
        action(".union", ".union(A, B, Обединение)",
                "Елементите, които са в A или в B.");
        action(".intersection", ".intersection(A, B, Сечение)",
                "Елементите, които са и в двата списъка.");
        action(".difference", ".difference(A, B, Разлика)",
                "Елементите от A, които ги няма в B.");
        action(".min", ".min(Списък, НайМалко)",
                "Най-малката стойност в списъка.");
        action(".max", ".max(Списък, НайГолямо)",
                "Най-голямата стойност в списъка.");
        action(".random", ".random(Стойност)",
                "Слага случайно число. .random(X) дава дроб между 0 и 1. .random(N, X) и .random(От, До, X) ограничават интервала. Резултатът трябва да е променлива.");
        action(".date", ".date(Година, Месец, Ден)",
                "Текущата дата. Свободните аргументи се попълват, зададените се проверяват.");
        action(".time", ".time(Час, Минута, Секунда)",
                "Текущият час.");
        action(".wait", ".wait(Милисекунди)",
                "Спира плана за дадените милисекунди или докато се появи събитието, ако аргументът е цел като \"+!провери\".");
        action(".at", ".at(Кога, Събитие)",
                "Насрочва събитие. Пример: .at(\"now + 2 s\", \"+!check\").");
        action(".abolish", ".abolish(Вярване)",
                "Маха от базата вярванията, които пасват на шаблона.");
        action(".desire", ".desire(Цел)",
                "Истина, ако целта още е желание: агентът я гони или я чака.");
        action(".intend", ".intend(Цел)",
                "Истина, ако агентът вече изпълнява план за тази цел.");
        action(".drop_desire", ".drop_desire(Цел)",
                "Отказва се от желанието и спира намеренията за него.");
        action(".drop_intention", ".drop_intention(Цел)",
                "Спира текущото намерение за тази цел.");
        action(".drop_all_desires", ".drop_all_desires",
                "Маха всички желания.");
        action(".drop_all_intentions", ".drop_all_intentions",
                "Спира всички намерения.");
        action(".drop_all_events", ".drop_all_events",
                "Изчиства опашката от събития.");
        action(".drop_event", ".drop_event(Събитие)",
                "Маха конкретно чакащо събитие.");
        action(".succeed_goal", ".succeed_goal(Цел)",
                "Приключва целта като успешна и спира плана, който я гони.");
        action(".fail_goal", ".fail_goal(Цел)",
                "Проваля целта. Ако има план за -!цел, той поема грешката.");
        action(".fail", ".fail",
                "Проваля текущата стъпка на плана.");
        action(".current_intention", ".current_intention(Намерение)",
                "Връща намерението, което се изпълнява в момента.");
        action(".suspend", ".suspend(Намерение)",
                "Временно спира намерение.");
        action(".resume", ".resume(Намерение)",
                "Пусна спряно намерение.");
        action(".findall", ".findall(Шаблон, Условие, Списък)",
                "Събира в списък всички шаблони, за които условието е истина.");
        action(".setof", ".setof(Шаблон, Условие, Списък)",
                "Като .findall, но без повторения и подредено.");
        action(".count", ".count(Условие, Брой)",
                "Колко решения има условието.");
        action(".eval", ".eval(Израз, Резултат)",
                "Пресмята аритметичен или логически израз и унифицира резултата.");
        action(".add_plan", ".add_plan(План)",
                "Добавя план в библиотеката на агента, докато работи.");
        action(".remove_plan", ".remove_plan(Етикет)",
                "Маха план по етикета му.");
        action(".relevant_plans", ".relevant_plans(Събитие, Списък)",
                "Плановете, чиято глава пасва на събитието.");
        action(".list_plans", ".list_plans(Списък)",
                "Всички планове на агента.");
        action(".term2string", ".term2string(Терм, Низ)",
                "Превръща терм в низ или низ обратно в терм.");
        action(".atom", ".atom(Терм)",
                "Истина, ако термът е атом: дума, започваща с малка буква.");
        action(".number", ".number(Терм)",
                "Истина, ако термът е число.");
        action(".string", ".string(Терм)",
                "Истина, ако термът е низ в кавички.");
        action(".list", ".list(Терм)",
                "Истина, ако термът е списък.");
        action(".structure", ".structure(Терм)",
                "Истина, ако термът е структура с аргументи, например offers(X).");
        action(".literal", ".literal(Терм)",
                "Истина, ако термът е литерал.");
        action(".ground", ".ground(Терм)",
                "Истина, ако в терма няма свободни променливи.");
        action(".create_agent", ".create_agent(Име, Файл)",
                "Създава нов агент от .asl файл.");
        action(".kill_agent", ".kill_agent(Име)",
                "Спира агент.");
        action(".save_agent", ".save_agent(Файл)",
                "Записва текущите вярвания и планове във файл.");
        action(".stopMAS", ".stopMAS",
                "Спира цялата многоагентна система.");
        action(".perceive", ".perceive",
                "Поисква ново възприятие от средата.");
        action(".include", ".include(Файл)",
                "Зарежда друг .asl файл в този агент.");
        action(".df_register", ".df_register(Услуга)",
                "Записва агента в указателя, че предлага услуга.");
        action(".df_search", ".df_search(Услуга, Агенти)",
                "Търси кой агент предлага услугата.");
        action(".df_deregister", ".df_deregister(Услуга)",
                "Маха услугата от указателя.");
        action(".version", ".version(Текст)",
                "Версията на Jason.");
        action(".head", ".head(Списък, Първи)",
                "Първият елемент на списъка.");
        keyword("true", "true", "Празно условие, което винаги успява. Празен контекст на план се пише : true.");
        keyword("false", "false", "Условие, което винаги се проваля.");
        keyword("not", "not Условие", "Истина, когато условието не може да се изведе от вярванията. В контекста стои след двоеточието.");
        keyword("div", "A div B", "Целочислено деление.");
        keyword("mod", "A mod B", "Остатък от деление.");
        keyword("include", "{ include(\"файл.asl\") }", "Вмъква друг файл с агентски код.");
        keyword("begin", "begin ... end", "Начало на блок, често около пространство от имена.");
        keyword("end", "end", "Край на блока, отворен с begin.");
        keyword("namespace", "namespace", "Именува група вярвания и планове, за да не се смесват с другите.");
        keyword("global", "global", "Пространството от имена се вижда и от другите модули.");
        keyword("local", "local", "Пространството от имена остава само в този файл.");
        keyword("source", "[source(агент)]", "Анотация кой агент е изпратил вярването или целта. В плана се пише, за да се реагира само на съобщение от определен агент.");
        project("MAS", "MAS име { ... }", "Име на многоагентната система. След него във фигурни скоби са средата и агентите.");
        project("agents", "agents: име; друго #брой;", "Списък на агентите. Име търси файл име.asl в същата папка. #5 пуска пет копия.");
        project("environment", "environment: Клас", "Java класът на средата. Той дава възприятията и изпълнява външните действия.");
        project("infrastructure", "infrastructure: Centralised", "Как се пускат агентите. Centralised ги държи в един процес.");
        project("Centralised", "infrastructure: Centralised", "Всички агенти вървят в една програма, на една машина.");
        project("executionControl", "executionControl: Клас", "Допълнителен контрол върху стъпките на агентите, полезен при демонстрация.");
        project("classpath", "classpath: \"път\"", "Къде са Java класовете на средата и архитектурите.");
        project("aslSourcePath", "aslSourcePath: \"път\"", "Папка с .asl файловете, ако не са до .mas2j файла.");
        project("agentClass", "име agentClass Клас", "Java клас, който замества стандартния агент на Jason.");
        project("agentArchClass", "име agentArchClass Клас", "Архитектура: как агентът възприема, праща съобщения и върши външни действия.");
        project("beliefBaseClass", "име beliefBaseClass Клас", "Друга реализация на базата с вярвания.");
        project("goals", "goals: стартирай", "Цели, които агентът получава при пускане.");
        project("beliefs", "beliefs: факт", "Вярвания, с които агентът тръгва.");
        project("at", "име at \"хост\"", "На коя машина да се пусне агентът.");
        project("verbose", "verbose: 2", "Колко подробни да са логовете.");
        project("discard", "discard: ...", "Кои събития да се игнорират.");
        project("mas", "mas име { ... }", "В .jcm файл: име на JaCaMo проекта.");
        project("agent", "agent име { ... }", "В .jcm: един агент, неговите цели, вярвания и организация.");
        project("workspace", "workspace име { ... }", "Работно пространство на CArtAgO, в което живеят артефактите.");
        project("artifact", "artifact име: Клас", "Артефакт в средата. Агентите го ползват като инструмент.");
        project("organisation", "organisation име", "Организация по Moise: групи, схеми и роли.");
        project("group", "group име", "Група в организацията.");
        project("scheme", "scheme име", "Схема със социални цели.");
        project("roles", "roles: готвач, клиент", "Роли, които агентът може да поеме.");
        project("join", "join група", "Агентът влиза в групата.");
        project("focus", "focus: артефакт", "Агентът наблюдава артефакта и получава събитията му.");
        project("platform", "platform: ...", "Къде се изпълнява JaCaMo системата.");
        project("uses", "uses: ...", "Коя организация или артефакт ползва агентът.");
        project("instances", "instances: брой", "Колко копия от агента да се пуснат.");
        project("asl-path", "asl-path: път", "Папка с AgentSpeak файловете.");
        project("class-path", "class-path: път", "Папка с Java класовете.");
        project("ag-class", "ag-class: Клас", "Java клас на агента.");
        project("ag-arch", "ag-arch: Клас", "Архитектура на агента.");
        project("ag-bb-class", "ag-bb-class: Клас", "Клас на базата с вярвания.");
        project("players", "players: ...", "Кой участва в схемата или групата.");
        project("responsible-for", "responsible-for: ...", "Коя група отговаря за схемата.");
        project("debug", "debug", "Пуснато е проследяване на този агент или артефакт.");
    }

    private AgentSpeakDocs() {
    }

    public static List<Tip> actions() {
        List<Tip> tips = new ArrayList<>();
        ACTIONS.forEach((name, entry) -> tips.add(new Tip(name, body(name, entry))));
        return tips;
    }

    public static @Nullable String hover(PsiFile file, int offset) {
        if (file.getTextLength() > 256 * 1024 || offset < 0 || offset >= file.getTextLength()) {
            return null;
        }
        String text = file.getText();
        if (insideString(text, offset)) {
            return null;
        }
        if (file.getLanguage().isKindOf(JasonLanguage.INSTANCE)) {
            return jason(text, offset);
        }
        if (file.getLanguage().isKindOf(Mas2jLanguage.INSTANCE) || file.getLanguage().isKindOf(JcmLanguage.INSTANCE)) {
            return project(text, offset);
        }
        return null;
    }

    private static @Nullable String jason(String text, int offset) {
        String token = word(text, offset);
        if (token == null) {
            return null;
        }
        if (token.startsWith(".")) {
            String name = token.toLowerCase(Locale.ROOT);
            Entry action = ACTIONS.get(name);
            if (action != null) {
                return page(token, L.t("internal action", "вътрешно действие"), sig(name, action), body(name, action), null);
            }
            return page(token, L.t("internal action", "вътрешно действие"), token + "(...)",
                    L.t("Name of an internal action. It is not in the Jason standard library. It is defined in Java and called with a leading dot.",
                            "Име на вътрешно действие. Няма го в стандартната библиотека на Jason. Дефинира се в Java и се вика с точка отпред."),
                    null);
        }
        Entry keyword = KEYWORDS.get(token);
        if (keyword != null) {
            return page(token, L.t("keyword", "ключова дума"), sig(token, keyword), body(token, keyword), null);
        }
        String glued = glue(text, offset);
        Entry operator = operator(glued);
        if (operator != null) {
            return page(glued, L.t("operator", "оператор"), operator.signature, operator.body, null);
        }
        if (isVariable(token)) {
            return variable(text, offset, token);
        }
        if (isAtom(token)) {
            return atom(text, token);
        }
        return null;
    }

    private static @Nullable String project(String text, int offset) {
        String token = word(text, offset);
        if (token == null) {
            return null;
        }
        if ("#".equals(token)) {
            return page("#", L.t("agent count", "брой агенти"), L.t("name #count", "име #брой"),
                    L.t("How many copies of the agent to start. client #5 starts five clients.",
                            "Колко копия от агента да тръгнат. client #5 пуска пет клиента."), null);
        }
        Entry entry = PROJECT.get(token);
        if (entry == null && Mas2jTokenTypes.KEYWORDS.contains(token)) {
            return page(token, L.t("project section", "част от проекта"), token,
                    L.t("A keyword in the JaCaMo project file.",
                            "Ключова дума във файла на JaCaMo проекта."), null);
        }
        if (entry == null) {
            if (token.matches("[A-Za-z_]\\w*")) {
                return page(token, L.t("name", "име"), token,
                        L.t("A name in the JaCaMo project. Under agents: this is an agent and its file is " + token + ".asl. After environment: this is the Java class of the environment.",
                                "Име в JaCaMo проекта. Под agents: това е агент и файлът му е " + token + ".asl. След environment: това е Java клас на средата."),
                        null);
            }
            return null;
        }
        return page(token, L.t("project section", "част от проекта"), sig(token, entry), body(token, entry), null);
    }

    private static @Nullable String variable(String text, int offset, String name) {
        if ("_".equals(name)) {
            return page("_", L.t("anonymous variable", "анонимна променлива"), "_",
                    L.t("Matches anything and the value is discarded. In [Topping|_] the underscore is the tail of the list, which is not needed.",
                            "Пасва на каквото и да е и стойността се изхвърля. В [Topping|_] подчертата е опашката на списъка, която не ни трябва."),
                    null);
        }
        int[] range = clause(text, offset);
        String clause = text.substring(range[0], range[1]).trim();
        int times = 0;
        Matcher matcher = Pattern.compile("\\b" + Pattern.quote(name) + "\\b").matcher(clause);
        while (matcher.find()) {
            times++;
        }
        String body = L.t(
                "A Jason variable. It starts with a capital letter or with _. Its value comes from unification: a plan head, a context, or an internal action. In this clause it occurs " + times + " times.",
                "Променлива в Jason. Започва с главна буква или с _. Стойността идва от унификация: глава на план, контекст или вътрешно действие. В тази клауза се среща " + times + " пъти.");
        String shown = clause.length() > 400 ? clause.substring(0, 400) + "…" : clause;
        return page(name, L.t("variable", "променлива"), name, body, shown);
    }

    private static String atom(String text, String name) {
        Entry performative = performative(name);
        if (performative != null) {
            return page(name, L.t("performative", "перформатив"), performative.signature, performative.body, null);
        }
        List<String> plans = new ArrayList<>();
        Matcher matcher = Pattern.compile("(?m)^\\s*([+\\-][!?])?" + Pattern.quote(name) + "\\b.*$").matcher(text);
        while (matcher.find() && plans.size() < 6) {
            plans.add(matcher.group().strip());
        }
        String body = plans.isEmpty()
                ? L.t("An atom. It may be the name of a belief, a goal, an external action, or an argument. This file has no plan with that name.",
                "Атом. Може да е име на вярване, цел, външно действие или аргумент. Няма план с това име в текущия файл.")
                : L.t("The name of a belief, a goal, or a plan. This file has lines like these.",
                "Име на вярване, цел или план. В този файл има такива редове.");
        String extra = plans.isEmpty() ? null : String.join("\n", plans);
        return page(name, L.t("atom", "атом"), name, body, extra);
    }

    private static @Nullable Entry performative(String name) {
        return switch (name) {
            case "tell" -> new Entry("tell", L.t("The receiver adds the content as a belief.", "Получателят добавя съдържанието като вярване."));
            case "untell" -> new Entry("untell", L.t("The receiver removes that belief.", "Получателят маха това вярване."));
            case "achieve" -> new Entry("achieve", L.t("The receiver gets a goal to achieve, as if +!goal had appeared.", "Получателят получава цел за постигане, все едно се е появило +!цел."));
            case "unachieve" -> new Entry("unachieve", L.t("The receiver drops the goal.", "Получателят се отказва от целта."));
            case "askOne" -> new Entry("askOne", L.t("Asks for one matching belief. The answer is waited for.", "Пита за едно вярване, което пасва. Отговорът се чака."));
            case "askAll" -> new Entry("askAll", L.t("Asks for every belief that matches.", "Пита за всички вярвания, които пасват."));
            case "tellHow" -> new Entry("tellHow", L.t("Sends a plan to the other agent.", "Праща план на другия агент."));
            case "untellHow" -> new Entry("untellHow", L.t("Tells the other agent to remove a plan.", "Кара другия агент да махне план."));
            case "askHow" -> new Entry("askHow", L.t("Asks which plans the other agent has for an event.", "Пита какви планове има другият за дадено събитие."));
            default -> null;
        };
    }

    private static @Nullable Entry operator(String glued) {
        return switch (glued) {
            case "+!" -> new Entry(L.t("+!goal", "+!цел"), L.t("Adds an achievement goal. The plan +!start is chosen when the agent wants to achieve start.", "Добавяне на цел за постигане. Планът +!старт се избира, когато агентът поиска да постигне старт."));
            case "-!" -> new Entry(L.t("-!goal", "-!цел"), L.t("An achievement goal has failed. A plan here repairs the failure.", "Целта за постигане се е провалила. Тук се пише план, който оправя грешката."));
            case "+?" -> new Entry(L.t("+?goal", "+?цел"), L.t("A test goal. The plan says how to establish a belief when it is not already known.", "Цел за проверка. Планът отговаря как да се установи вярване, ако го няма готово."));
            case "-?" -> new Entry(L.t("-?goal", "-?цел"), L.t("The test has failed.", "Проверката се е провалила."));
            case "<-" -> new Entry(L.t("context <- body", "контекст <- тяло"), L.t("Starts the plan body. The steps after the arrow run when the context is true.", "Започва тялото на плана. Стъпките след стрелката се изпълняват, ако контекстът е истина."));
            case ":-" -> new Entry(L.t("head :- body", "глава :- тяло"), L.t("A rule, as in Prolog. The head is true when the body is true.", "Правило, както в Prolog. Главата е истина, ако тялото е истина."));
            case "+" -> new Entry(L.t("+belief", "+вярване"), L.t("A belief was added. The plan +likes(X) runs when such a belief appears.", "Добавяне на вярване. Планът +харесва(X) тръгва, когато такова вярване се появи."));
            case "-" -> new Entry(L.t("-belief", "-вярване"), L.t("A belief was removed. The plan runs when the belief disappears.", "Махане на вярване. Планът тръгва, когато вярването изчезне."));
            case "!" -> new Entry(L.t("!goal", "!цел"), L.t("An achievement goal. In a body, !order makes the agent run a subgoal.", "Цел за постигане. В тялото !поръчай кара агента да изпълни подцел."));
            case "?" -> new Entry(L.t("?goal", "?цел"), L.t("A test goal. ?price(X) asks whether the belief can be established.", "Цел за проверка. ?цена(X) пита дали вярването може да се установи."));
            case "&" -> new Entry("A & B", L.t("Both conditions must be true.", "И двете условия трябва да са истина."));
            case "|" -> new Entry("A | B", L.t("One of the conditions is enough.", "Стига едното условие да е истина."));
            case ";" -> new Entry(L.t("step;", "стъпка;"), L.t("Ends one step in the body. The next step runs if this one succeeded.", "Край на една стъпка в тялото. Следващата тръгва, ако тази е успяла."));
            case "." -> new Entry(L.t("plan.", "план."), L.t("The period closes a plan, a rule, or a fact.", "Точката затваря плана, правилото или факта."));
            case "=" -> new Entry(L.t("X = term", "X = терм"), L.t("Unification. The variable takes the value, or the two sides must match.", "Унификация. Променливата поема стойността или двете страни трябва да паснат."));
            case "==" -> new Entry("A == B", L.t("Structural equality. It does not bind a free variable.", "Структурно равенство, без да дава стойност на свободна променлива."));
            case "\\==" -> new Entry("A \\== B", L.t("The two sides are not structurally equal.", "Двете страни не са структурно равни."));
            case "=<" -> new Entry("A =< B", L.t("Less than or equal. Jason writes =<, not <=.", "По-малко или равно. В Jason се пише =<, а не <=."));
            case ">=" -> new Entry("A >= B", L.t("Greater than or equal.", "По-голямо или равно."));
            case "<" -> new Entry("A < B", L.t("Less than.", "По-малко."));
            case ">" -> new Entry("A > B", L.t("Greater than.", "По-голямо."));
            case "~" -> new Entry(L.t("~literal", "~литерал"), L.t("Strong negation. The agent believes the literal is false.", "Силно отрицание. Агентът вярва, че литералът е неверен."));
            case ":" -> new Entry(L.t("event : context", "събитие : контекст"), L.t("Separates the plan event from the context in which the plan applies.", "Отделя събитието на плана от контекста, в който планът е приложим."));
            default -> null;
        };
    }

    private static String glue(String text, int offset) {
        int start = offset;
        int end = offset + 1;
        while (start > 0 && glue(text.charAt(start - 1))) {
            start--;
        }
        while (end < text.length() && glue(text.charAt(end))) {
            end++;
        }
        if (start < text.length() && text.charAt(start) == '.' && end > start + 1 && Character.isLetter(text.charAt(start + 1))) {
            return ".";
        }
        return text.substring(start, Math.min(end, start + 3));
    }

    private static boolean glue(char c) {
        return "<>-+=\\:+!?".indexOf(c) >= 0 || c == '&' || c == '|' || c == '~';
    }

    private static int[] clause(String text, int offset) {
        int start = 0;
        boolean quote = false;
        for (int i = 0; i < offset && i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '"') {
                quote = !quote;
            }
            if (!quote && c == '.' && (i + 1 >= text.length() || !Character.isLetter(text.charAt(i + 1)))) {
                start = i + 1;
            }
        }
        quote = false;
        int end = text.length();
        for (int i = offset; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '"') {
                quote = !quote;
            }
            if (!quote && c == '.' && (i + 1 >= text.length() || !Character.isLetter(text.charAt(i + 1)))) {
                end = i + 1;
                break;
            }
        }
        return new int[]{start, end};
    }

    private static @Nullable String word(String text, int offset) {
        if (offset < 0 || offset >= text.length()) {
            return null;
        }
        char current = text.charAt(offset);
        if (Character.isWhitespace(current)) {
            return null;
        }
        if (current == '.' && offset + 1 < text.length() && Character.isLetter(text.charAt(offset + 1))) {
            int end = offset + 2;
            while (end < text.length() && (Character.isLetterOrDigit(text.charAt(end)) || text.charAt(end) == '_')) {
                end++;
            }
            return text.substring(offset, end);
        }
        if (Character.isLetterOrDigit(current) || current == '_') {
            int start = offset;
            int end = offset + 1;
            while (start > 0 && (Character.isLetterOrDigit(text.charAt(start - 1)) || text.charAt(start - 1) == '_')) {
                start--;
            }
            if (start > 0 && text.charAt(start - 1) == '.') {
                start--;
            }
            while (end < text.length() && (Character.isLetterOrDigit(text.charAt(end)) || text.charAt(end) == '_')) {
                end++;
            }
            return text.substring(start, end);
        }
        return String.valueOf(current);
    }

    private static boolean isVariable(String token) {
        return "_".equals(token) || (!token.isEmpty() && (Character.isUpperCase(token.charAt(0)) || token.charAt(0) == '_'));
    }

    private static boolean insideString(String text, int offset) {
        boolean quote = false;
        int end = Math.min(offset, text.length());
        for (int i = 0; i < end; i++) {
            if (text.charAt(i) == '"' && (i == 0 || text.charAt(i - 1) != '\\')) {
                quote = !quote;
            }
        }
        return quote;
    }

    private static boolean isAtom(String token) {
        return !token.isEmpty() && Character.isLowerCase(token.charAt(0));
    }

    private static String page(String title, String kind, String signature, String body, @Nullable String extra) {
        StringBuilder html = new StringBuilder("<html><body style='width:420px'><b>");
        html.append(escape(title)).append("</b> <i>").append(escape(kind)).append("</i><br><code>");
        html.append(escape(signature)).append("</code><br>").append(escape(body));
        if (extra != null && !extra.isBlank()) {
            html.append("<br><pre>").append(escape(extra)).append("</pre>");
        }
        return html.append("</body></html>").toString();
    }

    private static String sig(String name, Entry entry) {
        String english = englishSignature(name);
        return english == null ? entry.signature : L.t(english, entry.signature);
    }

    private static String body(String name, Entry entry) {
        String english = englishBody(name);
        return english == null ? entry.body : L.t(english, entry.body);
    }

    private static String englishSignature(String name) {
        return switch (name) {
            case ".print", ".println" -> name + "(Argument, ...)";
            case ".printf" -> ".printf(Format, Arguments)";
            case ".send" -> ".send(Receiver, Performative, Content)";
            case ".broadcast" -> ".broadcast(Performative, Content)";
            case ".my_name" -> ".my_name(Name)";
            case ".all_names" -> ".all_names(List)";
            case ".shuffle" -> ".shuffle(List, Shuffled)";
            case ".member" -> ".member(Element, List)";
            case ".length" -> ".length(List, Count)";
            case ".nth" -> ".nth(Index, List, Element)";
            case ".concat" -> ".concat(First, Second, Result)";
            case ".reverse" -> ".reverse(List, Reversed)";
            case ".sort" -> ".sort(List, Sorted)";
            case ".delete" -> ".delete(Element, List, Rest)";
            case ".prefix" -> ".prefix(Start, WholeList)";
            case ".suffix" -> ".suffix(End, WholeList)";
            case ".sublist" -> ".sublist(Part, List)";
            case ".substring" -> ".substring(Part, String)";
            case ".lower_case" -> ".lower_case(Text, Lowercase)";
            case ".upper_case" -> ".upper_case(Text, Uppercase)";
            case ".empty" -> ".empty(List)";
            case ".union" -> ".union(A, B, Union)";
            case ".intersection" -> ".intersection(A, B, Intersection)";
            case ".difference" -> ".difference(A, B, Difference)";
            case ".min" -> ".min(List, Smallest)";
            case ".max" -> ".max(List, Largest)";
            case ".random" -> ".random(Value)";
            case ".date" -> ".date(Year, Month, Day)";
            case ".time" -> ".time(Hour, Minute, Second)";
            case ".wait" -> ".wait(Milliseconds)";
            case ".at" -> ".at(When, Event)";
            case ".abolish" -> ".abolish(Belief)";
            case ".desire", ".intend", ".drop_desire", ".drop_intention", ".succeed_goal", ".fail_goal" -> name + "(Goal)";
            case ".drop_event" -> ".drop_event(Event)";
            case ".current_intention", ".suspend", ".resume" -> name + "(Intention)";
            case ".findall", ".setof" -> name + "(Template, Condition, List)";
            case ".count" -> ".count(Condition, Count)";
            case ".eval" -> ".eval(Expression, Result)";
            case ".add_plan" -> ".add_plan(Plan)";
            case ".remove_plan" -> ".remove_plan(Label)";
            case ".relevant_plans" -> ".relevant_plans(Event, List)";
            case ".list_plans" -> ".list_plans(List)";
            case ".term2string" -> ".term2string(Term, String)";
            case ".create_agent" -> ".create_agent(Name, File)";
            case ".kill_agent" -> ".kill_agent(Name)";
            case ".save_agent" -> ".save_agent(File)";
            case ".include" -> ".include(File)";
            case ".df_register", ".df_deregister" -> name + "(Service)";
            case ".df_search" -> ".df_search(Service, Agents)";
            case ".version" -> ".version(Text)";
            case ".head" -> ".head(List, First)";
            case "not" -> "not Condition";
            case "div" -> "A div B";
            case "mod" -> "A mod B";
            case "include" -> "{ include(\"file.asl\") }";
            case "source" -> "[source(agent)]";
            case "MAS" -> "MAS name { ... }";
            case "agents" -> "agents: name; other #count;";
            case "environment" -> "environment: Class";
            case "infrastructure" -> "infrastructure: Centralised";
            case "Centralised" -> "infrastructure: Centralised";
            case "executionControl" -> "executionControl: Class";
            case "classpath" -> "classpath: \"path\"";
            case "aslSourcePath" -> "aslSourcePath: \"path\"";
            case "agentClass" -> "name agentClass Class";
            case "agentArchClass" -> "name agentArchClass Class";
            case "beliefBaseClass" -> "name beliefBaseClass Class";
            case "goals" -> "goals: start";
            case "beliefs" -> "beliefs: fact";
            case "at" -> "name at \"host\"";
            case "verbose" -> "verbose: 2";
            case "mas" -> "mas name { ... }";
            case "agent" -> "agent name { ... }";
            case "workspace" -> "workspace name { ... }";
            case "artifact" -> "artifact name: Class";
            case "organisation" -> "organisation name";
            case "group" -> "group name";
            case "scheme" -> "scheme name";
            case "roles" -> "roles: cook, client";
            case "join" -> "join group";
            case "focus" -> "focus: artifact";
            case "asl-path" -> "asl-path: path";
            case "class-path" -> "class-path: path";
            case "ag-class", "ag-arch", "ag-bb-class" -> name + ": Class";
            default -> null;
        };
    }

    private static String englishBody(String name) {
        return switch (name) {
            case ".print" -> "Prints to the console. Several arguments are written one after another. Example: .print(\"I want a pizza with \", Topping).";
            case ".println" -> "Like .print, then moves to the next line.";
            case ".printf" -> "Prints from a format string. Placeholders in the string are filled by the following arguments.";
            case ".send" -> "Sends a message to another agent. The performative says what the receiver should do: tell adds a belief, untell removes it, achieve starts a goal, unachieve stops it, askOne asks for one answer, askAll asks for all of them, tellHow sends a plan, untellHow removes a plan. Example: .send(pizzeria, achieve, offers(Topping)).";
            case ".broadcast" -> "Sends the same message to every known agent. The performative is the same as in .send.";
            case ".my_name" -> "Binds the current agent's name to the variable.";
            case ".all_names" -> "A list of the names of the agents this agent can see.";
            case ".shuffle" -> "The first argument is a list. The second is unified with a shuffled copy. Example: .shuffle(L, [Topping|_]) takes one random topping.";
            case ".member" -> "True when the element is in the list. If the element is a free variable, it returns the elements one by one.";
            case ".length" -> "The number of elements in the list.";
            case ".nth" -> "The element at a position. The index starts at 0.";
            case ".concat" -> "Joins two lists or two strings into the third argument.";
            case ".reverse" -> "Reverses the order of the elements.";
            case ".sort" -> "Sorts the list.";
            case ".delete" -> "Removes the element from the list.";
            case ".prefix" -> "The first list is the start of the second.";
            case ".suffix" -> "The first list is the end of the second.";
            case ".sublist" -> "The part occurs as a contiguous slice of the list.";
            case ".substring" -> "The part occurs in the string.";
            case ".lower_case" -> "Makes the letters lowercase.";
            case ".upper_case" -> "Makes the letters uppercase.";
            case ".empty" -> "True when the list is empty.";
            case ".union" -> "The elements that are in A or in B.";
            case ".intersection" -> "The elements that are in both lists.";
            case ".difference" -> "The elements of A that are not in B.";
            case ".min" -> "The smallest value in the list.";
            case ".max" -> "The largest value in the list.";
            case ".random" -> "Binds a random number. .random(X) gives a fraction between 0 and 1. .random(N, X) and .random(From, To, X) limit the range. The result must be a variable.";
            case ".date" -> "The current date. Free arguments are filled in; given arguments are checked.";
            case ".time" -> "The current time.";
            case ".wait" -> "Pauses the plan for the given milliseconds, or until the event appears when the argument is a goal such as \"+!check\".";
            case ".at" -> "Schedules an event. Example: .at(\"now + 2 s\", \"+!check\").";
            case ".abolish" -> "Removes beliefs that match the pattern.";
            case ".desire" -> "True if the goal is still a desire: the agent is pursuing it or waiting for it.";
            case ".intend" -> "True if the agent is already running a plan for this goal.";
            case ".drop_desire" -> "Drops the desire and stops the intentions for it.";
            case ".drop_intention" -> "Stops the current intention for this goal.";
            case ".drop_all_desires" -> "Removes every desire.";
            case ".drop_all_intentions" -> "Stops every intention.";
            case ".drop_all_events" -> "Clears the event queue.";
            case ".drop_event" -> "Removes one waiting event.";
            case ".succeed_goal" -> "Finishes the goal as successful and stops the plan that was pursuing it.";
            case ".fail_goal" -> "Fails the goal. If there is a plan for -!goal, that plan handles the failure.";
            case ".fail" -> "Fails the current step of the plan.";
            case ".current_intention" -> "Returns the intention that is running now.";
            case ".suspend" -> "Pauses an intention.";
            case ".resume" -> "Resumes a paused intention.";
            case ".findall" -> "Collects into a list every template for which the condition is true.";
            case ".setof" -> "Like .findall, without duplicates and sorted.";
            case ".count" -> "How many solutions the condition has.";
            case ".eval" -> "Evaluates an arithmetic or logical expression and unifies the result.";
            case ".add_plan" -> "Adds a plan to the agent's library while it is running.";
            case ".remove_plan" -> "Removes a plan by its label.";
            case ".relevant_plans" -> "The plans whose head matches the event.";
            case ".list_plans" -> "Every plan of the agent.";
            case ".term2string" -> "Turns a term into a string, or a string back into a term.";
            case ".atom" -> "True if the term is an atom: a word that starts with a lowercase letter.";
            case ".number" -> "True if the term is a number.";
            case ".string" -> "True if the term is a quoted string.";
            case ".list" -> "True if the term is a list.";
            case ".structure" -> "True if the term is a structure with arguments, for example offers(X).";
            case ".literal" -> "True if the term is a literal.";
            case ".ground" -> "True if the term has no free variables.";
            case ".create_agent" -> "Creates a new agent from an .asl file.";
            case ".kill_agent" -> "Stops an agent.";
            case ".save_agent" -> "Writes the current beliefs and plans to a file.";
            case ".stopMAS" -> "Stops the whole multi-agent system.";
            case ".perceive" -> "Asks the environment for a new perception.";
            case ".include" -> "Loads another .asl file into this agent.";
            case ".df_register" -> "Registers the agent in the directory as offering a service.";
            case ".df_search" -> "Finds which agent offers the service.";
            case ".df_deregister" -> "Removes the service from the directory.";
            case ".version" -> "The Jason version.";
            case ".head" -> "The first element of the list.";
            case "true" -> "An empty condition that always succeeds. An empty plan context is written : true.";
            case "false" -> "A condition that always fails.";
            case "not" -> "True when the condition cannot be inferred from the beliefs. In a context it stands after the colon.";
            case "div" -> "Integer division.";
            case "mod" -> "The remainder of a division.";
            case "include" -> "Inserts another file of agent code.";
            case "begin" -> "The start of a block, often around a namespace.";
            case "end" -> "The end of the block opened by begin.";
            case "namespace" -> "Names a group of beliefs and plans so they do not mix with the others.";
            case "global" -> "The namespace is visible to the other modules.";
            case "local" -> "The namespace stays inside this file.";
            case "source" -> "An annotation of which agent sent the belief or the goal. It is written in a plan so the agent reacts only to a message from a particular agent.";
            case "MAS" -> "The name of the multi-agent system. The environment and the agents follow inside the braces.";
            case "agents" -> "The list of agents. A name looks for name.asl in the same folder. #5 starts five copies.";
            case "environment" -> "The Java class of the environment. It provides perceptions and runs external actions.";
            case "infrastructure" -> "How the agents are started. Centralised keeps them in one process.";
            case "Centralised" -> "All agents run in one program, on one machine.";
            case "executionControl" -> "Extra control over the agents' steps, useful for a demonstration.";
            case "classpath" -> "Where the Java classes of the environment and the architectures are.";
            case "aslSourcePath" -> "The folder of .asl files, when they are not next to the .mas2j file.";
            case "agentClass" -> "A Java class that replaces Jason's standard agent.";
            case "agentArchClass" -> "The architecture: how the agent perceives, sends messages, and performs external actions.";
            case "beliefBaseClass" -> "Another implementation of the belief base.";
            case "goals" -> "Goals the agent receives when it starts.";
            case "beliefs" -> "Beliefs the agent starts with.";
            case "at" -> "Which machine the agent should run on.";
            case "verbose" -> "How detailed the logs should be.";
            case "discard" -> "Which events to ignore.";
            case "mas" -> "In a .jcm file: the name of the JaCaMo project.";
            case "agent" -> "In .jcm: one agent, its goals, beliefs, and organisation.";
            case "workspace" -> "A CArtAgO workspace, where the artifacts live.";
            case "artifact" -> "An artifact in the environment. Agents use it as a tool.";
            case "organisation" -> "A Moise organisation: groups, schemes, and roles.";
            case "group" -> "A group in the organisation.";
            case "scheme" -> "A scheme of social goals.";
            case "roles" -> "Roles the agent can take.";
            case "join" -> "The agent joins the group.";
            case "focus" -> "The agent watches the artifact and receives its events.";
            case "platform" -> "Where the JaCaMo system runs.";
            case "uses" -> "Which organisation or artifact the agent uses.";
            case "instances" -> "How many copies of the agent to start.";
            case "asl-path" -> "The folder of AgentSpeak files.";
            case "class-path" -> "The folder of Java classes.";
            case "ag-class" -> "The Java class of the agent.";
            case "ag-arch" -> "The agent architecture.";
            case "ag-bb-class" -> "The class of the belief base.";
            case "players" -> "Who takes part in the scheme or the group.";
            case "responsible-for" -> "Which group is responsible for the scheme.";
            case "debug" -> "Tracing is on for this agent or artifact.";
            default -> null;
        };
    }

    private static void action(String name, String signature, String body) {
        ACTIONS.put(name, new Entry(signature, body));
    }

    private static void keyword(String name, String signature, String body) {
        KEYWORDS.put(name, new Entry(signature, body));
    }

    private static void project(String name, String signature, String body) {
        PROJECT.put(name, new Entry(signature, body));
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
