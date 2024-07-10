package com.guillaumevdn.questcreator.integration.holographicdisplays.element;

import java.util.List;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.container.ContainerElement;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementStringList;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItem;
import com.guillaumevdn.gcore.lib.element.type.container.ElementItemMode;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.time.TimeUnit;
import com.guillaumevdn.gcore.lib.time.duration.ElementDuration;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.integration.holographicdisplays.IntegrationInstanceHolographicDisplays;

/**
 * @author GuillaumeVDN
 */
public class ElementHolographicDisplaysHologram extends ContainerElement {

	private ElementStringList lines = addStringList("lines", Need.required(), TextEditorQC.descriptionIntegrationHolographicDisplaysLines);
	private ElementItem item = addItem("item", Need.optional(), ElementItemMode.BUILDABLE, TextEditorQC.descriptionIntegrationHolographicDisplaysItem);
	private ElementDuration expiration;

	public ElementHolographicDisplaysHologram(Element parent, String id, Need need, boolean allowExpiration, Text editorDescription) {
		super(parent, id, need, editorDescription);
		this.expiration = !allowExpiration ? null
				: addDuration("expiration", Need.optional(), 10, TimeUnit.MINUTE, TextEditorQC.descriptionIntegrationHolographicDisplaysExpiration);
	}

	// ----- get
	public ElementStringList getLines() {
		return lines;
	}

	public ElementItem getItem() {
		return item;
	}

	public ElementDuration getExpiration() {
		return expiration;
	}

	// ----- create
	public void create(Location location, List<Player> players, Replacer replacer, Integer customExpirationTicks) {
		lines.directParseAndIfPresentDo(replacer, lines -> {
			ItemStack item = getItem().parse(replacer).orNull();
			Integer expirationTicks = customExpirationTicks != null ? customExpirationTicks
					: (getExpiration() == null ? null : getExpiration().parse(replacer).ifPresentMap(millis -> (int) (millis / 50L)).orNull());
			IntegrationInstanceHolographicDisplays integration = (IntegrationInstanceHolographicDisplays) QuestCreator.inst()
					.getIntegration("HolographicDisplays").getInstance();
			integration.setHologram("questcreator_" + UUID.randomUUID(), location, players, replacer != null ? replacer.parse(lines) : lines, item,
					expirationTicks);
		});
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.PAPER;
	}

	@Override
	public List<String> editorCurrentValue() {
		List<String> desc = lines.parseGeneric().orEmptyList();
		item.parseGeneric().ifPresentDo(item -> ItemUtils.describeSingleLine(item));
		return !desc.isEmpty() ? desc : null;
	}

}
