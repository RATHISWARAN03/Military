package com.milassert.dao;
import java.sql.Connection;
import java.util.Set;
import com.milassert.model.User;

public interface UserDao {
	public User findByUsername(String username);
	public String getPasswordHash(String username);
	public Set<String> loadRoles(Connection conn, int userId);
}
