package com.guillaumevdn.questcreator.integration.mmoitems;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;

import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.Type;
import net.citizensnpcs.api.event.NPCClickEvent;
import net.citizensnpcs.api.npc.NPC;

public class ObjectPlayerMMOItemsCitizensNpcInteract extends EventObject<NPCClickEvent> {

	// base
	private PPInteger npc = addComponent(new PPInteger("npc", this, null, 0, Integer.MAX_VALUE, true, SETTINGS_SLOT_START, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CITIZENSNPCIDLORE.getLines()));
	private PPString itemType = addComponent(new PPString("item_type", this, null, true, SETTINGS_SLOT_START, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MMOITEMTYPELORE.getLines()));
	private PPString itemId = addComponent(new PPString("item_id", this, null, true, SETTINGS_SLOT_START + 1, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MMOITEMIDLORE.getLines()));
	private PPInteger itemAmount = addComponent(new PPInteger("item_amount", this, "1", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMAMOUNTLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 3, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	private PPBoolean mustHaveInHand = addComponent(new PPBoolean("must_have_in_hand", this, "false", false, SETTINGS_SLOT_START + 4, EditorGUI.ICON_BOOLEAN, GLocale.GUI_GENERIC_EDITOR_ITEM_MUSTHAVEINHANDLORE.getLines()));
	private PPBoolean removeAfterAction = addComponent(new PPBoolean("remove_after_action", this, "false", false, SETTINGS_SLOT_START + 5, EditorGUI.ICON_BOOLEAN, GLocale.GUI_GENERIC_EDITOR_ITEM_REMOVEAFTERACTIONLORE.getLines()));

	public ObjectPlayerMMOItemsCitizensNpcInteract(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationMMOItems().OBJECT_PLAYER_MMOITEMS_CITIZENS_NPC_INTERACT, NPCClickEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPInteger getNpc() {
		return npc;
	}

	public Integer getNpc(Player parser) {
		return npc.getParsedValue(parser);
	}

	public PPString getItemType() {
		return itemType;
	}

	public String getItemType(Player parser) {
		return itemType.getParsedValue(parser);
	}

	public PPString getItemId() {
		return itemId;
	}

	public String getItemId(Player parser) {
		return itemId.getParsedValue(parser);
	}

	public PPInteger getAmount() {
		return amount;
	}

	public Integer getAmount(Player parser) {
		return amount.getParsedValue(parser);
	}

	public PPInteger getItemAmount() {
		return itemAmount;
	}

	public Integer getItemAmount(Player parser) {
		return itemAmount.getParsedValue(parser);
	}

	public PPBoolean getMustHaveInHand() {
		return mustHaveInHand;
	}

	public Boolean getMustHaveInHand(Player parser) {
		return mustHaveInHand.getParsedValue(parser);
	}

	public PPBoolean getRemoveAfterAction() {
		return removeAfterAction;
	}

	public Boolean getRemoveAfterAction(Player parser) {
		return removeAfterAction.getParsedValue(parser);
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
		if (clicked.getId() == getNpc(leader) && getLocation().isValid(clicked.getEntity().getLocation(), player, leader)) {
			// build item
			String rawItemType = getItemType(leader);
			Type itemType = rawItemType != null ? Type.get(rawItemType) : null;
			String itemId = getItemId(leader);
			try {
				ItemStack item = MMOItems.plugin.getItems().getItem(itemType, itemId);
				item.setAmount(getItemAmount(leader));
				// must have in hand
				if (getMustHaveInHand(leader)) {
					ItemStack check = player.getItemInHand();
					if (check != null && check.isSimilar(item) && check.getAmount() > item.getAmount()) {
						// check progress conditions
						ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
						if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
							return BranchProgressAttemptResult.NONE;
						} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
							return BranchProgressAttemptResult.COMPLETE;
						}
						// progress conditions are valid, continue
						// take
						if (getRemoveAfterAction(leader)) {
							int newAmount = check.getAmount() - item.getAmount();
							if (newAmount > 0) {
								check.setAmount(newAmount);
								player.setItemInHand(check);
							} else {
								player.setItemInHand(null);
							}
						}
						// progress
						progress.alterCurrent(1D);
						return progress.isComplete() ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
					}
					return BranchProgressAttemptResult.NONE;
				}
				// check inventory
				else {
					for (int slot = 0; slot < player.getInventory().getSize(); ++slot) {
						ItemStack cont = player.getInventory().getContents()[slot];
						if (cont != null && cont.isSimilar(item) && cont.getAmount() > item.getAmount()) {
							// check progress conditions
							ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
							if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
								return BranchProgressAttemptResult.NONE;
							} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
								return BranchProgressAttemptResult.COMPLETE;
							}
							// progress conditions are valid, continue
							// take
							if (getRemoveAfterAction(leader)) {
								int newAmount = cont.getAmount() - item.getAmount();
								if (newAmount > 0) {
									cont.setAmount(newAmount);
									player.getInventory().setItem(slot, cont);
								} else {
									player.getInventory().setItem(slot, null);
								}
							}
							// progress
							progress.alterCurrent(1D);
							return progress.isComplete() ? BranchProgressAttemptResult.COMPLETE : BranchProgressAttemptResult.PROGRESS;
						}
					}
				}
			} catch (Throwable ignored) {
				QuestCreator.inst().error("Could not check MMOItems item " + itemId + " (type : " + itemType + ")");
			}
		}
		return BranchProgressAttemptResult.NONE;
	}

	// click type
	public static enum ClickType {
		RIGHT_CLICK,
		LEFT_CLICK;
	}

}
