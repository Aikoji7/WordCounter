package com.example.lab2a_ai;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.Objects;

/**
 * Represents a single calculation entry in the current session's history.
 */
public final class CalculationHistoryItem implements Parcelable {

    private static final int MAX_PREVIEW_LENGTH = 160;

    public static final Creator<CalculationHistoryItem> CREATOR = new Creator<CalculationHistoryItem>() {
        @Override
        public CalculationHistoryItem createFromParcel(Parcel in) {
            return new CalculationHistoryItem(in);
        }

        @Override
        public CalculationHistoryItem[] newArray(int size) {
            return new CalculationHistoryItem[size];
        }
    };

    private final String inputText;
    private final TextStatistics statistics;
    private transient String cachedPreview;

    public CalculationHistoryItem(String inputText, TextStatistics statistics) {
        this.inputText = inputText != null ? inputText : "";
        this.statistics = Objects.requireNonNull(statistics, "statistics must not be null");
    }

    private CalculationHistoryItem(Parcel in) {
        String readText = in.readString();
        this.inputText = readText != null ? readText : "";
        int sentences = in.readInt();
        int words = in.readInt();
        int punctuation = in.readInt();
        int numbers = in.readInt();
        this.statistics = new TextStatistics(sentences, words, punctuation, numbers);
    }

    public String getInputText() {
        return inputText;
    }

    public TextStatistics getStatistics() {
        return statistics;
    }

    /**
     * Returns a bounded, single-line normalized preview of the input text for compact history display.
     */
    public String getSingleLinePreview() {
        if (cachedPreview == null) {
            cachedPreview = buildSingleLinePreview(inputText);
        }
        return cachedPreview;
    }

    private static String buildSingleLinePreview(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        StringBuilder preview = new StringBuilder(Math.min(text.length(), MAX_PREVIEW_LENGTH + 3));
        boolean pendingSpace = false;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (Character.isWhitespace(ch)) {
                if (preview.length() > 0) {
                    pendingSpace = true;
                }
                continue;
            }
            if (pendingSpace) {
                if (preview.length() >= MAX_PREVIEW_LENGTH) {
                    preview.append("...");
                    return preview.toString();
                }
                preview.append(' ');
                pendingSpace = false;
            }
            if (preview.length() >= MAX_PREVIEW_LENGTH) {
                preview.append("...");
                return preview.toString();
            }
            preview.append(ch);
        }
        return preview.toString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(inputText);
        dest.writeInt(statistics.getSentenceCount());
        dest.writeInt(statistics.getWordCount());
        dest.writeInt(statistics.getPunctuationCount());
        dest.writeInt(statistics.getNumberCount());
    }
}
