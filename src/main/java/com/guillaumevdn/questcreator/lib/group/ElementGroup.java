package com.guillaumevdn.questcreator.lib.group;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.guillaumevdn.gcore.lib.GPlugin;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.SuperElement;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementBoolean;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementInteger;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.condition.element.ElementConditions;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.model.ElementModelReferenceList;
import com.guillaumevdn.questcreator.lib.reward.ElementRewardObjectList;

/**
 * @author GuillaumeVDN
 */
public class ElementGroup extends ContainerElement implements SuperElement {

	private ElementModelReferenceList quests = add(new ElementModelReferenceList(this, "models", Need.required(), TextEditorQC.descriptionGroupQuests));
	private ElementInteger maxConcurrent = addInteger("max_concurrent", Need.optional(1), 0, TextEditorQC.descriptionGroupMaxConcurrent);
	private ElementBoolean executionOrder = addBoolean("execution_order", Need.optional(true), TextEditorQC.descriptionGroupExecutionOrder);
	private ElementConditions conditionsStartRestriction = add(
			new ElementConditions(this, "conditions_start_restriction", Need.optional(), TextEditorQC.descriptionGroupConditionsStartRestriction));
	private ElementRewardObjectList rewards = add(new ElementRewardObjectList(this, "rewards", false, Need.optional(), TextEditorQC.descriptionGroupRewards));

	public ElementGroup(File file, String id) {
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
	public ElementModelReferenceList getQuests() {
		return quests;
	}

	public ElementInteger getMaxConcurrent() {
		return maxConcurrent;
	}

	public ElementBoolean getExecutionOrder() {
		return executionOrder;
	}

	public ElementConditions getConditionsStartRestriction() {
		return conditionsStartRestriction;
	}

	public ElementRewardObjectList getRewards() {
		return rewards;
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.CHEST;
	}

	@Override
	public List<String> editorCurrentValue() {
		List<ElementModel> quests = this.quests.parseGeneric().orNull();
		return quests == null ? null : CollectionUtils.asList("quests : " + StringUtils.toTextString(", ", quests));
	}

}
