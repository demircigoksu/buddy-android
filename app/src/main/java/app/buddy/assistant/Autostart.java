package app.buddy.assistant;

import android.content.Context;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * The user's own start-up script in Buddy's Linux (/root/.buddy/autostart.sh): runs whenever Buddy's service starts, so
 * also after an update of Buddy or a restart of the phone. For what has to stay up without a terminal open, such as an
 * SSH tunnel to the user's own server. Without the file nothing happens; it is never written by Buddy. When the script
 * ends it is run again, at most once a minute, for as long as the file is there.
 */
final class Autostart {
    private static final String SCRIPT = "root/.buddy/autostart.sh";
    private static final long PAUSE_MS = 60_000;
    private static boolean running;

    private Autostart() {
    }

    private static boolean wanted(Context app) {
        return Linux.installed(app) && new File(Linux.root(app), SCRIPT).isFile();
    }

    static void ensure(Context c) {
        Context app = c.getApplicationContext();
        synchronized (Autostart.class) {
            if (running || !wanted(app)) return;
            running = true;
        }
        Thread t = new Thread(() -> run(app), "autostart");
        t.setDaemon(true);
        t.start();
    }

    private static void run(Context app) {
        try {
            while (wanted(app)) {
                try {
                    Process p = Linux.builder(app, "/bin/sh", "/" + SCRIPT).start();
                    p.getOutputStream().close();
                    byte[] buf = new byte[4096];
                    try (InputStream in = p.getInputStream()) { // (read, or a script that prints would stop at a full pipe)
                        while (in.read(buf) >= 0) ;
                    }
                    p.waitFor();
                } catch (IOException ignored) {
                    // couldn't start: again after the pause
                }
                Thread.sleep(PAUSE_MS);
            }
        } catch (InterruptedException ignored) {
            // the process is ending
        } finally {
            synchronized (Autostart.class) {
                running = false;
            }
        }
    }
}
