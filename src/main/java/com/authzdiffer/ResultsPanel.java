package com.authzdiffer;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.ui.editor.EditorOptions;
import burp.api.montoya.ui.editor.HttpRequestEditor;
import burp.api.montoya.ui.editor.HttpResponseEditor;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import javax.swing.JButton;
import java.awt.FlowLayout;

public class ResultsPanel extends JPanel {

    private final ResultsTableModel model = new ResultsTableModel();
    private final HttpRequestEditor replayedRequestViewer;
    private final HttpResponseEditor originalResponseViewer;
    private final HttpResponseEditor replayedResponseViewer;


    public ResultsPanel(MontoyaApi api) {
        super(new BorderLayout());

        replayedRequestViewer = api.userInterface().createHttpRequestEditor(EditorOptions.READ_ONLY);
        originalResponseViewer = api.userInterface().createHttpResponseEditor(EditorOptions.READ_ONLY);
        replayedResponseViewer = api.userInterface().createHttpResponseEditor(EditorOptions.READ_ONLY);

        JTabbedPane details = new JTabbedPane();
        details.addTab("Replayed request", replayedRequestViewer.uiComponent());
        details.addTab("Original response", originalResponseViewer.uiComponent());
        details.addTab("Replayed response", replayedResponseViewer.uiComponent());

        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int viewRow = table.getSelectedRow();
            if (viewRow < 0) {
                return;
            }
            int modelRow = table.convertRowIndexToModel(viewRow);
            showResult(model.getResult(modelRow));
        });

        JSplitPane split = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT, new JScrollPane(table), details);
        split.setResizeWeight(0.4);
        JButton clearButton = new JButton("Clear results");
        clearButton.addActionListener(e -> model.clear());
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(clearButton);
        add(toolbar, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
    }

    private void showResult(ReplayResult result) {
        replayedRequestViewer.setRequest(result.getReplayed().request());

        if (result.getOriginal().hasResponse()) {
            originalResponseViewer.setResponse(result.getOriginal().response());
        }
        if (result.getReplayed().hasResponse()) {
            replayedResponseViewer.setResponse(result.getReplayed().response());
        }
    }

    public void addResult(ReplayResult result) {
        SwingUtilities.invokeLater(() -> model.addResult(result));
    }
}