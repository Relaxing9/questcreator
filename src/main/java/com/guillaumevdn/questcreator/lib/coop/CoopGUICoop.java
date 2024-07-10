package com.guillaumevdn.questcreator.lib.coop;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsingError;
import com.guillaumevdn.gcore.lib.function.QuadriConsumer;
import com.guillaumevdn.gcore.lib.gui.element.ExtraElementGUIItemHolder;
import com.guillaumevdn.gcore.lib.gui.struct.ClickCall;
import com.guillaumevdn.gcore.lib.gui.struct.active.ActiveExtraElementGUI;
import com.guillaumevdn.gcore.lib.gui.struct.active.ItemHolder;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.questcreator.ConfigQC;

/**
 * @author GuillaumeVDN
 */
public class CoopGUICoop extends ActiveExtraElementGUI {

	private Coop coop;

	public CoopGUICoop(Coop coop) {
		super(ConfigQC.guiCoopCoop, coop, null, Option.DONT_UNREGISTER_ON_CLOSE);
		this.coop = coop;

		addItem(new ExtraElementGUIItemHolder(ConfigQC.guiCoopCoop.getItemLeave()) {

			@Override
			protected void build(ItemStack itemIcon, QuadriConsumer<ItemStack, Set<String>, Integer, Consumer<ClickCall>> callback) throws ParsingError {
				Set<String> placeholders = StringUtils.getPlaceholders(itemIcon);
				itemIcon = getReplacer().parse(itemIcon);

				callback.accept(itemIcon, placeholders, -1, call -> {
					CoopUtils.quitCoop(call.getClicker(), null);
				});
			}

		});
	}

	@Override
	protected List<ItemHolder> buildDynamic() {
		List<ItemHolder> more = new ArrayList<>();
		CoopGUILeader.addPlayersHolders(coop, this, more);
		return more;
	}

}
