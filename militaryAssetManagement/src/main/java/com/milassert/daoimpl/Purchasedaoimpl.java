package com.milassert.daoimpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.sql.Date;
import java.util.List;

import com.milassert.dao.PurchaseDao;
import com.milassert.model.Purchase;
import com.milassert.util.DBConnection;
import com.milassert.util.TransactionDetails;

public class Purchasedaoimpl implements PurchaseDao{
		private static final String INSERT = "INSERT INTO purchases (base_id, assetTypeId, quantity, purchase_date) VALUES (?,?,?,?)";
		private static final String CHECK ="SELECT * FROM purchases WHERE 1=1 ";
	 public void save(Purchase p, int userId) {
	        try (Connection conn = DBConnection.getConnection();
	             PreparedStatement ps = conn.prepareStatement(INSERT)) {

	            ps.setInt(1, p.getBaseId());
	            ps.setInt(2, p.getAssetTypeId());
	            ps.setInt(3, p.getQuantity());
	            ps.setDate(4, Date.valueOf(p.getPurchaseDate()));
	            ps.executeUpdate();

	            TransactionDetails.log(userId, "PURCHASE",
	                    "Purchased " + p.getQuantity() + " of assetType=" + p.getAssetTypeId()
	                            + " for base=" + p.getBaseId());
	        } catch (SQLException e) {
	            throw new RuntimeException(e);
	        }
	    }

	    public List<Purchase> findByFilters(Integer baseId, Integer assetTypeId,
	                                        LocalDate from, LocalDate to) {
	        List<Purchase> list = new ArrayList<>();

	        StringBuilder sb = new StringBuilder(CHECK);
	        List<Object> params = new ArrayList<>();

	        if (baseId != null) {
	            sb.append(" AND base_id=?");
	            params.add(baseId);
	        }
	        if (assetTypeId != null) {
	            sb.append(" AND assetTypeId=?");
	            params.add(assetTypeId);
	        }
	        if (from != null) {
	            sb.append(" AND purchase_date>=?");
	            params.add(Date.valueOf(from));
	        }
	        if (to != null) {
	            sb.append(" AND purchase_date<=?");
	            params.add(Date.valueOf(to));
	        }
	        sb.append(" ORDER BY purchase_date DESC");

	        try (Connection conn = DBConnection.getConnection();
	             PreparedStatement ps = conn.prepareStatement(sb.toString())) {

	            for (int i = 0; i < params.size(); i++) {
	                ps.setObject(i + 1, params.get(i));
	            }

	            try (ResultSet rs = ps.executeQuery()) {
	                while (rs.next()) {
	                    Purchase p = new Purchase();
	                    p.setId(rs.getInt("id"));
	                    p.setBaseId(rs.getInt("base_id"));
	                    p.setAssetTypeId(rs.getInt("assetTypeId"));
	                    p.setQuantity(rs.getInt("quantity"));
	                    p.setPurchaseDate(rs.getDate("purchase_date").toLocalDate());
	                    list.add(p);
	                }
	            }
	        } catch (SQLException e) {
	            throw new RuntimeException(e);
	        }
	        return list;
	    }
}
