package com.guillaumevdn.questcreator.integration.quantumrpg;

public class ObjectPlayerQuantumRPGActiveItemUse {}/*extends EventObject<QuantumPlayerActiveItemUseEvent> {

	// base
	private PPString itemId = addComponent(new PPString("item_id", this, null, true, SETTINGS_SLOT_START, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_QUANTUMRPGITEMIDLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 0, Integer.MAX_VALUE, false, SETTINGS_SLOT_START + 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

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
	public CallResult checkProgress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, QuantumPlayerActiveItemUseEvent  event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		String itemId = getItemId(leader);
		if ((itemId != null ? event.getActiveItem().getId().equals(itemId) : true)
				&& checkAndTakeProgressConditions(quest)) {
			progress.alterCurrent(event.getItem().getAmount());
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}*/
