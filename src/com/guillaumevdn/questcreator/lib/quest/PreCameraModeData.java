package com.guillaumevdn.questcreator.lib.quest;

import org.bukkit.entity.Player;

/**
 * @author GuillaumeVDN
 */
public final class PreCameraModeData {

	private final boolean allowFlight, flying;
	private final float flySpeed, walkSpeed;

	public PreCameraModeData(Player player) {
		this(player.getAllowFlight(), player.isFlying(), player.getFlySpeed(), player.getWalkSpeed());
	}

	public PreCameraModeData(boolean allowFlight, boolean flying, float flySpeed, float walkSpeed) {
		this.allowFlight = allowFlight;
		this.flying = flying;
		this.flySpeed = flySpeed;
		this.walkSpeed = walkSpeed;
	}

	// ----- get	
	public boolean getAllowFlight() {
		return allowFlight;
	}

	public boolean getFlying() {
		return flying;
	}

	public float getFlySpeed() {
		return flySpeed;
	}

	public float getWalkSpeed() {
		return walkSpeed;
	}

	// ----- obj
	@Override
	public String toString() {
		return allowFlight + "/" + flying + "/" + flySpeed + "/" + walkSpeed;
	}

	public static PreCameraModeData fromString(String raw) {
		String[] split = raw.split("/");
		try {
			return new PreCameraModeData(Boolean.valueOf(split[0]), Boolean.valueOf(split[1]), Float.valueOf(split[2]), Float.valueOf(split[3]));
		} catch (Throwable exception) {
			throw new IllegalArgumentException("couldn't decode pre camera mode data '" + raw + "'", exception);
		}
	}

}
