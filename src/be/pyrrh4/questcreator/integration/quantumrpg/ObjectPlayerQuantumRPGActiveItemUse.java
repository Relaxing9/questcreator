package be.pyrrh4.questcreator.integration.quantumrpg;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.EventObject;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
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
		progress.setGoal(getAmount(quest.getLeader().getPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, QuantumPlayerActiveItemUseEvent  event, Player player) {
		Player leader = quest.getLeader().getPlayer();
		String itemId = getItemId(leader);
		if (itemId != null ? event.getActiveItem().getId().equals(itemId) : true) {
			progress.alterCurrent(event.getItem().getAmount());
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
