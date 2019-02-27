package be.pyrrh4.questcreator.model.object.type.player;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;

import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.BlockSetting;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.ItemListSetting;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractEventQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectPlayerBlockInteract extends AbstractEventQuestObject<PlayerInteractEvent> {

	// base
	public ObjectPlayerBlockInteract(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.PLAYER_BLOCK_INTERACT, PlayerInteractEvent.class);
		registerSetting(new BlockSetting(this, "block", true, EditorGUI.ICON_BLOCK, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_BLOCKLORE.getLines()));
		registerSetting(new ItemListSetting(this, "items", true, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE.getLines()));
		registerSetting(new SettingEnum<ClickType>("click_type", null, false, ClickType.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CLICKTYPELORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		progress.setGoal(getLoadSetting("block", BlockSetting.class).getAmount(quest.getLeader().getPlayer()));
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerInteractEvent event, Player player) {
		if (event.getAction().toString().contains("CLICK_BLOCK")) {
			Block block = event.getClickedBlock();
			BlockSetting blockSetting = getLoadSetting("block");
			LocationSetting loc = getLoadSetting("location");
			ItemListSetting items = getLoadSetting("items");
			Player leader = quest.getLeader().getPlayer();
			ClickType clickType = getSettingEnum("click_type", ClickType.class).getParsed(leader);
			if (loc.isValid(player, block.getLocation()) && blockSetting.isValid(block, leader) && items.isValid(player, leader) && (clickType == null ? true : clickType.toString().equals(event.getAction().toString().replace("_BLOCK", "")))) {
				progress.alterCurrent(1D);
				if (progress.isComplete()) {
					items.remove(player, leader, false);
					return CallResult.COMPLETE;
				}
				return CallResult.PROGRESS;
			}
		}
		return CallResult.NONE;
	}

	// click type
	public static enum ClickType {
		RIGHT_CLICK,
		LEFT_CLICK;
	}

}
