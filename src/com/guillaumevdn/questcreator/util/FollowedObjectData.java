package com.guillaumevdn.questcreator.util;

public class FollowedObjectData {

	// base
	private String branchId;
	private String objectId;
	private String additionalValue;
	private long when;

	public FollowedObjectData(String branchId, String objectId, String additionnalValue) {
		this(branchId, objectId, additionnalValue, System.currentTimeMillis());
	}

	public FollowedObjectData(String branchId, String objectId, String additionnalValue, long when) {
		this.branchId = branchId;
		this.objectId = objectId;
		this.additionalValue = additionnalValue;
		this.when = when;
	}

	// get
	public String getBranchId() {
		return branchId;
	}

	public String getObjectId() {
		return objectId;
	}

	public String getAdditionalValue() {
		return additionalValue;
	}

	public long getWhen() {
		return when;
	}

	public boolean equals(String branchId, String objectId) {
		return getBranchId().equals(branchId) && getObjectId().equals(objectId);
	}

}
