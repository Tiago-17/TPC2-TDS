package com.tds.recipetds;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.tds.recipetds.models.Recipe;
import com.tds.recipetds.utils.FavoritesManager;
import com.google.gson.Gson;
import java.util.List;
import java.util.Locale;

public class RecipeDetailActivity extends AppCompatActivity {

    private Recipe recipe;
    private String userIngredientsQuery = "";
    private int currentServings;
    private FavoritesManager favoritesManager;
    
    private TextView recipeNameTextView;
    private TextView recipeCategoryTextView;
    private TextView recipeIngredientsTextView;
    private TextView recipePreparationTextView;
    private Spinner servingsSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        // Ajustar padding para não ficar por baixo da status bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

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
        servingsSpinner = findViewById(R.id.servingsSpinner);

        favoritesManager = new FavoritesManager(this);

        // Receber dados da receita
        String recipeJson = getIntent().getStringExtra("recipe");
        userIngredientsQuery = getIntent().getStringExtra("userIngredients");
        if (userIngredientsQuery == null) userIngredientsQuery = "";

        if (recipeJson != null) {
            Gson gson = new Gson();
            recipe = gson.fromJson(recipeJson, Recipe.class);
            currentServings = recipe.getPorcoes();
            setupServingsSpinner();
            displayRecipeDetails();
        }

        if (savedInstanceState != null) {
            currentServings = savedInstanceState.getInt("currentServings");
            // Restaurar a seleção do spinner se necessário
            displayRecipeDetails();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("currentServings", currentServings);
    }

    private void setupServingsSpinner() {
        Integer[] options = {1, 2, 4, 6, 8, 10, 12};
        ArrayAdapter<Integer> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        servingsSpinner.setAdapter(adapter);

        // Definir seleção inicial baseada na dose base da receita
        for (int i = 0; i < options.length; i++) {
            if (options[i] == recipe.getPorcoes()) {
                servingsSpinner.setSelection(i);
                break;
            }
        }

        servingsSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentServings = (Integer) parent.getItemAtPosition(position);
                displayRecipeDetails();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void displayRecipeDetails() {
        if (recipe == null) return;

        recipeNameTextView.setText(recipe.getNome());
        recipeCategoryTextView.setText(recipe.getCategoria());

        // Exibir ingredientes com escala de doses e indicação de falta
        StringBuilder ingredientsText = new StringBuilder();
        List<Recipe.Ingredient> ingredientsList = recipe.getIngredientes();
        
        if (ingredientsList != null) {
            double ratio = (double) currentServings / recipe.getPorcoes();
            String[] userQueryWords = userIngredientsQuery.toLowerCase().split("[,\\s]+");

            for (int i = 0; i < ingredientsList.size(); i++) {
                Recipe.Ingredient ing = ingredientsList.get(i);
                double scaledAmount = ing.getQuantidade() * ratio;
                
                // Formatação da quantidade escalada
                String qtdStr = (scaledAmount == (long) scaledAmount) ? 
                        String.format(Locale.getDefault(), "%d", (long) scaledAmount) : 
                        String.format(Locale.getDefault(), "%.1f", scaledAmount);

                // Verificar se o utilizador tem o ingrediente
                boolean hasIngredient = false;
                if (!userIngredientsQuery.isEmpty()) {
                    for (String word : userQueryWords) {
                        if (!word.isEmpty() && ing.getItem().toLowerCase().contains(word)) {
                            hasIngredient = true;
                            break;
                        }
                    }
                }

                String prefix = hasIngredient ? "✅ " : "❌ ";
                ingredientsText.append(prefix)
                        .append(qtdStr).append(" ")
                        .append(ing.getUnidade()).append(" de ")
                        .append(ing.getItem());

                if (i < ingredientsList.size() - 1) {
                    ingredientsText.append("\n");
                }
            }
        }
        recipeIngredientsTextView.setText(ingredientsText.toString());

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
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.recipe_detail_menu, menu);
        updateFavoriteIcon(menu.findItem(R.id.action_favorite));
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // Voltar para a tela anterior
            return true;
        } else if (item.getItemId() == R.id.action_favorite) {
            if (recipe != null) {
                favoritesManager.toggleFavorite(recipe.getId());
                updateFavoriteIcon(item);
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void updateFavoriteIcon(MenuItem item) {
        if (recipe != null && item != null) {
            if (favoritesManager.isFavorite(recipe.getId())) {
                item.setIcon(android.R.drawable.btn_star_big_on);
            } else {
                item.setIcon(android.R.drawable.btn_star_big_off);
            }
        }
    }
}
