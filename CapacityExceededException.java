package com.foodrelief.util;


public class CapacityExceededException extends Exception {

    public CapacityExceededException(String msg) {
        super(msg);
    }

    @Override
    public String toString() {
        return "CapacityExceededException : " + getMessage();
    }
}