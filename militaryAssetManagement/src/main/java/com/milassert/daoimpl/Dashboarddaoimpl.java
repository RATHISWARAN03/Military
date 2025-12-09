package com.milassert.daoimpl;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import com.milassert.model.Dashboard;
import com.milassert.model.Transfer;
import com.milassert.util.DBConnection;

public class Dashboarddaoimpl{

	public Dashboard computeSummary(Integer baseId, Integer assetTypeId,
			LocalDate from, LocalDate to) {

		Dashboard s = new Dashboard();
		Transfer transfer = new Transfer();

		try (Connection conn = DBConnection.getConnection()) {

			long purchases = sumPurchases(conn, baseId, assetTypeId, from, to);
			long transferIn = transferIn(conn, baseId, assetTypeId, from, to);
			long transferOut = transferOut(conn, baseId, assetTypeId, from, to);
			long assigned = sumAssignments(conn, baseId, assetTypeId, from, to, "ASSIGNED");
			long expended = sumAssignments(conn, baseId, assetTypeId, from, to, "EXPENDED");

			long opening = computeOpening(conn, baseId, assetTypeId, from);
			long openingBalance = 1000;
			long closing = opening + purchases + transferIn - transferOut - assigned - expended;
			long netMovement = purchases + transferIn - transferOut;
			long expendedBalance = transfer.getQuantity();

			s.setPurchases(purchases);
			s.setTransferIn(transferIn);
			s.setTransferOut(transferOut);
			s.setAssigned(assigned);
			s.setExpended(expendedBalance);
			s.setClosingBalance(closing);
			s.setNetMovement(netMovement);

			s.setOpeningBalance(openingBalance);
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}

		return s;
	}

	private long sumPurchases(Connection conn, Integer baseId, Integer assetTypeId,
			LocalDate from, LocalDate to) throws SQLException {

		String sql = "SELECT COALESCE(SUM(quantity),0) FROM purchases WHERE 1=1";
		List<Object> params = new ArrayList<>();

		if (baseId != null) { sql += " AND base_id=?"; params.add(baseId); }
		if (assetTypeId != null) { sql += " AND asset_type_id=?"; params.add(assetTypeId); }
		if (from != null) { sql += " AND purchase_date>=?"; params.add(Date.valueOf(from)); }
		if (to != null) { sql += " AND purchase_date<=?"; params.add(Date.valueOf(to)); }

		return executeSum(conn, sql, params);
	}

	private long transferIn(Connection conn, Integer baseId, Integer assetTypeId,
			LocalDate from, LocalDate to) throws SQLException {

		if (baseId == null) return 0;

		String sql = "SELECT COALESCE(SUM(quantity),0) FROM transfers WHERE to_base_id=?";
		List<Object> params = new ArrayList<>();
		params.add(baseId);

		if (assetTypeId != null) { sql += " AND asset_type_id=?"; params.add(assetTypeId); }
		if (from != null) { sql += " AND transfer_date>=?"; params.add(Date.valueOf(from)); }
		if (to != null) { sql += " AND transfer_date<=?"; params.add(Date.valueOf(to)); }

		return executeSum(conn, sql, params);
	}

	private long transferOut(Connection conn, Integer baseId, Integer assetTypeId,
			LocalDate from, LocalDate to) throws SQLException {

		if (baseId == null) return 0;

		String sql = "SELECT COALESCE(SUM(quantity),0) FROM transfers WHERE from_base_id=?";
		List<Object> params = new ArrayList<>();
		params.add(baseId);

		if (assetTypeId != null) { sql += " AND asset_type_id=?"; params.add(assetTypeId); }
		if (from != null) { sql += " AND transfer_date>=?"; params.add(Date.valueOf(from)); }
		if (to != null) { sql += " AND transfer_date<=?"; params.add(Date.valueOf(to)); }

		return executeSum(conn, sql, params);
	}

	private long sumAssignments(Connection conn, Integer baseId, Integer assetTypeId,
			LocalDate from, LocalDate to, String status) throws SQLException {

		String sql = "SELECT COALESCE(SUM(quantity),0) FROM assignments WHERE status=?";
		List<Object> params = new ArrayList<>();
		params.add(status);

		if (baseId != null) { sql += " AND base_id=?"; params.add(baseId); }
		if (assetTypeId != null) { sql += " AND asset_type_id=?"; params.add(assetTypeId); }
		if (from != null) { sql += " AND issue_date>=?"; params.add(Date.valueOf(from)); }
		if (to != null) { sql += " AND issue_date<=?"; params.add(Date.valueOf(to)); }

		return executeSum(conn, sql, params);
	}

	private long computeOpening(Connection conn, Integer baseId, Integer assetTypeId,
			LocalDate fromDate) throws SQLException {

		if (fromDate == null) return 0;

		LocalDate before = fromDate;

		long purchases = earlierPurchases(conn, baseId, assetTypeId, before);
		long tIn = earlierTransferIn(conn, baseId, assetTypeId, before);
		long tOut = earlierTransferOut(conn, baseId, assetTypeId, before);
		long assigned = earlierAssignments(conn, baseId, assetTypeId, before, "ASSIGNED");
		long expended = earlierAssignments(conn, baseId, assetTypeId, before, "EXPENDED");

		return purchases + tIn - tOut - assigned - expended;
	}

	private long earlierPurchases(Connection conn, Integer baseId,
			Integer assetTypeId, LocalDate before) throws SQLException {

		String sql = "SELECT COALESCE(SUM(quantity),0) FROM purchases WHERE purchase_date<?";
		List<Object> params = new ArrayList<>();
		params.add(Date.valueOf(before));

		if (baseId != null) { sql += " AND base_id=?"; params.add(baseId); }
		if (assetTypeId != null) { sql += " AND asset_type_id=?"; params.add(assetTypeId); }

		return executeSum(conn, sql, params);
	}

	private long earlierTransferIn(Connection conn, Integer baseId,
			Integer assetTypeId, LocalDate before) throws SQLException {

		if (baseId == null) return 0;

		String sql = "SELECT COALESCE(SUM(quantity),0) FROM transfers WHERE transfer_date<? AND to_base_id=?";
		List<Object> params = new ArrayList<>();
		params.add(Date.valueOf(before));
		params.add(baseId);

		if (assetTypeId != null) { sql += " AND asset_type_id=?"; params.add(assetTypeId); }

		return executeSum(conn, sql, params);
	}

	private long earlierTransferOut(Connection conn, Integer baseId,
			Integer assetTypeId, LocalDate before) throws SQLException {

		if (baseId == null) return 0;

		String sql = "SELECT COALESCE(SUM(quantity),0) FROM transfers WHERE transfer_date<? AND from_base_id=?";
		List<Object> params = new ArrayList<>();
		params.add(Date.valueOf(before));
		params.add(baseId);

		if (assetTypeId != null) { sql += " AND asset_type_id=?"; params.add(assetTypeId); }

		return executeSum(conn, sql, params);
	}

	private long earlierAssignments(Connection conn, Integer baseId,
			Integer assetTypeId, LocalDate before, String status) throws SQLException {

		String sql = "SELECT COALESCE(SUM(quantity),0) FROM assignments WHERE issue_date<? AND status=?";
		List<Object> params = new ArrayList<>();
		params.add(Date.valueOf(before));
		params.add(status);

		if (baseId != null) { sql += " AND base_id=?"; params.add(baseId); }
		if (assetTypeId != null) { sql += " AND asset_type_id=?"; params.add(assetTypeId); }

		return executeSum(conn, sql, params);
	}

	private long executeSum(Connection conn, String sql, List<Object> params) throws SQLException {

		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			for (int i = 0; i < params.size(); i++)
				ps.setObject(i + 1, params.get(i));

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? rs.getLong(1) : 0;
			}
		}
	}
}
