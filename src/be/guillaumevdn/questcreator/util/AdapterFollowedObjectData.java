package be.guillaumevdn.questcreator.util;

import java.io.IOException;

import be.guillaumevdn.gcore.libs.com.google.gson.TypeAdapter;
import be.guillaumevdn.gcore.libs.com.google.gson.stream.JsonReader;
import be.guillaumevdn.gcore.libs.com.google.gson.stream.JsonToken;
import be.guillaumevdn.gcore.libs.com.google.gson.stream.JsonWriter;

public class AdapterFollowedObjectData extends TypeAdapter<FollowedObjectData> {

	@Override
	public FollowedObjectData read(JsonReader reader) throws IOException {
		if (reader.peek() == JsonToken.NULL) {
			reader.nextNull();
			return null;
		}
		String[] raw = reader.nextString().split(",");
		return new FollowedObjectData(raw[0], raw[1], raw[2].equals("null") ? null : raw[2], Long.parseLong(raw[3]));
	}

	@Override
	public void write(JsonWriter writer, FollowedObjectData object) throws IOException {
		if (object == null) {
			writer.nullValue();
			return;
		}
		writer.value(object.getBranchId() + "," + object.getObjectId() + "," + String.valueOf(object.getAdditionalValue()) + "," + String.valueOf(object.getWhen()));
	}

}
