package com.guillaumevdn.questcreator.integration.legacy_npc.activator;

import java.util.List;
import java.util.Map;

import org.bukkit.Location;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.element.editor.SlotPlacement;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.legacy_npc.NPC;
import com.guillaumevdn.gcore.lib.legacy_npc.NPCManager;
import com.guillaumevdn.gcore.lib.string.TextElement;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.gcore.lib.wrapper.WrapperInteger;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypePhysical;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivator;

/**
 * @author GuillaumeVDN
 */
public final class ActivatorTypeLegacyNPCs extends ActivatorTypePhysical {

	public ActivatorTypeLegacyNPCs(String id) {
		super(id, CommonMats.PLAYER_HEAD, false);
	}

	// ----- elements
	@Override
	protected void doFillTypeSpecificElements(ElementActivator activator) {
		super.doFillTypeSpecificElements(activator);
		activator.addIntegerList("npcs", Need.required(), 1, SlotPlacement.START_ROW, new TextElement(CollectionUtils.asList("§7The NPCs ids")));
	}

	// ----- get
	private RWWeakHashMap<ElementActivator, Pair<Long, Map<Object, Location>>> locationsCache = new RWWeakHashMap<>(10, 1f);

	@Override
	public Map<Object, Location> getKeyedLocations(ElementActivator activator, Replacer replacer) {
		List<Integer> ids = activator.directParseOrNull("npcs", replacer);
		if (ids == null) {
			return null;
		}
		Pair<Long, Map<Object, Location>> cache = locationsCache.get(activator);
		if (cache == null || System.currentTimeMillis() - cache.getA() > ConfigQC.activatorsLocationsCacheRefreshMillis) {
			WrapperInteger key = WrapperInteger.of(-1);
			Map<Object, Location> locs = CollectionUtils.asMap(map -> ids.stream()
					.map(id -> NPCManager.inst().getNpc(replacer.getReplacerData().getPlayer(), id))
					.filter(npc -> npc != null)
					.map(npc -> !npc.isSpawned() ? null : npc.getLocation())
					.filter(loc -> loc != null)
					.forEach(location -> map.put(key.alter(1), location))
					);
			locationsCache.put(activator, cache = Pair.of(System.currentTimeMillis(), locs));
		}
		return cache.getB();
	}

	public boolean match(ElementActivator activator, NPC npc, Replacer replacer) {
		return activator.parseElementAsList("npcs", Integer.class, replacer).orEmptyList().stream().anyMatch(n -> n == npc.getId());
	}

}
