package com.authzdiffer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import burp.api.montoya.MontoyaApi;
import burp.api.montoya.http.handler.HttpHandler;
import burp.api.montoya.http.handler.HttpRequestToBeSent;
import burp.api.montoya.http.handler.HttpResponseReceived;
import burp.api.montoya.http.handler.RequestToBeSentAction;
import burp.api.montoya.http.handler.ResponseReceivedAction;

public class RequestLogger implements HttpHandler {

    private final MontoyaApi api;
    private final List<CapturedExchange> exchanges = new CopyOnWriteArrayList<>();

    public RequestLogger(MontoyaApi api) {
        this.api = api;
    }

    @Override
    public RequestToBeSentAction handleHttpRequestToBeSent(HttpRequestToBeSent request) {
        api.logging().logToOutput(
                request.method() + " " + request.path()
                        + " | auth header: " + request.hasHeader("Authorization")
                        + " | cookie: " + request.hasHeader("Cookie")
                        + " | body bytes: " + request.body().length()
        );
        return RequestToBeSentAction.continueWith(request);
    }

    @Override
    public ResponseReceivedAction handleHttpResponseReceived(HttpResponseReceived response) {
        api.logging().logToOutput(
                "  -> " + response.statusCode()
                        + " | " + response.initiatingRequest().path()
                        + " | body bytes: " + response.body().length()
        );
        exchanges.add(new CapturedExchange(response.initiatingRequest(), response));
        api.logging().logToOutput("  stored exchanges: " + exchanges.size());
        return ResponseReceivedAction.continueWith(response);
    }
}
