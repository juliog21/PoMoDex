package com.pokedex.kantopokedex;

import java.util.ArrayList;
import java.util.List;

public class FavoritesManager {

    private ArrayList<DetailedPokemon> favorites;

    public FavoritesManager() {
        favorites = new ArrayList<>();
    }

    public void addFavorite(DetailedPokemon pokemon) {
        if (pokemon == null) return;
        if (favorites.size() < 12 && favorites.stream().noneMatch(f -> f.getId()
                == pokemon.getId())) {
            favorites.add(pokemon);
        }
    }

    public boolean removeFavorite(String query) {
        return favorites.removeIf(p ->
                p.getName().equalsIgnoreCase(query) ||
                        String.valueOf(p.getId()).equals(query)
        );
    }

    public List<DetailedPokemon> getFavorites() {
        return favorites;
    }

    public int getFavoriteCount() {
        return favorites.size();
    }

    public boolean isFavorite(DetailedPokemon pokemon) {
        return pokemon != null && favorites.stream().anyMatch(f -> f.getId()
                == pokemon.getId());
    }
}