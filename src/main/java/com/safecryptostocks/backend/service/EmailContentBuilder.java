package com.safecryptostocks.backend.service;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class EmailContentBuilder {

    public String buildTradeEmail(String userEmail, String type, String coinName, String coinSymbol,
                                  double quantity, double price, double total) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        return "Hi " + userEmail + ",\n\n"
                + "Your " + type.toUpperCase() + " transaction was successful.\n\n"
                + "Coin: " + coinName + " (" + coinSymbol + ")\n"
                + "Quantity: " + quantity + "\n"
                + "Price per Coin: ₹" + String.format("%,.2f", price) + "\n"
                + "Total Amount: ₹" + String.format("%,.2f", total) + "\n"
                + "Date: " + time + "\n\n"
                + "Thank you for trading with SafeCryptoStocks!";
    }
}
