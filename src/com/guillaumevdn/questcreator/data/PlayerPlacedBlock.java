package com.guillaumevdn.questcreator.data;

import com.guillaumevdn.gcore.lib.compatibility.material.Mat;

/**
 * @author GuillaumeVDN
 */
public final class PlayerPlacedBlock {

	public final Mat mat;
	public final long placed;
	private transient boolean setMustUpdateInDB = false;

	public PlayerPlacedBlock(Mat mat, long placed) {
		this.mat = mat;
		this.placed = placed;
	}

	public boolean mustUpdateInDB() {
		return setMustUpdateInDB;
	}

	public void setMustUpdateInDB(boolean setMustUpdateInDB) {
		this.setMustUpdateInDB = setMustUpdateInDB;
	}

	@Override
	public String toString() {
		return mat + "-" + placed;
	}

}
