package com.example.lab2a_ai;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

/**
 * Adapter that binds {@link CalculationHistoryItem} entries into the history {@link android.widget.ListView}.
 */
public class HistoryAdapter extends BaseAdapter {

    private final Context context;
    private final LayoutInflater inflater;
    private final List<CalculationHistoryItem> items;

    public HistoryAdapter(Context context, List<CalculationHistoryItem> items) {
        this.context = context;
        this.inflater = LayoutInflater.from(context);
        this.items = items;
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public CalculationHistoryItem getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_history, parent, false);
            holder = new ViewHolder(convertView.findViewById(R.id.historyItemTextView));
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        CalculationHistoryItem item = getItem(position);
        TextStatistics stats = item.getStatistics();
        String formattedEntry = context.getString(
                R.string.history_entry_format,
                item.getSingleLinePreview(),
                stats.getSentenceCount(),
                stats.getWordCount(),
                stats.getPunctuationCount(),
                stats.getNumberCount()
        );
        holder.entryTextView.setText(formattedEntry);

        return convertView;
    }

    private static final class ViewHolder {
        private final TextView entryTextView;

        private ViewHolder(TextView entryTextView) {
            this.entryTextView = entryTextView;
        }
    }
}
