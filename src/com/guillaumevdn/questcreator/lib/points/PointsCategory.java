package com.guillaumevdn.questcreator.lib.points;

/**
 * @author GuillaumeVDN
 */
public final class PointsCategory {

	private String id;
	private String name;

	public PointsCategory(String id, String name) {
		this.id = id.toLowerCase();
		this.name = name;
	}

	// ----- get
	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

}
