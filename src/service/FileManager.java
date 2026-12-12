package service;

import model.LibraryItem;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** File handling: load/save the data file and create timestamped backups. */
public class FileManager {

    private final Path dataFile;
    private final Path backupDir;

    public FileManager(String dataFile, String backupDir) {
        this.dataFile = Paths.get(dataFile);
        this.backupDir = Paths.get(backupDir);
    }

    public List<LibraryItem> load() {
        List<LibraryItem> list = new ArrayList<>();
        if (!Files.exists(dataFile)) {
            System.out.println("[File] Data file not found. Starting with an empty library.");
            return list;
        }
        try (BufferedReader br = Files.newBufferedReader(dataFile, StandardCharsets.UTF_8)) {
            String line;
            int lineNo = 0;
            while ((line = br.readLine()) != null) {
                lineNo++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                try {
                    String[] p = line.split(",", -1);
                    if (p.length != 8) throw new IllegalArgumentException("expected 8 fields");
                    LibraryItem item = LibraryItem.create(p[1], Integer.parseInt(p[0].trim()),
                            p[2], p[3], p[4], Integer.parseInt(p[5].trim()));
                    if (!p[6].trim().equals("-")) {
                        item.issue(p[6].trim(), LocalDate.parse(p[7].trim()));
                    }
                    list.add(item);
                } catch (RuntimeException e) {
                    System.out.println("[File] Skipped invalid line " + lineNo + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("[File] Could not read data file: " + e.getMessage());
        }
        return list;
    }

    public void save(Collection<LibraryItem> items) throws IOException {
        writeTo(dataFile, items);
    }

    public Path backup(Collection<LibraryItem> items) throws IOException {
        Files.createDirectories(backupDir);
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        Path target = backupDir.resolve("library_backup_" + stamp + ".txt");
        writeTo(target, items);
        return target;
    }

    private void writeTo(Path path, Collection<LibraryItem> items) throws IOException {
        if (path.getParent() != null) Files.createDirectories(path.getParent());
        try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            bw.write("# ID,Type,Title,Author,Category,Year,IssuedTo,IssueDate");
            bw.newLine();
            for (LibraryItem i : items) {
                bw.write(i.toFileString());
                bw.newLine();
            }
        }
    }
}
