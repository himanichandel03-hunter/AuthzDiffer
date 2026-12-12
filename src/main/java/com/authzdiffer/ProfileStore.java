package com.authzdiffer;

public class ProfileStore {

    private volatile AuthProfile userB;

    public void setUserB(AuthProfile profile) {
        this.userB = profile;
    }

    public AuthProfile getUserB() {
        return userB;
    }

    public boolean hasUserB() {
        return userB != null;
    }
}