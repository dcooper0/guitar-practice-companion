package com.guitarpractice.practice_companion.exception;

public class PracticeSessionNotFoundException extends RuntimeException{
    public PracticeSessionNotFoundException(String message){
        super(message);
    }
}
