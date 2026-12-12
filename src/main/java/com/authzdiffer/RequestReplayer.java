package com.authzdiffer;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.http.message.requests.HttpRequest;

public class RequestReplayer {

    private final MontoyaApi api;

    public RequestReplayer(MontoyaApi api) {
        this.api = api;
    }

    public HttpRequestResponse replay(HttpRequest original, AuthProfile profile) {
        HttpRequest modified = original
                .withRemovedHeader("Cookie")
                .withRemovedHeader("Authorization")
                .withRemovedHeader("If-None-Match")
                .withRemovedHeader("If-Modified-Since");

        if (profile.getCookie() != null) {
            modified = modified.withAddedHeader("Cookie", profile.getCookie());
        }
        if (profile.getAuthorization() != null) {
            modified = modified.withAddedHeader("Authorization", profile.getAuthorization());
        }

        return api.http().sendRequest(modified);
    }
}