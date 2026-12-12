package service;

import java.io.IOException;
import java.nio.file.Path;

/** A Thread subclass that writes a backup file while the menu stays responsive. */
public class BackupThread extends Thread {

    private final LibraryService service;
    private final FileManager files;
    private Path result;
    private String error;

    public BackupThread(LibraryService service, FileManager files) {
        super("BackupThread");
        this.service = service;
        this.files = files;
    }

    @Override
    public void run() {
        try {
            System.out.println("[Backup] Preparing...");
            Thread.sleep(600);
            System.out.println("[Backup] Writing the backup file...");
            result = files.backup(service.snapshot());
            Thread.sleep(600);
            System.out.println("[Backup] Completed.");
        } catch (IOException | InterruptedException e) {
            error = e.getMessage();
        }
    }

    public Path getResult() { return result; }
    public String getError() { return error; }
}
