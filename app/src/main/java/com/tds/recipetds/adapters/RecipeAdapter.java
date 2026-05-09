package com.tds.recipetds.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.view.ContextThemeWrapper;
import androidx.recyclerview.widget.RecyclerView;
import com.tds.recipetds.R;
import com.tds.recipetds.models.Recipe;
import com.tds.recipetds.utils.FavoritesManager;
import java.util.ArrayList;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private List<Recipe> recipes;
    private OnRecipeClickListener listener;
    private FavoritesManager favoritesManager;

    // Interface para clique nos itens
    public interface OnRecipeClickListener {
        void onRecipeClick(Recipe recipe);
    }

    public RecipeAdapter(OnRecipeClickListener listener, FavoritesManager favoritesManager) {
        this.recipes = new ArrayList<>();
        this.listener = listener;
        this.favoritesManager = favoritesManager;
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(parent.getContext(), R.style.Theme_RecipeTDS);
        View view = LayoutInflater.from(contextThemeWrapper)
                .inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipes.get(position);
        boolean isFavorite = favoritesManager != null && favoritesManager.isFavorite(recipe.getId());
        holder.bind(recipe, listener, isFavorite);
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    // Atualizar a lista de receitas
    public void setRecipes(List<Recipe> recipes) {
        this.recipes = recipes;
        notifyDataSetChanged();
    }

    // ViewHolder
    static class RecipeViewHolder extends RecyclerView.ViewHolder {
        TextView recipeName;
        TextView recipeCategory;
        TextView recipeIngredientCount;
        ImageView favoriteIndicator;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            recipeName = itemView.findViewById(R.id.recipeName);
            recipeCategory = itemView.findViewById(R.id.recipeCategory);
            recipeIngredientCount = itemView.findViewById(R.id.recipeIngredientCount);
            favoriteIndicator = itemView.findViewById(R.id.favoriteIndicator);
        }

        public void bind(Recipe recipe, OnRecipeClickListener listener, boolean isFavorite) {
            recipeName.setText(recipe.getNome());
            recipeCategory.setText(recipe.getCategoria());

            int count = recipe.getIngredientes() != null ? recipe.getIngredientes().size() : 0;
            recipeIngredientCount.setText(count + " ingredientes");

            if (favoriteIndicator != null) {
                favoriteIndicator.setVisibility(isFavorite ? View.VISIBLE : View.GONE);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRecipeClick(recipe);
                }
            });
        }
    }
}