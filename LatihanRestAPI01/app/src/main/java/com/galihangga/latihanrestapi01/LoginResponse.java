package com.galihangga.latihanrestapi01;


public class LoginResponse {
    private boolean success;
    private String message, token;
    private UserData user;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }

    public UserData getUser() {
        return user;
    }
}
