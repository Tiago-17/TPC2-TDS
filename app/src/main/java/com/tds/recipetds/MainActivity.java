package com.tds.recipetds;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.tds.recipetds.adapters.RecipeAdapter;
import com.tds.recipetds.models.Recipe;
import com.tds.recipetds.utils.FavoritesManager;
import com.tds.recipetds.utils.JsonHelper;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RecipeAdapter adapter;
    private TextInputEditText searchBar;
    private Spinner categorySpinner;
    private TextView emptyTextView;
    private Toolbar toolbar;

    private List<Recipe> allRecipes;
    private List<Recipe> filteredRecipes;
    private FavoritesManager favoritesManager;

    private String currentSearchQuery = "";
    private String currentCategory = "Todas";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Ponto 7: Splash Screen
        SplashScreen.installSplashScreen(this);
        EdgeToEdge.enable(this);
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Ajustar padding para não ficar por baixo da status bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Ponto 6: Toolbar para o menu de tema
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Inicializar views
        recyclerView = findViewById(R.id.recyclerView);
        searchBar = findViewById(R.id.searchBar);
        categorySpinner = findViewById(R.id.categorySpinner);
        emptyTextView = findViewById(R.id.emptyTextView);

        favoritesManager = new FavoritesManager(this);

        // Configurar RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecipeAdapter(this::openRecipeDetail, favoritesManager);
        recyclerView.setAdapter(adapter);

        // Carregar receitas
        allRecipes = JsonHelper.loadRecipes(this);
        
        // Configurar Spinner de categorias
        setupCategorySpinner();

        // Configurar barra de pesquisa
        setupSearchBar();

        // Ponto 5: Restaurar estado se houver rotação
        if (savedInstanceState != null) {
            currentSearchQuery = savedInstanceState.getString("searchQuery", "");
            currentCategory = savedInstanceState.getString("category", "Todas");
            searchBar.setText(currentSearchQuery);
            
            // Restaurar seleção do Spinner após o setup
            categorySpinner.post(() -> {
                ArrayAdapter<String> spinnerAdapter = (ArrayAdapter<String>) categorySpinner.getAdapter();
                if (spinnerAdapter != null) {
                    int pos = spinnerAdapter.getPosition(currentCategory);
                    if (pos >= 0) {
                        categorySpinner.setSelection(pos);
                    }
                }
            });
        }
        
        applyFilters();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("searchQuery", currentSearchQuery);
        outState.putString("category", currentCategory);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_toggle_theme) {
            toggleTheme();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Atualizar a lista para refletir mudanças nos favoritos
        applyFilters();
    }

    private void toggleTheme() {
        int nightMode = AppCompatDelegate.getDefaultNightMode();
        if (nightMode == AppCompatDelegate.MODE_NIGHT_YES) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        }
    }

    private void setupCategorySpinner() {
        Set<String> categorySet = new HashSet<>();
        for (Recipe recipe : allRecipes) {
            if (recipe.getCategoria() != null) {
                categorySet.add(recipe.getCategoria());
            }
        }

        List<String> categories = new ArrayList<>(categorySet);
        java.util.Collections.sort(categories);
        
        // Adicionar opções especiais no início
        categories.add(0, "Apenas Favoritos");
        categories.add(0, "Todas");

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(spinnerAdapter);

        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentCategory = categories.get(position);
                applyFilters();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupSearchBar() {
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString();
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void applyFilters() {
        List<Recipe> result;
        
        if ("Apenas Favoritos".equals(currentCategory)) {
            result = new ArrayList<>();
            for (Recipe r : allRecipes) {
                if (favoritesManager.isFavorite(r.getId())) {
                    result.add(r);
                }
            }
        } else {
            result = JsonHelper.filterByCategory(allRecipes, currentCategory);
        }

        filteredRecipes = JsonHelper.filterByIngredients(result, currentSearchQuery);
        adapter.setRecipes(filteredRecipes);
        updateEmptyView();
    }

    private void updateEmptyView() {
        if (filteredRecipes == null || filteredRecipes.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyTextView.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyTextView.setVisibility(View.GONE);
        }
    }

    private void openRecipeDetail(Recipe recipe) {
        Intent intent = new Intent(this, RecipeDetailActivity.class);
        Gson gson = new Gson();
        String recipeJson = gson.toJson(recipe);
        intent.putExtra("recipe", recipeJson);
        intent.putExtra("userIngredients", currentSearchQuery);
        startActivity(intent);
    }
}
