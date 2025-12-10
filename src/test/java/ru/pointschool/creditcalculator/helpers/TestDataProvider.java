package ru.pointschool.creditcalculator.helpers;


public class TestDataProvider {
    // Константы для суммы кредита
    public static final int MIN_LOAN_AMOUNT = 100_000;
    public static final int MAX_LOAN_AMOUNT = 500_000;
    public static final int TOTAL_CREDIT = 500_000;
    
    // Константы для первоначального взноса
    public static final int MIN_INITIAL_PAYMENT = 0;
    public static final int ZERO_INITIAL_PAYMENT = 0;
    
    // Константы для срока кредита
    public static final int MIN_CREDIT_TERM = 12;
    public static final int MAX_CREDIT_TERM = 60;
    
    // Тестовые значения для позитивных сценариев
    public static final int TEST_LOAN_AMOUNT_100K = 100_000;
    public static final int TEST_LOAN_AMOUNT_150K = 150_000;
    public static final int TEST_LOAN_AMOUNT_200K = 200_000;
    public static final int TEST_LOAN_AMOUNT_250K = 250_000;
    public static final int TEST_LOAN_AMOUNT_300K = 300_000;
    public static final int TEST_LOAN_AMOUNT_400K = 400_000;
    public static final int TEST_LOAN_AMOUNT_500K = 500_000;
    
    public static final int TEST_INITIAL_PAYMENT_50K = 50_000;
    public static final int TEST_INITIAL_PAYMENT_75K = 75_000;
    public static final int TEST_INITIAL_PAYMENT_100K = 100_000;
    public static final int TEST_INITIAL_PAYMENT_150K = 150_000;
    public static final int TEST_INITIAL_PAYMENT_200K = 200_000;
    public static final int TEST_INITIAL_PAYMENT_250K = 250_000;
    
    public static final int TEST_CREDIT_TERM_12 = 12;
    public static final int TEST_CREDIT_TERM_24 = 24;
    public static final int TEST_CREDIT_TERM_36 = 36;
    public static final int TEST_CREDIT_TERM_48 = 48;
    public static final int TEST_CREDIT_TERM_60 = 60;
    
    // Негативные значения для тестов
    public static final int INVALID_LOAN_BELOW_MIN = 99_999;
    public static final int INVALID_LOAN_ABOVE_MAX = 500_001;
    public static final int INVALID_CREDIT_TERM_BELOW_MIN = 11;
    public static final int INVALID_CREDIT_TERM_ABOVE_MAX = 61;
}
