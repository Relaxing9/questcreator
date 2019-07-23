package com.guillaumevdn.questcreator.integration.quantumrpg;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.BranchProgression;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.CallResult;
import com.guillaumevdn.questcreator.module.object.EventObject;
import com.guillaumevdn.questcreator.module.object.QObject;

import su.nightexpress.quantumrpg.modules.identify.events.QuantumPlayerIdentifyItemEvent;

public class ObjectPlayerQuantumRPGItemIdentify extends EventObject<QuantumPlayerIdentifyItemEvent> {

	// base
	private PPString tomeId = addComponent(new PPString("tome_id", this, null, true, QObject.SETTINGS_SLOT_START_36, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGTOMEIDLORE.getLines()));
	private PPString itemName = addComponent(new PPString("item_name", this, null, true, QObject.SETTINGS_SLOT_START_36 + 1, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 0, Integer.MAX_VALUE, false, QObject.SETTINGS_SLOT_START_36 + 2, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerQuantumRPGItemIdentify(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationQuantumRPG().OBJECT_PLAYER_QUANTUMRPG_ITEM_IDENTIFY, QuantumPlayerIdentifyItemEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getTomeId() {
		return tomeId;
	}

	public String getTomeId(Player parser) {
		return tomeId.getParsedValue(parser);
	}

	public PPString getItemName() {
		return itemName;
	}

	public String getItemName(Player parser) {
		return itemName.getParsedValue(parser);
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
		progress.setGoal(getAmount(quest.getLeader().toPlayer()));
	}

	@Override
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, QuantumPlayerIdentifyItemEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		String tomeId = getTomeId(leader);
		String itemName = getItemName(leader);
		if ((tomeId != null ? tomeId.equals(event.getTome().getId()) : true)) {
			if (itemName != null) {
				if (event.getResult().getItemMeta().getDisplayName().equals(itemName)
						&& checkAndTakeProgressConditions(quest)) {
					progress.alterCurrent(event.getResult().getAmount());
				}
			} else {
				if (checkAndTakeProgressConditions(quest)) {
					progress.alterCurrent(event.getResult().getAmount());
				}
			}
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
