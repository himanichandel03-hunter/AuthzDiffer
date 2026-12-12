package com.authzdiffer;

public class AuthProfile {

    private final String name;
    private final String cookie;
    private final String authorization;

    public AuthProfile(String name, String cookie, String authorization) {
        this.name = name;
        this.cookie = cookie;
        this.authorization = authorization;
    }

    public String getName() {
        return name;
    }

    public String getCookie() {
        return cookie;
    }

    public String getAuthorization() {
        return authorization;
    }

    @Override
    public String toString() {
        return name;
    }
}
