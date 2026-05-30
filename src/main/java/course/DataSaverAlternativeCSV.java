package course;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class DataSaverAlternativeCSV implements DataSaver {
    private static final String FILE_NAME = "data.csv";
    private static final Object fileLock = new Object();
    private static final List<String> TABLE_ORDER = Arrays.asList("WEATHER", "NEWS", "CURRENCY");

    @Override
    public void saveData(Object data, ApiClass apiClass){
        if (data == null) return;

        String tableName = apiClass.getName();
        String header = "";
        List<String> rows = new ArrayList<>();

        if (apiClass.getResponseType() == CurrencyRates.class) {
            CurrencyRates rates = (CurrencyRates) data;
            if (rates.getRates() == null) return;
            String date = rates.getDate();
            if (date == null || date.equals("null")) {
                date = "N/A";
            }
            header = "date,base_currency,eur,gbp,jpy,cny";
            String row = String.format("\"%s\",USD,%.4f,%.4f,%.4f,%.4f",
                    date,
                    rates.getRates().getOrDefault("EUR", 0.0),
                    rates.getRates().getOrDefault("GBP", 0.0),
                    rates.getRates().getOrDefault("JPY", 0.0),
                    rates.getRates().getOrDefault("CNY", 0.0)
            );
            rows.add(row);
        } else if (apiClass.getResponseType() == WeatherData.class) {
            WeatherData weather = (WeatherData) data;
            WeatherData.WeatherCurrent current = weather.getCurrent();
            header = "tempC,condition,windKph,humidity,lastUpdated";
            String row = String.format("%.1f,\"%s\",%.1f,%d,\"%s\"",
                    current.getTempC(),
                    current.getCondition().getText(),
                    current.getWindKph(),
                    current.getHumidity(),
                    current.getLastUpdated()
            );
            rows.add(row);
        } else if (apiClass.getResponseType() == NewsResponse.class) {
            NewsResponse news = (NewsResponse) data;
            if (news.getArticles() == null || news.getArticles().isEmpty()) return;
            header = "publishedAt,title,author,source,url";
            for (NewsResponse.Article article : news.getArticles()) {
                String row = String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"",
                        article.getPublishedAt() != null ? article.getPublishedAt() : "N/A",
                        escape(article.getTitle()),
                        escape(article.getAuthor() != null ? article.getAuthor() : "N/A"),
                        escape(article.getSource() != null ? article.getSource().getName() : "N/A"),
                        article.getUrl() != null ? article.getUrl() : "N/A"
                );
                rows.add(row);
            }
        }
        updateCSV(tableName, header, rows);
    }

    private String escape(String s) {
        if (s == null) return "N/A";
        return s.replace("\"", "\"\"");
    }

    private void updateCSV(String tableName, String header, List<String> newRows) {
        synchronized (fileLock) {
            try {
                File file = new File(FILE_NAME);
                List<String> lines = new ArrayList<>();
                boolean isNewFile = !file.exists();

                if (!isNewFile) {
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            if (!line.trim().isEmpty()) {
                                lines.add(line);
                            }
                        }
                    }
                }

                Map<String, List<String>> allData = new LinkedHashMap<>();
                Map<String, String> allHeaders = new HashMap<>();
                String currentTable = null;
                String currentHeader = null;

                for (String line : lines) {
                    if (line.startsWith("Таблица: ")) {
                        currentTable = line.substring(9);
                        currentHeader = null;
                    } else if (currentTable != null && currentHeader == null) {
                        currentHeader = line;
                        allHeaders.put(currentTable, currentHeader);
                    } else if (currentTable != null && currentHeader != null) {
                        allData.computeIfAbsent(currentTable, k -> new ArrayList<>()).add(line);
                    }
                }

                if (!allHeaders.containsKey(tableName)) {
                    allHeaders.put(tableName, header);
                }
                allData.computeIfAbsent(tableName, k -> new ArrayList<>()).addAll(newRows);

                List<String> newLines = new ArrayList<>();
                for (String orderedTable : TABLE_ORDER) {
                    if (allData.containsKey(orderedTable)) {
                        if (!newLines.isEmpty()) {
                            newLines.add("");
                        }
                        newLines.add("Таблица: " + orderedTable);
                        newLines.add(allHeaders.get(orderedTable));
                        newLines.addAll(allData.get(orderedTable));
                    }
                }

                try (OutputStreamWriter osw = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
                     PrintWriter writer = new PrintWriter(osw)) {
                    if (isNewFile) {
                        writer.write('\uFEFF');
                    }

                    for (String line : newLines) {
                        writer.println(line);
                    }
                }
            } catch (IOException e) {
                System.err.println("CSV update error: " + e.getMessage());
            }
        }
    }
}