package be.guillaumevdn.questcreator.integration.quantumrpg;

import java.util.List;

import org.bukkit.entity.Player;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.object.EventObject;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import su.nightexpress.quantumrpg.modules.active_items.events.QuantumPlayerActiveItemUseEvent;

public class ObjectPlayerQuantumRPGActiveItemUse extends EventObject<QuantumPlayerActiveItemUseEvent> {

	// base
	private PPString itemId = addComponent(new PPString("item_id", this, null, true, 18, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMIDLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 0, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerQuantumRPGActiveItemUse(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationQuantumRPG().OBJECT_PLAYER_QUANTUMRPG_ACTIVE_ITEM_USE, QuantumPlayerActiveItemUseEvent .class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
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

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getAmount(quest.getLeader().toPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, QuantumPlayerActiveItemUseEvent  event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		String itemId = getItemId(leader);
		if (itemId != null ? event.getActiveItem().getId().equals(itemId) : true) {
			progress.alterCurrent(event.getItem().getAmount());
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
