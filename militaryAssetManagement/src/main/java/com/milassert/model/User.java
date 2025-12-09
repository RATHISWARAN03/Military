package com.milassert.model;

import java.util.HashSet;
import java.util.Set;

public class User {
	private int id;
    private String username;
    private String passwordHash;
    private int baseId;
    private boolean active;
    private Set<String> roles = new HashSet<>();
    
    public User() {
		
	}
	
	public User(int id, String username, String passwordHash, int baseId, boolean active, Set<String> roles) {
		super();
		this.id = id;
		this.username = username;
		this.passwordHash = passwordHash;
		this.baseId = baseId;
		this.active = active;
		this.roles = roles;
	}

	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public int getBaseId() {
		return baseId;
	}
	public void setBaseId(int baseId) {
		this.baseId = baseId;
	}
	public boolean isActive() {
		return active;
	}
	public void setActive(boolean active) {
		this.active = active;
	}
	public Set<String> getRoles() {
		return roles;
	}
	public void setRoles(Set<String> roles) {
		this.roles = roles;
	}
	public String getPasswordHash() {
		return passwordHash;
	}
	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}

	@Override
	public String toString() {
		return "User [id=" + id + ", username=" + username + ", passwordHash=" + passwordHash + ", baseId=" + baseId
				+ ", active=" + active + ", roles=" + roles + "]";
	}
}
