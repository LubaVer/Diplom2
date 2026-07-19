package steps;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.http.ContentType;
import model.User;

import java.io.FileNotFoundException;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class UserAPI {

    @Step("получение базового URI для Stellar Burgers")
    public static void baseURI() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
    }

    @Step("Создание пользователя")
    public static Response createUser(User user) {

        return given()
                .contentType(ContentType.JSON)
                .body(user.toJSON())
                .when()
                .post("/api/auth/register");

    }

    @Step("Подготовка данных для авторизации из файла {fileName}")
    public static User prepareValidLoginRequest(String fileName) throws FileNotFoundException {
        return new User(fileName);
    }

    @Step("Отправка POST‑запроса для авторизации пользователя с проверкой статуса")
    public static Response sendLoginRequestAndCheckStatus(User loginRequest) {
        return given()
                .contentType(ContentType.JSON)
                .body(loginRequest.toJSON())
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .extract().response();
    }

    @Step("Отправка POST‑запроса для авторизации с логином '{login}'")
    public static Response sendLoginRequest(String login, String password) {
        User request = new User(login, password);
        return given()
                .contentType(ContentType.JSON)
                .body(request.toJSON())
                .when()
                .post("/api/auth/login")
                .then()
                .extract().response();
    }

    @Step("Отправка PATCH‑запроса для изменения пользователя")
    public static Response sendUpdateUserDataRequest(User request, String token) {
        if (token != null && !token.isEmpty()) {
            return given()
                    .contentType(ContentType.JSON)
                    .header("Authorization", token)
                    .body(request.toJSON())
                    .when()
                    .patch("/api/auth/user")
                    .then()
                    .extract().response();
        }

        return given()
                .contentType(ContentType.JSON)
                .body(request.toJSON())
                .when()
                .patch("/api/auth/user")
                .then()
                .extract().response();
    }

    @Step("Проверка поля ошибки '{expectedField}': содержит '{description}'")
    public static void checkErrorMessage(Response response, String expectedField, String description) {
        response.then()
                .body(expectedField, containsString(description));
    }

    @Step("Проверка поля ошибки '{expectedField}': содержит '{description}' и successField = '{successFlag}'")
    public static void checkSuccessAndErrorMessage(Response response, String successField, boolean successFlag, String expectedMsgField, String msgDescription) {
        response.then()
                .body(successField, is(successFlag))
                .body(expectedMsgField, containsString(msgDescription));
    }

    @Step("Проверка статуса кода: {expectedStatusCode}")
    public static void checkStatusCode(Response response, int expectedStatusCode) {
        response.then().statusCode(expectedStatusCode);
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

    @Step("Удаление пользователя")
    public static void deleteUser(String token) {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", token)
                .when()
                .delete("/api/auth/user");

    }
}

