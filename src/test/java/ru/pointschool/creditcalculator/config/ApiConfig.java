package ru.pointschool.creditcalculator.config;

/**
 * Конфигурация API для кредитного калькулятора
 */
public class ApiConfig {
    /**
     * Базовый URL API
     * Может быть переопределен через системное свойство: -Dapi.url=...
     */
    public static final String BASE_URL = System.getProperty("api.url", "https://creditcalculator.pointschool.ru");

    /**
     * Таймаут подключения в миллисекундах
     */
    public static final int CONNECTION_TIMEOUT_MS = 5000;

    /**
     * Таймаут чтения данных в миллисекундах
     */
    public static final int SOCKET_TIMEOUT_MS = 10000;
}

