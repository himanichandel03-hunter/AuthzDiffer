package com.authzdiffer;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.ui.contextmenu.ContextMenuEvent;
import burp.api.montoya.ui.contextmenu.ContextMenuItemsProvider;
import burp.api.montoya.http.message.requests.HttpRequest;

import javax.swing.JMenuItem;
import java.awt.Component;
import java.util.List;

public class ReplayContextMenu implements ContextMenuItemsProvider {

    private final MontoyaApi api;
    private final RequestReplayer replayer;
    private final AuthProfile unauthenticated = new AuthProfile("Unauthenticated", null, null);
    private final ResponseComparator comparator = new ResponseComparator();
    private final ProfileStore profiles;
    private final ResultsPanel resultsPanel;

    public ReplayContextMenu(MontoyaApi api, RequestReplayer replayer,
                             ProfileStore profiles, ResultsPanel resultsPanel) {
        this.api = api;
        this.replayer = replayer;
        this.profiles = profiles;
        this.resultsPanel = resultsPanel;
    }

    @Override
    public List<Component> provideMenuItems(ContextMenuEvent event) {
        List<HttpRequestResponse> selected = event.selectedRequestResponses();
        if (selected.isEmpty()) {
            return List.of();
        }

        JMenuItem replayItem = new JMenuItem("Authz Differ: replay as Unauthenticated");
        replayItem.addActionListener(e -> replaySelected(selected, unauthenticated));

        JMenuItem saveItem = new JMenuItem("Authz Differ: save credentials as User B");
        saveItem.addActionListener(e -> saveAsUserB(selected.get(0)));

        JMenuItem replayAsB = new JMenuItem("Authz Differ: replay as User B");
        replayAsB.addActionListener(e -> {
            if (profiles.hasUserB()) {
                replaySelected(selected, profiles.getUserB());
            } else {
                api.logging().logToOutput("No User B saved yet. Use 'save credentials as User B' first.");
            }
        });

        return List.of(replayItem, saveItem, replayAsB);
    }

    private void saveAsUserB(HttpRequestResponse source) {
        HttpRequest request = source.request();
        String cookie = request.hasHeader("Cookie") ? request.headerValue("Cookie") : null;
        String authorization = request.hasHeader("Authorization") ? request.headerValue("Authorization") : null;

        profiles.setUserB(new AuthProfile("User B", cookie, authorization));

        api.logging().logToOutput(
                "Saved User B profile | cookie: " + (cookie != null)
                        + " | authorization: " + (authorization != null)
        );
    }

    private void replaySelected(List<HttpRequestResponse> selected, AuthProfile profile) {
        new Thread(() -> {
            for (HttpRequestResponse original : selected) {
                HttpRequestResponse replayed = replayer.replay(original.request(), profile);

                var originalResponse = original.hasResponse() ? original.response() : null;
                var replayedResponse = replayed.hasResponse() ? replayed.response() : null;

                ResponseComparator.Verdict verdict = comparator.compare(originalResponse, replayedResponse);

                String originalStatus = originalResponse != null
                        ? String.valueOf(originalResponse.statusCode()) : "none";
                String replayedStatus = replayedResponse != null
                        ? String.valueOf(replayedResponse.statusCode()) : "none";

                api.logging().logToOutput(
                        "REPLAY [" + profile + "] "
                                + original.request().method() + " " + original.request().path()
                                + " | original: " + originalStatus
                                + " | replayed: " + replayedStatus
                                + " | verdict: " + verdict
                );
                resultsPanel.addResult(new ReplayResult(
                        original.request().method(),
                        original.request().path(),
                        profile.getName(),
                        originalResponse != null ? originalResponse.statusCode() : 0,
                        replayedResponse != null ? replayedResponse.statusCode() : 0,
                        verdict,
                        original,
                        replayed
                ));
            }
        }).start();
    }
}