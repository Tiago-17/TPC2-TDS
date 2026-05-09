package com.tds.recipetds;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.tds.recipetds.adapters.RecipeAdapter;
import com.tds.recipetds.models.Recipe;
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

    private List<Recipe> allRecipes;
    private List<Recipe> filteredRecipes;

    private String currentSearchQuery = "";
    private String currentCategory = "Todas";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar views
        recyclerView = findViewById(R.id.recyclerView);
        searchBar = findViewById(R.id.searchBar);
        categorySpinner = findViewById(R.id.categorySpinner);
        emptyTextView = findViewById(R.id.emptyTextView);

        // Configurar RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecipeAdapter(this::openRecipeDetail);
        recyclerView.setAdapter(adapter);

        // Carregar receitas do JSON
        loadRecipes();

        // Configurar Spinner de categorias
        setupCategorySpinner();

        // Configurar barra de pesquisa
        setupSearchBar();

        // Restaurar estado se houver rotação
        if (savedInstanceState != null) {
            currentSearchQuery = savedInstanceState.getString("searchQuery", "");
            currentCategory = savedInstanceState.getString("category", "Todas");
            searchBar.setText(currentSearchQuery);

            // O spinner será restaurado automaticamente
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("searchQuery", currentSearchQuery);
        outState.putString("category", currentCategory);
    }

    private void loadRecipes() {
        allRecipes = JsonHelper.loadRecipes(this);
        filteredRecipes = new ArrayList<>(allRecipes);
        adapter.setRecipes(filteredRecipes);
        updateEmptyView();
    }

    private void setupCategorySpinner() {
        // Extrair categorias únicas das receitas
        Set<String> categorySet = new HashSet<>();
        categorySet.add("Todas");
        for (Recipe recipe : allRecipes) {
            if (recipe.getCategoria() != null) {
                categorySet.add(recipe.getCategoria());
            }
        }

        List<String> categories = new ArrayList<>(categorySet);

        // Configurar adapter do Spinner
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(spinnerAdapter);

        // Listener para mudanças de categoria
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentCategory = categories.get(position);
                applyFilters();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Não fazer nada
            }
        });
    }

    private void setupSearchBar() {
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Não usado
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString();
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Não usado
            }
        });
    }

    private void applyFilters() {
        // Aplicar filtro de categoria
        filteredRecipes = JsonHelper.filterByCategory(allRecipes, currentCategory);

        // Aplicar filtro de busca
        filteredRecipes = JsonHelper.filterByIngredients(filteredRecipes, currentSearchQuery);

        // Atualizar RecyclerView
        adapter.setRecipes(filteredRecipes);
        updateEmptyView();
    }

    private void updateEmptyView() {
        if (filteredRecipes.isEmpty()) {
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
        startActivity(intent);
    }
}