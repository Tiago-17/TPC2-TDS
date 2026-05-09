package com.tds.recipetds;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.tds.recipetds.models.Recipe;
import com.google.gson.Gson;
import java.util.List;

public class RecipeDetailActivity extends AppCompatActivity {

    private Recipe recipe;
    private TextView recipeNameTextView;
    private TextView recipeCategoryTextView;
    private TextView recipeIngredientsTextView;
    private TextView recipePreparationTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        // Configurar Toolbar com botão de voltar
        Toolbar toolbar = findViewById(R.id.detailToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Detalhes da Receita");
        }

        // Inicializar views
        recipeNameTextView = findViewById(R.id.recipeDetailName);
        recipeCategoryTextView = findViewById(R.id.recipeDetailCategory);
        recipeIngredientsTextView = findViewById(R.id.recipeDetailIngredients);
        recipePreparationTextView = findViewById(R.id.recipeDetailPreparation);

        // Receber dados da receita
        String recipeJson = getIntent().getStringExtra("recipe");
        if (recipeJson != null) {
            Gson gson = new Gson();
            recipe = gson.fromJson(recipeJson, Recipe.class);
            displayRecipeDetails();
        }
    }

    private void displayRecipeDetails() {
        if (recipe == null) return;

        recipeNameTextView.setText(recipe.getNome());
        recipeCategoryTextView.setText(recipe.getCategoria());

        // Exibir ingredientes
        StringBuilder ingredients = new StringBuilder();
        List<Recipe.Ingredient> ingredientsList = recipe.getIngredientes();
        if (ingredientsList != null) {
            for (int i = 0; i < ingredientsList.size(); i++) {
                ingredients.append("• ").append(ingredientsList.get(i).toString());
                if (i < ingredientsList.size() - 1) {
                    ingredients.append("\n");
                }
            }
        }
        recipeIngredientsTextView.setText(ingredients.toString());

        // Exibir modo de preparo
        if (recipe.getPreparo() != null && !recipe.getPreparo().isEmpty()) {
            StringBuilder preparation = new StringBuilder();
            List<String> steps = recipe.getPreparo();
            for (int i = 0; i < steps.size(); i++) {
                preparation.append(i + 1).append(". ").append(steps.get(i));
                if (i < steps.size() - 1) {
                    preparation.append("\n\n");
                }
            }
            recipePreparationTextView.setText(preparation.toString());
        } else {
            recipePreparationTextView.setText("Modo de preparo não disponível.");
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // Voltar para a tela anterior
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}