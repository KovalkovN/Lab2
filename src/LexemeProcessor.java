import java.text.*;
import java.util.*;
import java.util.regex.*;

public class LexemeProcessor {

    public ProcessingResult process(String source, String delimiters, String line3) {
        copyDelimitersToCharArray(delimiters);

        String[] tokensFromTokenizer = tokenizeWithTokenizer(source, delimiters);
        String[] tokens = splitWithRegex(source, delimiters);

        Double[] realNumbers = findRealNumbers(tokens);
        String[] validTimes = findAndValidateTimes(tokens);

        String stringAfterInsert = insertRandomNumber(source, tokens);
        StringBuilder working = new StringBuilder(stringAfterInsert);
        String removedSubstring = removeShortestSubstring(working, delimiters, line3);

        String finalString = formatFinalString(working);
        String reversedOriginal = reverseString(source);

        Locale usLocale = Locale.US;
        String decimalNumbersString = formatDecimals(realNumbers);
        String currencyString = formatCurrency(realNumbers, usLocale);
        String percentString = formatPercent(realNumbers, usLocale);

        String lastDelimiterInfo = findLastDelimiter(source, delimiters);

        return new ProcessingResult(
                tokensFromTokenizer,
                tokens,
                realNumbers,
                validTimes,
                stringAfterInsert,
                removedSubstring,
                finalString,
                reversedOriginal,
                decimalNumbersString,
                currencyString,
                percentString,
                lastDelimiterInfo
        );
    }

    public String[] tokenizeWithTokenizer(String source, String delimiters) {
        StringTokenizer st = new StringTokenizer(source, delimiters);
        List<String> list = new ArrayList<>();
        while (st.hasMoreTokens()) {
            list.add(st.nextToken());
        }
        return list.toArray(new String[0]);
    }

    public String[] splitWithRegex(String source, String delimiters) {
        String regex = "[" + Pattern.quote(delimiters) + "]+";
        String[] raw = source.split(regex);
        List<String> clean = new ArrayList<>();
        for (String s : raw) {
            if (!s.isEmpty()) {
                clean.add(s);
            }
        }
        return clean.toArray(new String[0]);
    }

    public Double[] findRealNumbers(String[] tokens) {
        List<Double> numberList = new ArrayList<>();
        for (String token : tokens) {
            if (!token.isEmpty() && isRealNumber(token)) {
                numberList.add(Double.parseDouble(token));
            }
        }
        Double[] realNumbers = numberList.toArray(new Double[0]);
        Arrays.sort(realNumbers, (a, b) -> Double.compare(a, b));
        return realNumbers;
    }

    public String[] findAndValidateTimes(String[] tokens) {
        SimpleDateFormat timeParser = new SimpleDateFormat("HH-mm");
        timeParser.setLenient(false);
        DateFormat timeFormatter = new SimpleDateFormat("HH:mm");

        List<String> validTimeList = new ArrayList<>();
        for (String token : tokens) {
            if (isRealNumber(token)) {
                continue;
            }
            if (isValidTime(token)) {
                try {
                    Date date = timeParser.parse(token);
                    Calendar calendar = Calendar.getInstance();
                    calendar.setLenient(false);
                    calendar.setTime(date);

                    String[] parts = token.split("-");
                    int hours = Integer.parseInt(parts[0], 10);
                    int minutes = Integer.parseInt(parts[1], 10);

                    Formatter formatter = new Formatter();
                    formatter.format("%02d:%02d", hours, minutes);
                    formatter.close();

                    validTimeList.add(timeFormatter.format(date));
                } catch (ParseException ignored) {
                }
            }
        }

        String[] validTimes = validTimeList.toArray(new String[0]);
        Arrays.sort(validTimes, (a, b) -> a.compareTo(b));
        return validTimes;
    }

    public String insertRandomNumber(String source, String[] tokens) {
        StringBuilder sb = new StringBuilder(source);
        Random random = new Random();
        int randomVal = random.nextInt(100);

        String firstRealNumber = null;
        for (String token : tokens) {
            if (isRealNumber(token)) {
                firstRealNumber = token;
                break;
            }
        }

        if (firstRealNumber != null) {
            int pos = source.indexOf(firstRealNumber) + firstRealNumber.length();
            sb.insert(pos, " " + randomVal);
        } else {
            int mid = sb.length() / 2;
            sb.insert(mid, " " + randomVal + " ");
        }

        return sb.toString();
    }

    public String removeShortestSubstring(StringBuilder sb, String delimiters, String line3) {
        String text = sb.toString();
        String shortest = null;
        int delStart = -1;
        int delEnd = -1;

        int wordStart = 0;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (delimiters.indexOf(c) != -1) {
                wordStart = i + 1;
            } else if (line3.indexOf(c) != -1) {
                String sub = text.substring(wordStart, i + 1);
                if (shortest == null || sub.length() < shortest.length()) {
                    shortest = sub;
                    delStart = wordStart;
                    delEnd = i + 1;
                }
            }
        }

        if (shortest == null) {
            return "(не найдено)";
        }

        sb.delete(delStart, delEnd);
        return shortest;
    }

    public String formatFinalString(StringBuilder working) {
        return working.toString().replace("  ", " ").trim();
    }

    public String reverseString(String source) {
        return new StringBuilder(source).reverse().toString();
    }

    public void copyDelimitersToCharArray(String delimiters) {
        char[] delimChars = new char[delimiters.length()];
        delimiters.getChars(0, delimiters.length(), delimChars, 0);
    }

    public String findLastDelimiter(String source, String delimiters) {
        int lastPos = -1;
        char lastChar = '\0';
        for (int i = 0; i < delimiters.length(); i++) {
            char d = delimiters.charAt(i);
            int pos = source.lastIndexOf(d);
            if (pos > lastPos) {
                lastPos = pos;
                lastChar = d;
            }
        }
        if (lastPos == -1) {
            return "разделители не встречаются в первой строке";
        }
        return String.format("последний встретившийся разделитель '%c' на позиции %d", lastChar, lastPos);
    }

    public String formatDecimals(Double[] realNumbers) {
        if (realNumbers.length == 0) {
            return "(чисел нет)";
        }
        DecimalFormat df = new DecimalFormat("#0.00");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < realNumbers.length; i++) {
            if (i > 0) {
                sb.append("; ");
            }
            sb.append(df.format(realNumbers[i]));
        }
        return sb.toString();
    }

    public String formatCurrency(Double[] realNumbers, Locale locale) {
        if (realNumbers.length == 0) {
            return "(чисел нет)";
        }
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(locale);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < realNumbers.length; i++) {
            if (i > 0) {
                sb.append("; ");
            }
            sb.append(currencyFormat.format(realNumbers[i]));
        }
        return sb.toString();
    }

    public String formatPercent(Double[] realNumbers, Locale locale) {
        if (realNumbers.length == 0) {
            return "(чисел нет)";
        }
        NumberFormat percentFormat = NumberFormat.getPercentInstance(locale);
        percentFormat.setMaximumFractionDigits(2);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < realNumbers.length; i++) {
            if (i > 0) {
                sb.append("; ");
            }
            sb.append(percentFormat.format(realNumbers[i] / 100.0));
        }
        return sb.toString();
    }

    public boolean isRealNumber(String token) {
        Pattern pattern = Pattern.compile("^[+-]?\\d+\\.\\d+$");
        return pattern.matcher(token).matches();
    }

    public boolean isValidTime(String token) {
        Pattern pattern = Pattern.compile("^\\d{2}-\\d{2}$");
        if (!pattern.matcher(token).matches()) {
            return false;
        }
        try {
            SimpleDateFormat parser = new SimpleDateFormat("HH-mm");
            parser.setLenient(false);
            parser.parse(token);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }
}
