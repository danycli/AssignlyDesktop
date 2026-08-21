package com.assignly.analytics;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class EventQueueManager {
    private static final String DIR_NAME = ".assignly";
    private static final String FILE_NAME = "analytics_queue.json";
    
    private final Path queueFilePath;
    private final Gson gson;
    private Queue<AnalyticsEvent> queue;

    public EventQueueManager() {
        this.gson = new Gson();
        String userHome = System.getProperty("user.home");
        this.queueFilePath = Paths.get(userHome, DIR_NAME, FILE_NAME);
        this.queue = new LinkedList<>();
        loadQueue();
    }

    private void loadQueue() {
        if (!Files.exists(queueFilePath)) {
            return;
        }

        try (Reader reader = new FileReader(queueFilePath.toFile())) {
            Type listType = new TypeToken<ArrayList<AnalyticsEvent>>(){}.getType();
            List<AnalyticsEvent> loadedEvents = gson.fromJson(reader, listType);
            if (loadedEvents != null) {
                queue.addAll(loadedEvents);
            }
        } catch (IOException e) {
            e.printStackTrace();
            // If we fail to load, we start with an empty queue
        }
    }

    private synchronized void saveQueue() {
        try {
            if (!Files.exists(queueFilePath.getParent())) {
                Files.createDirectories(queueFilePath.getParent());
            }
            try (Writer writer = new FileWriter(queueFilePath.toFile())) {
                gson.toJson(new ArrayList<>(queue), writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public synchronized void enqueue(AnalyticsEvent event) {
        queue.add(event);
        saveQueue();
    }

    public synchronized AnalyticsEvent peek() {
        return queue.peek();
    }

    public synchronized void remove(AnalyticsEvent event) {
        queue.removeIf(e -> e.getEventId().equals(event.getEventId()));
        saveQueue();
    }

    public synchronized boolean isEmpty() {
        return queue.isEmpty();
    }
    
    public synchronized List<AnalyticsEvent> getAllEvents() {
        return new ArrayList<>(queue);
    }
}
