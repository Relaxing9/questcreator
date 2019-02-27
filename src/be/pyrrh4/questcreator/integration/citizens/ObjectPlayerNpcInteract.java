package be.pyrrh4.questcreator.integration.citizens;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.ItemListSetting;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import net.citizensnpcs.api.event.NPCClickEvent;
import net.citizensnpcs.api.npc.NPC;

public class ObjectPlayerNpcInteract extends AbstractEventQuestObject<NPCClickEvent> {

	// base
	public ObjectPlayerNpcInteract(Loadable<?> parent, String id) {
		super(parent, id, QuestCreator.inst().getIntegrationCitizens().OBJECT_PLAYER_NPC_INTERACT, NPCClickEvent.class);
		registerSetting(new SettingInteger("npc", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_NPCIDLORE.getLines()));
		registerSetting(new ItemListSetting(this, "items", false, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMSLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	private transient NpcData npc = null;

	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, NPCClickEvent event, Player player) {
		Player leader = quest.getLeader().getPlayer();
		if (this.npc == null) {
			this.npc = QuestCreator.inst().getIntegrationCitizens().getNpc(getSettingInteger("npc").getParsed(leader));
		}
		NPC clicked = event.getNPC();
		LocationSetting loc = getLoadSetting("location");
		ItemListSetting items = getLoadSetting("items");
		if (clicked.getId() == npc.getId() && loc.isValid(player, npc.getLocation()) && items.isValid(player, leader)) {
			progress.alterCurrent(1D);
			if (progress.isComplete()) {
				items.remove(player, leader, false);
				return CallResult.COMPLETE;
			}
			return CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

	// click type
	public static enum ClickType {
		RIGHT_CLICK,
		LEFT_CLICK;
	}

}
