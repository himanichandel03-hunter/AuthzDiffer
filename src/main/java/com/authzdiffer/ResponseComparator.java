package com.authzdiffer;

import burp.api.montoya.http.message.responses.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class ResponseComparator {

    public enum Verdict {
        BLOCKED,
        POSSIBLE_ISSUE,
        NEEDS_REVIEW,
        NO_RESPONSE,
        SAME_IDENTITY
    }
    private static final String[] SENSITIVE_KEYS = {
            "email", "password", "token", "secret", "apikey", "api_key",
            "address", "phone", "ssn", "creditcard"
    };

    public List<String> sensitiveHints(HttpResponse response) {
        List<String> found = new ArrayList<>();
        if (response == null) {
            return found;
        }
        String body = response.bodyToString().toLowerCase();
        for (String key : SENSITIVE_KEYS) {
            if (body.contains("\"" + key + "\"")) {
                found.add(key);
            }
        }
        return found;
    }

    public Verdict compare(HttpResponse original, HttpResponse replayed) {
        if (original == null || replayed == null) {
            return Verdict.NO_RESPONSE;
        }

        int replayedStatus = replayed.statusCode();

        // 401/403 means the server refused the replayed request
        if (replayedStatus == 401 || replayedStatus == 403) {
            return Verdict.BLOCKED;
        }
        // An original 304 has no Body to compare, but a 2xx replay that returns
        // content means the server granted access
        if (original.statusCode() == 304
                && replayedStatus >= 200 && replayedStatus < 300
                && replayed.body().length() > 0) {
            return Verdict.POSSIBLE_ISSUE;
        }
        // Same status and same body: the other user got the same content
        boolean sameStatus = original.statusCode() == replayedStatus;
        boolean sameBody = original.bodyToString().equals(replayed.bodyToString());

        if (sameStatus && sameBody) {
            return Verdict.POSSIBLE_ISSUE;
        }

        return Verdict.NEEDS_REVIEW;
    }
}