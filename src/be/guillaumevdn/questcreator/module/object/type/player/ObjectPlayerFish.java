package be.guillaumevdn.questcreator.module.object.type.player;

import java.util.List;

import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerFishEvent;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.object.EventObject;
import be.guillaumevdn.questcreator.module.object.QObjectType;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.container.CPItem;
import be.guillaumevdn.gcore.lib.parseable.container.CPMob;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;

public class ObjectPlayerFish extends EventObject<PlayerFishEvent> {

	// base
	private CPMob mob = addComponent(new CPMob("mob", this, false, 18, EditorGUI.ICON_MOB, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_MOBLORE.getLines()));
	private CPItem item = addComponent(new CPItem("item", this, false, 19, EditorGUI.ICON_ITEM, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ITEMLORE.getLines()));
	private PPInteger amount = addComponent(new PPInteger("amount", this, "1", 1, Integer.MAX_VALUE, false, 20, EditorGUI.ICON_NUMBER, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));

	public ObjectPlayerFish(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.PLAYER_FISH, PlayerFishEvent.class, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public CPMob getMob() {
		return mob;
	}

	public CPItem getItem() {
		return item;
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
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress, PlayerFishEvent event, Player player) {
		Player leader = quest.getLeader().toPlayer();
		if ((event.getState().equals(PlayerFishEvent.State.CAUGHT_ENTITY) && mob.isValid(event.getCaught(), player)) || (event.getState().equals(PlayerFishEvent.State.CAUGHT_FISH) && (mob.isValid(event.getCaught(), leader) || (event.getCaught() instanceof Item && item.isValid(((Item) event.getCaught()).getItemStack(), false, leader))) && getLocation().isValid(event.getCaught().getLocation(), player, leader))) {
			progress.alterCurrent(1D);
			return progress.isComplete() ? CallResult.COMPLETE : CallResult.PROGRESS;
		}
		return CallResult.NONE;
	}

}
