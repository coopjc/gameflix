package com.gameflix.model;

import com.gameflix.exception.game.InvalidSearchException;

public enum GameRating {
    E("E"),
    E10("E10"),
    T("T"),
    M("M"),
    AO("AO"),
    RP("RP");

    private final String value;

    GameRating(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}