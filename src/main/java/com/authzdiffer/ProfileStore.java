package com.authzdiffer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

public class ProfileStore {

    private final Map<String, AuthProfile> profiles = new ConcurrentSkipListMap<>();

    public void save(AuthProfile profile) {
        profiles.put(profile.getName(), profile);
    }

    public List<AuthProfile> all() {
        return new ArrayList<>(profiles.values());
    }

    public boolean isEmpty() {
        return profiles.isEmpty();
    }
}