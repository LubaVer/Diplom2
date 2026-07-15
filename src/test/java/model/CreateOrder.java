package model;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

public class CreateOrder {
    private List<String> ingredients;
    boolean corruptIngredient;

    public CreateOrder(){
        ingredients = new ArrayList<>();
    }

    public CreateOrder( boolean corruptIngredient){
        ingredients = new ArrayList<>();
        this.corruptIngredient = corruptIngredient;
    }

    public void addIngredient(String ingredientHash){
        if(corruptIngredient){
            String brokenIngredientHash = ingredientHash.substring(0, 10) + ingredientHash.substring(13, ingredientHash.length()-1);
            ingredients.add(brokenIngredientHash);
            return;
        }
        ingredients.add(ingredientHash);
    }

    public void addIngredient(Ingredient ingredient){
       addIngredient(ingredient.getId());
    }

    public String toJSON() {
        Gson gson = new Gson();
        return gson.toJson(this, CreateOrder.class);
    }
}
