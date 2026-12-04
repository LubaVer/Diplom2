package tests;

import io.restassured.response.Response;
import model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import steps.UserAPI;

import static org.hamcrest.Matchers.is;

public class CreateUserRequestTests {
    private User testUser;

    @BeforeEach
    void setUp() {
        UserAPI.baseURI();
    }

    @AfterEach
    void cleanUp(){
        if (testUser != null && !testUser.getToken().isEmpty()){
            UserAPI.deleteUser(testUser.getToken());
        }
    }

    @Test
    @DisplayName("Успешное создание уникального пользователя")
    void createUniqUserTest() {
        testUser = User.generateRandomUser();
        Response response = UserAPI.createUser(testUser);
        UserAPI.verifyResponseStructure(response);
        Response loginResponse = UserAPI.sendLoginRequest(testUser.getEmail(), testUser.getPassword());
        String token = loginResponse.then().extract().path("accessToken");
        testUser.setToken(token);
        response.then()
                .body("user.email", is(testUser.getEmail()))
                .body("user.name", is(testUser.getName()));

    }

    @Test
    @DisplayName("Создание существующего пользователя")
    void createDuplicateUserTest() {
        testUser = User.generateRandomUser();
        Response response = UserAPI.createUser(testUser);

        response.then()
                .statusCode(200)
                .body("success", is(true))
                .body("user.email", is(testUser.getEmail()))
                .body("user.name", is(testUser.getName()));
        Response loginResponse = UserAPI.sendLoginRequest(testUser.getEmail(), testUser.getPassword());
        String token = loginResponse.then().extract().path("accessToken");
        testUser.setToken(token);
        response = UserAPI.createUser(testUser);

        response.then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", is("User already exists"));
    }

    @ParameterizedTest
    @DisplayName("Создание пользователя без обязательного поля")
    @CsvSource(delimiter = ';',
            value = {
                    "''; 1234; David",
                    "test-data@yandex.ru; ''; David",
                    "test-data@yandex.ru; 12345; ''",
                    "''; ''; ''",
            })
    void createUserWithoutDataTest(String email, String password, String name) {
        testUser = new User(email, password, name);
        Response response = UserAPI.createUser(testUser);

        UserAPI.checkErrorMessage(response, "message", "Email, password and name are required fields");
        UserAPI.checkStatusCode(response, 403);
    }
}