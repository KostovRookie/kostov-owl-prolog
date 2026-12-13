package kostov.jason;

import com.intellij.psi.PsiFile;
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
        ACTIONS.forEach((name, entry) -> tips.add(new Tip(name, entry.body)));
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
            Entry action = ACTIONS.get(token.toLowerCase(Locale.ROOT));
            if (action != null) {
                return page(token, "вътрешно действие", action.signature, action.body, null);
            }
            return page(token, "вътрешно действие", token + "(...)",
                    "Име на вътрешно действие. Няма го в стандартната библиотека на Jason. Дефинира се в Java и се вика с точка отпред.",
                    null);
        }
        Entry keyword = KEYWORDS.get(token);
        if (keyword != null) {
            return page(token, "ключова дума", keyword.signature, keyword.body, null);
        }
        String glued = glue(text, offset);
        Entry operator = operator(glued);
        if (operator != null) {
            return page(glued, "оператор", operator.signature, operator.body, null);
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
            return page("#", "брой агенти", "име #брой",
                    "Колко копия от агента да тръгнат. client #5 пуска пет клиента.", null);
        }
        Entry entry = PROJECT.get(token);
        if (entry == null && Mas2jTokenTypes.KEYWORDS.contains(token)) {
            return page(token, "част от проекта", token,
                    "Ключова дума във файла на JaCaMo проекта.", null);
        }
        if (entry == null) {
            if (token.matches("[A-Za-z_]\\w*")) {
                return page(token, "име", token,
                        "Име в JaCaMo проекта. Под agents: това е агент и файлът му е " + token + ".asl. След environment: това е Java клас на средата.",
                        null);
            }
            return null;
        }
        return page(token, "част от проекта", entry.signature, entry.body, null);
    }

    private static @Nullable String variable(String text, int offset, String name) {
        if ("_".equals(name)) {
            return page("_", "анонимна променлива", "_",
                    "Пасва на каквото и да е и стойността се изхвърля. В [Topping|_] подчертата е опашката на списъка, която не ни трябва.",
                    null);
        }
        int[] range = clause(text, offset);
        String clause = text.substring(range[0], range[1]).trim();
        int times = 0;
        Matcher matcher = Pattern.compile("\\b" + Pattern.quote(name) + "\\b").matcher(clause);
        while (matcher.find()) {
            times++;
        }
        String body = "Променлива в Jason. Започва с главна буква или с _. Стойността идва от унификация: глава на план, контекст или вътрешно действие. В тази клауза се среща " + times + " пъти.";
        String shown = clause.length() > 400 ? clause.substring(0, 400) + "…" : clause;
        return page(name, "променлива", name, body, shown);
    }

    private static String atom(String text, String name) {
        Entry performative = performative(name);
        if (performative != null) {
            return page(name, "перформатив", performative.signature, performative.body, null);
        }
        List<String> plans = new ArrayList<>();
        Matcher matcher = Pattern.compile("(?m)^\\s*([+\\-][!?])?" + Pattern.quote(name) + "\\b.*$").matcher(text);
        while (matcher.find() && plans.size() < 6) {
            plans.add(matcher.group().strip());
        }
        String body = plans.isEmpty()
                ? "Атом. Може да е име на вярване, цел, външно действие или аргумент. Няма план с това име в текущия файл."
                : "Име на вярване, цел или план. В този файл има такива редове.";
        String extra = plans.isEmpty() ? null : String.join("\n", plans);
        return page(name, "атом", name, body, extra);
    }

    private static @Nullable Entry performative(String name) {
        return switch (name) {
            case "tell" -> new Entry("tell", "Получателят добавя съдържанието като вярване.");
            case "untell" -> new Entry("untell", "Получателят маха това вярване.");
            case "achieve" -> new Entry("achieve", "Получателят получава цел за постигане, все едно се е появило +!цел.");
            case "unachieve" -> new Entry("unachieve", "Получателят се отказва от целта.");
            case "askOne" -> new Entry("askOne", "Пита за едно вярване, което пасва. Отговорът се чака.");
            case "askAll" -> new Entry("askAll", "Пита за всички вярвания, които пасват.");
            case "tellHow" -> new Entry("tellHow", "Праща план на другия агент.");
            case "untellHow" -> new Entry("untellHow", "Кара другия агент да махне план.");
            case "askHow" -> new Entry("askHow", "Пита какви планове има другият за дадено събитие.");
            default -> null;
        };
    }

    private static @Nullable Entry operator(String glued) {
        return switch (glued) {
            case "+!" -> new Entry("+!цел", "Добавяне на цел за постигане. Планът +!старт се избира, когато агентът поиска да постигне старт.");
            case "-!" -> new Entry("-!цел", "Целта за постигане се е провалила. Тук се пише план, който оправя грешката.");
            case "+?" -> new Entry("+?цел", "Цел за проверка. Планът отговаря как да се установи вярване, ако го няма готово.");
            case "-?" -> new Entry("-?цел", "Проверката се е провалила.");
            case "<-" -> new Entry("контекст <- тяло", "Започва тялото на плана. Стъпките след стрелката се изпълняват, ако контекстът е истина.");
            case ":-" -> new Entry("глава :- тяло", "Правило, както в Prolog. Главата е истина, ако тялото е истина.");
            case "+" -> new Entry("+вярване", "Добавяне на вярване. Планът +харесва(X) тръгва, когато такова вярване се появи.");
            case "-" -> new Entry("-вярване", "Махане на вярване. Планът тръгва, когато вярването изчезне.");
            case "!" -> new Entry("!цел", "Цел за постигане. В тялото !поръчай кара агента да изпълни подцел.");
            case "?" -> new Entry("?цел", "Цел за проверка. ?цена(X) пита дали вярването може да се установи.");
            case "&" -> new Entry("A & B", "И двете условия трябва да са истина.");
            case "|" -> new Entry("A | B", "Стига едното условие да е истина.");
            case ";" -> new Entry("стъпка;", "Край на една стъпка в тялото. Следващата тръгва, ако тази е успяла.");
            case "." -> new Entry("план.", "Точката затваря плана, правилото или факта.");
            case "=" -> new Entry("X = терм", "Унификация. Променливата поема стойността или двете страни трябва да паснат.");
            case "==" -> new Entry("A == B", "Структурно равенство, без да дава стойност на свободна променлива.");
            case "\\==" -> new Entry("A \\== B", "Двете страни не са структурно равни.");
            case "=<" -> new Entry("A =< B", "По-малко или равно. В Jason се пише =<, а не <=.");
            case ">=" -> new Entry("A >= B", "По-голямо или равно.");
            case "<" -> new Entry("A < B", "По-малко.");
            case ">" -> new Entry("A > B", "По-голямо.");
            case "~" -> new Entry("~литерал", "Силно отрицание. Агентът вярва, че литералът е неверен.");
            case ":" -> new Entry("събитие : контекст", "Отделя събитието на плана от контекста, в който планът е приложим.");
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
