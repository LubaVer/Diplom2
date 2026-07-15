package tests;

import io.restassured.response.Response;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import steps.OrderAPI;
import steps.UserAPI;

public class CreateOrderTests {

    @BeforeEach
    void setUp() {
        OrderAPI.baseURI();
    }

    @ParameterizedTest
    @DisplayName("Создание заказа")
    @CsvSource(delimiter = ';',
            value = {
                    "true; true; true; 200",
                    "true; false; false; 400",
                    "false; true; true; 200",
                    "false; false; false; 400",
            })
    void createOrderTest(boolean auth, boolean ingredient, boolean successFlag, int statusCode) {
        String token = "";

        if (auth) {
            User testUser = User.generateRandomUser();
            Response createResponse = UserAPI.createUser(testUser);
            UserAPI.verifyResponseStructure(createResponse);
            Response loginResponse = UserAPI.sendLoginRequest(testUser.getEmail(), testUser.getPassword());
            token = loginResponse.then().extract().path("accessToken");
        }

        Response response = OrderAPI.createOrder(token, ingredient, false);
        OrderAPI.verifyResponse(response, successFlag, statusCode);

    }

    @ParameterizedTest
    @DisplayName("Создание заказа")
    @CsvSource(delimiter = ';',
            value = {
                    "true",
                    "false",
            })
    void createOrderWithInvalidIngredientHashTest(boolean auth) {
        String token = "";

        if (auth) {
            User testUser = User.generateRandomUser();
            Response createResponse = UserAPI.createUser(testUser);
            UserAPI.verifyResponseStructure(createResponse);
            Response loginResponse = UserAPI.sendLoginRequest(testUser.getEmail(), testUser.getPassword());
            token = loginResponse.then().extract().path("accessToken");
        }

        Response response = OrderAPI.createOrder(token, true, true);
        OrderAPI.verifyInternelServerErrorResponse(response);
    }
}
