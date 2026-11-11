import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.Formatter;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.StringTokenizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class LexemeProcessor {

    private static final Pattern REAL_NUMBER_PATTERN = Pattern.compile("^-?\\d+\\.\\d+$");
    private static final Pattern TIME_PATTERN = Pattern.compile("^\\d{2}-\\d{2}$");

    private final SimpleDateFormat timeParser;
    private final DateFormat timeFormatter;
    private final Random random = new Random();

    public LexemeProcessor() {
        timeParser = new SimpleDateFormat("HH-mm");
        timeParser.setLenient(false);
        timeFormatter = new SimpleDateFormat("HH:mm");
    }

    public ProcessingResult process(String source, String delimiters, String line3) {
        char[] delimChars = new char[delimiters.length()];
        delimiters.getChars(0, delimiters.length(), delimChars, 0);

        String[] tokens = tokenize(source, delimiters);
        String[] tokensViaSplit = splitWithRegex(source, delimiters);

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
        Arrays.sort(realNumbers, new Comparator<Double>() {
            @Override
            public int compare(Double a, Double b) {
                return Double.compare(a, b);
            }
        });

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
        Arrays.sort(validTimes, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                return a.compareTo(b);
            }
        });

        String stringAfterInsert = insertRandomAfterNumber(source, tokens);

        StringBuilder working = new StringBuilder(stringAfterInsert);
        String removedSubstring = removeShortestEndingWith(working, line3);

        String finalString = working.toString().replace("  ", " ").trim();
        String reversedOriginal = new StringBuilder(source).reverse().toString();

        Locale ruLocale = Locale.forLanguageTag("ru-RU");

        DecimalFormat df = new DecimalFormat("#0.00");
        StringBuilder numSb = new StringBuilder();
        for (int i = 0; i < realNumbers.length; i++) {
            if (i > 0) {
                numSb.append("; ");
            }
            numSb.append(df.format(realNumbers[i]));
        }
        String decimalNumbersString = numSb.length() == 0 ? "(чисел нет)" : numSb.toString();

        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(ruLocale);
        StringBuilder currSb = new StringBuilder();
        for (int i = 0; i < realNumbers.length; i++) {
            if (i > 0) {
                currSb.append("; ");
            }
            currSb.append(currencyFormat.format(realNumbers[i]));
        }
        String currencyString = currSb.length() == 0 ? "(чисел нет)" : currSb.toString();

        NumberFormat percentFormat = NumberFormat.getPercentInstance(ruLocale);
        percentFormat.setMaximumFractionDigits(2);
        StringBuilder percSb = new StringBuilder();
        for (int i = 0; i < realNumbers.length; i++) {
            if (i > 0) {
                percSb.append("; ");
            }
            percSb.append(percentFormat.format(realNumbers[i] / 100.0));
        }
        String percentString = percSb.length() == 0 ? "(чисел нет)" : percSb.toString();

        String lastDelimiterInfo = findLastDelimiterDiagnostics(source, delimiters);

        return new ProcessingResult(
                tokens,
                tokensViaSplit,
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
        if (delimiters.length() == 1) {
            String[] raw = source.split(Pattern.quote(delimiters));
            List<String> clean = new ArrayList<>();
            for (String s : raw) {
                if (!s.isEmpty()) {
                    clean.add(s);
                }
            }
            return clean.toArray(new String[0]);
        }

        String naiveRegex = "[" + delimiters + "]+";
        try {
            Pattern.compile(naiveRegex);
            String[] raw = source.split(naiveRegex);
            List<String> clean = new ArrayList<>();
            for (String s : raw) {
                if (!s.isEmpty()) {
                    clean.add(s);
                }
            }
            return clean.toArray(new String[0]);
        } catch (PatternSyntaxException e) {
            StringBuilder safe = new StringBuilder();
            for (int i = 0; i < delimiters.length(); i++) {
                if (i > 0) {
                    safe.append("|");
                }
                safe.append(Pattern.quote(String.valueOf(delimiters.charAt(i))));
            }
            String safeRegex = "(?:" + safe + ")+";
            String[] raw = source.split(safeRegex);
            List<String> clean = new ArrayList<>();
            for (String s : raw) {
                if (!s.isEmpty()) {
                    clean.add(s);
                }
            }
            return clean.toArray(new String[0]);
        }
    }

    public boolean isRealNumber(String token) {
        Matcher matcher = REAL_NUMBER_PATTERN.matcher(token);
        return matcher.matches();
    }

    public boolean isValidTime(String token) {
        Matcher matcher = TIME_PATTERN.matcher(token);
        if (!matcher.matches()) {
            return false;
        }
        try {
            timeParser.parse(token);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    public String insertRandomAfterNumber(String source, String[] tokens) {
        StringBuilder sb = new StringBuilder(source);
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

    public String removeShortestEndingWith(StringBuilder sb, String line3) {
        if (line3 == null || line3.isEmpty()) {
            return "(строка 3 пуста)";
        }

        String text = sb.toString();
        int bestStart = -1;
        int bestEnd = -1;
        int minLen = Integer.MAX_VALUE;

        for (int end = 1; end <= text.length(); end++) {
            char ch = text.charAt(end - 1);
            if (line3.indexOf(ch) >= 0) {
                for (int start = 0; start < end; start++) {
                    int len = end - start;
                    if (len < minLen) {
                        minLen = len;
                        bestStart = start;
                        bestEnd = end;
                    }
                }
            }
        }

        if (bestStart == -1) {
            return "(символы не найдены)";
        }

        String removed = text.substring(bestStart, bestEnd);
        sb.delete(bestStart, bestEnd);
        return removed;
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
