package com.tds.recipetds.utils;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

public class FavoritesManager {
    private static final String PREF_NAME = "recipe_favorites";
    private static final String KEY_FAVORITES = "favorites_ids";
    private SharedPreferences sharedPreferences;

    public FavoritesManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public boolean isFavorite(int recipeId) {
        Set<String> favorites = sharedPreferences.getStringSet(KEY_FAVORITES, new HashSet<>());
        return favorites.contains(String.valueOf(recipeId));
    }

    public void toggleFavorite(int recipeId) {
        Set<String> favorites = new HashSet<>(sharedPreferences.getStringSet(KEY_FAVORITES, new HashSet<>()));
        String idStr = String.valueOf(recipeId);
        
        if (favorites.contains(idStr)) {
            favorites.remove(idStr);
        } else {
            favorites.add(idStr);
        }
        
        sharedPreferences.edit().putStringSet(KEY_FAVORITES, favorites).apply();
    }
}
