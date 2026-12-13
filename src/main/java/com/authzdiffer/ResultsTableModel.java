package com.authzdiffer;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class ResultsTableModel extends AbstractTableModel {

    private final List<ReplayResult> results = new ArrayList<>();
    private final String[] columns = {
            "#", "Method", "Path", "Profile", "Original", "Replayed",
            "Orig. length", "Replay length", "Verdict", "Sensitive fields (hint)"
    };
    private final ResponseComparator comparator = new ResponseComparator();

    public synchronized void addResult(ReplayResult result) {
        results.add(result);
        int row = results.size() - 1;
        fireTableRowsInserted(row, row);
    }

    public synchronized ReplayResult getResult(int rowIndex) {
        return results.get(rowIndex);
    }

    public synchronized void clear() {
        int size = results.size();
        if (size == 0) {
            return;
        }
        results.clear();
        fireTableRowsDeleted(0, size - 1);
    }

    @Override
    public synchronized int getRowCount() {
        return results.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return switch (columnIndex) {
            case 0, 4, 5, 6, 7 -> Integer.class;
            default -> String.class;
        };
    }

    @Override
    public synchronized Object getValueAt(int rowIndex, int columnIndex) {
        ReplayResult r = results.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> rowIndex + 1;
            case 1 -> r.getMethod();
            case 2 -> r.getPath();
            case 3 -> r.getProfileName();
            case 4 -> r.getOriginalStatus();
            case 5 -> r.getReplayedStatus();
            case 6 -> bodyLength(r.getOriginal());
            case 7 -> bodyLength(r.getReplayed());
            case 8 -> r.getVerdict().toString();
            case 9 -> r.getSensitiveHints(comparator);
            default -> "";
        };
    }

    private int bodyLength(burp.api.montoya.http.message.HttpRequestResponse exchange) {
        return exchange.hasResponse() ? exchange.response().body().length() : 0;
    }
}