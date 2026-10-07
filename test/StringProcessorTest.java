import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class StringProcessorTest
{
    @Test
    void testSplitWithTokenizer()
    {
        StringProcessor sp = new StringProcessor();
        List<String> tokens = sp.splitWithTokenizer("3.14 hello;23-45,world", " ;,");
        assertEquals(Arrays.asList("3.14", "hello", "23-45", "world"), tokens);
    }

    @Test
    void testSplitWithRegex()
    {
        StringProcessor sp = new StringProcessor();
        List<String> tokens = sp.splitWithRegex("3.14 hello;23-45,world", " ;,");
        assertEquals(Arrays.asList("3.14", "hello", "23-45", "world"), tokens);
    }

    @Test
    void testExtractRealNumbers()
    {
        StringProcessor sp = new StringProcessor();
        List<String> tokens = Arrays.asList("3.14", "hello", "-7.5", "12-30", "99.9");
        List<Double> numbers = sp.extractRealNumbers(tokens);
        assertEquals(Arrays.asList(3.14, -7.5, 99.9), numbers);
    }

    @Test
    void testExtractNonNumbers()
    {
        StringProcessor sp = new StringProcessor();
        List<String> tokens = Arrays.asList("3.14", "hello", "23-45", "99.9");
        List<String> nonNumbers = sp.extractNonNumbers(tokens);
        assertEquals(Arrays.asList("hello", "23-45"), nonNumbers);
    }

    @Test
    void testExtractValidTimes()
    {
        StringProcessor sp = new StringProcessor();
        List<String> tokens = Arrays.asList("hello", "23-45", "12-30", "25-70", "world");
        List<String> validTimes = sp.extractValidTimes(tokens);
        assertEquals(Arrays.asList("23:45", "12:30"), validTimes);
    }

    @Test
    void testSortNumbers()
    {
        StringProcessor sp = new StringProcessor();
        List<Double> numbers = Arrays.asList(99.9, 3.14, 7.5);
        Double[] sorted = sp.sortNumbers(numbers);
        assertArrayEquals(new Double[]{3.14, 7.5, 99.9}, sorted);
    }

    @Test
    void testSortTimes()
    {
        StringProcessor sp = new StringProcessor();
        List<String> times = Arrays.asList("23:45", "12:30");
        String[] sorted = sp.sortTimes(times);
        assertArrayEquals(new String[]{"12:30", "23:45"}, sorted);
    }

    @Test
    void testFormatDecimal()
    {
        StringProcessor sp = new StringProcessor();
        Double[] numbers = new Double[]{3.14, 7.5};
        String[] formatted = sp.formatDecimal(numbers);
        assertEquals(2, formatted.length);
        assertTrue(formatted[0].contains("3") && formatted[0].contains("14"));
    }

    @Test
    void testInsertRandomNumber()
    {
        StringProcessor sp = new StringProcessor();
        List<String> tokens = Arrays.asList("3.14", "hello");
        String result = sp.insertRandomNumber("3.14 hello", tokens, 42);
        assertTrue(result.startsWith("3.14 42"));

        List<String> noNumTokens = Arrays.asList("hello", "world");
        String resultNoNum = sp.insertRandomNumber("hello world", noNumTokens, 42);
        assertTrue(resultNoNum.contains("42"));
    }

    @Test
    void testRemoveShortestSubstringEndingWith()
    {
        StringProcessor sp = new StringProcessor();
        String result = sp.removeShortestSubstringEndingWith("3.14 hello", "h");
        assertEquals("3.14 ello", result);
    }

    @Test
    void testRemoveMethods()
    {
        StringProcessor sp = new StringProcessor();
        assertEquals("heo", sp.remove("hello", 2, 4));
        assertEquals("heo", sp.remove("hello", "ll"));
    }

    public static void main(String[] args)
    {
        StringProcessorTest t = new StringProcessorTest();
        t.testSplitWithTokenizer();
        t.testSplitWithRegex();
        t.testExtractRealNumbers();
        t.testExtractNonNumbers();
        t.testExtractValidTimes();
        t.testSortNumbers();
        t.testSortTimes();
        t.testFormatDecimal();
        t.testInsertRandomNumber();
        t.testRemoveShortestSubstringEndingWith();
        t.testRemoveMethods();
        System.out.println("Все тесты пройдены успешно!");
    }
}
