package com.milassert.daoimpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.sql.Date;
import java.util.List;
import com.milassert.dao.TransferDao;
import com.milassert.model.Transfer;
import com.milassert.util.DBConnection;
import com.milassert.util.TransactionDetails;

public class Transferdaoimpl implements TransferDao {
	private static final String INSERT = "INSERT INTO transfers (from_base_id, to_base_id, asset_type_id, quantity, transfer_date) " +
			"VALUES (?,?,?,?,?)";
	private static final String ALTER = "SELECT * FROM transfers WHERE 1=1";
	public void save(Transfer t, int userId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT)) {

            ps.setInt(1, t.getFromBaseId());
            ps.setInt(2, t.getToBaseId());
            ps.setInt(3, t.getAssetTypeId());
            ps.setInt(4, t.getQuantity());
            ps.setDate(5, Date.valueOf(t.getTransferDate()));
            ps.executeUpdate();

            TransactionDetails.log(userId, "TRANSFER",
                    "Transfer " + t.getQuantity() + " assetType=" + t.getAssetTypeId() +
                            " from base=" + t.getFromBaseId() + " to base=" + t.getToBaseId());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Transfer> findByFilters(Integer baseId, Integer assetTypeId,
                                        LocalDate from, LocalDate to) {
        List<Transfer> list = new ArrayList<>();

        StringBuilder sb = new StringBuilder(ALTER);
        List<Object> params = new ArrayList<>();

        if (baseId != null) {
            sb.append(" AND (from_base_id=? OR to_base_id=?)");
            params.add(baseId);
            params.add(baseId);
        }
        if (assetTypeId != null) {
            sb.append(" AND asset_type_id=?");
            params.add(assetTypeId);
        }
        if (from != null) {
            sb.append(" AND transfer_date>=?");
            params.add(Date.valueOf(from));
        }
        if (to != null) {
            sb.append(" AND transfer_date<=?");
            params.add(Date.valueOf(to));
        }
        sb.append(" ORDER BY transfer_date DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transfer t = new Transfer();
                    t.setId(rs.getInt("id"));
                    t.setFromBaseId(rs.getInt("from_base_id"));
                    t.setToBaseId(rs.getInt("to_base_id"));
                    t.setAssetTypeId(rs.getInt("asset_type_id"));
                    t.setQuantity(rs.getInt("quantity"));
                    t.setTransferDate(rs.getDate("transfer_date").toLocalDate());
                    list.add(t);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }
}
