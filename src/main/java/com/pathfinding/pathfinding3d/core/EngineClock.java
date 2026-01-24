package com.pathfinding.pathfinding3d.core;
import javax.swing.Timer;
import java.util.ArrayList;
import java.util.List;

public class EngineClock {


    private Timer timer;
    private boolean running = false;
    private int tickMs = 200;

    private final List<EngineTickListener> listeners = new ArrayList<>();

    public EngineClock() {
    }

    public EngineClock(int tickMs) {
        this.tickMs = tickMs;
    }

    public void start() {
        if (running) return;

        running = true;
        timer = new Timer(tickMs, e -> tick());
        timer.start();
    }

    public void stop() {
        if (!running) return;

        running = false;
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    public void stepOnce() {
        tick();
    }

    public boolean isRunning() {
        return running;
    }

    public void registerListener(EngineTickListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void unregisterListener(EngineTickListener listener) {
        listeners.remove(listener);
    }

    private void tick() {
        for (EngineTickListener listener : listeners) {
            listener.onTick();
        }
    }
}
