package be.guillaumevdn.questcreator.util;

import java.io.IOException;

import be.guillaumevdn.questcreator.module.object.QObjectType;
import be.guillaumevdn.gcore.libs.com.google.gson.TypeAdapter;
import be.guillaumevdn.gcore.libs.com.google.gson.stream.JsonReader;
import be.guillaumevdn.gcore.libs.com.google.gson.stream.JsonToken;
import be.guillaumevdn.gcore.libs.com.google.gson.stream.JsonWriter;

public class AdapterQuestObjectType extends TypeAdapter<QObjectType> {

	@Override
	public QObjectType read(JsonReader reader) throws IOException {
		if (reader.peek() == JsonToken.NULL) {
			reader.nextNull();
			return null;
		}
		return QObjectType.valueOf(reader.nextString());
	}

	@Override
	public void write(JsonWriter writer, QObjectType type) throws IOException {
		if (type == null) {
			writer.nullValue();
			return;
		}
		writer.value(type.toString());
	}

}
