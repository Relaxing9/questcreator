package be.pyrrh4.questcreator.model.object.type.server;

import java.util.List;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.container.CPMob;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPBoolean;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.object.TimerObject;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.model.util.QuestUserRole;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerMobSpawn extends TimerObject {

	// base
	private CPMob mob = addComponent(new CPMob("mob", this, false, 18, EditorGUI.ICON_MOB, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MOBLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private PPBoolean questLimitedMob = addComponent(new PPBoolean("quest_limited_mob", this, "false", true, 20, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUESTLIMITEDMOBLORE.getLines()));

	public ObjectServerMobSpawn(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_MOB_SPAWN, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public CPMob getMob() {
		return mob;
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	public PPBoolean getQuestLimitedMob() {
		return questLimitedMob;
	}

	public Boolean getQuestLimitedMob(Player parser) {
		return questLimitedMob.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		Integer amount = getAmount(leader);
		Boolean questLimitedMob = getQuestLimitedMob(leader);
		for (int i = 0; i < amount; i++) {
			Entity entity = mob.spawn(getLocation().getLocationOrRandom(leader, PCUser.getOnlinePlayers(quest.getUsers(QuestUserRole.PLAYER)), leader), leader);
			if (questLimitedMob) {
				quest.linkMob(entity);
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
