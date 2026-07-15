package steps;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import model.CreateOrder;
import model.Ingredient;

import java.util.List;
import java.util.Random;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

public class OrderAPI {

    private static final Random RANDOM = new Random();

    @Step("получение базового URI для Stellar Burgers")
    public static void baseURI() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
    }

    @Step("Создание заказа")
    public static Response createOrder(String token, boolean addIngredients, boolean corruptIngredient) {
        List<Ingredient> ingredients = IngredientAPI.getIngredients();

        CreateOrder createOrder = new CreateOrder(corruptIngredient);

        if (addIngredients) {
            Ingredient ingredient = ingredients.get(RANDOM.nextInt(ingredients.size()));
            createOrder.addIngredient(ingredient);
        }
        if (token != null && !token.isEmpty()) {
            return given()
                    .contentType(ContentType.JSON)
                    .header("Authorization", token)
                    .body(createOrder.toJSON())
                    .when()
                    .post("/api/orders");
        }

        return given()
                .contentType(ContentType.JSON)
                .body(createOrder.toJSON())
                .when()
                .post("/api/orders");
    }

    @Step("Получение заказов клиента")
    public static Response getUserOrders(String token) {
        if (token != null && !token.isEmpty()) {
            return given()
                    .contentType(ContentType.JSON)
                    .header("Authorization", token)
                    .when()
                    .get("/api/orders");
        }
        return given()
                .contentType(ContentType.JSON)
                .when()
                .get("/api/orders");
    }

    @Step("Проверка структуры ответа: success = true")
    public static void verifyResponseStructure(Response response) {
        verifyResponse(response, true, 200);
    }

    @Step("Проверка структуры ответа")
    public static void verifyResponse(Response response, boolean successFlag, int statusCode) {
        response.then()
                .statusCode(statusCode)
                .body("success", is(successFlag));
    }

    @Step("Проверка структуры внутренней ошибки сервера")
    public static void verifyInternelServerErrorResponse(Response response) {
        response.then()
                .statusCode(500);
    }
}
