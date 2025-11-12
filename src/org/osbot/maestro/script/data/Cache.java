package org.osbot.maestro.script.data;

import org.osbot.maestro.script.slayer.utils.SlayerContainer;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class Cache {

    private final String path;

    public Cache(String path) {
        this.path = path;
        if (!validate()) {
            rebuild();
        } else {
            loadSlayerDataLocal();
        }
    }

    public String getPath() {
        return path;
    }

    public SlayerSettings getSettings() {
        File settingsFile = new File(path, Config.SLAYER_SETTINGS_FILE_NAME);
        if (settingsFile.exists()) {
            try (FileInputStream inputStream = new FileInputStream(settingsFile);
                 ObjectInputStream objectInputStream = new ObjectInputStream(inputStream)) {
                return (SlayerSettings) objectInputStream.readObject();
            } catch (FileNotFoundException e) {
                System.out.println("Settings file not found: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("Error reading settings: " + e.getMessage());
            } catch (ClassNotFoundException e) {
                System.out.println("Error loading settings: " + e.getMessage());
            }
        }
        return new SlayerSettings();
    }

    public void rebuild() {
        // Create directory if it doesn't exist
        File dir = new File(path);
        if (!dir.exists()) {
            if (dir.mkdirs()) {
                System.out.println("Created directory: " + path);
            }
        }

        downloadSlayerData();
        loadSlayerDataLocal();
    }

    private boolean validate() {
        File dir = new File(path);
        return dir.exists() && dir.isDirectory();
    }

    private void downloadSlayerData() {
        // Create comprehensive slayer data file with multiple masters and monsters
        File slayerDataFile = new File(path, Config.SLAYER_DATA_FILE_NAME);
        if (!slayerDataFile.exists()) {
            try (FileWriter writer = new FileWriter(slayerDataFile)) {
                writer.write(getDefaultSlayerData());
                System.out.println("Created comprehensive slayer data file");
            } catch (IOException e) {
                System.out.println("Error creating slayer data file: " + e.getMessage());
            }
        }
    }

    private String getDefaultSlayerData() {
        return "{\n" +
                "  \"masters\": [\n" +
                "    {\n" +
                "      \"name\": \"Vannaka\",\n" +
                "      \"slayerLevel\": 1,\n" +
                "      \"combatLevel\": 1,\n" +
                "      \"area\": {\n" +
                "        \"sw_position\": {\"x\": 3142, \"y\": 3509, \"z\": 0},\n" +
                "        \"ne_position\": {\"x\": 3145, \"y\": 3513, \"z\": 0}\n" +
                "      }\n" +
                "    },\n" +
                "    {\n" +
                "      \"name\": \"Mazchna\",\n" +
                "      \"slayerLevel\": 20,\n" +
                "      \"combatLevel\": 1,\n" +
                "      \"area\": {\n" +
                "        \"sw_position\": {\"x\": 3510, \"y\": 3475, \"z\": 0},\n" +
                "        \"ne_position\": {\"x\": 3515, \"y\": 3480, \"z\": 0}\n" +
                "      }\n" +
                "    },\n" +
                "    {\n" +
                "      \"name\": \"Chaeldar\",\n" +
                "      \"slayerLevel\": 70,\n" +
                "      \"combatLevel\": 1,\n" +
                "      \"area\": {\n" +
                "        \"sw_position\": {\"x\": 2440, \"y\": 4430, \"z\": 0},\n" +
                "        \"ne_position\": {\"x\": 2445, \"y\": 4435, \"z\": 0}\n" +
                "      }\n" +
                "    }\n" +
                "  ],\n" +
                "  \"tasks\": [\n" +
                "    {\n" +
                "      \"name\": \"Hill Giant\",\n" +
                "      \"monsters\": [\n" +
                "        {\n" +
                "          \"name\": \"Hill Giant\",\n" +
                "          \"combatLevel\": 28,\n" +
                "          \"wildernessLevel\": 0,\n" +
                "          \"npcCount\": 15,\n" +
                "          \"id\": 2098,\n" +
                "          \"poisonous\": false,\n" +
                "          \"cantMelee\": false,\n" +
                "          \"multicombat\": false,\n" +
                "          \"area\": {\n" +
                "            \"sw_position\": {\"x\": 3113, \"y\": 9834, \"z\": 0},\n" +
                "            \"ne_position\": {\"x\": 3124, \"y\": 9853, \"z\": 0}\n" +
                "          }\n" +
                "        }\n" +
                "      ],\n" +
                "      \"required_inventory_items\": [],\n" +
                "      \"required_worn_items\": []\n" +
                "    },\n" +
                "    {\n" +
                "      \"name\": \"Moss Giant\",\n" +
                "      \"monsters\": [\n" +
                "        {\n" +
                "          \"name\": \"Moss Giant\",\n" +
                "          \"combatLevel\": 42,\n" +
                "          \"wildernessLevel\": 0,\n" +
                "          \"npcCount\": 12,\n" +
                "          \"id\": 2091,\n" +
                "          \"poisonous\": false,\n" +
                "          \"cantMelee\": false,\n" +
                "          \"multicombat\": false,\n" +
                "          \"area\": {\n" +
                "            \"sw_position\": {\"x\": 3153, \"y\": 9889, \"z\": 0},\n" +
                "            \"ne_position\": {\"x\": 3167, \"y\": 9905, \"z\": 0}\n" +
                "          }\n" +
                "        }\n" +
                "      ],\n" +
                "      \"required_inventory_items\": [],\n" +
                "      \"required_worn_items\": []\n" +
                "    },\n" +
                "    {\n" +
                "      \"name\": \"Crawling Hand\",\n" +
                "      \"monsters\": [\n" +
                "        {\n" +
                "          \"name\": \"Crawling Hand\",\n" +
                "          \"combatLevel\": 8,\n" +
                "          \"wildernessLevel\": 0,\n" +
                "          \"npcCount\": 20,\n" +
                "          \"id\": 1648,\n" +
                "          \"poisonous\": false,\n" +
                "          \"cantMelee\": false,\n" +
                "          \"multicombat\": false,\n" +
                "          \"area\": {\n" +
                "            \"sw_position\": {\"x\": 3415, \"y\": 3540, \"z\": 0},\n" +
                "            \"ne_position\": {\"x\": 3430, \"y\": 3555, \"z\": 0}\n" +
                "          }\n" +
                "        }\n" +
                "      ],\n" +
                "      \"required_inventory_items\": [],\n" +
                "      \"required_worn_items\": []\n" +
                "    }\n" +
                "  ]\n" +
                "}";
    }

    private void loadSlayerDataLocal() {
        Map<String, Object> slayerData = new HashMap<>();
        File slayerDataFile = new File(path, Config.SLAYER_DATA_FILE_NAME);

        if (slayerDataFile.exists()) {
            try (FileReader reader = new FileReader(slayerDataFile)) {
                slayerData = SimpleJsonParser.parse(reader);
                System.out.println("Loaded slayer data from: " + slayerDataFile.getPath());
            } catch (FileNotFoundException e) {
                System.out.println("Slayer data file not found: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("Error reading slayer data: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Error parsing slayer data: " + e.getMessage());
            }
        } else {
            System.out.println("No slayer data file found");
        }

        RuntimeVariables.slayerContainer = SlayerContainer.wrap(slayerData);
    }

    // Simple JSON parser implementation
    private static class SimpleJsonParser {
        public static Map<String, Object> parse(Reader reader) throws IOException {
            Map<String, Object> result = new HashMap<>();

            BufferedReader bufferedReader = new BufferedReader(reader);
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                content.append(line);
            }

            String jsonString = content.toString().trim();

            if (jsonString.startsWith("{") && jsonString.endsWith("}")) {
                jsonString = jsonString.substring(1, jsonString.length() - 1).trim();

                if (!jsonString.isEmpty()) {
                    String[] pairs = jsonString.split(",");
                    for (String pair : pairs) {
                        String[] keyValue = pair.split(":", 2);
                        if (keyValue.length == 2) {
                            String key = keyValue[0].trim().replace("\"", "");
                            String value = keyValue[1].trim().replace("\"", "");

                            if (value.equals("true") || value.equals("false")) {
                                result.put(key, Boolean.parseBoolean(value));
                            } else if (value.matches("-?\\d+")) {
                                result.put(key, Integer.parseInt(value));
                            } else {
                                result.put(key, value);
                            }
                        }
                    }
                }
            }

            return result;
        }
    }
}