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
import net.datafaker.Faker;

import java.io.FileNotFoundException;

import static steps.UserAPI.*;

public class UserProfileTests {

    private Faker faker;
    private User testUser;

    @BeforeEach
    void setUp() {
        UserAPI.baseURI();
        faker = new Faker();
    }

    @AfterEach
    void cleanUp(){
        if (testUser != null && !testUser.getToken().isEmpty()){
            UserAPI.deleteUser(testUser.getToken());
        }
    }

    @Test
    @DisplayName("Изменение данных пользователя с неверным токеном")
    void changeUserDataWithWrongAuthTest() throws FileNotFoundException {
        User updateUserProfileRequest = UserAPI.prepareValidLoginRequest("src/test/resources/valid_user.json");
        Response loginResponse = UserAPI.sendLoginRequest(updateUserProfileRequest.getEmail(), updateUserProfileRequest.getPassword());
        String token = loginResponse.then().extract().path("accessToken");
        String brokenToken = token.substring(0, 10) + token.substring(13, token.length() - 1);
        Response response = UserAPI.sendUpdateUserDataRequest(updateUserProfileRequest, brokenToken);
        checkStatusCode(response, 403);
        checkSuccessAndErrorMessage(response, "success", false, "message",
                "invalid token");
    }

    @ParameterizedTest
    @DisplayName("Изменение данных авторизованного пользователя")
    @CsvSource(delimiter = ';',
            value = {"test-data@yandex.ru; 12345; David;true; 200",
                    "''; 1234; David; false; 403",
                    "test-data@yandex.ru; ''; David; true; 200",
                    "test-data@yandex.ru; 12345; '';true; 200",
                    "''; ''; ''; false; 403",
            })
    void changeUserDataWithAuthTest(String email, String password, String name, boolean successFlag, int statusCode) throws FileNotFoundException {
        testUser = User.generateRandomUser();
        Response createResponse = UserAPI.createUser(testUser);
        UserAPI.verifyResponseStructure(createResponse);
        Response loginResponse = UserAPI.sendLoginRequest(testUser.getEmail(), testUser.getPassword());
        String token = loginResponse.then().extract().path("accessToken");
        testUser.setToken(token);
        String newEmail = email;
        if (!email.isEmpty()) {
            newEmail = faker.internet().emailAddress();
        }
        testUser.setEmail(newEmail);
        testUser.setName(name);
        testUser.setPassword(password);
        Response response = UserAPI.sendUpdateUserDataRequest(testUser, token);
        UserAPI.verifyResponse(response, successFlag, statusCode);
    }


    @ParameterizedTest
    @DisplayName("Изменение данных пользователя без авторизации")
    @CsvSource(delimiter = ';',
            value = {"test-data@yandex.ru; 12345; David",
                    "''; 1234; David",
                    "test-data@yandex.ru; ''; David",
                    "test-data@yandex.ru; 12345; ''",
                    "''; ''; ''",
            })
    void changeUserDataWithoutAuthTest(String email, String password, String name) {
        User testUser = User.generateRandomUser();
        String newEmail = email;
        if (!email.isEmpty()) {
            newEmail = faker.internet().emailAddress();
        }
        testUser.setEmail(newEmail);
        testUser.setName(name);
        testUser.setPassword(password);

        Response response = UserAPI.sendUpdateUserDataRequest(testUser, "");
        checkStatusCode(response, 401);
        checkSuccessAndErrorMessage(response, "success", false, "message",
                "You should be authorised");
    }
}
