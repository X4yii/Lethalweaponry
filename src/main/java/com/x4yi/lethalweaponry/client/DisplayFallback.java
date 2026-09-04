package com.x4yi.lethalweaponry.client;

import org.lwjgl.LWJGLException;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;

public class DisplayFallback {
    static {
        if (Boolean.getBoolean("lethalweaponry.display.fallback")) {
            try {
                Display.create();
            } catch (LWJGLException e) {
                if (e.getMessage() != null && e.getMessage().contains("No modes available") || e.getCause() instanceof ArrayIndexOutOfBoundsException) {
                    System.err.println("[DisplayFallback] LWJGL failed to get modes, forcing 800x600...");
                } else {
                    System.err.println("[DisplayFallback] LWJGL failed to get modes, forcing 800x600... Error: " + e);
                }
                try {
                    Display.setDisplayMode(new DisplayMode(800, 600));
                    Display.create();
                } catch (LWJGLException ex) {
                    ex.printStackTrace();
                }
            } catch (Exception e) {
                if (e instanceof ArrayIndexOutOfBoundsException || e.getCause() instanceof ArrayIndexOutOfBoundsException) {
                    System.err.println("[DisplayFallback] Array bounds exception during Display init, forcing 800x600...");
                    try {
                        Display.setDisplayMode(new DisplayMode(800, 600));
                        Display.create();
                    } catch (LWJGLException ex) {
                        ex.printStackTrace();
                    }
                }
            }
        }
    }
}
