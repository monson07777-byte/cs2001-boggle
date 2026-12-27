package engine;

import java.util.function.IntConsumer;
import javax.swing.Timer;

public final class RoundTimerController {
    private final IntConsumer onTick;
    private final Runnable onFinished;
    private final Timer timer;

    private int remainingSeconds;
    private boolean paused;

    public RoundTimerController(IntConsumer onTick, Runnable onFinished) {
        this.onTick = onTick;
        this.onFinished = onFinished;
        this.timer = new Timer(1000, e -> handleTick());
    }

    public void start(int seconds) {
        this.remainingSeconds = Math.max(0, seconds);
        this.paused = false;
        timer.stop();
        if (onTick != null) {
            onTick.accept(remainingSeconds);
        }
        if (remainingSeconds > 0) {
            timer.start();
        } else if (onFinished != null) {
            onFinished.run();
        }
    }

    public void pause() {
        if (!timer.isRunning() && remainingSeconds <= 0) {
            return;
        }
        paused = true;
        timer.stop();
    }

    public void resume() {
        if (!paused || remainingSeconds <= 0) {
            return;
        }
        paused = false;
        if (!timer.isRunning()) {
            timer.start();
        }
    }

    public void stop() {
        paused = false;
        timer.stop();
    }

    public boolean isPaused() {
        return paused;
    }

    public int getRemainingSeconds() {
        return remainingSeconds;
    }

    private void handleTick() {
        if (paused) {
            return;
        }
        remainingSeconds = Math.max(0, remainingSeconds - 1);
        if (onTick != null) {
            onTick.accept(remainingSeconds);
        }
        if (remainingSeconds == 0) {
            timer.stop();
            if (onFinished != null) {
                onFinished.run();
            }
        }
    }
}