package com.authzdiffer;

import burp.api.montoya.http.message.HttpRequestResponse;

public class ReplayResult {

    private final String method;
    private final String path;
    private final String profileName;
    private final int originalStatus;
    private final int replayedStatus;
    private final ResponseComparator.Verdict verdict;
    private final HttpRequestResponse original;
    private final HttpRequestResponse replayed;

    public ReplayResult(String method, String path, String profileName,
                        int originalStatus, int replayedStatus,
                        ResponseComparator.Verdict verdict,
                        HttpRequestResponse original, HttpRequestResponse replayed) {
        this.method = method;
        this.path = path;
        this.profileName = profileName;
        this.originalStatus = originalStatus;
        this.replayedStatus = replayedStatus;
        this.verdict = verdict;
        this.original = original;
        this.replayed = replayed;
    }

    public String getMethod() { return method; }
    public String getPath() { return path; }
    public String getProfileName() { return profileName; }
    public int getOriginalStatus() { return originalStatus; }
    public int getReplayedStatus() { return replayedStatus; }
    public ResponseComparator.Verdict getVerdict() { return verdict; }
    public HttpRequestResponse getOriginal() { return original; }
    public HttpRequestResponse getReplayed() { return replayed; }
    private String sensitiveHints;

    public synchronized String getSensitiveHints(ResponseComparator comparator) {
        if (sensitiveHints == null) {
            sensitiveHints = replayed.hasResponse()
                    ? String.join(", ", comparator.sensitiveHints(replayed.response()))
                    : "";
        }
        return sensitiveHints;
    }
}