package com.milassert.daoimpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;
import com.milassert.dao.AssignmentDao;
import com.milassert.model.Assignment;
import com.milassert.util.DBConnection;
import com.milassert.util.TransactionDetails;

public class Assignmentdaoimpl implements AssignmentDao {
	private static final String SQL = "INSERT INTO assignments (base_id, personnel_name, asset_type_id, quantity, issue_date, status) " +
			"VALUES (?,?,?,?,?,?)";
	private static final String ADD = "SELECT * FROM assignments WHERE 1=1";
	public void save(Assignment a, int userId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL)) {

            ps.setInt(1, a.getBaseId());
            ps.setString(2, a.getPersonnelName());
            ps.setInt(3, a.getAssetTypeId());
            ps.setInt(4, a.getQuantity());
            ps.setDate(5, Date.valueOf(a.getIssueDate()));
            ps.setString(6, a.getStatus());
            ps.executeUpdate();

            TransactionDetails.log(userId, "ASSIGNMENT",
                    "Assigned " + a.getQuantity() + " assetType=" + a.getAssetTypeId()
                            + " to " + a.getPersonnelName() + " at base=" + a.getBaseId());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Assignment> findByFilters(Integer baseId, Integer assetTypeId,LocalDate from, LocalDate to, String status) {
        List<Assignment> list = new ArrayList<>();

        StringBuilder sb = new StringBuilder(ADD);
        List<Object> params = new ArrayList<>();

        if (baseId != null) {
            sb.append(" AND base_id=?");
            params.add(baseId);
        }
        if (assetTypeId != null) {
            sb.append(" AND asset_type_id=?");
            params.add(assetTypeId);
        }
        if (from != null) {
            sb.append(" AND issue_date>=?");
            params.add(Date.valueOf(from));
        }
        if (to != null) {
            sb.append(" AND issue_date<=?");
            params.add(Date.valueOf(to));
        }
        if (status != null && !status.isBlank()) {
            sb.append(" AND status=?");
            params.add(status);
        }
        sb.append(" ORDER BY issue_date DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Assignment a = new Assignment();
                    a.setId(rs.getInt("id"));
                    a.setBaseId(rs.getInt("base_id"));
                    a.setPersonnelName(rs.getString("personnel_name"));
                    a.setAssetTypeId(rs.getInt("asset_type_id"));
                    a.setQuantity(rs.getInt("quantity"));
                    a.setIssueDate(rs.getDate("issue_date").toLocalDate());
                    a.setStatus(rs.getString("status"));
                    list.add(a);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }
}
