package com.gameflix.model;

import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public class GameSpecs {

    public static Specification<Game> titleContains(String q) {
        return (root, query, cb) -> {
            if(q == null || q.isBlank()) return null;
            return cb.like(cb.lower(root.get("title")), "%" + q.trim().toLowerCase() + "%");
        };
    }

    public static Specification<Game> hasGenre(String genre) {
        return (root, query, cb) -> {
          if(genre == null || genre.isBlank()) return null;
          return cb.equal(cb.lower(root.get("genre")), genre.trim().toLowerCase());
        };
    }

    public static Specification<Game> hasRating(GameRating rating) {
        return (root, query, cb) -> {
            if(rating == null) return null;
            return cb.equal(cb.lower(root.get("rating")), rating.toString().toLowerCase());
        };
    }
}