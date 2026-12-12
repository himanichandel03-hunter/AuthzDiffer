package com.authzdiffer;

import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.http.message.responses.HttpResponse;

public class CapturedExchange {

    private final HttpRequest request;
    private final HttpResponse response;

    public CapturedExchange(HttpRequest request, HttpResponse response) {
        this.request = request;
        this.response = response;
    }

    public HttpRequest getRequest() {
        return request;
    }

    public HttpResponse getResponse() {
        return response;
    }

    @Override
    public String toString() {
        return request.method() + " " + request.path() + " -> " + response.statusCode();
    }
}