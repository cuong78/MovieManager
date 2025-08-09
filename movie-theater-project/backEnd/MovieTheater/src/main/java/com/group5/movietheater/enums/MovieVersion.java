package com.group5.movietheater.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum MovieVersion {
    _2D("2D"),
    _3D("3D");

    private final String value;

    MovieVersion(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static MovieVersion fromValue(String value) {
        if (value == null) {
            return null;
        }

        for (MovieVersion version : MovieVersion.values()) {
            if (version.value.equals(value)) {
                return version;
            }
        }

        throw new IllegalArgumentException("Unknown MovieVersion: " + value);
    }
}
