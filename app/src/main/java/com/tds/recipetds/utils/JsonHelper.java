package com.tds.recipetds.utils;

import android.content.Context;
import com.tds.recipetds.models.Recipe;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class JsonHelper {

    /**
     * Carrega a lista de receitas do arquivo recipes.json em assets
     */
    public static List<Recipe> loadRecipes(Context context) {
        try {
            // Ler o arquivo JSON
            InputStream inputStream = context.getAssets().open("receitas.json");
            int size = inputStream.available();
            byte[] buffer = new byte[size];
            inputStream.read(buffer);
            inputStream.close();

            // Converter para String
            String json = new String(buffer, StandardCharsets.UTF_8);

            // Parse JSON para List<Recipe> usando Gson
            Gson gson = new Gson();
            Type listType = new TypeToken<List<Recipe>>(){}.getType();
            List<Recipe> recipes = gson.fromJson(json, listType);

            return recipes != null ? recipes : new ArrayList<>();

        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Filtra receitas por ingredientes fornecidos pelo usuário
     */
    public static List<Recipe> filterByIngredients(List<Recipe> recipes, String searchQuery) {
        List<Recipe> filtered = new ArrayList<>();

        if (searchQuery == null || searchQuery.trim().isEmpty()) {
            return recipes; // Retorna todas se não há busca
        }

        for (Recipe recipe : recipes) {
            if (recipe.containsIngredient(searchQuery)) {
                filtered.add(recipe);
            }
        }

        return filtered;
    }

    /**
     * Filtra receitas por categoria (vegetariano, peixe, carne, etc.)
     */
    public static List<Recipe> filterByCategory(List<Recipe> recipes, String category) {
        List<Recipe> filtered = new ArrayList<>();

        if (category == null || category.equals("Todas")) {
            return recipes; // Retorna todas se categoria for "Todas"
        }

        for (Recipe recipe : recipes) {
            if (recipe.getCategoria() != null &&
                    recipe.getCategoria().equalsIgnoreCase(category)) {
                filtered.add(recipe);
            }
        }

        return filtered;
    }
}