package com.example.lab2a_ai;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Unit tests for {@link TextCounter}.
 */
public class TextCounterTest {

    private final TextCounter textCounter = new TextCounter();

    @Test
    public void analyze_promptExample_returnsExpectedCounts() {
        TextStatistics stats = textCounter.analyze("Good morning");

        assertEquals(1, stats.getSentenceCount());
        assertEquals(2, stats.getWordCount());
        assertEquals(0, stats.getPunctuationCount());
        assertEquals(0, stats.getNumberCount());
    }

    @Test
    public void analyze_nullOrBlankInput_returnsAllZeros() {
        assertEquals(new TextStatistics(0, 0, 0, 0), textCounter.analyze(null));
        assertEquals(new TextStatistics(0, 0, 0, 0), textCounter.analyze(""));
        assertEquals(new TextStatistics(0, 0, 0, 0), textCounter.analyze("   \n\t  "));
    }

    @Test
    public void analyze_multipleSentencesAndPunctuation_countsCorrectly() {
        TextStatistics stats = textCounter.analyze("Hello, world! How are you? Great...");

        assertEquals(3, stats.getSentenceCount());
        assertEquals(6, stats.getWordCount());
        assertEquals(6, stats.getPunctuationCount());
        assertEquals(0, stats.getNumberCount());
    }

    @Test
    public void analyze_numbersAndDecimals_countedAsWordsAndNumbersWithoutDecimalPunctuation() {
        TextStatistics stats = textCounter.analyze("Pi is 3.14 and year is 2026.");

        assertEquals(1, stats.getSentenceCount());
        assertEquals(7, stats.getWordCount());
        assertEquals(1, stats.getPunctuationCount());
        assertEquals(2, stats.getNumberCount());
    }

    @Test
    public void analyze_trailingUnterminatedSentence_countsAsSentence() {
        TextStatistics stats = textCounter.analyze("First sentence. Second without period");

        assertEquals(2, stats.getSentenceCount());
        assertEquals(5, stats.getWordCount());
        assertEquals(1, stats.getPunctuationCount());
        assertEquals(0, stats.getNumberCount());
    }

    @Test
    public void analyze_contractionsHyphensAndAlphanumerics_countsProperly() {
        TextStatistics stats = textCounter.analyze("Don't skip the 2nd well-known item2.");

        assertEquals(1, stats.getSentenceCount());
        assertEquals(6, stats.getWordCount());
        assertEquals(3, stats.getPunctuationCount());
        assertEquals(0, stats.getNumberCount());
    }
}
