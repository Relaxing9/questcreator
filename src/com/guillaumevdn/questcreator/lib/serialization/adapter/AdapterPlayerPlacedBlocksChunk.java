package com.guillaumevdn.questcreator.lib.serialization.adapter;

import com.guillaumevdn.gcore.lib.serialization.adapter.DataAdapter;
import com.guillaumevdn.gcore.lib.serialization.data.DataIO;
import com.guillaumevdn.questcreator.data.PlayerPlacedBlocksChunk;

/**
 * @author GuillaumeVDN
 */
public final class AdapterPlayerPlacedBlocksChunk extends DataAdapter<PlayerPlacedBlocksChunk> {

	public static final AdapterPlayerPlacedBlocksChunk INSTANCE = new AdapterPlayerPlacedBlocksChunk();

	private AdapterPlayerPlacedBlocksChunk() {
		super(PlayerPlacedBlocksChunk.class, 1);
	}

	@Override
	public void write(PlayerPlacedBlocksChunk data, DataIO writer) throws Throwable {
		data.writeJson(writer);
	}

	@Override
	public PlayerPlacedBlocksChunk read(int version, DataIO reader) throws Throwable {
		if (version == 1) {
			PlayerPlacedBlocksChunk data = new PlayerPlacedBlocksChunk();
			data.readJson(reader);
			return data;
		}
		throw new IllegalArgumentException("unknown adapter version " + version);
	}

}
