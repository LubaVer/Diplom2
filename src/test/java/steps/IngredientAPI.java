package steps;

import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import model.Ingredient;
import model.IngredientResponse;

import java.util.List;

import static io.restassured.RestAssured.given;

public class IngredientAPI {
    @Step("Получение всех ингредиентов")
    public static List<Ingredient> getIngredients() {
        return given()
                .contentType(ContentType.JSON)
                .when()
                .get("/api/ingredients")
                .as(IngredientResponse.class)
                .getData();
    }
}
