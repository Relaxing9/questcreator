package com.guillaumevdn.questcreator.lib.state;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.guillaumevdn.gcore.lib.GPlugin;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.SuperElement;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementString;
import com.guillaumevdn.gcore.lib.element.type.map.ElementStringMap;
import com.guillaumevdn.gcore.lib.location.position.ElementPosition;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.model.ElementModelReferenceList;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObjectList;

/**
 * @author GuillaumeVDN
 */
public class ElementState extends ContainerElement implements SuperElement {

	private ElementString displayName = addString("display_name", Need.optional(), TextEditorQC.descriptionStateDisplayName);
	private ElementQuestStateList quests = add(new ElementQuestStateList(this, "quests", Need.required(), TextEditorQC.descriptionStateQuests));
	private ElementModelReferenceList stopQuests = add(
			new ElementModelReferenceList(this, "stop_quests", Need.optional(), TextEditorQC.descriptionStateStopQuests));
	private ElementStringMap userVariables = addStringMap("user_variables", Need.optional(), TextEditorQC.descriptionStateUserVariables);
	private ElementPosition position = addPosition("position", Need.optional(), TextEditorQC.descriptionStatePosition);
	private ElementQuestObjectList preStateObjects = add(
			new ElementQuestObjectList(true, this, "pre_state_objects", Need.optional(), TextEditorQC.descriptionQuestStatePreStateObjects));
	private ElementQuestObjectList postStateObjects = add(
			new ElementQuestObjectList(true, this, "post_state_objects", Need.optional(), TextEditorQC.descriptionQuestStatePostStateObjects));

	public ElementState(File file, String id) {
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

	public ElementQuestStateList getQuests() {
		return quests;
	}

	public ElementModelReferenceList getStopQuests() {
		return stopQuests;
	}

	public ElementStringMap getUserVariables() {
		return userVariables;
	}

	public ElementPosition getPosition() {
		return position;
	}

	public ElementQuestObjectList getPreStateObjects() {
		return preStateObjects;
	}

	public ElementQuestObjectList getPostStateObjects() {
		return postStateObjects;
	}

	// ----- methods
	@Override
	public Mat editorIconType() {
		return CommonMats.COMMAND_BLOCK;
	}

}
