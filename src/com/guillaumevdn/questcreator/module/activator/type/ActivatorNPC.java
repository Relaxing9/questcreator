package com.guillaumevdn.questcreator.module.activator.type;

import java.util.List;
import java.util.Map;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.data.GUser;
import com.guillaumevdn.gcore.data.GUserNpcData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.npc.Npc;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPDouble;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.lib.versioncompat.particle.ParticleManager;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.activator.Activator;
import com.guillaumevdn.questcreator.module.activator.ActivatorType;
import com.guillaumevdn.questcreator.module.activator.ParticleAssignable;
import com.guillaumevdn.questcreator.module.activator.PlayerStatus;
import com.guillaumevdn.questcreator.util.ClickType;

public class ActivatorNPC extends Activator implements ParticleAssignable {

	// base
	private PPInteger id = addComponent(new PPInteger("id", this, null, 0, Integer.MAX_VALUE, true, 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_CITIZENSNPCIDLORE.getLines()));
	private PPInteger minQuestsForGui = addComponent(new PPInteger("min_quests_for_gui", this, "1", 0, Integer.MAX_VALUE, false, 2, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_MINQUESTSFORGUILORE.getLines()));
	private PPEnum<ClickType> interactionClick = addComponent(new PPEnum<ClickType>("interaction_click", this, ClickType.RIGHT_CLICK.name(), ClickType.class, "click type", false, 3, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_INTERACTIONCLICKTYPELORE.getLines()));
	private PPBoolean sneakClickCancel = addComponent(new PPBoolean("sneak_click_cancel", this, "false", false, 4, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_SNEAKCLICKCANCELLORE.getLines()));
	private PPDouble offy = addComponent(new PPDouble("particle_offy", this, "2", Double.MIN_VALUE, Double.MAX_VALUE, false, 5, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_OFFYLORE.getLines()));
	private PPDouble offx = addComponent(new PPDouble("particle_offx", this, "0", Double.MIN_VALUE, Double.MAX_VALUE, false, 6, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_OFFXLORE.getLines()));
	private PPDouble offz = addComponent(new PPDouble("particle_offz", this, "0", Double.MIN_VALUE, Double.MAX_VALUE, false, 7, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_OFFZLORE.getLines()));
	private PPEnum<ParticleManager.Type> particleAvailable = addComponent(new PPEnum<ParticleManager.Type>("particle_available", this, null, ParticleManager.Type.class, "particle type", false, 8, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEAVAILABLELORE.getLines()));
	private PPEnum<ParticleManager.Type> particleProgress = addComponent(new PPEnum<ParticleManager.Type>("particle_progress", this, null, ParticleManager.Type.class, "particle type", false, 9, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEPROGRESSLORE.getLines()));
	private PPEnum<ParticleManager.Type> particleCooldown = addComponent(new PPEnum<ParticleManager.Type>("particle_cooldown", this, null, ParticleManager.Type.class, "particle type", false, 10, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLECOOLDOWNLORE.getLines()));
	private PPEnum<ParticleManager.Type> particleCompleted = addComponent(new PPEnum<ParticleManager.Type>("particle_completed", this, null, ParticleManager.Type.class, "particle type", false, 11, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLECOMPLETEDLORE.getLines()));
	private PPEnum<ParticleManager.Type> particleUnavailable = addComponent(new PPEnum<ParticleManager.Type>("particle_unavailable", this, null, ParticleManager.Type.class, "particle type", false, 12, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_PARTICLEUNAVAILABLELORE.getLines()));
	private PPString customGUI = addComponent(new PPString("custom_gui", this, null, false, 13, EditorGUI.ICON_GUI, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_ACTIVATORCUSTOMGUILORE.getLines()));
	private PPEnum<ClickType> guiClickTypeInfo = addComponent(new PPEnum<ClickType>("gui_click_type_info", this, ClickType.LEFT_CLICK.name(), ClickType.class, "click type", false, 14, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_CLICKTYPEINFOLORE.getLines()));
	private PPEnum<ClickType> guiClickTypeStart = addComponent(new PPEnum<ClickType>("gui_click_type_start", this, ClickType.RIGHT_CLICK.name(), ClickType.class, "click type", false, 15, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_CLICKTYPESTARTLORE.getLines()));
	private PPEnum<ClickType> guiClickTypeStop = addComponent(new PPEnum<ClickType>("gui_click_type_stop", this, ClickType.RIGHT_CLICK.name(), ClickType.class, "click type", false, 16, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_CLICKTYPESTOPLORE.getLines()));
	private PPBoolean guiShowQuestAvailable = addComponent(new PPBoolean("gui_show_quest_available", this, "true", false, 17, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTAVAILABLELORE.getLines()));
	private PPBoolean guiShowQuestProgress = addComponent(new PPBoolean("gui_show_quest_progress", this, "true", false, 18, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTPROGRESSLORE.getLines()));
	private PPBoolean guiShowQuestCooldown = addComponent(new PPBoolean("gui_show_quest_cooldown", this, "true", false, 19, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTCOOLDOWNLORE.getLines()));
	private PPBoolean guiShowQuestCompleted = addComponent(new PPBoolean("gui_show_quest_completed", this, "true", false, 20, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTCOMPLETEDLORE.getLines()));
	private PPBoolean guiShowQuestUnavailable = addComponent(new PPBoolean("gui_show_quest_unavailable", this, "true", false, 21, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTUNAVAILABLELORE.getLines()));

	public ActivatorNPC(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, ActivatorType.NPC, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getNpcId() {
		return id;
	}

	public Integer getNpcId(Player parser) {
		return id.getParsedValue(parser);
	}

	public PPInteger getMinQuestsForGui() {
		return minQuestsForGui;
	}

	public Integer getMinQuestsForGui(Player parser) {
		return minQuestsForGui.getParsedValue(parser);
	}

	public PPEnum<ClickType> getInteractionClick() {
		return interactionClick;
	}

	public ClickType getInteractionClick(Player parser) {
		return interactionClick.getParsedValue(parser);
	}

	public PPBoolean getSneakClickCancel() {
		return sneakClickCancel;
	}

	public Boolean getSneakClickCancel(Player parser) {
		return sneakClickCancel.getParsedValue(parser);
	}

	public PPDouble getOffY() {
		return offy;
	}

	public Double getOffY(Player parser) {
		return offy.getParsedValue(parser);
	}

	public PPDouble getOffX() {
		return offx;
	}

	public Double getOffX(Player parser) {
		return offx.getParsedValue(parser);
	}

	public PPDouble getOffZ() {
		return offz;
	}

	public Double getOffZ(Player parser) {
		return offz.getParsedValue(parser);
	}

	public PPEnum<ParticleManager.Type> getParticleAvailable() {
		return particleAvailable;
	}

	public ParticleManager.Type getParticleAvailable(Player parser) {
		return particleAvailable.getParsedValue(parser);
	}

	public PPEnum<ParticleManager.Type> getParticleProgress() {
		return particleProgress;
	}

	public ParticleManager.Type getParticleProgress(Player parser) {
		return particleProgress.getParsedValue(parser);
	}

	public PPEnum<ParticleManager.Type> getParticleCooldown() {
		return particleCooldown;
	}

	public ParticleManager.Type getParticleCooldown(Player parser) {
		return particleCooldown.getParsedValue(parser);
	}

	public PPEnum<ParticleManager.Type> getParticleCompleted() {
		return particleCompleted;
	}

	public ParticleManager.Type getParticleCompleted(Player parser) {
		return particleCompleted.getParsedValue(parser);
	}

	public PPEnum<ParticleManager.Type> getParticleUnavailable() {
		return particleUnavailable;
	}

	public ParticleManager.Type getParticleUnavailable(Player parser) {
		return particleUnavailable.getParsedValue(parser);
	}
	
	public PPString getCustomGUI() {
		return customGUI;
	}
	
	public String getCustomGUI(Player parser) {
		return customGUI.getParsedValue(parser);
	}

	public PPEnum<ClickType> getGuiClickTypeInfo() {
		return guiClickTypeInfo;
	}

	public ClickType getGuiClickTypeInfo(Player parser) {
		return guiClickTypeInfo.getParsedValue(parser);
	}

	public PPEnum<ClickType> getGuiClickTypeStart() {
		return guiClickTypeStart;
	}

	public ClickType getGuiClickTypeStart(Player parser) {
		return guiClickTypeStart.getParsedValue(parser);
	}

	public PPEnum<ClickType> getGuiClickTypeStop() {
		return guiClickTypeStop;
	}

	public ClickType getGuiClickTypeStop(Player parser) {
		return guiClickTypeStop.getParsedValue(parser);
	}

	public PPBoolean getGuiShowQuestAvailable() {
		return guiShowQuestAvailable;
	}

	public Boolean getGuiShowQuestAvailable(Player parser) {
		return guiShowQuestAvailable.getParsedValue(parser);
	}

	public PPBoolean getGuiShowQuestProgress() {
		return guiShowQuestProgress;
	}

	public Boolean getGuiShowQuestProgress(Player parser) {
		return guiShowQuestProgress.getParsedValue(parser);
	}

	public PPBoolean getGuiShowQuestCooldown() {
		return guiShowQuestCooldown;
	}

	public Boolean getGuiShowQuestCooldown(Player parser) {
		return guiShowQuestCooldown.getParsedValue(parser);
	}

	public PPBoolean getGuiShowQuestCompleted() {
		return guiShowQuestCompleted;
	}

	public Boolean getGuiShowQuestCompleted(Player parser) {
		return guiShowQuestCompleted.getParsedValue(parser);
	}

	public PPBoolean getGuiShowQuestUnavailable() {
		return guiShowQuestUnavailable;
	}

	public Boolean getGuiShowQuestUnavailable(Player parser) {
		return guiShowQuestUnavailable.getParsedValue(parser);
	}

	// methods
	@Override
	public Location calculateParticlesBaseLocation(Player player) {
		// no GCore NPCs
		if (GCore.inst().getNpcManager() == null) {
			return null;
		}

		// npc
		Integer npcId = getNpcId(player);
		GUserNpcData userNpc = npcId == null ? null : GUser.get(player).getUserNpcData(npcId);
		if (userNpc == null) {
			return null;
		}

		// not spawned
		Npc npc = GCore.inst().getNpcManager().getNpc(player, npcId);
		if (npc == null || !npc.isSpawned()) {// same world, and we can see it (< 50 blocks away)
			return null;
		}

		// location
		return player.getWorld().equals(npc.getLocation().getWorld()) ? npc.getLocation() : null;
	}

	@Override
	public Map<Location, ParticleManager.Type> calculateParticles(Player player, Location location) {
		// offset
		Double offy = getOffY(player);
		Double offx = getOffX(player);
		Double offz = getOffZ(player);
		if (offy == null || offx == null || offz == null) {
			return null;
		}

		// search for particle
		PlayerStatus status = getStatus(player);
		ParticleManager.Type effect = null;
		if (!status.getProgress().isEmpty()) {
			effect = getParticleProgress(player);
		} else if (!status.getAvailable().isEmpty()) {
			effect = getParticleAvailable(player);
		} else if (!status.getCooldown().isEmpty()) {
			effect = getParticleCooldown(player);
		} else if (!status.getUnavailable().isEmpty()){
			effect = getParticleUnavailable(player);
		} else if (!status.getCompleted().isEmpty()){
			effect = getParticleCompleted(player);
		}
		if (effect == null) {
			return null;
		}

		// return
		Map<Location, ParticleManager.Type> result = Utils.asMap(location.clone().add(offx, offy, offz), effect);
		return result;
	}

}
