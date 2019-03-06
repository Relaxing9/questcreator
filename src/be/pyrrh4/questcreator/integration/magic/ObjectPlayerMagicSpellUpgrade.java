package be.pyrrh4.questcreator.integration.magic;

import java.util.List;

import org.bukkit.entity.Player;

import com.elmakers.mine.bukkit.api.event.SpellUpgradeEvent;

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

public class ObjectPlayerMagicSpellUpgrade extends EventObject<SpellUpgradeEvent> {

	// base
	private PPString spellId = addComponent(new PPString("spell_id", this, null, true, 18, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MAGICSPELLIDLORE.getLines()));
	private PPString wandId = addComponent(new PPString("wand_id", this, null, true, 19, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MAGICWANDIDLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 20, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerMagicSpellUpgrade(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationMagic().OBJECT_PLAYER_MAGIC_SPELL_UPGRADE, SpellUpgradeEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getSpellId() {
		return spellId;
	}

	public String getSpellId(Player parser) {
		return spellId.getParsedValue(parser);
	}

	public PPString getWandId() {
		return wandId;
	}

	public String getWandId(Player parser) {
		return wandId.getParsedValue(parser);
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
		progress.setGoal(getAmount(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, SpellUpgradeEvent event, Player player) {
		Player leader = quest.getLeader().getPlayer();
		String spellId = getSpellId(leader);
		String wandId = getWandId(leader);
		if ((spellId == null ? true : spellId.equals(event.getNewSpell().getKey())) && (wandId == null ? true : wandId.equals(event.getWand().getId())) && getLocation().isValid(player, leader)) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
