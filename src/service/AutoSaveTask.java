package service;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Background task (Runnable) that saves changed data every few seconds. */
public class AutoSaveTask implements Runnable {

    private final LibraryService service;
    private final FileManager files;
    private final int seconds;
    private volatile boolean running = true;

    public AutoSaveTask(LibraryService service, FileManager files, int seconds) {
        this.service = service;
        this.files = files;
        this.seconds = seconds;
    }

    public void stop() { running = false; }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(seconds * 1000L);
            } catch (InterruptedException e) {
                return;
            }
            if (running && service.isModified()) {
                try {
                    files.save(service.snapshot());
                    service.markSaved();
                    System.out.println("\n[Auto-Save] " + service.count() + " record(s) saved at "
                            + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
                } catch (IOException e) {
                    System.out.println("\n[Auto-Save] Failed: " + e.getMessage());
                }
            }
        }
    }
}
