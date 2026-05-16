package com.tds.recipetds;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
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
    private LinearLayout ingredientsContainer;
    private TextView recipePreparationTextView;
    private Spinner servingsSpinner;
    private java.util.HashSet<Integer> checkedIngredients = new java.util.HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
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
        ingredientsContainer = findViewById(R.id.ingredientsContainer);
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
            java.io.Serializable savedChecked = savedInstanceState.getSerializable("checkedIngredients");
            if (savedChecked instanceof java.util.HashSet) {
                checkedIngredients = (java.util.HashSet<Integer>) savedChecked;
            }
            displayRecipeDetails();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("currentServings", currentServings);
        outState.putSerializable("checkedIngredients", checkedIngredients);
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
        ingredientsContainer.removeAllViews();
        List<Recipe.Ingredient> ingredientsList = recipe.getIngredientes();
        
        if (ingredientsList != null) {
            double ratio = (double) currentServings / recipe.getPorcoes();
            String[] userQueryWords = userIngredientsQuery.toLowerCase().split("[,\\s]+");

            for (int i = 0; i < ingredientsList.size(); i++) {
                final int index = i;
                Recipe.Ingredient ing = ingredientsList.get(i);
                
                View ingredientView = getLayoutInflater().inflate(R.layout.item_ingredient, ingredientsContainer, false);
                View ingredientRow = ingredientView.findViewById(R.id.ingredientRow);
                ImageView statusIcon = ingredientView.findViewById(R.id.ingredientStatusIcon);
                TextView ingredientText = ingredientView.findViewById(R.id.ingredientText);

                double scaledAmount = ing.getQuantidade() * ratio;
                
                // Formatação da quantidade escalada
                String qtdStr = (scaledAmount == (long) scaledAmount) ? 
                        String.format(Locale.getDefault(), "%d", (long) scaledAmount) : 
                        String.format(Locale.getDefault(), "%.1f", scaledAmount);

                // Estado inicial baseado na pesquisa (apenas se ainda não estiver preenchido por restauro de estado)
                if (checkedIngredients.isEmpty() && !userIngredientsQuery.isEmpty()) {
                    for (String word : userQueryWords) {
                        if (!word.isEmpty() && ing.getItem().toLowerCase().contains(word)) {
                            checkedIngredients.add(index);
                            break;
                        }
                    }
                }

                updateIngredientUI(statusIcon, ingredientText, index, qtdStr, ing);

                View.OnClickListener toggleListener = v -> {
                    if (checkedIngredients.contains(index)) {
                        checkedIngredients.remove(index);
                    } else {
                        checkedIngredients.add(index);
                    }
                    updateIngredientUI(statusIcon, ingredientText, index, qtdStr, ing);
                };

                ingredientRow.setOnClickListener(toggleListener);

                ingredientsContainer.addView(ingredientView);
            }
        }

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

    private void updateIngredientUI(ImageView statusIcon, TextView text, int index, String qtdStr, Recipe.Ingredient ing) {
        boolean isChecked = checkedIngredients.contains(index);
        
        if (isChecked) {
            statusIcon.setImageResource(R.drawable.ic_check);
            statusIcon.setColorFilter(ContextCompat.getColor(this, android.R.color.holo_green_dark));
            text.setPaintFlags(text.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            text.setAlpha(0.5f);
        } else {
            statusIcon.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
            statusIcon.setColorFilter(ContextCompat.getColor(this, android.R.color.holo_red_dark));
            text.setPaintFlags(text.getPaintFlags() & (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG));
            text.setAlpha(1.0f);
        }

        text.setText(qtdStr + " " + ing.getUnidade() + " de " + ing.getItem());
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
