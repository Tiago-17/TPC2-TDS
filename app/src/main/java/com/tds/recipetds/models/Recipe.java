package com.tds.recipetds.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Recipe {
    private int id;
    private String nome;
    private String categoria;
    
    @SerializedName("doses_base")
    private int porcoes;
    
    private List<Ingredient> ingredientes;
    
    @SerializedName("passos")
    private List<String> preparo;

    public Recipe() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public int getPorcoes() {
        return porcoes;
    }

    public void setPorcoes(int porcoes) {
        this.porcoes = porcoes;
    }

    public List<Ingredient> getIngredientes() {
        return ingredientes;
    }

    public void setIngredientes(List<Ingredient> ingredientes) {
        this.ingredientes = ingredientes;
    }

    public List<String> getPreparo() {
        return preparo;
    }

    public void setPreparo(List<String> preparo) {
        this.preparo = preparo;
    }

    // Método para verificar se a receita contém determinado ingrediente
    public boolean containsIngredient(String searchQuery) {
        if (ingredientes == null || searchQuery == null) return false;
        String query = searchQuery.toLowerCase();
        for (Ingredient ing : ingredientes) {
            if (ing.getItem().toLowerCase().contains(query)) {
                return true;
            }
        }
        return false;
    }

    public static class Ingredient {
        private String item;
        private double quantidade;
        private String unidade;

        public String getItem() {
            return item;
        }

        public void setItem(String item) {
            this.item = item;
        }

        public double getQuantidade() {
            return quantidade;
        }

        public void setQuantidade(double quantidade) {
            this.quantidade = quantidade;
        }

        public String getUnidade() {
            return unidade;
        }

        public void setUnidade(String unidade) {
            this.unidade = unidade;
        }

        @Override
        public String toString() {
            // Formatação amigável: "8.0 unidades de Ovos" ou similar
            // Se a quantidade for inteira, remover o .0
            String qtdStr = (quantidade == (long) quantidade) ? String.format("%d", (long) quantidade) : String.format("%s", quantidade);
            return qtdStr + " " + unidade + " de " + item;
        }
    }
}
