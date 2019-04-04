package be.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.QuestUserRole;
import be.guillaumevdn.questcreator.module.object.QObjectType;
import be.guillaumevdn.questcreator.module.object.TimerObject;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.gcore.GCore;
import be.guillaumevdn.gcore.data.UserInfo;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import be.guillaumevdn.gcore.lib.util.Utils;

public class ObjectServerMoneyChange extends TimerObject {

	// base
	private PPEnum<Operation> operation = addComponent(new PPEnum<Operation>("operation", this, "ADD", Operation.class, "operation", false, 18, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
	private PPInteger value = addComponent(new PPInteger("value", this, "1", 0, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));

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

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().toPlayer();
		Operation operation = getOperation(leader);
		Integer value = getValue(leader);
		for (Player pl : UserInfo.getOnlinePlayers(quest.getUsers(getForLeaderOnly(leader) ? Utils.asList(QuestUserRole.LEADER) : Utils.emptyList(QuestUserRole.class)))) {
			if (operation.equals(Operation.ADD)) {
				if (GCore.inst().getVaultIntegration() != null) GCore.inst().getVaultIntegration().add(pl, value);
			} else if (operation.equals(Operation.SET)) {
				double current = GCore.inst().getVaultIntegration() == null ? 0D : GCore.inst().getVaultIntegration().get(pl);
				if (current < value) {
					if (GCore.inst().getVaultIntegration() != null) GCore.inst().getVaultIntegration().add(pl, value - current);
				} else if (current > value) {
					if (GCore.inst().getVaultIntegration() != null) GCore.inst().getVaultIntegration().take(pl, current - value);
				}
			} else if (operation.equals(Operation.TAKE)) {
				double balance = GCore.inst().getVaultIntegration().get(pl);
				if (balance < value) {
					if (GCore.inst().getVaultIntegration() != null) GCore.inst().getVaultIntegration().take(pl, balance);
					QuestCreator.inst().warning("Player " + pl.getName() + " hasn't enough money so only took " + Utils.round(balance) + " for object " + getId() + " of branch " + activeBranch.getBranchId() + " in quest " + quest.getModel().getId() + " (leader " + quest.getLeader().toPlayer().getName() + ")");
				} else {
					if (GCore.inst().getVaultIntegration() != null) GCore.inst().getVaultIntegration().take(pl, value);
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
