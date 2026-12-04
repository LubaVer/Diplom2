package model;

import com.google.gson.Gson;
import com.google.gson.stream.JsonReader;
import utils.UserDataGenerator;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;

public class User {
    private String email;
    private String password;
    private String name;
    private transient String token = "";

    public User() {
    }

    public User(String fileName) throws FileNotFoundException {
        File file = new File(fileName);
        JsonReader jsonReader = new JsonReader(new FileReader(file));
        Gson gson = new Gson();
        User loginRequest = gson.fromJson(jsonReader, User.class);
        this.email = loginRequest.email;
        this.password = loginRequest.password;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getName() {
        return name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public User(String email, String password, String name) {
        this.email = email;
        this.password = password;
        this.name = name;
    }

    public User(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public static User generateRandomUser() {
        String email = UserDataGenerator.generateEmail();
        String password = UserDataGenerator.generatePassword();
        String name = UserDataGenerator.generateName();
        return new User(email, password, name);
    }

    public String toJSON() {
        Gson gson = new Gson();
        return gson.toJson(this, User.class);
    }


}
