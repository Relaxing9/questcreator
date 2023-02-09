package com.guillaumevdn.questcreator.integration.citizens.activator;

import java.util.Map;

import org.bukkit.Location;

import com.guillaumevdn.gcore.integration.citizens.element.ElementCitizensNPCList;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.Version;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.editor.SlotPlacement;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.gcore.lib.wrapper.WrapperInteger;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.TextEditorQC;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypePhysical;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivator;

import net.citizensnpcs.api.npc.NPC;

/**
 * @author GuillaumeVDN
 */
public final class ActivatorTypeCitizensNPCs extends ActivatorTypePhysical {

	public ActivatorTypeCitizensNPCs(String id) {
		super(id, CommonMats.PLAYER_HEAD, Version.ATLEAST_1_14 /* otherwise throws an error "can't add trait asynchronously" sometimes */);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementActivator activator) {
		super.doFillTypeSpecificElements(activator);
		activator.add(new ElementCitizensNPCList(activator, "npcs", Need.required(), TextEditorQC.descriptionIntegrationCitizensNPCs), SlotPlacement.START_ROW);
	}

	// ----- get
	private RWWeakHashMap<ElementActivator, Pair<Long, Map<Object, Location>>> locationsCache = new RWWeakHashMap<>(10, 1f);

	@Override
	public Map<Object, Location> getKeyedLocations(ElementActivator activator, Replacer replacer) {
		Pair<Long, Map<Object, Location>> cache = locationsCache.get(activator);
		if (cache == null || System.currentTimeMillis() - cache.getA() > ConfigQC.activatorsLocationsCacheRefreshMillis) {
			ElementCitizensNPCList npcs = activator.getElementAs("npcs");
			WrapperInteger key = WrapperInteger.of(-1);
			Map<Object, Location> locs = CollectionUtils.asMap(map -> npcs
					.parse(replacer).orEmptyList().stream()
					.map(npc -> !npc.isSpawned() ? null : npc.getEntity().getLocation())
					.filter(loc -> loc != null)
					.forEach(location -> map.put(key.alter(1), location)));
			locationsCache.put(activator, cache = Pair.of(System.currentTimeMillis(), locs));
		}
		return cache.getB();
	}

	public boolean match(ElementActivator activator, NPC npc, Replacer replacer) {
		return activator.parseElementAsList("npcs", NPC.class, replacer).orEmptyList().stream().anyMatch(n -> n.getId() == npc.getId());
	}

}
