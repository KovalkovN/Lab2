import java.util.Arrays;

public class ProcessingResult {

    private String[] tokensFromTokenizer;
    private String[] tokens;
    private Double[] realNumbers;
    private String[] validTimes;
    private String stringAfterInsert;
    private String removedSubstring;
    private String finalString;
    private String reversedOriginal;
    private String decimalNumbersString;
    private String currencyString;
    private String percentString;
    private String lastDelimiterInfo;

    public ProcessingResult(String[] tokensFromTokenizer,
                            String[] tokens,
                            Double[] realNumbers,
                            String[] validTimes,
                            String stringAfterInsert,
                            String removedSubstring,
                            String finalString,
                            String reversedOriginal,
                            String decimalNumbersString,
                            String currencyString,
                            String percentString,
                            String lastDelimiterInfo) {
        this.tokensFromTokenizer = tokensFromTokenizer;
        this.tokens = tokens;
        this.realNumbers = realNumbers;
        this.validTimes = validTimes;
        this.stringAfterInsert = stringAfterInsert;
        this.removedSubstring = removedSubstring;
        this.finalString = finalString;
        this.reversedOriginal = reversedOriginal;
        this.decimalNumbersString = decimalNumbersString;
        this.currencyString = currencyString;
        this.percentString = percentString;
        this.lastDelimiterInfo = lastDelimiterInfo;
    }

    public String[] getTokensFromTokenizer() {
        return tokensFromTokenizer;
    }

    public String[] getTokens() {
        return tokens;
    }

    public Double[] getRealNumbers() {
        return realNumbers;
    }

    public String[] getValidTimes() {
        return validTimes;
    }

    public String getStringAfterInsert() {
        return stringAfterInsert;
    }

    public String getRemovedSubstring() {
        return removedSubstring;
    }

    public String getFinalString() {
        return finalString;
    }

    public String getReversedOriginal() {
        return reversedOriginal;
    }

    public String getDecimalNumbersString() {
        return decimalNumbersString;
    }

    public String getCurrencyString() {
        return currencyString;
    }

    public String getPercentString() {
        return percentString;
    }

    public String getLastDelimiterInfo() {
        return lastDelimiterInfo;
    }

    public String buildReport(String originalLine) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Исходная строка:                 \"%s\"%n", originalLine));
        sb.append(String.format("Лексемы (StringTokenizer):       %s%n", Arrays.toString(tokensFromTokenizer)));
        sb.append(String.format("Лексемы (String.split с regex):  %s%n", Arrays.toString(tokens)));
        sb.append(String.format("Диагностика (String.lastIndexOf):%s%n", lastDelimiterInfo));
        sb.append(String.format("Вещественные числа (отсортированы): %s%n", decimalNumbersString));
        sb.append(String.format("Числа как валюта (NumberFormat): %s%n", currencyString));
        sb.append(String.format("Числа как проценты (NumberFormat):%s%n", percentString));
        sb.append(String.format("Найденное время (ЧЧ-ММ):         %s%n", Arrays.toString(validTimes)));
        sb.append(String.format("Строка после вставки числа:      \"%s\"%n", stringAfterInsert));
        sb.append(String.format("Удаленная подстрока:             \"%s\"%n", removedSubstring));
        sb.append(String.format("Итоговая строка:                 \"%s\"%n", finalString));
        sb.append(String.format("Разворот (StringBuilder.reverse):\"%s\"%n", reversedOriginal));
        return sb.toString();
    }
}
