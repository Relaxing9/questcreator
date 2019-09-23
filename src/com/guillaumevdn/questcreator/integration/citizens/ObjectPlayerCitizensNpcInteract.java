package com.guillaumevdn.questcreator.integration.citizens;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.messenger.Text;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.list.LPItem;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPText;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

import net.citizensnpcs.api.event.NPCClickEvent;
import net.citizensnpcs.api.npc.NPC;

public class ObjectPlayerCitizensNpcInteract extends EventObject<NPCClickEvent> {

	// base
	private PPInteger npc = addComponent(new PPInteger("npc", this, null, 0, Integer.MAX_VALUE, true, SETTINGS_SLOT_START, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CITIZENSNPCIDLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private LPItem items = addComponent(new LPItem("items", this, false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_ITEM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMSLORE.getLines()));
	private PPInteger itemsNeeded = addComponent(new PPInteger("items_needed", this, "100", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 3, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMSNEEDEDLORE.getLines()));
	private PPText itemErrorMessage = addComponent(new PPText("items_error_message", this, Utils.emptyList(), false, SETTINGS_SLOT_START + 4, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ITEMERRORMESSAGELORE.getLines()));

	public ObjectPlayerCitizensNpcInteract(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationCitizens().OBJECT_PLAYER_CITIZENS_NPC_INTERACT, NPCClickEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getNpc() {
		return npc;
	}

	public Integer getNpc(Player parser) {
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
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, NPCClickEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		NPC clicked = event.getNPC();
		if (clicked.getId() == getNpc(leader)
				&& getLocation().isValid(clicked.getEntity().getLocation(), player, leader)) {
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

	// click type
	public static enum ClickType {
		RIGHT_CLICK,
		LEFT_CLICK;
	}

}
