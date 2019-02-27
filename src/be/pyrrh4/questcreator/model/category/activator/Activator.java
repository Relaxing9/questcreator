package be.pyrrh4.questcreator.model.category.activator;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import be.pyrrh4.pyrcore.PCLocale;
import be.pyrrh4.pyrcore.lib.configuration.YMLConfiguration;
import be.pyrrh4.pyrcore.lib.loadable.LoadResult;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorCallback;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorItem;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.loadable.QCLoadable;
import be.pyrrh4.questcreator.model.category.activator.type.ActivatorDisabled;
import be.pyrrh4.questcreator.model.util.StartCause;

public abstract class Activator extends QCLoadable<Activator> {

	// base
	private ActivatorType type;
	private List<StartCause> startCauses;

	public Activator(Loadable<?> parent, String id, ActivatorType type, List<StartCause> startCauses) {
		super(parent, id, true, EditorGUI.ICON_IMPORTANT, QCLocale.GUI_QUESTCREATOR_EDITOR_CATEGORY_ACTIVATORLORE.getLines());
		this.type = type;
		this.startCauses = startCauses;
	}

	// get
	public ActivatorType getType() {
		return type;
	}

	public List<StartCause> getStartCauses() {
		return startCauses;
	}

	// overriden
	@Override
	public List<String> loadDescribe(String spaces, int depth) {
		List<String> desc = super.loadDescribe(spaces, depth);
		desc.add(0, spaces + "§7> §6type §7: §e" + type.getId());
		return desc;
	}

	@Override
	public void saveSettings(YMLConfiguration config, String configRoot) {
		super.saveSettings(config, configRoot);
		config.set(configRoot + ".type", type.getId());
	}

	@Override
	public int loadEditorFillReplacers(final EditorGUI gui, final EditorGUI parent, final String name, final EditorCallback onModif) {
		// add item
		gui.setRegularItem(new EditorItem("activator_type", 0, Mat.ENDER_CHEST, "§6type",
				EditorGUI.fillItemLore(QCLocale.GUI_QUESTCREATOR_EDITOR_CATEGORY_ACTIVATORTYPELORE.getLines(), "activator type", Utils.asList("§e" + type.getId()), true)) {
			@Override
			protected void onClick(Player player, ClickType clickType, int pageIndex) {
				// init sub
				EditorGUI subEnum = new EditorGUI(gui, "Select type") {
					private EditorGUI subEnumThis = this;
					@Override
					protected void fill() {
						// values
						int valueSlot = -1;
						for (final ActivatorType value : Utils.asObjectSortedList(ActivatorType.values())) {
							subEnumThis.setRegularItem(new EditorItem("value_" + value.getId(), ++valueSlot, Mat.ENDER_CHEST, value.getId(), null) {
								@Override
								protected void onClick(Player player, ClickType clickType, int pageIndex) {
									LoadResult<Activator> result = value.createNew(Activator.this.loadParent(), Activator.this.getId());
									// error loading
									if (result.getError() != null) {
										player.sendMessage("§cError : " + result.getError());
										gui.open(player);
									}
									// initialize new GUI and open it
									else {
										Activator.this.loadParent().loadEditorReplace(result.getResult(), player, gui, parent, name, onModif);
										onModif.callback();
									}
								}
							});
						}
						// back
						subEnumThis.setPersistentItem(new EditorItem("back", 52, Mat.ARROW, PCLocale.GUI_GENERIC_EDITORITEMBACK.getLine(), null) {
							@Override
							protected void onClick(Player player, ClickType clickType, int pageIndex) {
								gui.open(player);
							}
						});
					}
				};
				// open sub
				subEnum.open(player);
			}
		});
		// return
		return 1;
	}

	// static methods
	/**
	 * Load a activator from a configuration
	 * @param path the activator root path
	 * @return the load result
	 */
	public static LoadResult<Activator> load(Loadable<?> parent, String id, YMLConfiguration config, String configPath, String configErrorPrefix) {
		// missing type
		if (!config.contains(configPath + ".type")) {
			return new LoadResult<Activator>(parent.loadResult().getConfigErrorPrefix(), new ActivatorDisabled(parent, id), "missing setting of type 'activator type' at '" + configPath + ".type'", true);
		}

		// invalid type
		ActivatorType type = ActivatorType.valueOf(config.getString(configPath + ".type", null));
		if (type == null) {
			return new LoadResult<Activator>(parent.loadResult().getConfigErrorPrefix(), new ActivatorDisabled(parent, id), "invalid setting of type 'activator type' at '" + configPath + ".type'", true);
		}

		// create activator
		return type.createNew(parent, id, config, configPath, configErrorPrefix);
	}

}
