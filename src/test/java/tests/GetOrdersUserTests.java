package tests;

import io.restassured.response.Response;
import model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import steps.OrderAPI;
import steps.UserAPI;

public class GetOrdersUserTests {

    private User testUser;

    @BeforeEach
    void setUp() {
        OrderAPI.baseURI();
    }

    @AfterEach
    void cleanUp(){
        if (testUser != null && !testUser.getToken().isEmpty()){
            UserAPI.deleteUser(testUser.getToken());
        }
    }

    @Test
    @DisplayName("Получение заказов пользователя без авторизации")
    public void getOrdersWithoutAuth() {

        Response response = OrderAPI.getUserOrders("");
        OrderAPI.verifyResponse(response, false, 401);
    }

    @Test
    @DisplayName("Получение заказов пользователя с авторизацией")
    public void getOrdersWithAuth() {

        testUser = User.generateRandomUser();
        Response createResponse = UserAPI.createUser(testUser);
        UserAPI.verifyResponseStructure(createResponse);
        Response loginResponse = UserAPI.sendLoginRequest(testUser.getEmail(), testUser.getPassword());
        String token = loginResponse.then().extract().path("accessToken");
        testUser.setToken(token);
        Response response = OrderAPI.createOrder(token, true, false);
        OrderAPI.verifyResponse(response, true, 200);
        response = OrderAPI.getUserOrders(token);
        OrderAPI.verifyResponse(response, true, 200);

    }
}
