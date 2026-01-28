package com.example.weatherbot.config;

import com.kaleert.nyagram.command.CommandContext;
import com.kaleert.nyagram.exception.ArgumentParseException;
import com.kaleert.nyagram.exception.BotControllerAdvice;
import com.kaleert.nyagram.exception.BotExceptionHandler;

@BotControllerAdvice
public class GlobalErrorHandler {

    // Ловим ошибки валидации (в том числе из FSM методов)
    @BotExceptionHandler(ArgumentParseException.class)
    public void handleValidation(ArgumentParseException e, CommandContext ctx) {
        // Если ошибка произошла внутри FSM (ввод времени), пользователь получит этот ответ
        // и останется в том же состоянии, чтобы попробовать снова.
        ctx.reply("⚠️ " + e.getMessage() + "\nПопробуйте еще раз.");
    }
    
    @BotExceptionHandler(Exception.class)
    public void handleGeneric(Exception e, CommandContext ctx) {
        ctx.reply("❌ Произошла непредвиденная ошибка.");
        e.printStackTrace(); // Логируем
    }
}