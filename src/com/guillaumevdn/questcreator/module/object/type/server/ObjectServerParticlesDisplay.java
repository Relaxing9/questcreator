package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.versioncompat.particle.ParticleManager;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectServerParticlesDisplay extends TimerObject {

	// base
	private PPEnum<ParticleManager.Type> particleType = addComponent(new PPEnum<ParticleManager.Type>("particle_type", this, ParticleManager.Type.HEART.name(), ParticleManager.Type.class, "particle type", false, SETTINGS_SLOT_START, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PARTICLETYPELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private PPBoolean questsPlayerOnly = addComponent(new PPBoolean("quest_players_only", this, "true", false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PARTICLEQUESTPLAYERSONLYLORE.getLines()));

	public ObjectServerParticlesDisplay(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_PARTICLES_DISPLAY, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPEnum<ParticleManager.Type> getParticleType() {
		return particleType;
	}

	public ParticleManager.Type getParticleType(Player parser) {
		return particleType.getParsedValue(parser);
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	public PPBoolean getQuestsPlayerOnly() {
		return questsPlayerOnly;
	}

	public Boolean getQuestsPlayerOnly(Player parser) {
		return questsPlayerOnly.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		Player leader = quest.getLeader().toPlayer();
		ParticleManager.Type particleType = getParticleType(leader);
		Integer amount = getAmount(leader);
		Boolean questPlayersOnly = getQuestsPlayerOnly(leader);
		if (getLocation().isValid()) {
			// check progress conditions
			ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
			if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
				return BranchProgressAttemptResult.NONE;
			} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
				return BranchProgressAttemptResult.COMPLETE;
			}
			// progress conditions are valid, continue
			List<Player> users = affected;
			for (int i = 0; i < amount; i++) {
				Location locat = getLocation().getLocationOrRandom(leader, users, leader);
				ParticleManager.INSTANCE.send(particleType, locat, 1.0F, 1, questPlayersOnly ? users : locat.getWorld().getPlayers());
			}
		}
		progress.setCurrent(1D);
		return BranchProgressAttemptResult.COMPLETE;
	}

}
