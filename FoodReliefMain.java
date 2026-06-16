package com.foodrelief.app;

import java.sql.Timestamp;
import java.util.Scanner;

import com.foodrelief.bean.Donation;
import com.foodrelief.service.FoodReliefService;
import com.foodrelief.util.CapacityExceededException;
import com.foodrelief.util.DonationAlreadyAssignedException;
import com.foodrelief.util.ValidationException;

public class FoodReliefMain {

    private static FoodReliefService service = new FoodReliefService();

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {

            Donation donation = new Donation();

            donation.setDonationID("DN2001");
            donation.setDonorName("Meenakshi Rao");
            donation.setDonorPhone("9998887771");
            donation.setDonorAddress("Flat 5C, Sunrise Apartments");
            donation.setCityArea("Adyar");
            donation.setFoodType("COOKED");
            donation.setApproxQuantityKg(25.0);

            Timestamp preparedTime =
                    new Timestamp(System.currentTimeMillis());

            Timestamp expiryTime =
                    new Timestamp(
                            System.currentTimeMillis()
                                    + (3L * 60 * 60 * 1000));

            donation.setPreparedTime(preparedTime);
            donation.setExpiryCutoffTime(expiryTime);
            donation.setPreferredPickupSlot("Within next 2 hours");
            donation.setDonationStatus("OPEN");

            donation.setRemarks(
                    "Vegetarian food in stainless steel containers");

            boolean result =
                    service.registerNewDonation(donation);

            System.out.println(
                    result
                            ? "DONATION REGISTERED"
                            : "DONATION REGISTRATION FAILED");

        } catch (ValidationException e) {

            System.out.println(
                    "Validation Error : " + e);

        } catch (Exception e) {

            System.out.println(
                    "System Error : " + e.getMessage());
        }

        try {

            Timestamp assignedTime =
                    new Timestamp(System.currentTimeMillis());

            boolean result =
                    service.createTripForDonation(
                            "DN2001",
                            "VL201",
                            "CAR",
                            50.0,
                            assignedTime,
                            "Shelter Home B, Main Road",
                            "Shelter Home B");

            System.out.println(
                    result
                            ? "TRIP CREATED"
                            : "TRIP CREATION FAILED");

        } catch (CapacityExceededException e) {

            System.out.println(
                    "Capacity Error : " + e);

        } catch (DonationAlreadyAssignedException e) {

            System.out.println(
                    "Assignment Error : " + e);

        } catch (ValidationException e) {

            System.out.println(
                    "Validation Error : " + e);

        } catch (Exception e) {

            System.out.println(
                    "System Error : " + e.getMessage());
        }

        sc.close();
    }
}