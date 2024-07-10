package com.guillaumevdn.questcreator.lib.activator.element;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.GPlugin;
import com.guillaumevdn.gcore.lib.collection.LowerCaseHashMap;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.SuperElement;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.ElementTypableElementType;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.TypableContainerElement;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.activator.ActivatorStatus;
import com.guillaumevdn.questcreator.lib.activator.ActivatorType;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypes;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.QuestStatus;

/**
 * @author GuillaumeVDN
 */
public class ElementActivator extends TypableContainerElement<ActivatorType> implements SuperElement {

	public ElementActivator(File file, String id) {
		super(ActivatorTypes.inst(), null, id, Need.optional(), null);
		this.file = file;
	}

	@Override
	protected final ElementTypableElementType<ActivatorType> addType() {
		return add(new ElementActivatorType(this, "type", TextEditorQC.descriptionActivatorType));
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

	// ----- on change type : update map
	@Override
	public void onTypeChange(ActivatorType oldType, ActivatorType newType) {
		if (oldType != null) {
			LowerCaseHashMap<ElementActivator> map = ConfigQC.activatorsByType.get(oldType);
			if (map != null) {
				map.remove(getId());
			}
		}
		ConfigQC.activatorsByType.computeIfAbsent(newType, __ -> new LowerCaseHashMap<>(5, 1f)).put(getId(), this);
	}

	// ----- do
	public ActivatorStatus buildStatus(Player player) {
		UserQC user = UserQC.cachedOrNull(player);
		ActivatorStatus status = new ActivatorStatus();
		if (user != null && player.isOnline()) { // null on connect or disconnect
			Replacer replacer = Replacer.justPlayer(player);
			ConfigQC.models.values().stream().filter(mod -> mod.getActivators().parse(replacer).orEmptyList().contains(this)).forEach(model -> {
				QuestStatus modelStatus = user.getQuestStatus(model, player, replacer);
				status.add(model, modelStatus);
				if (modelStatus.equals(QuestStatus.PROGRESS)) {
					status.getProgressQuests().add(user.getCachedActiveQuest(model.getId()));
				}
			});
		}
		// done
		return status;
	}

	public ElementModel findFirstModelWithStatus(Player player, QuestStatus status) {
		return UserQC.forCached(player, user -> {
			Replacer replacer = Replacer.justPlayer(player);
			for (ElementModel model : ConfigQC.models.values()) {
				if (model.getActivators().parse(replacer).orEmptyList().contains(this) && user.getQuestStatus(model, player, replacer).equals(status)) {
					return model;
				}
			}
			return null;
		}, null);
	}

}
