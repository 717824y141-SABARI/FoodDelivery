package com.foodrelief.dao;
import java.sql.Connection;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;
import com.foodrelief.util.DBUtil;
import com.foodrelief.bean.Trip;


public class TripDAO {

	public int generateTripID()
			throws Exception{

			    Connection con =
			            DBUtil.getDBConnection();

			    Statement st =
			            con.createStatement();

			    ResultSet rs =
			            st.executeQuery(
			             "SELECT NVL(MAX(trip_id),860000)+1 FROM TRIP_TBL");

			    rs.next();

			    return rs.getInt(1);
			}
	public boolean insertTrip(Trip trip)
			throws Exception{

			    String sql=
			            "INSERT INTO TRIP_TBL VALUES(?,?,?,?,?,?,?,?,?,?,?,?)";

			    Connection con =
			            DBUtil.getDBConnection();

			    PreparedStatement ps=
			            con.prepareStatement(sql);

			    ps.setInt(1,trip.getTripID());
			    ps.setString(2,trip.getDonationID());
			    ps.setString(3,trip.getVolunteerID());
			    ps.setString(4,trip.getVehicleType());
			    ps.setDouble(5,trip.getVehicleCapacityKg());
			    ps.setTimestamp(6,trip.getAssignedTime());
			    ps.setTimestamp(7,trip.getPickupTime());
			    ps.setString(8,trip.getDeliveryLocation());
			    ps.setString(9,trip.getDeliveryNgoOrShelterName());
			    ps.setDouble(10,trip.getDeliveredQuantityKg());
			    ps.setString(11,trip.getTripStatus());
			    ps.setString(12,trip.getNotes());

			    return ps.executeUpdate()>0;
			}

	public Trip findTrip(int tripID)
			throws Exception {

			    Connection con =
			      DBUtil.getDBConnection();

			    String sql =
			      "SELECT * FROM TRIP_TBL WHERE TRIP_ID=?";

			    PreparedStatement ps =
			      con.prepareStatement(sql);

			    ps.setInt(1,tripID);

			    ResultSet rs =
			      ps.executeQuery();

			    if(rs.next()) {

			        Trip trip = new Trip();

			        trip.setTripID(rs.getInt("TRIP_ID"));
			        trip.setDonationID(rs.getString("DONATION_ID"));
			        trip.setVolunteerID(rs.getString("VOLUNTEER_ID"));
			        trip.setVehicleType(rs.getString("VEHICLE_TYPE"));
			        trip.setVehicleCapacityKg(
			                rs.getDouble("VEHICLE_CAPACITY_KG"));
			        trip.setAssignedTime(
			                rs.getTimestamp("ASSIGNED_TIME"));
			        trip.setPickupTime(
			                rs.getTimestamp("PICKUP_TIME"));
			        trip.setDeliveryLocation(
			                rs.getString("DELIVERY_LOCATION"));
			        trip.setDeliveryNgoOrShelterName(
			                rs.getString("DELIVERY_NGO_NAME"));
			        trip.setDeliveredQuantityKg(
			                rs.getDouble("DELIVERED_QUANTITY_KG"));
			        trip.setTripStatus(
			                rs.getString("TRIP_STATUS"));
			        trip.setNotes(
			                rs.getString("NOTES"));

			        return trip;
			    }

			    return null;
			}

	public List<Trip>
	findTripsByVolunteerAndDate(
	        String volunteerID,
	        Date date)
	throws Exception {

	    List<Trip> trips =
	      new ArrayList<>();

	    Connection con =
	      DBUtil.getDBConnection();

	    String sql =
	      "SELECT * FROM TRIP_TBL " +
	      "WHERE VOLUNTEER_ID=? " +
	      "AND TRUNC(ASSIGNED_TIME)=?";

	    PreparedStatement ps =
	      con.prepareStatement(sql);

	    ps.setString(1,volunteerID);
	    ps.setDate(2,date);

	    ResultSet rs =
	      ps.executeQuery();

	    while(rs.next()) {

	        Trip trip = new Trip();

	        trip.setTripID(rs.getInt("TRIP_ID"));
	        trip.setDonationID(
	                rs.getString("DONATION_ID"));

	        trip.setTripStatus(
	                rs.getString("TRIP_STATUS"));

	        trips.add(trip);
	    }

	    return trips;
	}

	public List<Trip>
	findTripsByDate(Date date)
	throws Exception {

	    List<Trip> list =
	      new ArrayList<>();

	    Connection con =
	      DBUtil.getDBConnection();

	    String sql =
	      "SELECT * FROM TRIP_TBL " +
	      "WHERE TRUNC(ASSIGNED_TIME)=?";

	    PreparedStatement ps =
	      con.prepareStatement(sql);

	    ps.setDate(1,date);

	    ResultSet rs =
	      ps.executeQuery();

	    while(rs.next()) {

	        Trip trip = new Trip();

	        trip.setTripID(
	            rs.getInt("TRIP_ID"));

	        trip.setVolunteerID(
	            rs.getString("VOLUNTEER_ID"));

	        trip.setTripStatus(
	            rs.getString("TRIP_STATUS"));

	        list.add(trip);
	    }

	    return list;
	}

	public boolean updateTripStatusAndOutcome(
	        int tripID,
	        String newStatus,
	        double deliveredQty,
	        String notes)
	throws Exception {

	    Connection con =
	      DBUtil.getDBConnection();

	    String sql =
	      "UPDATE TRIP_TBL " +
	      "SET TRIP_STATUS=?, " +
	      "DELIVERED_QUANTITY_KG=?, " +
	      "NOTES=? " +
	      "WHERE TRIP_ID=?";

	    PreparedStatement ps =
	      con.prepareStatement(sql);

	    ps.setString(1,newStatus);
	    ps.setDouble(2,deliveredQty);
	    ps.setString(3,notes);
	    ps.setInt(4,tripID);

	    return ps.executeUpdate() > 0;
	}
}