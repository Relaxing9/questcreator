package be.pyrrh4.questcreator.model.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.entity.ProjectileHitEvent;

import be.pyrrh4.pyrcore.PCLocale;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPEnum;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPMat;
import be.pyrrh4.pyrcore.lib.util.ProjectileType;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.EventObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerProjectileShoot extends EventObject<ProjectileHitEvent> {

	// base
	private PPMat blockType = addComponent(new PPMat("block_type", this, null, false, 18, EditorGUI.ICON_BLOCK, PCLocale.GUI_GENERIC_EDITOR_BLOCKTYPELORE.getLines()));
	private PPEnum<ProjectileType> projectileType = addComponent(new PPEnum<ProjectileType>("projectile_type", this, null, ProjectileType.class, "projectile type", false, 19, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PROJECTILETYPELORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 20, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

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
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().getPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, ProjectileHitEvent event, Player player) {
		Projectile entity = event.getEntity();
		Player leader = quest.getLeader().getPlayer();
		Mat blockType = getBlockType(leader);
		ProjectileType projectileType = getProjectileType(leader);
		if (getLocation().isValid(entity.getLocation(), player, leader) && (blockType != null ? blockType.isMat(event.getHitBlock()) : true) && (projectileType != null ? projectileType.equals(ProjectileType.get(entity)) : true)) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
