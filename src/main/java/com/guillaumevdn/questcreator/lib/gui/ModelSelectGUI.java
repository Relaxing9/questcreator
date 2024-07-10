package com.guillaumevdn.questcreator.lib.gui;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.function.TriConsumer;
import com.guillaumevdn.gcore.lib.gui.element.ExtraGUIItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.GUIItem;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.Quest;

/**
 * @author GuillaumeVDN
 */
public class ModelSelectGUI extends ActiveExtraElementGUI {

	private Runnable doCancel;

	public ModelSelectGUI(Collection<ElementModel> models, Replacer replacer, Consumer<ElementModel> onSelect, Runnable doCancel) {
		super(ConfigQC.guiModelSelect, replacer);
		this.doCancel = doCancel;

		models.forEach(model -> {
			addItem(new ExtraGUIItemHolder("model_" + model.getId()) {

				@Override
				protected void build(TriConsumer<Collection<? extends GUIItem>, Set<String>, Integer> callback) throws ParsingError {

					List<String> desc = model.getDescription().parse(getReplacer()).orEmptyText().parseLines().stream().map(line -> "§7" + line)
							.collect(Collectors.toList());
					GUIItem item = new GUIItem(getId(), ItemUtils.createItem(model.editorIconType(),
							"§a" + model.getDisplayName().parse(getReplacer()).orElse(model.getId()), desc == null ? null : desc.isEmpty() ? null : desc),
							call -> {
								ModelSelectGUI.this.doCancel = null;
								deactivate(true);
								onSelect.accept(model);
							});

					callback.accept(CollectionUtils.asList(item), null, -1);
				}

			});
		});
	}

	@Override
	public void onClose(Player clicker) {
		cancel();
	}

	@Override
	public void onDeactivate() {
		cancel();
	}

	private void cancel() {
		if (doCancel != null) {
			Runnable doCancel = this.doCancel;
			this.doCancel = null; // in the cancel runnable might be something like "reopen another GUI" -> and that will trigger "onClose", that will
									// trigger cancel() again, ect ; so prevent that
			doCancel.run();
		}
	}

	// ----- static
	public static void open(Collection<ElementModel> models, Player player, Replacer replacer, Consumer<ElementModel> select, Runnable cancel) {
		new ModelSelectGUI(models, replacer, select, cancel).openFor(player, null);
	}

	public static void openQuests(Collection<Quest> quests, Player player, Replacer replacer, Consumer<Quest> select, Runnable cancel) {
		open(quests.stream().map(quest -> quest.getModel()).collect(Collectors.toList()), player, replacer, model -> {
			for (Quest quest : quests) {
				if (quest.getModel().equals(model)) {
					select.accept(quest);
					break;
				}
			}
		}, cancel);
	}

}
