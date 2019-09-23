package com.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.event.NpcInteractEvent;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.messenger.Text;
import com.guillaumevdn.gcore.lib.npc.Npc;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.list.LPItem;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPText;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.NpcObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class ObjectPlayerNpcInteract extends EventObject<NpcInteractEvent> implements NpcObject {

	// base
	private PPInteger npc = addComponent(new PPInteger("npc", this, null, 0, Integer.MAX_VALUE, true, SETTINGS_SLOT_START, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_NPCIDLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private LPItem items = addComponent(new LPItem("items", this, false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_ITEM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMSLORE.getLines()));
	private PPInteger itemsNeeded = addComponent(new PPInteger("items_needed", this, "100", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 3, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMSNEEDEDLORE.getLines()));
	private PPText itemErrorMessage = addComponent(new PPText("items_error_message", this, Utils.emptyList(), false, SETTINGS_SLOT_START + 4, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ITEMERRORMESSAGELORE.getLines()));

	public ObjectPlayerNpcInteract(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_NPC_INTERACT, NpcInteractEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getNpcId() {
		return npc;
	}

	@Override
	public Integer getNpcId(Player parser) {
		return npc.getParsedValue(parser);
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	public LPItem getItems() {
		return items;
	}

	public PPInteger getItemsNeeded() {
		return itemsNeeded;
	}

	public Integer getItemsNeeded(Player parser) {
		return itemsNeeded.getParsedValue(parser);
	}

	public PPText getItemErrorMessage() {
		return itemErrorMessage;
	}

	public Text getItemErrorMessage(Player parser) {
		return itemErrorMessage.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().toPlayer()).doubleValue());
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, NpcInteractEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		Npc npc = event.getNpc();
		if (npc.getId() == getNpcId(leader) && getLocation().isValid(npc.getLocation(), player, leader)) {
			// hasn't the items
			int itemsNeeded = getItemsNeeded(leader);
			if (!items.contains(player, leader, itemsNeeded)) {
				Text message = getItemErrorMessage(leader);
				if (message != null) message.send(player);
				return BranchProgressAttemptResult.PROGRESS;// return PROGRESS so it doesn't open the activator menu (QuestManager.check returns true) ; the player is DOOOOOMMMED there he MUST GIVE THE ITEMMMSSS
			}
			// check progress conditions
			ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
			if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
				return BranchProgressAttemptResult.NONE;
			} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
				return BranchProgressAttemptResult.COMPLETE;
			}
			// progress conditions are valid, continue
			// take items and progress
			items.take(player, leader, false, itemsNeeded);
			progress.alterCurrent(1D);
			return progress.isComplete() ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
		}
		return BranchProgressAttemptResult.NONE;
	}

}
