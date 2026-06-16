package com.foodrelief.util;

public class DonationAlreadyAssignedException extends Exception {

    public DonationAlreadyAssignedException(String msg) {
        super(msg);
    }

    @Override
    public String toString() {
        return "DonationAlreadyAssignedException : "
                + getMessage();
    }
}
