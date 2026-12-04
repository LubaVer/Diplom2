package utils;

import java.util.Random;

import net.datafaker.Faker;

public class UserDataGenerator {

    private static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyz";
    private static final Random random = new Random();

    /**
     * Генерирует случайную строку заданной длины из букв
     */
    private static String generateRandomString(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("Длина строки должна быть положительной: " + length);
        }
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }

    /**
     * Генерирует имя пользователя (фиксированное для читаемости отчётов)
     */
    public static String generateName() {
        String[] names = {"John", "Alice", "Bob", "Carol", "David"};
        return names[random.nextInt(names.length)];
    }

    /**
     * Генерирует случайный пароль длиной 8–16 символов
     */
    public static String generatePassword() {
        int length = 8 + random.nextInt(9); // 8–16 символов
        return generateRandomString(length);
    }

    public static String generateEmail() {
        Faker faker = new Faker();
        return faker.internet().emailAddress();
    }
}
