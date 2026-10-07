import java.io.*;
import java.text.*;
import java.util.*;
import java.util.regex.*;

public class StringProcessor
{
    public String show(List<String> list)
    {
        return list.isEmpty() ? "не найдено" : String.join("; ", list);
    }

    public String show(String[] array)
    {
        return array.length == 0 ? "не найдено" : String.join("; ", array);
    }

    public List<String> splitWithTokenizer(String text, String delimiters)
    {
        List<String> tokens = new ArrayList<>();
        StringTokenizer tokenizer = new StringTokenizer(text, delimiters);
        while (tokenizer.hasMoreTokens())
        {
            tokens.add(tokenizer.nextToken());
        }
        return tokens;
    }

    public List<String> splitWithRegex(String text, String delimiters)
    {
        List<String> tokens = new ArrayList<>();
        StringBuilder regexBuilder = new StringBuilder("(?:");
        for (int i = 0; i < delimiters.length(); i++)
        {
            if (i > 0)
            {
                regexBuilder.append("|");
            }
            regexBuilder.append(Pattern.quote(String.valueOf(delimiters.charAt(i))));
        }
        regexBuilder.append(")+");

        String[] parts = text.split(regexBuilder.toString());
        for (String part : parts)
        {
            if (!part.isEmpty())
            {
                tokens.add(part);
            }
        }
        return tokens;
    }

    public List<String> splitTokens(String text, String delimiters)
    {
        if (delimiters.length() == 1)
        {
            List<String> tokens = new ArrayList<>();
            String[] parts = text.split(Pattern.quote(delimiters));
            for (String part : parts)
            {
                if (!part.isEmpty())
                {
                    tokens.add(part);
                }
            }
            return tokens;
        }
        return splitWithRegex(text, delimiters);
    }

    public String remove(String source, int start, int end)
    {
        return source.substring(0, start) + source.substring(end);
    }

    public String remove(String source, String target)
    {
        return source.replace(target, "");
    }

    public List<Double> extractRealNumbers(List<String> tokens)
    {
        List<Double> numbers = new ArrayList<>();
        Pattern doublePattern = Pattern.compile("^-?\\d+\\.\\d+$");
        for (String token : tokens)
        {
            Matcher matcher = doublePattern.matcher(token);
            if (matcher.matches())
            {
                numbers.add(Double.parseDouble(token));
            }
        }
        return numbers;
    }

    public List<String> extractNonNumbers(List<String> tokens)
    {
        List<String> nonNumbers = new ArrayList<>();
        Pattern doublePattern = Pattern.compile("^-?\\d+\\.\\d+$");
        for (String token : tokens)
        {
            Matcher matcher = doublePattern.matcher(token);
            if (!matcher.matches())
            {
                nonNumbers.add(token);
            }
        }
        return nonNumbers;
    }

    public List<String> extractValidTimes(List<String> nonNumbers)
    {
        List<String> times = new ArrayList<>();
        Pattern timePattern = Pattern.compile("^\\d{2}-\\d{2}$");
        SimpleDateFormat inFmt = new SimpleDateFormat("HH-mm");
        inFmt.setLenient(false);
        DateFormat outFmt = new SimpleDateFormat("HH:mm");

        for (String token : nonNumbers)
        {
            Matcher matcher = timePattern.matcher(token);
            if (matcher.matches())
            {
                try
                {
                    Date date = inFmt.parse(token);
                    Calendar cal = Calendar.getInstance();
                    cal.setLenient(false);
                    cal.setTime(date);

                    String[] parts = token.split("-");
                    int hour = Integer.parseInt(parts[0], 10);
                    int minute = Integer.parseInt(parts[1], 10);

                    Formatter formatter = new Formatter();
                    formatter.format("%02d:%02d", hour, minute);
                    times.add(outFmt.format(date));
                    formatter.close();
                }
                catch (ParseException ignored)
                {
                }
            }
        }
        return times;
    }

    public Double[] sortNumbers(List<Double> numbers)
    {
        Double[] array = numbers.toArray(new Double[0]);
        Arrays.sort(array, new Comparator<Double>()
        {
            @Override
            public int compare(Double a, Double b)
            {
                return Double.compare(a, b);
            }
        });
        return array;
    }

    public String[] sortTimes(List<String> times)
    {
        String[] array = times.toArray(new String[0]);
        Arrays.sort(array, new Comparator<String>()
        {
            @Override
            public int compare(String a, String b)
            {
                return a.compareTo(b);
            }
        });
        return array;
    }

    public String[] formatDecimal(Double[] numbers)
    {
        DecimalFormat df = new DecimalFormat("#0.00");
        String[] result = new String[numbers.length];
        for (int i = 0; i < numbers.length; i++)
        {
            result[i] = df.format(numbers[i]);
        }
        return result;
    }

    public String[] formatCurrency(Double[] numbers, Locale locale)
    {
        NumberFormat nf = NumberFormat.getCurrencyInstance(locale);
        String[] result = new String[numbers.length];
        for (int i = 0; i < numbers.length; i++)
        {
            result[i] = nf.format(numbers[i]);
        }
        return result;
    }

    public String[] formatPercent(Double[] numbers, Locale locale)
    {
        NumberFormat pf = NumberFormat.getPercentInstance(locale);
        pf.setMaximumFractionDigits(2);
        String[] result = new String[numbers.length];
        for (int i = 0; i < numbers.length; i++)
        {
            result[i] = pf.format(numbers[i] / 100.0);
        }
        return result;
    }

    public String insertRandomNumber(String line1, List<String> tokens, int randomValue)
    {
        StringBuilder sb = new StringBuilder(line1);
        Pattern doublePattern = Pattern.compile("^-?\\d+\\.\\d+$");
        String targetToken = null;

        for (String token : tokens)
        {
            if (doublePattern.matcher(token).matches())
            {
                targetToken = token;
                break;
            }
        }

        if (targetToken != null)
        {
            int pos = line1.indexOf(targetToken) + targetToken.length();
            sb.insert(pos, " " + randomValue);
        }
        else
        {
            sb.insert(sb.length() / 2, " " + randomValue + " ");
        }
        return sb.toString();
    }

    public String removeShortestSubstringEndingWith(String text, String line3)
    {
        if (text == null || text.isEmpty() || line3 == null || line3.isEmpty())
        {
            return text;
        }

        String shortest = null;
        int delStart = -1;
        int delEnd = -1;

        for (int end = 1; end <= text.length(); end++)
        {
            char current = text.charAt(end - 1);
            if (line3.indexOf(current) >= 0)
            {
                for (int start = 0; start < end; start++)
                {
                    String sub = text.substring(start, end);
                    if (shortest == null || sub.length() < shortest.length())
                    {
                        shortest = sub;
                        delStart = start;
                        delEnd = end;
                    }
                }
            }
        }

        if (shortest != null)
        {
            StringBuilder sb = new StringBuilder(text);
            sb.delete(delStart, delEnd);
            return sb.toString();
        }
        return text;
    }

    public void run()
    {
        try
        {
            BufferedReader br = new BufferedReader(new FileReader("input.txt"));
            String line1 = br.readLine();
            String line2 = br.readLine();
            br.close();

            if (line1 == null || line2 == null)
            {
                System.out.println("В файле input.txt должно быть две строки!");
                return;
            }

            Scanner sc = new Scanner(System.in);
            System.out.print("Введите символы для поиска подстроки (строка 3): ");
            String line3 = sc.nextLine();

            char[] delims = new char[line2.length()];
            line2.getChars(0, line2.length(), delims, 0);
            StringBuilder delimsView = new StringBuilder();
            for (char c : delims)
            {
                delimsView.append('\'').append(c).append("' ");
            }

            System.out.println("\nСтрока:      " + line1);
            System.out.println("Разделители: " + delimsView);

            List<String> tokensTokenizer = splitWithTokenizer(line1, line2);
            List<String> tokensRegex = splitWithRegex(line1, line2);
            List<String> tokens = tokensRegex;

            System.out.println("Лексемы (StringTokenizer): " + tokensTokenizer);
            System.out.println("Лексемы (RegEx split - доп. балл): " + tokensRegex);

            List<Double> numbers = extractRealNumbers(tokens);
            List<String> nonNumbers = extractNonNumbers(tokens);

            Double[] sortedNumbers = sortNumbers(numbers);

            Locale ru = Locale.forLanguageTag("ru-RU");
            String[] decimalStrings = formatDecimal(sortedNumbers);
            String[] moneyStrings = formatCurrency(sortedNumbers, ru);
            String[] percentStrings = formatPercent(sortedNumbers, ru);

            List<String> validTimes = extractValidTimes(nonNumbers);
            String[] sortedTimes = sortTimes(validTimes);

            int rnd = new Random().nextInt(100);
            String lineWithRandom = insertRandomNumber(line1, tokens, rnd);

            String processed = removeShortestSubstringEndingWith(lineWithRandom, line3);
            String finalStr = processed.replace("  ", " ");

            StringBuffer sbf = new StringBuffer(finalStr);
            String reversed = sbf.reverse().toString();

            System.out.println("\nРезультат:");
            System.out.println("Вещественные числа: " + show(decimalStrings));
            System.out.println("В рублях:           " + show(moneyStrings));
            System.out.println("В процентах:        " + show(percentStrings));
            System.out.println("Время (ЧЧ-ММ):      " + show(sortedTimes));
            System.out.println("Случайное число:    " + rnd);
            System.out.println("Итоговая строка:    " + finalStr);
            System.out.println("Наоборот:           " + reversed);

            String result = String.format("Числа: %s | Время: %s | Строка: %s",
                    show(decimalStrings), show(sortedTimes), finalStr);

            BufferedWriter bw = new BufferedWriter(new FileWriter("output.txt"));
            bw.write("Исходная строка: " + line1);
            bw.newLine();
            bw.write(result);
            bw.newLine();
            bw.close();

            System.out.println("\nРезультат записан в output.txt");
        }
        catch (FileNotFoundException e)
        {
            System.out.println("Файл не найден: " + e.getMessage());
        }
        catch (IOException e)
        {
            System.out.println("Ошибка чтения/записи файла: " + e.getMessage());
        }
        catch (PatternSyntaxException e)
        {
            System.out.println("Ошибка регулярного выражения: " + e.getMessage());
        }
    }
}
