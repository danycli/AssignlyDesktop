package com.assignly.service;

import me.friwi.jcefmaven.CefAppBuilder;
import me.friwi.jcefmaven.CefInitializationException;
import me.friwi.jcefmaven.UnsupportedPlatformException;
import me.friwi.jcefmaven.impl.progress.ConsoleProgressHandler;
import org.cef.CefApp;

import java.io.File;
import java.io.IOException;

public class JcefService {

    private static CefApp cefAppInstance = null;
    private static boolean isInitializing = false;

    /**
     * Initializes JCEF. If binaries are missing, jcefmaven will download them automatically.
     * This blocks the calling thread, so it should be called on a background thread if UI needs to stay responsive.
     */
    public static synchronized void initialize(String installDir) throws UnsupportedPlatformException, CefInitializationException, IOException, InterruptedException {
        if (cefAppInstance != null) {
            return;
        }
        if (isInitializing) {
            return;
        }
        isInitializing = true;

        try {
            // Fix for "Unable to determine GraphicsConfiguration" JOGL crashes on some Windows machines
            System.setProperty("jogl.disable.openglcore", "true");
            System.setProperty("sun.java2d.opengl", "false");

            CefAppBuilder builder = new CefAppBuilder();
            
            // Set the directory where native files will be extracted
            File dir = new File(installDir, "jcef-bundle");
            builder.setInstallDir(dir);
            
            // Add progress reporting for the download phase
            builder.setProgressHandler(new ConsoleProgressHandler());
            
            // Configure settings (Windowed Rendering bypasses JOGL completely)
            builder.getCefSettings().windowless_rendering_enabled = false;
            builder.getCefSettings().user_agent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/146.0.0.0 Safari/537.36";
            
            // Force Software Rendering in Chromium to avoid JOGL hardware crashes
            builder.addJcefArgs("--disable-gpu", "--disable-gpu-compositing");

            // Prevent Java argfile bugs in VS Code by forcing the native jcef_helper.exe
            String helperName = System.getProperty("os.name").toLowerCase().contains("win") ? "jcef_helper.exe" : "jcef_helper";
            File helper = new File(dir, "bin/lib/win64/" + helperName); // jcefmaven structure varies, let's just use the root dir as fallback
            builder.getCefSettings().browser_subprocess_path = new File(dir, helperName).getAbsolutePath();

            // Build the CefApp instance (thread-safe, handles download and extraction)
            cefAppInstance = builder.build();
        } finally {
            isInitializing = false;
        }
    }

    public static CefApp getApp() {
        return cefAppInstance;
    }

    /**
     * MUST be called during application shutdown to avoid jcef_helper zombie processes.
     */
    public static void dispose() {
        if (cefAppInstance != null) {
            cefAppInstance.dispose();
            cefAppInstance = null;
        }
    }
}
