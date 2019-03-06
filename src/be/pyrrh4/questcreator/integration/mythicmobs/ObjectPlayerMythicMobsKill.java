package be.pyrrh4.questcreator.integration.mythicmobs;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPEnum;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPInteger;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.EventObject;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import io.lumine.xikage.mythicmobs.api.bukkit.events.MythicMobDeathEvent;

public class ObjectPlayerMythicMobsKill extends EventObject<MythicMobDeathEvent> {

	// base
	private PPString mobId = addComponent(new PPString("mob_id", this, null, true, 18, EditorGUI.ICON_MOB, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBIDLORE.getLines()));
	private PPEnum<IdentificationMethod> mobIdMethod = addComponent(new PPEnum<IdentificationMethod>("mob_id_method", this, null, IdentificationMethod.class, "mob identification method", true, 19, EditorGUI.ICON_ENUM, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MYTHICMOBIDMETHODLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 20, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerMythicMobsKill(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QuestCreator.inst().getIntegrationMythicMobs().OBJECT_PLAYER_MYTHICMOBS_KILL, MythicMobDeathEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getMobId() {
		return mobId;
	}

	public String getMobId(Player parser) {
		return mobId.getParsedValue(parser);
	}

	public PPEnum<IdentificationMethod> getMobIdMethod() {
		return mobIdMethod;
	}

	public IdentificationMethod getMobIdMethod(Player parser) {
		return mobIdMethod.getParsedValue(parser);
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
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, MythicMobDeathEvent event, Player player) {
		Player leader = quest.getLeader().getPlayer();
		String mobId = getMobId(leader);
		IdentificationMethod mobIdMethod = getMobIdMethod(leader);
		if ((mobId == null ? true : (mobIdMethod == null ? false : ((mobIdMethod.equals(IdentificationMethod.BY_FACTION) ?
				Utils.equals(event.getMob().getFaction(), mobId)
				: Utils.equals(event.getMob().getType().getInternalName(), mobId)))))
				&& getLocation().isValid(player, leader)) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

	// identification method
	public static enum IdentificationMethod {
		BY_NAME, BY_FACTION;
	}

}
