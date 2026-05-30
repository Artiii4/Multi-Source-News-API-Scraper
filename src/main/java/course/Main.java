package course;

import course.api.ApiResource;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        if (args.length < 4) {
            System.err.println("Necessary parameters: <threads> <timeout_seconds> <format> <api1> [api2] ...");
            System.err.println("APIs: CURRENCY NEWS WEATHER");
            System.exit(1);
        }
        try {
            int threadCount = Integer.parseInt(args[0]);
            long timeout = Long.parseLong(args[1]);
            Format format = Format.valueOf(args[2].toUpperCase());
            DataSaver dataSaver = format == Format.JSON ? new DataSaverJSON() : new DataSaverAlternativeCSV();

            List<ApiResource> apiResources = new ArrayList<>();
            for (int i = 3; i < args.length; i++) {
                apiResources.add(ApiClass.valueOf(args[i].toUpperCase()).getApiResource());
            }

            ApiFetcher fetcher = new ApiFetcher(threadCount, timeout, apiResources, dataSaver);
            fetcher.startFetching();

        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}