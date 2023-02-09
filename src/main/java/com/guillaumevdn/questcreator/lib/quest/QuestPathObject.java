package com.guillaumevdn.questcreator.lib.quest;

/**
 * @author GuillaumeVDN
 */
public class QuestPathObject {

	private String branchId;
	private String objectId;
	private String extraData;
	private long when;

	public QuestPathObject(String branchId, String objectId, String extraData) {
		this(branchId, objectId, extraData, System.currentTimeMillis());
	}

	public QuestPathObject(String branchId, String objectId, String extraData, long when) {
		this.branchId = branchId;
		this.objectId = objectId;
		this.extraData = extraData;
		this.when = when;
	}

	// ----- get
	public String getBranchId() {
		return branchId;
	}

	public String getObjectId() {
		return objectId;
	}

	public String getExtraData() {
		return extraData;
	}

	public long getWhen() {
		return when;
	}

	public boolean equals(String branchId, String objectId) {
		return getBranchId().equals(branchId) && getObjectId().equals(objectId);
	}

	// ----- obj
	@Override
	public String toString() {
		return branchId + "/" + objectId + "/" + extraData + "/" + when;
	}

	public static QuestPathObject fromString(String raw) {
		String[] split = raw.split("/");
		try {
			return new QuestPathObject(split[0], split[1], split[2], Long.valueOf(split[3]));
		} catch (Throwable exception) {
			throw new IllegalArgumentException("couldn't decode quest path object '" + raw + "'", exception);
		}
	}

}
