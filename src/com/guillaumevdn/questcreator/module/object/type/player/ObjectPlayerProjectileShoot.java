package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.entity.ProjectileHitEvent;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPMat;
import com.guillaumevdn.gcore.lib.util.ProjectileType;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectPlayerProjectileShoot extends EventObject<ProjectileHitEvent> {

	// base
	private PPMat blockType = addComponent(new PPMat("block_type", this, null, false, SETTINGS_SLOT_START, EditorGUI.ICON_BLOCK, GLocale.GUI_GENERIC_EDITOR_BLOCKTYPELORE.getLines()));
	private PPEnum<ProjectileType> projectileType = addComponent(new PPEnum<ProjectileType>("projectile_type", this, null, ProjectileType.class, "projectile type", false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PROJECTILETYPELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerProjectileShoot(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_PROJECTILE_SHOOT, ProjectileHitEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPMat getBlockType() {
		return blockType;
	}

	public Mat getBlockType(Player parser) {
		return blockType.getParsedValue(parser);
	}

	public PPEnum<ProjectileType> getProjectileType() {
		return projectileType;
	}

	public ProjectileType getProjectileType(Player parser) {
		return projectileType.getParsedValue(parser);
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
		progress.setGoal(getAmount(quest.getLeader().toPlayer()));
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, ProjectileHitEvent event, Player player) {
		Projectile entity = event.getEntity();
		Player leader = quest.getLeader().toPlayer();
		Mat blockType = getBlockType(leader);
		ProjectileType projectileType = getProjectileType(leader);
		if (getLocation().isValid(entity.getLocation(), player, leader)
				&& (blockType != null ? blockType.isMat(event.getHitBlock()) : true)
				&& (projectileType != null ? projectileType.equals(ProjectileType.get(entity)) : true)) {
			// check progress conditions
			ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
			if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
				return BranchProgressAttemptResult.NONE;
			} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
				return BranchProgressAttemptResult.COMPLETE;
			}
			// progress conditions are valid, continue
			progress.alterCurrent(1D);
			return progress.isComplete() ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
		}
		return BranchProgressAttemptResult.NONE;
	}

}
