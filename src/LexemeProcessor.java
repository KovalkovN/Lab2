import java.text.*;
import java.util.*;
import java.util.regex.*;

public class LexemeProcessor {

    public ProcessingResult process(String source, String delimiters, String line3) {
        char[] delimChars = new char[delimiters.length()];
        delimiters.getChars(0, delimiters.length(), delimChars, 0);

        String[] tokensFromTokenizer = tokenize(source, delimiters);
        String[] tokens = splitWithRegex(source, delimiters);

        List<Double> numberList = new ArrayList<>();
        List<String> nonNumberTokens = new ArrayList<>();

        for (String token : tokens) {
            if (token.isEmpty()) {
                continue;
            }
            if (isRealNumber(token)) {
                numberList.add(Double.parseDouble(token));
            } else {
                nonNumberTokens.add(token);
            }
        }

        Double[] realNumbers = numberList.toArray(new Double[0]);
        Arrays.sort(realNumbers, (a, b) -> Double.compare(a, b));

        SimpleDateFormat timeParser = new SimpleDateFormat("HH-mm");
        timeParser.setLenient(false);
        DateFormat timeFormatter = new SimpleDateFormat("HH:mm");

        List<String> validTimeList = new ArrayList<>();
        for (String token : nonNumberTokens) {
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

        String stringAfterInsert = insertRandomAfterNumber(source, tokens);

        StringBuilder working = new StringBuilder(stringAfterInsert);
        String removedSubstring = removeShortestEndingWith(working, delimiters, line3);

        String finalString = working.toString().replace("  ", " ").trim();
        String reversedOriginal = new StringBuilder(source).reverse().toString();

        Locale usLocale = Locale.US;

        String decimalNumbersString;
        String currencyString;
        String percentString;

        if (realNumbers.length == 0) {
            decimalNumbersString = "(чисел нет)";
            currencyString = "(чисел нет)";
            percentString = "(чисел нет)";
        } else {
            DecimalFormat df = new DecimalFormat("#0.00");
            StringBuilder numSb = new StringBuilder();
            for (int i = 0; i < realNumbers.length; i++) {
                if (i > 0) {
                    numSb.append("; ");
                }
                numSb.append(df.format(realNumbers[i]));
            }
            decimalNumbersString = numSb.toString();

            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(usLocale);
            StringBuilder currSb = new StringBuilder();
            for (int i = 0; i < realNumbers.length; i++) {
                if (i > 0) {
                    currSb.append("; ");
                }
                currSb.append(currencyFormat.format(realNumbers[i]));
            }
            currencyString = currSb.toString();

            NumberFormat percentFormat = NumberFormat.getPercentInstance(usLocale);
            percentFormat.setMaximumFractionDigits(2);
            StringBuilder percSb = new StringBuilder();
            for (int i = 0; i < realNumbers.length; i++) {
                if (i > 0) {
                    percSb.append("; ");
                }
                percSb.append(percentFormat.format(realNumbers[i] / 100.0));
            }
            percentString = percSb.toString();
        }

        String lastDelimiterInfo = findLastDelimiterDiagnostics(source, delimiters);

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

    public String[] tokenize(String source, String delimiters) {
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

    public String insertRandomAfterNumber(String source, String[] tokens) {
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

    public String removeShortestEndingWith(StringBuilder sb, String delimiters, String line3) {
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

    public String findLastDelimiterDiagnostics(String source, String delimiters) {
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
}
