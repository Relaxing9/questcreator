package com.guillaumevdn.questcreator.lib.gui;

import java.util.Collection;
import java.util.Set;
import java.util.function.Consumer;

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
import com.guillaumevdn.questcreator.lib.pool.ElementPool;

/**
 * @author GuillaumeVDN
 */
public class PoolSelectGUI extends ActiveExtraElementGUI {

	private Runnable doCancel;

	public PoolSelectGUI(Collection<ElementPool> pools, Replacer replacer, Consumer<ElementPool> onSelect, Runnable doCancel) {
		super(ConfigQC.guiPoolSelect, replacer);
		this.doCancel = doCancel;

		pools.forEach(pool -> {
			addItem(new ExtraGUIItemHolder("pool_" + pool.getId()) {

				@Override
				protected void build(TriConsumer<Collection<? extends GUIItem>, Set<String>, Integer> callback) throws ParsingError {
					GUIItem item = new GUIItem("pool_" + pool.getId(),
							ItemUtils.createItem(pool.editorIconType(), "§a" + pool.getDisplayName().parse(getReplacer()).orNull(), null), call -> {
								PoolSelectGUI.this.doCancel = null;
								deactivate(true);
								onSelect.accept(pool);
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
	public static void open(Collection<ElementPool> models, Player player, Replacer replacer, Consumer<ElementPool> select, Runnable cancel) {
		new PoolSelectGUI(models, replacer, select, cancel).openFor(player, null);
	}

}
