package com.foodrelief.dao;
import java.sql.Connection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.foodrelief.bean.Donation;
import com.foodrelief.util.DBUtil;
public class DonationDAO {

	public boolean insertDonation(Donation donation)
			throws Exception {

			    Connection con = DBUtil.getDBConnection();

			    String sql =
			            "INSERT INTO DONATION_TBL VALUES(?,?,?,?,?,?,?,?,?,?,?,?)";

			    PreparedStatement ps =
			            con.prepareStatement(sql);

			    ps.setString(1, donation.getDonationID());
			    ps.setString(2, donation.getDonorName());
			    ps.setString(3, donation.getDonorPhone());
			    ps.setString(4, donation.getDonorAddress());
			    ps.setString(5, donation.getCityArea());
			    ps.setString(6, donation.getFoodType());
			    ps.setDouble(7, donation.getApproxQuantityKg());
			    ps.setTimestamp(8, donation.getPreparedTime());
			    ps.setTimestamp(9, donation.getExpiryCutoffTime());
			    ps.setString(10, donation.getPreferredPickupSlot());
			    ps.setString(11, donation.getDonationStatus());
			    ps.setString(12, donation.getRemarks());

			    return ps.executeUpdate() > 0;
			}
	public Donation findDonation(String id)
			throws Exception {

			    Connection con =
			            DBUtil.getDBConnection();

			    String sql =
			            "SELECT * FROM DONATION_TBL WHERE donation_id=?";

			    PreparedStatement ps =
			            con.prepareStatement(sql);

			    ps.setString(1,id);

			    ResultSet rs =
			            ps.executeQuery();

			    if(rs.next()){

			        Donation d =
			                new Donation();

			        d.setDonationID(
			                rs.getString(1));

			        d.setDonorName(
			                rs.getString(2));

			        d.setDonationStatus(
			                rs.getString(11));

			        d.setApproxQuantityKg(
			                rs.getDouble(7));

			        d.setExpiryCutoffTime(
			                rs.getTimestamp(9));

			        return d;
			    }

			    return null;
			}
	
	public boolean updateDonationStatus(
	        String donationID,
	        String status)
	throws Exception {

	    Connection con =
	            DBUtil.getDBConnection();

	    String sql=
	            "UPDATE DONATION_TBL SET donation_status=? WHERE donation_id=?";

	    PreparedStatement ps=
	            con.prepareStatement(sql);

	    ps.setString(1,status);
	    ps.setString(2,donationID);

	    return ps.executeUpdate()>0;
	}
	public boolean updateDonationStatusAndRemarks(
	        String donationID,
	        String status,
	        String remarks)
	throws Exception {

	    Connection con =
	            DBUtil.getDBConnection();

	    String sql =
	        "UPDATE DONATION_TBL " +
	        "SET DONATION_STATUS=?, REMARKS=? " +
	        "WHERE DONATION_ID=?";

	    PreparedStatement ps =
	            con.prepareStatement(sql);

	    ps.setString(1, status);
	    ps.setString(2, remarks);
	    ps.setString(3, donationID);

	    return ps.executeUpdate() > 0;
	}
	public List<Donation> viewDonationsByStatusAndArea(
	        String status,
	        String cityArea)
	throws Exception {

	    List<Donation> list = new ArrayList<>();

	    Connection con = DBUtil.getDBConnection();

	    String sql =
	        "SELECT * FROM DONATION_TBL " +
	        "WHERE DONATION_STATUS=? AND CITY_AREA=?";

	    PreparedStatement ps =
	        con.prepareStatement(sql);

	    ps.setString(1, status);
	    ps.setString(2, cityArea);

	    ResultSet rs = ps.executeQuery();

	    while(rs.next()) {

	        Donation d = new Donation();

	        d.setDonationID(
	                rs.getString("DONATION_ID"));

	        d.setDonorName(
	                rs.getString("DONOR_NAME"));

	        d.setDonorPhone(
	                rs.getString("DONOR_PHONE"));

	        d.setCityArea(
	                rs.getString("CITY_AREA"));

	        d.setDonationStatus(
	                rs.getString("DONATION_STATUS"));

	        list.add(d);
	    }

	    return list;
	}
}