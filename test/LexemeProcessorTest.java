import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LexemeProcessorTest {

    private LexemeProcessor processor = new LexemeProcessor();

    @Test
    void testTokenizeSingleDelimiter() {
        ProcessingResult result = processor.process("3.14 hello 23-45", " ", "h");
        assertArrayEquals(new String[]{"3.14", "hello", "23-45"}, result.getTokensFromTokenizer());
        assertArrayEquals(new String[]{"3.14", "hello", "23-45"}, result.getTokens());
    }

    @Test
    void testTokenizeMultipleDelimiters() {
        ProcessingResult result = processor.process("3.14,, ;hello;23-45", ",; ", "h");
        assertArrayEquals(new String[]{"3.14", "hello", "23-45"}, result.getTokensFromTokenizer());
        assertArrayEquals(new String[]{"3.14", "hello", "23-45"}, result.getTokens());
    }

    @Test
    void testRealNumberRecognition() {
        assertTrue(processor.isRealNumber("3.14"));
        assertTrue(processor.isRealNumber("+3.14"));
        assertTrue(processor.isRealNumber("-7.5"));
        assertFalse(processor.isRealNumber("hello"));
        assertFalse(processor.isRealNumber("23-45"));
    }

    @Test
    void testRealNumberExtractionAndSorting() {
        ProcessingResult result = processor.process("99.9 +3.14 -7.5", " ", "x");
        assertArrayEquals(new Double[]{-7.5, 3.14, 99.9}, result.getRealNumbers());
    }

    @Test
    void testValidTimeRecognition() {
        assertTrue(processor.isValidTime("23-45"));
        assertTrue(processor.isValidTime("12-30"));
        assertFalse(processor.isValidTime("25-70"));
        assertFalse(processor.isValidTime("hello"));
    }

    @Test
    void testTimeExtractionAndSorting() {
        ProcessingResult result = processor.process("23-45 hello 12-30 25-70", " ", "x");
        assertArrayEquals(new String[]{"12:30", "23:45"}, result.getValidTimes());
    }

    @Test
    void testInsertRandomAfterRealNumber() {
        ProcessingResult result = processor.process("+3.14 hello", " ", "x");
        assertTrue(result.getStringAfterInsert().startsWith("+3.14 "));
        assertTrue(result.getStringAfterInsert().length() > "+3.14 hello".length());
    }

    @Test
    void testInsertRandomInMiddleWhenNoNumbers() {
        ProcessingResult result = processor.process("hello world", " ", "x");
        assertTrue(result.getStringAfterInsert().length() > "hello world".length());
    }

    @Test
    void testRemoveShortestEndingWith() {
        ProcessingResult result = processor.process("3.14 hello", " ", "l");
        assertEquals("hel", result.getRemovedSubstring());
        assertTrue(result.getFinalString().contains("lo"));
    }

    @Test
    void testReversedOriginal() {
        ProcessingResult result = processor.process("abc 123", " ", "x");
        assertEquals("321 cba", result.getReversedOriginal());
    }
}
