package com.milassert.model;

import java.time.LocalDate;

public class Assignment {
	private int id;
    private int baseId;
    private String personnelName;
    private int assetTypeId;
    private int quantity;
    private LocalDate issueDate;
    private String status;
    
    public Assignment() {
	}

	public Assignment(int id, int baseId, String personnelName, int assetTypeId, int quantity, LocalDate issueDate,
			String status) {
		super();
		this.id = id;
		this.baseId = baseId;
		this.personnelName = personnelName;
		this.assetTypeId = assetTypeId;
		this.quantity = quantity;
		this.issueDate = issueDate;
		this.status = status;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getBaseId() {
		return baseId;
	}

	public void setBaseId(int baseId) {
		this.baseId = baseId;
	}

	public String getPersonnelName() {
		return personnelName;
	}

	public void setPersonnelName(String personnelName) {
		this.personnelName = personnelName;
	}

	public int getAssetTypeId() {
		return assetTypeId;
	}

	public void setAssetTypeId(int assetTypeId) {
		this.assetTypeId = assetTypeId;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public LocalDate getIssueDate() {
		return issueDate;
	}

	public void setIssueDate(LocalDate issueDate) {
		this.issueDate = issueDate;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	@Override
	public String toString() {
		return "Assignment [id=" + id + ", baseId=" + baseId + ", personnelName=" + personnelName + ", assetTypeId="
				+ assetTypeId + ", quantity=" + quantity + ", issueDate=" + issueDate + ", status=" + status + "]";
	}    
}
