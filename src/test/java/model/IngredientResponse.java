package model;

import java.util.List;

public class IngredientResponse {
    private Boolean success;
    private List<Ingredient> data;

    public IngredientResponse() {
    }

    public List<Ingredient> getData() {
        return data;
    }

    public Boolean getSuccess() {
        return success;
    }
}