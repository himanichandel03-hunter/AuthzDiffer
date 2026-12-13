package com.authzdiffer;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.ui.contextmenu.ContextMenuEvent;
import burp.api.montoya.ui.contextmenu.ContextMenuItemsProvider;
import burp.api.montoya.http.message.requests.HttpRequest;

import javax.swing.JMenuItem;
import javax.swing.JMenu;
import javax.swing.JOptionPane;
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

        JMenu replayMenu = new JMenu("Authz Differ: replay as");

        JMenuItem unauthItem = new JMenuItem("Unauthenticated");
        unauthItem.addActionListener(e -> replaySelected(selected, unauthenticated));
        replayMenu.add(unauthItem);

        for (AuthProfile profile : profiles.all()) {
            JMenuItem item = new JMenuItem(profile.getName());
            item.addActionListener(e -> replaySelected(selected, profile));
            replayMenu.add(item);
        }

        JMenuItem saveItem = new JMenuItem("Authz Differ: save credentials as profile...");
        saveItem.addActionListener(e -> saveProfile(selected.get(0)));

        return List.of(replayMenu, saveItem);
    }
    private void saveProfile(HttpRequestResponse source) {
        String name = JOptionPane.showInputDialog(
                null, "Profile name (for example Admin or Normal user):",
                "Save profile", JOptionPane.QUESTION_MESSAGE);
        if (name == null || name.isBlank()) {
            return;
        }

        HttpRequest request = source.request();
        String cookie = request.hasHeader("Cookie") ? request.headerValue("Cookie") : null;
        String authorization = request.hasHeader("Authorization") ? request.headerValue("Authorization") : null;

        profiles.save(new AuthProfile(name.trim(), cookie, authorization));

        api.logging().logToOutput(
                "Saved profile '" + name.trim() + "' | cookie: " + (cookie != null)
                        + " | authorization: " + (authorization != null)
        );
    }

    private boolean isSameIdentity(HttpRequest request, AuthProfile profile) {
        String auth = request.hasHeader("Authorization") ? request.headerValue("Authorization") : null;
        String cookie = request.hasHeader("Cookie") ? request.headerValue("Cookie") : null;

        if (profile.getAuthorization() != null) {
            return profile.getAuthorization().equals(auth);
        }
        if (profile.getCookie() != null) {
            return profile.getCookie().equals(cookie);
        }
        // Unauthenticated profile: same identity only if the original had no credentials either
        return auth == null && cookie == null;
    }
    private boolean isStaticFile(String path) {
        String p = path.toLowerCase();
        int q = p.indexOf('?');
        if (q >= 0) {
            p = p.substring(0, q);
        }
        for (String ext : new String[]{".js", ".css", ".png", ".jpg", ".jpeg", ".gif",
                ".svg", ".ico", ".woff", ".woff2", ".ttf", ".avif", ".webp", ".map"}) {
            if (p.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }

    private void replaySelected(List<HttpRequestResponse> selected, AuthProfile profile) {
        new Thread(() -> {
            for (HttpRequestResponse original : selected) {
                if (isStaticFile(original.request().path())) {
                    api.logging().logToOutput("Skipped static file: " + original.request().path());
                    continue;
                }
                HttpRequestResponse replayed = replayer.replay(original.request(), profile);

                var originalResponse = original.hasResponse() ? original.response() : null;
                var replayedResponse = replayed.hasResponse() ? replayed.response() : null;

                ResponseComparator.Verdict verdict = isSameIdentity(original.request(), profile)
                        ? ResponseComparator.Verdict.SAME_IDENTITY
                        : comparator.compare(originalResponse, replayedResponse);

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