package org.example;

public class ErrorResponseDto {
    public String title;
    public String errorText;

    public ErrorResponseDto(String title, String errorText) {
        this.title = title;
        this.errorText = errorText;
    }
}
