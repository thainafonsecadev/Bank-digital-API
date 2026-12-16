package com.thainafonsecadev.bancodigital.Validation;

public final class DocumentoValidator {

    private static final int[] CPF_FIRST_WEIGHTS = {10, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] CPF_SECOND_WEIGHTS = {11, 10, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] CNPJ_FIRST_WEIGHTS = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] CNPJ_SECOND_WEIGHTS = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private DocumentoValidator() {
    }

    public static boolean isValid(String document) {
        if (document == null) {
            return false;
        }

        String digits = document.replaceAll("\\D", "");
        if ((digits.length() != 11 && digits.length() != 14)
                || digits.chars().distinct().count() == 1) {
            return false;
        }

        int[] firstWeights = digits.length() == 11 ? CPF_FIRST_WEIGHTS : CNPJ_FIRST_WEIGHTS;
        int[] secondWeights = digits.length() == 11 ? CPF_SECOND_WEIGHTS : CNPJ_SECOND_WEIGHTS;
        int firstDigit = calculateDigit(digits, firstWeights);
        int secondDigit = calculateDigit(digits, secondWeights);

        return digits.charAt(digits.length() - 2) - '0' == firstDigit
                && digits.charAt(digits.length() - 1) - '0' == secondDigit;
    }

    private static int calculateDigit(String digits, int[] weights) {
        int sum = 0;
        for (int i = 0; i < weights.length; i++) {
            sum += (digits.charAt(i) - '0') * weights[i];
        }
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }
}
