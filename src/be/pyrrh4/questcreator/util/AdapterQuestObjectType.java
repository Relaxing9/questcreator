package be.pyrrh4.questcreator.util;

import java.io.IOException;

import be.pyrrh4.pyrcore.libs.com.google.gson.TypeAdapter;
import be.pyrrh4.pyrcore.libs.com.google.gson.stream.JsonReader;
import be.pyrrh4.pyrcore.libs.com.google.gson.stream.JsonToken;
import be.pyrrh4.pyrcore.libs.com.google.gson.stream.JsonWriter;
import be.pyrrh4.questcreator.module.object.QObjectType;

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
