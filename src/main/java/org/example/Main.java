package org.example;

import org.example.bot.CreditBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public class Main {
    public static void main(String[] args) {
        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(new CreditBot());
            System.out.println("Credit Bot запущен!");
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}
