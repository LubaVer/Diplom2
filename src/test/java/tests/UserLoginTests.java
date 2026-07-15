package tests;

import io.restassured.response.Response;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import steps.UserAPI;

import java.io.FileNotFoundException;

import static steps.UserAPI.*;

public class UserLoginTests {

    @BeforeEach
    void setUp() {
        UserAPI.baseURI();
    }

    @Test
    @DisplayName("Логин под существующим пользователем")
    void successfulLoginTest() throws FileNotFoundException {
        User validLoginRequest = UserAPI.prepareValidLoginRequest("src/test/resources/valid_user.json");
        Response response = UserAPI.sendLoginRequestAndCheckStatus(validLoginRequest);
        UserAPI.verifyResponseStructure(response);
    }

    @ParameterizedTest
    @DisplayName("Запрос логина с неполными данными")
    @CsvFileSource(files = "src/test/resources/invalid-login-test-data.csv")
    void loginWithInvalidCredentialsTest(
            String login,
            String password,
            int expectedStatusCode,
            String successField,
            Boolean successFlag,
            String expectedField,
            String description) {
        Response response = sendLoginRequest(login, password);
        checkStatusCode(response, expectedStatusCode);
        if (expectedStatusCode >= 400) {
            checkSuccessAndErrorMessage(response, successField, successFlag, expectedField, description);
        }
    }
}

