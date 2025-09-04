import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

// Класс для разбора команд типа "list -producer \"Южные овощи\" -name перец -max-price 121"
// на команды (в примере команда это "list"), пары ключ-значение ("producer" - "Южные овощи" и т. д.)
// и значения без ключей (должны быть расположены в конце списка аргументов).
// Ключами считаются слова, начинающиеся с минуса.
//
// Использование:
//
// .parseCommand();
// .parseCommand();
// ...
// .parseCommand();
//
// .parseArguments();
//
// далее порядок не важен
//
// .get("key", "defaultVal")
// .getArgumentsWithoutOptionsNames()
// .getFlag("key")
// ...
public class CommandLineParser {
    private Scanner commandWithArguments;
    private Map<String, String> optionsValues;
    private List<String> argumentsWithoutOptionsNames;

    public CommandLineParser(String commandWithArguments) {
        this.commandWithArguments = new Scanner(commandWithArguments);
        optionsValues = null;
        argumentsWithoutOptionsNames = null;
    }

    public String parseCommand() {
        if (commandWithArguments.hasNext()) {
            return commandWithArguments.next();
        } else {
            return "";
        }
    }

    public void parseArguments() {
        optionsValues = new HashMap<>();
        argumentsWithoutOptionsNames = new ArrayList<>();

        if (!commandWithArguments.hasNext()) {
            return;
        }

        String arguments = commandWithArguments.nextLine();
        String currentOption = null;
        boolean parsingStringInQuotationMarks = false;
        boolean wholeLineParsed = arguments.isEmpty();
        StringBuilder currentValue = new StringBuilder();

        // Посимвольное разбиение строки на слова, разделённые пробелами и
        // последующее заполнение коллекций этими словами. Между двойными кавычками пробелы, как разделитель, игнорируются.
        for (int i = 0; !wholeLineParsed; i++) {
            wholeLineParsed = (i >= arguments.length());

            char ch = '\0';
            boolean quotationMarkFound = false;

            if (!wholeLineParsed) {
                ch = arguments.charAt(i);

                quotationMarkFound = ch == '\"';
            }

            if (wholeLineParsed || !parsingStringInQuotationMarks && Character.isWhitespace(ch) || quotationMarkFound) {
                if (quotationMarkFound) {
                    parsingStringInQuotationMarks = !parsingStringInQuotationMarks;
                }

                if (currentValue.isEmpty()) {
                    continue;
                }

                String parsedWord = currentValue.toString();

                if (argumentsWithoutOptionsNames.isEmpty()) {
                    boolean parsedWordBetweenQuotationMarks = (quotationMarkFound && !parsingStringInQuotationMarks);

                    if (!parsedWordBetweenQuotationMarks && parsedWord.startsWith("-")) {
                        if (currentOption != null) {
                            // Два названия опций подряд => предыдущее было флажком, не подразумевающим значения.
                            optionsValues.put(currentOption, "");
                        }

                        currentOption = parsedWord.substring(1);
                    } else if (currentOption == null) {
                        argumentsWithoutOptionsNames.add(parsedWord);
                    } else {
                        optionsValues.put(currentOption, parsedWord);

                        currentOption = null;
                    }
                } else {
                    argumentsWithoutOptionsNames.add(parsedWord);
                }

                currentValue.setLength(0);

                continue;
            }

            currentValue.append(ch);
        }

        if (currentOption != null) {
            // Два названия опций подряд => предыдущее было флажком, не подразумевающим значения.
            optionsValues.put(currentOption, "");
        }

        commandWithArguments = null;
    }

    public String get(String optionName, String defaultValue) {
        return optionsValues.getOrDefault(optionName, defaultValue);
    }

    public int get(String optionName, int defaultValue) {
        String optionAsStr = optionsValues.getOrDefault(optionName, "");

        if (optionAsStr.isEmpty()) {
            return defaultValue;
        }

        return Integer.parseInt(optionAsStr);
    }

    public double get(String optionName, double defaultValue) {
        String optionAsStr = optionsValues.getOrDefault(optionName, "");

        if (optionAsStr.isEmpty()) {
            return defaultValue;
        }

        return Double.parseDouble(optionName);
    }

    public short get(String optionName, short defaultValue) {
        String optionAsStr = optionsValues.getOrDefault(optionName, "");

        if (optionAsStr.isEmpty()) {
            return defaultValue;
        }

        return Short.parseShort(optionName);
    }

    public boolean getFlag(String optionName) {
        String optionAsStr = optionsValues.getOrDefault(optionName, null);

        if (optionAsStr == null) {
            return false;
        }

        return optionAsStr.isEmpty();
    }

    public List<String> getArgumentsWithoutOptionsNames() {
        return new ArrayList<>(argumentsWithoutOptionsNames);
    }
}
