package com.guillaumevdn.questcreator.lib.pool;

import java.io.File;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.guillaumevdn.gcore.lib.GPlugin;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.element.editor.SlotPlacement;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.SuperElement;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementInteger;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.time.frame.ElementTimeFrame;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.group.ElementGroup;
import com.guillaumevdn.questcreator.lib.reward.ElementRewardObjectList;
import com.guillaumevdn.questcreator.lib.time.frame.ElementTimeFrameList;

/**
 * @author GuillaumeVDN
 */
public class ElementPool extends ContainerElement implements SuperElement {

	private ElementString displayName = addString("display_name", Need.optional(getId()), TextEditorQC.descriptionPoolDisplayName);
	private ElementTimeFrameList timeFrames = add(new ElementTimeFrameList(this, "time_frames", Need.required(), TextEditorQC.descriptionPoolTimeFrames));

	private ElementPoolOrder order = add(new ElementPoolOrder(this, "order", Need.optional(PoolOrder.IN_ORDER), TextEditorQC.descriptionPoolOrder),
			SlotPlacement.START_ROW);
	private ElementInteger amount = addInteger("amount", Need.required(), TextEditorQC.descriptionPoolAmount);
	private ElementPoolAmountTolerance amountTolerance = add(new ElementPoolAmountTolerance(this, "amount_tolerance",
			Need.optional(PoolAmountTolerance.DONT_COUNT_STARTED), TextEditorQC.descriptionPoolAmountTolerance));
	private ElementPoolQuestList quests = add(new ElementPoolQuestList(this, "quests", Need.optional(), TextEditorQC.descriptionPoolQuests));
	private ElementPoolQuestGroupList questGroups = add(
			new ElementPoolQuestGroupList(this, "quest_groups", Need.optional(), TextEditorQC.descriptionPoolQuests));

	private ElementRewardObjectList rewards = add(new ElementRewardObjectList(this, "rewards", true, Need.optional(), TextEditorQC.descriptionPoolRewards),
			SlotPlacement.START_ROW);

	public ElementPool(File file, String id) {
		super(null, id, Need.optional(), null);
		this.file = file;
	}

	// ----- super element
	private File file;
	private List<String> loadErrors = new ArrayList<>();
	private YMLConfiguration config = null;

	@Override
	public GPlugin getPlugin() {
		return QuestCreator.inst();
	}

	@Override
	public File getOwnFile() {
		return file;
	}

	@Override
	public List<String> getLoadErrors() {
		return Collections.unmodifiableList(loadErrors);
	}

	@Override
	public YMLConfiguration getConfiguration() {
		if (config == null) {
			reloadConfiguration();
		}
		return config;
	}

	@Override
	public String getConfigurationPath() {
		return "";
	}

	@Override
	public void addLoadError(String error) {
		loadErrors.add(error);
	}

	@Override
	public void reloadConfiguration() {
		this.config = new YMLConfiguration(getPlugin(), file);
	}

	// ----- get
	public ElementString getDisplayName() {
		return displayName;
	}

	public ElementTimeFrameList getTimeFrames() {
		return timeFrames;
	}

	public ElementPoolOrder getOrder() {
		return order;
	}

	public ElementInteger getAmount() {
		return amount;
	}

	public ElementPoolAmountTolerance getAmountTolerance() {
		return amountTolerance;
	}

	public ElementPoolQuestList getQuests() {
		return quests;
	}

	public boolean containsQuest(String modelId, Replacer replacer) {
		return quests.getValue(modelId).isPresent() || questGroups.values().stream().anyMatch(questGroup -> {
			ElementGroup group = ConfigQC.groups.getElement(questGroup.getId()).orNull();
			return group != null && group.getQuests().parse(replacer).orEmptyList().stream().anyMatch(model -> model.getId().equalsIgnoreCase(modelId));
		});
	}

	public ElementPoolQuestGroupList getQuestGroups() {
		return questGroups;
	}

	public ElementRewardObjectList getRewards() {
		return rewards;
	}

	// ----- do
	public Pair<ElementTimeFrame, Pair<ZonedDateTime, ZonedDateTime>> getActiveTimeFrame(Replacer replacer) {
		for (ElementTimeFrame frame : timeFrames.getActualValues()) {
			Pair<ZonedDateTime, ZonedDateTime> active = frame.getActive(replacer);
			if (active != null) {
				return Pair.of(frame, active);
			}
		}
		return null;
	}

	public Pair<ElementTimeFrame, Pair<ZonedDateTime, ZonedDateTime>> getNextTimeFrame(Replacer replacer) {
		for (ElementTimeFrame frame : timeFrames.getActualValues()) {
			Pair<ZonedDateTime, ZonedDateTime> active = frame.getNext(replacer);
			if (active != null) {
				return Pair.of(frame, active);
			}
		}
		return null;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.GOLD_NUGGET;
	}

}
