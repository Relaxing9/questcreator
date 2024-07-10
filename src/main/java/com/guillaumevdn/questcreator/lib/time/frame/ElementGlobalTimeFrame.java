package com.guillaumevdn.questcreator.lib.time.frame;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.guillaumevdn.gcore.lib.GPlugin;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.SuperElement;
import com.guillaumevdn.gcore.lib.time.frame.ElementTimeFrame;
import com.guillaumevdn.questcreator.QuestCreator;

/**
 * @author GuillaumeVDN
 */
public class ElementGlobalTimeFrame extends ElementTimeFrame implements SuperElement {

	public ElementGlobalTimeFrame(File file, String id) {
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

}
