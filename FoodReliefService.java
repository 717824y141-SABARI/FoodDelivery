package com.foodrelief.service;

import java.sql.Connection;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;

import com.foodrelief.bean.Donation;
import com.foodrelief.bean.Trip;
import com.foodrelief.dao.DonationDAO;
import com.foodrelief.dao.TripDAO;
import com.foodrelief.util.DBUtil;
import com.foodrelief.util.ValidationException;
import com.foodrelief.util.CapacityExceededException;
import com.foodrelief.util.DonationAlreadyAssignedException;

public class FoodReliefService {

    private DonationDAO donationDAO = new DonationDAO();
    private TripDAO tripDAO = new TripDAO();

    public Donation viewDonationDetails(String donationID)
            throws Exception {

        if (donationID == null || donationID.trim().isEmpty()) {
            throw new ValidationException(
                    "Donation ID cannot be empty");
        }

        return donationDAO.findDonation(donationID);
    }

    public List<Donation> viewDonationsByStatusAndArea(
            String status,
            String cityArea)
            throws Exception {

        return donationDAO.viewDonationsByStatusAndArea(
                status,
                cityArea);
    }

    public boolean registerNewDonation(
            Donation donation)
            throws Exception {

        if (donation == null)
            throw new ValidationException(
                    "Donation cannot be null");

        if (donation.getDonationID() == null ||
            donation.getDonationID().trim().isEmpty())
            throw new ValidationException(
                    "Donation ID required");

        if (donation.getDonorName() == null ||
            donation.getDonorName().trim().isEmpty())
            throw new ValidationException(
                    "Donor Name required");

        if (donation.getApproxQuantityKg() <= 0)
            throw new ValidationException(
                    "Quantity must be positive");

        donation.setDonationStatus("OPEN");

        return donationDAO.insertDonation(donation);
    }

    public List<Trip> listTripsByVolunteerAndDate(
            String volunteerID,
            Date date)
            throws Exception {

        if (volunteerID == null ||
            volunteerID.trim().isEmpty()) {
            throw new ValidationException(
                    "Volunteer ID required");
        }

        if (date == null) {
            throw new ValidationException(
                    "Date required");
        }

        return tripDAO.findTripsByVolunteerAndDate(
                volunteerID,
                date);
    }

    public List<Trip> listTripsByDate(Date date)
            throws Exception {

        if (date == null)
            throw new ValidationException(
                    "Date required");

        return tripDAO.findTripsByDate(date);
    }

    public boolean createTripForDonation(
            String donationID,
            String volunteerID,
            String vehicleType,
            double vehicleCapacityKg,
            Timestamp assignedTime,
            String deliveryLocation,
            String deliveryNgoName)
            throws Exception {

        Donation donation =
                donationDAO.findDonation(donationID);

        if (donation == null)
            return false;

        if (!donation.getDonationStatus()
                .equalsIgnoreCase("OPEN")) {

            throw new DonationAlreadyAssignedException(
                    "Donation already assigned");
        }

        if (vehicleCapacityKg <
                donation.getApproxQuantityKg()) {

            throw new CapacityExceededException(
                    "Vehicle capacity insufficient");
        }

        Connection con = null;

        try {

            con = DBUtil.getDBConnection();
            con.setAutoCommit(false);

            Trip trip = new Trip();

            trip.setTripID(
                    tripDAO.generateTripID());

            trip.setDonationID(donationID);
            trip.setVolunteerID(volunteerID);
            trip.setVehicleType(vehicleType);
            trip.setVehicleCapacityKg(vehicleCapacityKg);
            trip.setAssignedTime(assignedTime);
            trip.setDeliveryLocation(deliveryLocation);
            trip.setDeliveryNgoOrShelterName(
                    deliveryNgoName);
            trip.setTripStatus("PLANNED");
            trip.setDeliveredQuantityKg(0);

            boolean tripInserted =
                    tripDAO.insertTrip(trip);

            boolean donationUpdated =
                    donationDAO.updateDonationStatus(
                            donationID,
                            "ASSIGNED");

            if (tripInserted &&
                donationUpdated) {

                con.commit();
                return true;
            }

            con.rollback();

        } catch (Exception e) {

            if (con != null)
                con.rollback();

            throw e;

        } finally {

            if (con != null)
                con.close();
        }

        return false;
    }

    public boolean updateTripOutcome(
            int tripID,
            String newStatus,
            double deliveredQty,
            String notes)
            throws Exception {

        Trip trip = tripDAO.findTrip(tripID);

        if (trip == null)
            return false;

        Donation donation =
                donationDAO.findDonation(
                        trip.getDonationID());

        if (donation == null)
            return false;

        tripDAO.updateTripStatusAndOutcome(
                tripID,
                newStatus,
                deliveredQty,
                notes);

        if (newStatus.equalsIgnoreCase(
                "COMPLETED")) {

            String donationStatus =
                    deliveredQty > 0
                    ? "DELIVERED"
                    : "DISCARDED";

            donationDAO
                .updateDonationStatusAndRemarks(
                        donation.getDonationID(),
                        donationStatus,
                        notes);
        }

        return true;
    }

    public boolean closeOrCancelDonation(
            String donationID,
            Timestamp referenceTime,
            String closeReason)
            throws Exception {

        Donation donation =
                donationDAO.findDonation(
                        donationID);

        if (donation == null)
            return false;

        if (donation.getDonationStatus()
                .equalsIgnoreCase("DELIVERED")
                ||
            donation.getDonationStatus()
                .equalsIgnoreCase("DISCARDED")) {

            return donationDAO
                    .updateDonationStatusAndRemarks(
                            donationID,
                            donation.getDonationStatus(),
                            closeReason);
        }

        return donationDAO
                .updateDonationStatusAndRemarks(
                        donationID,
                        "CANCELLED",
                        closeReason);
    }
}