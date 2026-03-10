package com.example.boardPrompt.global.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    private String error;
    private String message;

    public static ErrorResponse forbidden(String message) {
        return new ErrorResponse("Forbidden", message);
    }
}
