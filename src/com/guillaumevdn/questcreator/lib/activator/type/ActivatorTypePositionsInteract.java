package com.guillaumevdn.questcreator.lib.activator.type;

import java.util.Map;

import org.bukkit.Location;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.editor.SlotPlacement;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.list.ElementPositionList;
import com.guillaumevdn.gcore.lib.location.position.Position;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.gcore.lib.wrapper.WrapperInteger;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypePhysical;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivator;

/**
 * @author GuillaumeVDN
 */
public final class ActivatorTypePositionsInteract extends ActivatorTypePhysical {

	public ActivatorTypePositionsInteract(String id) {
		super(id, CommonMats.OAK_LOG, false);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementActivator activator) {
		super.doFillTypeSpecificElements(activator);
		activator.addPositionList("positions", Need.required(), SlotPlacement.START_ROW, TextEditorQC.descriptionActivatorPositionsInteract);	
	}

	// ----- get
	private RWWeakHashMap<ElementActivator, Pair<Long, Map<Object, Location>>> locationsCache = new RWWeakHashMap<>(10, 1f);

	@Override
	public Map<Object, Location> getKeyedLocations(ElementActivator activator, Replacer replacer) {
		ElementPositionList positions = activator.getElementAs("positions");
		Pair<Long, Map<Object, Location>> cache = locationsCache.get(activator);
		if (cache == null || System.currentTimeMillis() - cache.getA() > ConfigQC.activatorsLocationsCacheRefreshMillis) {
			WrapperInteger key = WrapperInteger.of(-1);
			Map<Object, Location> locs = CollectionUtils.asMap(map -> positions.parse(replacer).orEmptyList().forEach(position -> {
				Location location = position.findRandom();
				if (location != null) {
					map.put(key.alter(1), location);
				}
			}));
			locationsCache.put(activator, cache = Pair.of(System.currentTimeMillis(), locs));
		}
		return cache.getB();
	}

	public boolean match(ElementActivator activator, Location block, Replacer replacer) {
		return activator.parseElementAsList("positions", Position.class, replacer).orEmptyList().stream().anyMatch(position -> position.match(block));
	}

}
