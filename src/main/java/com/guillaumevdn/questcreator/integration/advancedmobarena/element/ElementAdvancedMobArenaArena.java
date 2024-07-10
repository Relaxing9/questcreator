package com.guillaumevdn.questcreator.integration.advancedmobarena.element;

import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.element.struct.Element;
import com.guillaumevdn.gcore.lib.element.struct.Need;
import com.guillaumevdn.gcore.lib.element.type.basic.ElementAbstractEnum;
import com.guillaumevdn.gcore.lib.plugin.PluginUtils;
import com.guillaumevdn.gcore.lib.string.Text;

import su.nightexpress.ama.AMA;
import su.nightexpress.ama.api.arena.IArena;

/**
 * @author GuillaumeVDN
 */
public class ElementAdvancedMobArenaArena extends ElementAbstractEnum<IArena> {

    public ElementAdvancedMobArenaArena(Element parent, String id, Need need, Text editorDescription) {
        super(IArena.class, false, parent, id, need, editorDescription);
    }

    @Override
    public List<IArena> getValues() {
        final AMA ama = PluginUtils.getPluginC("AdvancedMobArena");
        return CollectionUtils.asList(ama.getArenaManager().getArenas());
    }

    @Override
    public Mat editorIconType() {
        return CommonMats.DIAMOND_SWORD;
    }

}
