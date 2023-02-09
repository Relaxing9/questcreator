package com.guillaumevdn.questcreator.lib.activator.type;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.bukkit.Location;
import org.bukkit.entity.Entity;

import com.guillaumevdn.gcore.TextEditorGeneric;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.element.editor.SlotPlacement;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.location.position.type.single.PositionTypeClosestEntityRelativeSingle;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypePhysical;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivator;

/**
 * @author GuillaumeVDN
 */
public final class ActivatorTypeEntities extends ActivatorTypePhysical {

	public ActivatorTypeEntities(String id) {
		super(id, CommonMats.ZOMBIE_HEAD, false);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementActivator activator) {
		super.doFillTypeSpecificElements(activator);
		activator.addEntityTypeList("entity_types", Need.optional(), SlotPlacement.START_ROW, TextEditorGeneric.descriptionPositionTypeClosestEntityTypes);
		activator.addStringList("entity_names", Need.optional(), TextEditorGeneric.descriptionPositionTypeClosestEntityNames);
		activator.addDyeColorList("entity_colors", Need.optional(), TextEditorGeneric.descriptionPositionTypeClosestEntityColors);
	}

	// ----- get
	public List<Entity> getEntities(ElementActivator activator, Replacer replacer) {
		return PositionTypeClosestEntityRelativeSingle.findMatchingStream(activator, replacer).collect(Collectors.toList());
	}

	public boolean match(ElementActivator activator, Entity entity, Replacer replacer) {
		return PositionTypeClosestEntityRelativeSingle.matches(entity, activator, replacer);
	}

	@Override
	public Map<Object, Location> getKeyedLocations(ElementActivator activator, Replacer replacer) {
		return CollectionUtils.asMap(map -> getEntities(activator, replacer).forEach(entity -> map.put(entity.getUniqueId(), entity.getLocation())));
	}

}
