package be.pyrrh4.questcreator.model.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.list.LPItem;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPBoolean;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.object.TimerObject;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.model.util.QuestUserRole;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import be.pyrrh4.questcreator.util.QCUtils;

public class ObjectServerItemsGive extends TimerObject {

	// base
	private LPItem items = addComponent(new LPItem("items", this, true, 18, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private PPBoolean leaderOnly = addComponent(new PPBoolean("leader_only", this, "false", false, 20, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ACTIONLEADERONLYLORE.getLines()));
	private PPBoolean preventAbandonment = addComponent(new PPBoolean("prevent_abandonment", this, "false", false, 21, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PREVENTABANDONMENTLORE.getLines()));

	public ObjectServerItemsGive(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_ITEMS_GIVE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public LPItem getItems() {
		return items;
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	public PPBoolean getLeaderOnly() {
		return leaderOnly;
	}

	public Boolean getLeaderOnly(Player parser) {
		return leaderOnly.getParsedValue(parser);
	}

	public PPBoolean getPreventAbandonment() {
		return preventAbandonment;
	}

	public Boolean getPreventAbandonment(Player parser) {
		return preventAbandonment.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		Integer amount = getAmount(leader);
		Boolean leaderOnly = getLeaderOnly(leader);
		Boolean preventAbandonment = getPreventAbandonment(leader);
		for (Player player : PCUser.getOnlinePlayers(quest.getUsers(leaderOnly ? Utils.asList(QuestUserRole.LEADER) : null))) {
			for (int i = 0; i < amount; i++) {
				QCUtils.giveItems(items, player, player, preventAbandonment ? quest : null);
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
