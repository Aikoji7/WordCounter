package com.example.lab2a_ai;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reusable text analyzer that counts sentences, words, punctuation marks, and numbers.
 *
 * <p>Counting rules:
 * <ul>
 *     <li><b>Sentences:</b> Terminated by '.', '!', or '?' (consecutive terminators like "..." or
 *     "?!" count as one ending; decimal points inside numbers like "3.14" do not end a sentence).
 *     Non-empty text without terminators, or trailing alphanumeric content after the last
 *     terminator, counts as an additional sentence.</li>
 *     <li><b>Words:</b> Alphanumeric tokens separated by whitespace or punctuation, keeping
 *     internal apostrophes, hyphens, and decimal points (e.g., "don't", "well-known", "3.14").
 *     Numbers also count as words.</li>
 *     <li><b>Punctuation marks:</b> Unicode punctuation characters, excluding decimal dots inside
 *     numbers.</li>
 *     <li><b>Numbers:</b> Standalone integer or decimal digit sequences not attached to letters
 *     (e.g., "42", "3.14").</li>
 * </ul>
 */
public final class TextCounter {

    private static final Pattern WORD_PATTERN =
            Pattern.compile("[\\p{L}\\p{N}]+(?:['’\\-][\\p{L}\\p{N}]+|\\.\\d+)*");

    private static final Pattern NUMBER_PATTERN =
            Pattern.compile("(?<![\\p{L}\\p{N}])\\d+(?:\\.\\d+)?(?![\\p{L}\\p{N}])");

    /**
     * Counts sentences, words, punctuation marks, and numbers in the given text.
     *
     * @param input text to analyze (may be {@code null} or blank)
     * @return immutable {@link TextStatistics} containing all four counts
     */
    public TextStatistics analyze(String input) {
        if (input == null || input.trim().isEmpty()) {
            return new TextStatistics(0, 0, 0, 0);
        }

        int sentences = countSentences(input);
        int words = countMatches(WORD_PATTERN, input);
        int punctuation = countPunctuationMarks(input);
        int numbers = countMatches(NUMBER_PATTERN, input);

        return new TextStatistics(sentences, words, punctuation, numbers);
    }

    private int countSentences(String text) {
        int sentenceCount = 0;
        boolean inTerminatorRun = false;
        boolean hasContentSinceLastTerminator = false;

        for (int i = 0; i < text.length(); i++) {
            char currentChar = text.charAt(i);
            boolean isSentenceEnd = isSentenceTerminator(currentChar)
                    && !(currentChar == '.' && isDecimalDot(text, i));

            if (isSentenceEnd) {
                if (!inTerminatorRun) {
                    sentenceCount++;
                    inTerminatorRun = true;
                    hasContentSinceLastTerminator = false;
                }
            } else {
                inTerminatorRun = false;
                if (Character.isLetterOrDigit(currentChar)) {
                    hasContentSinceLastTerminator = true;
                }
            }
        }

        if (hasContentSinceLastTerminator) {
            sentenceCount++;
        }

        return sentenceCount;
    }

    private int countMatches(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    private int countPunctuationMarks(String text) {
        int count = 0;
        int length = text.length();

        for (int i = 0; i < length; ) {
            int codePoint = text.codePointAt(i);
            int charCount = Character.charCount(codePoint);

            if (isPunctuationCodePoint(codePoint)) {
                boolean isDecimalPoint = codePoint == '.' && isDecimalDot(text, i);
                if (!isDecimalPoint) {
                    count++;
                }
            }

            i += charCount;
        }

        return count;
    }

    private boolean isSentenceTerminator(char ch) {
        return ch == '.' || ch == '!' || ch == '?';
    }

    private boolean isDecimalDot(String text, int index) {
        return index > 0
                && index + 1 < text.length()
                && Character.isDigit(text.charAt(index - 1))
                && Character.isDigit(text.charAt(index + 1));
    }

    private boolean isPunctuationCodePoint(int codePoint) {
        int type = Character.getType(codePoint);
        return type == Character.CONNECTOR_PUNCTUATION
                || type == Character.DASH_PUNCTUATION
                || type == Character.START_PUNCTUATION
                || type == Character.END_PUNCTUATION
                || type == Character.INITIAL_QUOTE_PUNCTUATION
                || type == Character.FINAL_QUOTE_PUNCTUATION
                || type == Character.OTHER_PUNCTUATION;
    }
}
