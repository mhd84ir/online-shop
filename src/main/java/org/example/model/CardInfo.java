package org.example.model;

import java.util.regex.Pattern;
import org.example.model.exception.ValidationException;

/** Bank card data typed on the gateway page. It is never stored and never printed in full. */
public record CardInfo(String cardNumber) {

    private static final Pattern FORMAT = Pattern.compile("^\\d{16}$");

    public CardInfo {
        cardNumber = Digits.withoutSeparators(cardNumber);
        if (!FORMAT.matcher(cardNumber).matches()) {
            throw new ValidationException("شماره کارت باید ۱۶ رقم باشد.");
        }
    }

    public static CardInfo of(String raw) {
        return new CardInfo(raw);
    }

    public String masked() {
        return cardNumber.substring(0, 4) + "-****-****-" + cardNumber.substring(12);
    }

    @Override
    public String toString() {
        return "CardInfo[" + masked() + "]";
    }
}
