package com.assignly.analytics;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import okhttp3.*;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.prefs.Preferences;

public class AnalyticsManager {

    private static AnalyticsManager instance;

    // Prefs keys
    private static final String PREF_INSTALL_ID = "installation_id";
    private static final String PREF_FIRST_INSTALL_TIME = "first_install_time";
    private static final String PREF_IS_REGISTERED = "is_registered";

    // API Config
    private static final String BASE_URL = "https://assignly.site"; // Adjust to backend URL
    public static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final Preferences prefs;
    private final EventQueueManager queueManager;
    private final OkHttpClient httpClient;
    private final ScheduledExecutorService executorService;
    private final Gson gson;

    private String installationId;
    private long firstInstallTime;
    private boolean isRegistered;

    private AnalyticsManager() {
        prefs = Preferences.userNodeForPackage(AnalyticsManager.class);
        queueManager = new EventQueueManager();
        httpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build();
        executorService = Executors.newScheduledThreadPool(1);
        gson = new Gson();

        initPrefs();
    }

    public static synchronized AnalyticsManager getInstance() {
        if (instance == null) {
            instance = new AnalyticsManager();
        }
        return instance;
    }

    private void initPrefs() {
        installationId = prefs.get(PREF_INSTALL_ID, null);
        firstInstallTime = prefs.getLong(PREF_FIRST_INSTALL_TIME, 0);
        isRegistered = prefs.getBoolean(PREF_IS_REGISTERED, false);

        if (installationId == null) {
            installationId = UUID.randomUUID().toString();
            firstInstallTime = System.currentTimeMillis();
            isRegistered = false;

            prefs.put(PREF_INSTALL_ID, installationId);
            prefs.putLong(PREF_FIRST_INSTALL_TIME, firstInstallTime);
            prefs.putBoolean(PREF_IS_REGISTERED, isRegistered);
        }
    }

    public void start() {
        // Enqueue INSTALL event if not registered
        if (!isRegistered) {
            enqueueInstallEvent();
        }

        // Boot heartbeat
        enqueueHeartbeatEvent();

        // Recurring 24-hour heartbeat
        executorService.scheduleAtFixedRate(this::enqueueHeartbeatEvent, 24, 24, TimeUnit.HOURS);

        // Queue flusher (retries every 1 minute)
        executorService.scheduleWithFixedDelay(this::flushQueue, 0, 1, TimeUnit.MINUTES);
    }

    private void enqueueInstallEvent() {
        JsonObject payload = new JsonObject();
        payload.addProperty("installationId", installationId);
        payload.addProperty("platform", "desktop");
        payload.addProperty("version", "1.1.0"); // Update with actual version
        payload.addProperty("firstInstallTime", firstInstallTime);

        AnalyticsEvent event = new AnalyticsEvent(AnalyticsEvent.EventType.INSTALL, payload.toString());
        queueManager.enqueue(event);
    }

    private void enqueueHeartbeatEvent() {
        JsonObject payload = new JsonObject();
        payload.addProperty("installationId", installationId);

        AnalyticsEvent event = new AnalyticsEvent(AnalyticsEvent.EventType.HEARTBEAT, payload.toString());
        queueManager.enqueue(event);
    }

    private synchronized void flushQueue() {
        if (queueManager.isEmpty()) {
            return;
        }

        // We process elements one by one. If one fails (e.g., no internet), we stop flushing
        for (AnalyticsEvent event : queueManager.getAllEvents()) {
            boolean success = sendEvent(event);
            if (success) {
                queueManager.remove(event);

                if (event.getType() == AnalyticsEvent.EventType.INSTALL) {
                    markRegistered();
                }
            } else {
                // If a network request fails, we break out and try again on the next schedule
                break;
            }
        }
    }

    private boolean sendEvent(AnalyticsEvent event) {
        String endpoint = event.getType() == AnalyticsEvent.EventType.INSTALL ? "/api/install" : "/api/heartbeat";
        String url = BASE_URL + endpoint;

        RequestBody body = RequestBody.create(event.getPayload(), JSON);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            // Treat 200-299 as success
            return response.isSuccessful();
        } catch (IOException e) {
            // ConnectException, UnknownHostException, etc.
            System.err.println("Analytics failed to send event: " + e.getMessage());
            return false;
        }
    }

    private void markRegistered() {
        isRegistered = true;
        prefs.putBoolean(PREF_IS_REGISTERED, true);
    }
    
    // For clean shutdown
    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(2, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
