package com.example.bankcards.util;

import org.springframework.stereotype.Component;

@Component
public class CardNumberMasker {

    public String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return cardNumber;
        }
        String lastFour = cardNumber.substring(cardNumber.length() - 4);
        return String.format("**** **** **** %s", lastFour);
    }

    public String maskCardNumber(String cardNumber, int visibleDigits) {
        if (cardNumber == null || cardNumber.length() < visibleDigits) {
            return cardNumber;
        }
        String lastDigits = cardNumber.substring(cardNumber.length() - visibleDigits);
        return String.format("**** **** **** %s", lastDigits);
    }
}