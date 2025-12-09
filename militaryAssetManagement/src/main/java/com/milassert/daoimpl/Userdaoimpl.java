package com.milassert.daoimpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

import com.milassert.dao.UserDao;
import com.milassert.model.User;
import com.milassert.util.DBConnection;

public class Userdaoimpl implements UserDao {

	private static final String USER_SQL ="SELECT id, username, password_hash, base_id, active FROM users WHERE username=?";
	private static final String ROLE_SQL ="SELECT r.role_name FROM roles r " + "JOIN user_roles ur ON r.id = ur.role_id WHERE ur.user_id=?";

	public User findByUsername(String username) {
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(USER_SQL)) {

			ps.setString(1, username);
			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next()) return null;

				User u = new User();
				u.setId(rs.getInt("id"));
				u.setUsername(rs.getString("username"));
				u.setPasswordHash(rs.getString("password_hash"));
				u.setBaseId(rs.getInt("base_id"));
				u.setActive(rs.getBoolean("active"));

				Set<String> roles = loadRoles(conn, u.getId());
				u.setRoles(roles);
				return u;
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}

	public String getPasswordHash(String username) {
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement("SELECT password_hash FROM users WHERE username=?")) {

			ps.setString(1, username);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getString(1);
				}
				return null;
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}

	public Set<String> loadRoles(Connection conn, int userId) {
		Set<String> roles = new HashSet<>();
		try (PreparedStatement ps = conn.prepareStatement(ROLE_SQL)) {
			ps.setInt(1, userId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					roles.add(rs.getString(1));
				}
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return roles;
	}
}

