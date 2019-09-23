package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.lib.util.collection.SortedMap;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectServerFireworkSpawn extends TimerObject {

	// static fields
	private static SortedMap<String, Color> COLORS = new SortedMap<String, Color>();

	static {
		Map<String, Color> map = Utils.asMap("AQUA", Color.AQUA, "BLACK", Color.BLACK, "BLUE", Color.BLUE, "FUCHSIA", Color.FUCHSIA, "GRAY", Color.GRAY, "GREEN", Color.GREEN,
				"LIME", Color.LIME, "MAROON", Color.MAROON, "NAVY", Color.NAVY, "OLIVE", Color.OLIVE, "ORANGE", Color.ORANGE, "PURPLE", Color.PURPLE, "RED", Color.RED, "SILVER", Color.SILVER,
				"TEAL", Color.TEAL, "WHITE", Color.WHITE, "YELLOW", Color.YELLOW);
		for (String key : map.keySet()) {
			COLORS.put(key, map.get(key));
		}
	}

	// base
	private PPEnum<FireworkEffect.Type> fireworkType = addComponent(new PPEnum<FireworkEffect.Type>("firework.type", this, FireworkEffect.Type.CREEPER.name(), FireworkEffect.Type.class, "firework effect", false, SETTINGS_SLOT_START, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_FIREWORKPOWERLORE.getLines()));
	private PPString fireworkColor = addComponent(new PPString("firework.color", this, "AQUA", false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_COLORLORE.getLines()));
	private PPString fireworkFadeColor = addComponent(new PPString("firework.fade_color", this, "BLUE", false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_FADECOLORLORE.getLines()));
	private PPBoolean fireworkFlicker = addComponent(new PPBoolean("firework.flicker", this, "true", false, SETTINGS_SLOT_START + 3, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_FLICKERLORE.getLines()));
	private PPBoolean fireworkTrail = addComponent(new PPBoolean("firework.trail", this, "true", false, SETTINGS_SLOT_START + 4, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TRAILLORE.getLines()));
	private PPInteger fireworkPower = addComponent(new PPInteger("firework.power", this, "1", 0, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 5, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_FIREWORKPOWERLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 6, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectServerFireworkSpawn(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_FIREWORK_SPAWN, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPEnum<FireworkEffect.Type> getFireworkType() {
		return fireworkType;
	}

	public FireworkEffect.Type getFireworkType(Player parser) {
		return fireworkType.getParsedValue(parser);
	}

	public PPString getFireworkColor() {
		return fireworkColor;
	}

	public String getFireworkColor(Player parser) {
		return fireworkColor.getParsedValue(parser);
	}

	public PPString getFireworkFadeColor() {
		return fireworkFadeColor;
	}

	public String getFireworkFadeColor(Player parser) {
		return fireworkFadeColor.getParsedValue(parser);
	}

	public PPBoolean getFireworkFlicker() {
		return fireworkFlicker;
	}

	public Boolean getFireworkFlicker(Player parser) {
		return fireworkFlicker.getParsedValue(parser);
	}

	public PPBoolean getFireworkTrail() {
		return fireworkTrail;
	}

	public Boolean getFireworkTrail(Player parser) {
		return fireworkTrail.getParsedValue(parser);
	}

	public PPInteger getFireworkPower() {
		return fireworkPower;
	}

	public Integer getFireworkPower(Player parser) {
		return fireworkPower.getParsedValue(parser);
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// check progress conditions
		ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
		if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
			return BranchProgressAttemptResult.NONE;
		} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
			return BranchProgressAttemptResult.COMPLETE;
		}
		// progress conditions are valid, continue
		// progress
		Player leader = quest.getLeader().toPlayer();
		FireworkEffect effect = FireworkEffect.builder().with(getFireworkType(leader)).withColor(COLORS.get(getFireworkColor(leader)))
				.withFade(COLORS.get(getFireworkFadeColor(leader))).flicker(getFireworkFlicker(leader)).trail(getFireworkTrail(leader)).build();
		Collection<Player> allPlayers = UserInfo.getOnlinePlayers(quest.getUsers());
		Integer power = getFireworkPower(leader);
		for (int i = 0; i < getAmount(leader); i++) {
			Location location = getLocation().getLocationOrRandom(leader, allPlayers, leader);
			Firework firework = (Firework) location.getWorld().spawnEntity(location, EntityType.FIREWORK);
			FireworkMeta meta = firework.getFireworkMeta();
			meta.addEffect(effect);
			meta.setPower(power);
			firework.setFireworkMeta(meta);
		}
		progress.setCurrent(1D);
		return BranchProgressAttemptResult.COMPLETE;
	}

}
