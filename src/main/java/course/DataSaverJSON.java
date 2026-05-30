package course;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.io.*;

public class DataSaverJSON implements DataSaver {
    private final String outputFile;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public DataSaverJSON() {
        this("output.json");
    }

    public DataSaverJSON(String fileName) {
        this.outputFile = fileName;
        try {
            File file = new File(outputFile);
            if (!file.exists()) {
                try (Writer writer = new FileWriter(outputFile)) {
                    writer.write("[]");
                }
            }
        } catch (IOException e) {
            System.err.println("JSON file creation error: " + e.getMessage());
        }
    }

    @Override
    public synchronized void saveData(Object data, ApiClass apiClass){
        JsonArray jsonArray = new JsonArray();
        File file = new File(outputFile);

        if (file.exists()) {
            try (Reader reader = new FileReader(file)) {
                jsonArray = JsonParser.parseReader(reader).getAsJsonArray();
            } catch (Exception e) {
                System.err.println("Error parsing existing JSON: " + e.getMessage());
                jsonArray = new JsonArray();
            }
        }

        JsonElement newData = gson.toJsonTree(data);
        jsonArray.add(newData);

        try (Writer writer = new FileWriter(outputFile)) {
            gson.toJson(jsonArray, writer);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}