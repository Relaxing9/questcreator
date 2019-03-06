package be.pyrrh4.questcreator.model.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.PyrCore;
import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPBoolean;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPEnum;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.object.TimerObject;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.model.util.QuestUserRole;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerMoneyChange extends TimerObject {

	// base
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "ADD", Operation.class, "operation", false, 18, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPInteger value = addComponent(new PPInteger("value", this, "1", 0, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));
	private PPBoolean leaderOnly = addComponent(new PPBoolean("leader_only", this, "false", false, 20, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ACTIONLEADERONLYLORE.getLines()));

	public ObjectServerMoneyChange(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_MONEY_CHANGE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPEnum<Operation> getOperation() {
		return operation;
	}

	public Operation getOperation(Player parser) {
		return operation.getParsedValue(parser);
	}

	public PPInteger getValue() {
		return value;
	}

	public Integer getValue(Player parser) {
		return value.getParsedValue(parser);
	}

	public PPBoolean getLeaderOnly() {
		return leaderOnly;
	}

	public Boolean getLeaderOnly(Player parser) {
		return leaderOnly.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		Operation operation = getOperation(leader);
		Integer value = getValue(leader);
		Boolean leaderOnly = getLeaderOnly(leader);
		for (Player pl : PCUser.getOnlinePlayers(quest.getUsers(leaderOnly ? Utils.asList(QuestUserRole.LEADER) : Utils.emptyList(QuestUserRole.class)))) {
			if (operation.equals(Operation.ADD)) {
				if (PyrCore.inst().getVaultIntegration() != null) PyrCore.inst().getVaultIntegration().add(pl, value);
			} else if (operation.equals(Operation.SET)) {
				double current = PyrCore.inst().getVaultIntegration() == null ? 0D : PyrCore.inst().getVaultIntegration().get(pl);
				if (current < value) {
					if (PyrCore.inst().getVaultIntegration() != null) PyrCore.inst().getVaultIntegration().add(pl, value - current);
				} else if (current > value) {
					if (PyrCore.inst().getVaultIntegration() != null) PyrCore.inst().getVaultIntegration().take(pl, current - value);
				}
			} else if (operation.equals(Operation.TAKE)) {
				double balance = PyrCore.inst().getVaultIntegration().get(pl);
				if (balance < value) {
					if (PyrCore.inst().getVaultIntegration() != null) PyrCore.inst().getVaultIntegration().take(pl, balance);
					QuestCreator.inst().warning("Player " + pl.getName() + " hasn't enough money so only took " + Utils.round(balance) + " for object " + getId() + " of branch " + activeBranch.getBranchId() + " in quest " + quest.getModel().getId() + " (leader " + quest.getLeader().getOfflinePlayer().getName() + ")");
				} else {
					if (PyrCore.inst().getVaultIntegration() != null) PyrCore.inst().getVaultIntegration().take(pl, value);
				}
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

	// operation
	public static enum Operation {
		ADD, SET, TAKE;
	}

}
