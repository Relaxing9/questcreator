package com.guillaumevdn.questcreator.lib.activator.element;

import java.util.Map;

import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParseableMapElement;
import com.guillaumevdn.gcore.lib.element.struct.parsing.ParsedCache;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementParticleScript;
import com.guillaumevdn.gcore.lib.element.type.map.ElementAbstractEnumMap;
import com.guillaumevdn.gcore.lib.particlescript.ParticleScript;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.quest.QuestStatus;

/**
 * @author GuillaumeVDN
 */
public class ElementQuestStatusParticleScriptCollection extends ElementAbstractEnumMap<QuestStatus, ElementParticleScript>
		implements ParseableMapElement<QuestStatus, ParticleScript, ElementParticleScript> {

	public ElementQuestStatusParticleScriptCollection(Element parent, String id, Need need, Text editorDescription) {
		super(QuestStatus.class, parent, id, need, editorDescription, CollectionUtils.asList(QuestStatus.values()));
	}

	// ----- add
	@Override
	public ElementParticleScript createElement(String elementId) {
		return new ElementParticleScript(this, elementId,
				Need.optional(
						ConfigQC.defaultActivatorParticleScript == null ? null : ConfigGCore.particleScripts.get(ConfigQC.defaultActivatorParticleScript)),
				null);
	}

	// ----- parsing
	private ParsedCache<Map<QuestStatus, ParticleScript>> cache = new ParsedCache<>();

	@Override
	public ParsedCache<Map<QuestStatus, ParticleScript>> getCache() {
		return hasParseableLocations() ? null : cache;
	}

	@Override
	public final void resetCache() {
		cache.clear();
	}

	// ----- editor
	@Override
	public Mat editorIconType() {
		return CommonMats.NETHER_STAR;
	}

}
