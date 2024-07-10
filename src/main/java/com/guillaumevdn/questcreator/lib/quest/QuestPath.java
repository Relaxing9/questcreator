package com.guillaumevdn.questcreator.lib.quest;

import com.guillaumevdn.gcore.lib.concurrency.AtomicRef;
import com.guillaumevdn.gcore.lib.concurrency.RWArrayList;
import com.guillaumevdn.gcore.lib.tuple.Pair;

/**
 * @author GuillaumeVDN
 */
public final class QuestPath {

	private final AtomicRef<Pair<String, String>> lastObject;
	private final RWArrayList<QuestPathObject> followedPath;

	public QuestPath() {
		this(Pair.of(null, null), new RWArrayList<>(5));
	}

	public QuestPath(Pair<String, String> lastObject, RWArrayList<QuestPathObject> followedPath) {
		this.lastObject = AtomicRef.of(lastObject);
		this.followedPath = followedPath;
	}

	// ----- get
	public Pair<String, String> getLastObject() {
		return lastObject.get();
	}

	public RWArrayList<QuestPathObject> getFollowedPath() {
		return followedPath;
	}

	public boolean contains(String branchId, String objectId, String extraData) {
		return followedPath.streamResult(s -> s.anyMatch(data -> data.getBranchId().equalsIgnoreCase(branchId) && data.getObjectId().equalsIgnoreCase(objectId)
				&& (extraData == null ? true : extraData.equals(data.getExtraData()))));
	}

	// ----- set
	public void setLastObject(String branchId, String objectId) {
		lastObject.set(Pair.of(branchId, objectId)); // replace pair
	}

}
