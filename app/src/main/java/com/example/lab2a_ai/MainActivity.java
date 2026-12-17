package com.example.lab2a_ai;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.os.BundleCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Random;

/**
 * Main screen for the Word Counter application.
 */
public class MainActivity extends AppCompatActivity {

    private static final String KEY_HISTORY_ITEMS = "key_history_items";
    private static final String KEY_SENTENCE_COUNT = "key_sentence_count";
    private static final String KEY_WORD_COUNT = "key_word_count";
    private static final String KEY_PUNCTUATION_COUNT = "key_punctuation_count";
    private static final String KEY_NUMBER_COUNT = "key_number_count";
    private static final String KEY_LAST_TEST_INDEX = "key_last_test_index";
    private static final int MAX_HISTORY_ITEMS = 50;
    private static final int MAX_SAVED_HISTORY_CHARS = 100_000;

    private final TextCounter textCounter = new TextCounter();
    private final Random random = new Random();
    private final ArrayList<CalculationHistoryItem> historyItems = new ArrayList<>();

    private TextInputLayout inputLayout;
    private TextInputEditText inputEditText;
    private TextView sentencesCountTextView;
    private TextView wordsCountTextView;
    private TextView punctuationCountTextView;
    private TextView numbersCountTextView;

    private HistoryAdapter historyAdapter;
    private TextStatistics currentStatistics = new TextStatistics(0, 0, 0, 0);
    private String[] testSentences;
    private int lastTestSentenceIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets visibleInsets = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime()
            );
            v.setPadding(visibleInsets.left, visibleInsets.top, visibleInsets.right, visibleInsets.bottom);
            return insets;
        });

        bindViews();
        testSentences = getResources().getStringArray(R.array.test_sentences);

        if (savedInstanceState != null) {
            restoreState(savedInstanceState);
        }

        setupHistoryList();
        setupListeners();
        displayStatistics(currentStatistics);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putParcelableArrayList(KEY_HISTORY_ITEMS, buildBoundedSavedHistory());
        outState.putInt(KEY_SENTENCE_COUNT, currentStatistics.getSentenceCount());
        outState.putInt(KEY_WORD_COUNT, currentStatistics.getWordCount());
        outState.putInt(KEY_PUNCTUATION_COUNT, currentStatistics.getPunctuationCount());
        outState.putInt(KEY_NUMBER_COUNT, currentStatistics.getNumberCount());
        outState.putInt(KEY_LAST_TEST_INDEX, lastTestSentenceIndex);
    }

    private ArrayList<CalculationHistoryItem> buildBoundedSavedHistory() {
        ArrayList<CalculationHistoryItem> bounded = new ArrayList<>();
        int totalChars = 0;
        for (CalculationHistoryItem item : historyItems) {
            String text = item.getInputText();
            int textLength = text != null ? text.length() : 0;
            if (totalChars + textLength > MAX_SAVED_HISTORY_CHARS) {
                continue;
            }
            bounded.add(item);
            totalChars += textLength;
        }
        return bounded;
    }

    private void bindViews() {
        inputLayout = findViewById(R.id.inputLayout);
        inputEditText = findViewById(R.id.inputEditText);
        sentencesCountTextView = findViewById(R.id.sentencesCountTextView);
        wordsCountTextView = findViewById(R.id.wordsCountTextView);
        punctuationCountTextView = findViewById(R.id.punctuationCountTextView);
        numbersCountTextView = findViewById(R.id.numbersCountTextView);
    }

    private void restoreState(Bundle savedInstanceState) {
        ArrayList<CalculationHistoryItem> savedHistory = BundleCompat.getParcelableArrayList(
                savedInstanceState,
                KEY_HISTORY_ITEMS,
                CalculationHistoryItem.class
        );
        if (savedHistory != null) {
            historyItems.clear();
            int limit = Math.min(savedHistory.size(), MAX_HISTORY_ITEMS);
            for (int i = 0; i < limit; i++) {
                CalculationHistoryItem item = savedHistory.get(i);
                if (item != null) {
                    historyItems.add(item);
                }
            }
        }

        currentStatistics = new TextStatistics(
                savedInstanceState.getInt(KEY_SENTENCE_COUNT, 0),
                savedInstanceState.getInt(KEY_WORD_COUNT, 0),
                savedInstanceState.getInt(KEY_PUNCTUATION_COUNT, 0),
                savedInstanceState.getInt(KEY_NUMBER_COUNT, 0)
        );
        lastTestSentenceIndex = savedInstanceState.getInt(KEY_LAST_TEST_INDEX, -1);
    }

    private void setupHistoryList() {
        ListView historyListView = findViewById(R.id.historyListView);
        TextView emptyHistoryTextView = findViewById(R.id.emptyHistoryTextView);
        historyListView.setEmptyView(emptyHistoryTextView);

        historyAdapter = new HistoryAdapter(this, historyItems);
        historyListView.setAdapter(historyAdapter);
        historyListView.setOnItemClickListener((parent, view, position, id) -> {
            CalculationHistoryItem selected = historyAdapter.getItem(position);
            setInputText(selected.getInputText());
        });
    }

    private void setupListeners() {
        MaterialButton countButton = findViewById(R.id.countButton);
        MaterialButton generateTestButton = findViewById(R.id.generateTestButton);

        countButton.setOnClickListener(v -> handleCountAction());
        generateTestButton.setOnClickListener(v -> handleGenerateTestSentence());

        inputEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // No action needed.
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (inputLayout.getError() != null && s != null && !s.toString().trim().isEmpty()) {
                    inputLayout.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                // No action needed.
            }
        });
    }

    private void handleCountAction() {
        Editable editable = inputEditText.getText();
        String rawText = editable != null ? editable.toString() : "";

        if (rawText.trim().isEmpty()) {
            showEmptyInputWarning();
            return;
        }

        inputLayout.setError(null);
        currentStatistics = textCounter.analyze(rawText);
        displayStatistics(currentStatistics);

        if (historyItems.isEmpty() || !rawText.equals(historyItems.get(0).getInputText())) {
            historyItems.add(0, new CalculationHistoryItem(rawText, currentStatistics));
            while (historyItems.size() > MAX_HISTORY_ITEMS) {
                historyItems.remove(historyItems.size() - 1);
            }
            historyAdapter.notifyDataSetChanged();
        }
    }

    private void handleGenerateTestSentence() {
        if (testSentences == null || testSentences.length == 0) {
            return;
        }

        int nextIndex = random.nextInt(testSentences.length);
        if (testSentences.length > 1 && nextIndex == lastTestSentenceIndex) {
            nextIndex = (nextIndex + 1) % testSentences.length;
        }
        lastTestSentenceIndex = nextIndex;

        setInputText(testSentences[nextIndex]);
    }

    private void setInputText(String text) {
        inputLayout.setError(null);
        inputEditText.setText(text);
        if (text != null) {
            inputEditText.setSelection(text.length());
        }
    }

    private void showEmptyInputWarning() {
        String warningMessage = getString(R.string.error_empty_input);
        inputLayout.setError(warningMessage);
        inputEditText.requestFocus();
        Toast.makeText(this, warningMessage, Toast.LENGTH_SHORT).show();
    }

    private void displayStatistics(TextStatistics statistics) {
        Locale locale = Locale.getDefault();
        sentencesCountTextView.setText(String.format(locale, "%d", statistics.getSentenceCount()));
        wordsCountTextView.setText(String.format(locale, "%d", statistics.getWordCount()));
        punctuationCountTextView.setText(String.format(locale, "%d", statistics.getPunctuationCount()));
        numbersCountTextView.setText(String.format(locale, "%d", statistics.getNumberCount()));
    }
}
