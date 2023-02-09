package com.guillaumevdn.questcreator.lib.element.container;

import java.util.List;
import java.util.function.Supplier;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;

public class ActiveDialog {

	private AbstractQuest quest;
	private Replacer replacer;
	private ElementModel model;
	private Branch branch;
	private AbstractElementQuestObject object;
	private ElementDialogReset dialogReset;
	private Supplier<Location> location;
	private Long resetDelay;
	private Double resetDistance;
	private Long lastClicked = System.currentTimeMillis();
	private Goto resetGoto;
	private int index = -1;

	public ActiveDialog(AbstractQuest quest, Branch branch, AbstractElementQuestObject object, ElementDialogReset dialogReset, Supplier<Location> location) {
		this.quest = quest;
		this.replacer = quest;
		this.model = null;
		this.branch = branch;
		this.object = object;
		this.dialogReset = dialogReset;
		this.location = location;
		this.resetDelay = dialogReset.getResetDelay().parse(quest).orNull();
		this.resetDistance = dialogReset.getResetDistance().parse(quest).orNull();
		this.resetGoto = dialogReset.getResetGoto().parse(quest).orNull();
	}

	public ActiveDialog(ElementModel model, ElementDialogReset dialogReset, Replacer replacer, Supplier<Location> location) {
		this.quest = null;
		this.replacer = replacer;
		this.model = model;
		this.branch = null;
		this.object = null;
		this.dialogReset = dialogReset;
		this.location = location;
		this.resetDelay = dialogReset.getResetDelay().parse(replacer).orNull();
		this.resetDistance = dialogReset.getResetDistance().parse(replacer).orNull();
		this.resetGoto = null;
	}

	// ----- get
	public AbstractQuest getQuest() {
		return quest;
	}

	public Replacer getReplacer() {
		return replacer;
	}

	public ElementModel getModel() {
		return model;
	}

	public Branch getBranch() {
		return branch;
	}

	public AbstractElementQuestObject getObject() {
		return object;
	}

	public ElementDialogReset getDialogReset() {
		return dialogReset;
	}

	public Location getLocation() {
		return location.get();
	}

	public Long getResetDelay() {
		return resetDelay;
	}

	public Double getResetDistance() {
		return resetDistance;
	}

	public Long getLastClicked() {
		return lastClicked;
	}

	public Goto getResetGoto() {
		return resetGoto;
	}

	public int getNonProgressionIndex() {
		return index;
	}

	public boolean isGood(List<Player> players) {
		return isDelayGood() && isDistanceGood(players);
	}

	public boolean isDelayGood() {
		return resetDelay == null || System.currentTimeMillis() - lastClicked < resetDelay;
	}

	public boolean isDistanceGood(List<Player> players) {
		Location loc = getLocation();
		if (loc == null) {  // might happen, if npc is not spawned or the player changed world for activators
			return true;
		}
		return resetDistance == null || players.stream().anyMatch(pl -> pl.getWorld().equals(loc.getWorld()) && pl.getLocation().distance(loc) < resetDistance);
	}

	// ----- set
	public void setLastClicked(Long lastClicked) {
		this.lastClicked = lastClicked;
	}

	public void setNonProgressionIndex(int index) {
		this.index = index;
	}

}