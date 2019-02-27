package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.TreeType;
import org.bukkit.entity.Player;
import org.bukkit.event.world.StructureGrowEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerTreeGrow extends AbstractEventQuestObject<StructureGrowEvent> {

	// base
	public ObjectPlayerTreeGrow(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_TREE_GROW, StructureGrowEvent.class);
		registerSetting(new SettingEnum<TreeType>("tree_type", null, false, TreeType.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TREETYPELORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getSettingInteger("amount").getParsed(quest.getLeader().getPlayer()).doubleValue());
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, StructureGrowEvent event, Player player) {
		LocationSetting loc = getLoadSetting("location");
		Player leader = quest.getLeader().getPlayer();
		TreeType treeType = getSettingEnum("tree_type", TreeType.class).getParsed(leader);
		if (loc.isValid(player, event.getLocation()) && (treeType == null ? true : treeType.equals(event.getSpecies()))) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
