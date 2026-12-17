package com.example.lab2a_ai;

import java.util.Objects;

/**
 * Immutable value object holding text analysis counts for sentences, words,
 * punctuation marks, and numbers.
 */
public final class TextStatistics {

    private final int sentenceCount;
    private final int wordCount;
    private final int punctuationCount;
    private final int numberCount;

    /**
     * Creates a new {@code TextStatistics} instance.
     *
     * @param sentenceCount    number of sentences detected
     * @param wordCount        number of words detected
     * @param punctuationCount number of punctuation marks detected
     * @param numberCount      number of numeric tokens detected
     */
    public TextStatistics(int sentenceCount, int wordCount, int punctuationCount, int numberCount) {
        this.sentenceCount = sentenceCount;
        this.wordCount = wordCount;
        this.punctuationCount = punctuationCount;
        this.numberCount = numberCount;
    }

    public int getSentenceCount() {
        return sentenceCount;
    }

    public int getWordCount() {
        return wordCount;
    }

    public int getPunctuationCount() {
        return punctuationCount;
    }

    public int getNumberCount() {
        return numberCount;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TextStatistics)) {
            return false;
        }
        TextStatistics that = (TextStatistics) other;
        return sentenceCount == that.sentenceCount
                && wordCount == that.wordCount
                && punctuationCount == that.punctuationCount
                && numberCount == that.numberCount;
    }

    @Override
    public int hashCode() {
        return Objects.hash(sentenceCount, wordCount, punctuationCount, numberCount);
    }
}
