package be.guillaumevdn.questcreator.integration.magic;

import java.util.List;

import org.bukkit.entity.Player;

import com.elmakers.mine.bukkit.api.event.SpellUpgradeEvent;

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
		progress.setGoal(getAmount(quest.getLeader().toPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, SpellUpgradeEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		String spellId = getSpellId(leader);
		String wandId = getWandId(leader);
		if ((spellId == null ? true : spellId.equals(event.getNewSpell().getKey())) && (wandId == null ? true : wandId.equals(event.getWand().getId())) && getLocation().isValid(player, leader)) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
