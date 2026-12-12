package service;

import exceptions.DuplicateItemException;
import exceptions.ItemNotAvailableException;
import exceptions.ItemNotFoundException;
import model.LibraryItem;
import java.time.LocalDate;
import java.util.*;

/**
 * Business logic. Uses HashMap (store), HashSet (unique categories) and ArrayList (results).
 * Methods are synchronized because the auto-save thread reads the same data.
 */
public class LibraryService implements Manageable<LibraryItem> {

    private final Map<Integer, LibraryItem> items = new HashMap<>();
    private boolean modified = false;

    @Override
    public synchronized void add(LibraryItem item) throws DuplicateItemException {
        if (items.containsKey(item.getItemId())) {
            throw new DuplicateItemException("Item ID " + item.getItemId() + " already exists.");
        }
        items.put(item.getItemId(), item);
        modified = true;
    }

    @Override
    public synchronized List<LibraryItem> viewAll() {
        List<LibraryItem> list = new ArrayList<>(items.values());
        list.sort(Comparator.comparingInt(LibraryItem::getItemId));
        return list;
    }

    @Override
    public synchronized LibraryItem search(int id) throws ItemNotFoundException {
        LibraryItem item = items.get(id);
        if (item == null) throw new ItemNotFoundException("No item found with ID " + id + ".");
        return item;
    }

    /** Overloaded search: keyword in title or author (case-insensitive). */
    public synchronized List<LibraryItem> search(String keyword) {
        List<LibraryItem> found = new ArrayList<>();
        String k = keyword.toLowerCase();
        for (LibraryItem i : viewAll()) {
            if (i.getTitle().toLowerCase().contains(k) || i.getAuthor().toLowerCase().contains(k)) {
                found.add(i);
            }
        }
        return found;
    }

    @Override
    public synchronized void update(LibraryItem item) throws ItemNotFoundException {
        search(item.getItemId());
        items.put(item.getItemId(), item);
        modified = true;
    }

    @Override
    public synchronized void delete(int id) throws ItemNotFoundException {
        search(id);
        items.remove(id);
        modified = true;
    }

    public synchronized boolean exists(int id) { return items.containsKey(id); }
    public synchronized int count() { return items.size(); }

    // ---- issue / return
    public synchronized void issueItem(int id, String member, LocalDate date)
            throws ItemNotFoundException, ItemNotAvailableException {
        LibraryItem item = search(id);
        if (item.isIssued()) {
            throw new ItemNotAvailableException("'" + item.getTitle() + "' is already issued to " + item.getIssuedTo() + ".");
        }
        item.issue(member, date);
        modified = true;
    }

    /** Returns the late fine (0 if returned on time). */
    public synchronized double returnItem(int id, LocalDate today)
            throws ItemNotFoundException, ItemNotAvailableException {
        LibraryItem item = search(id);
        if (!item.isIssued()) {
            throw new ItemNotAvailableException("'" + item.getTitle() + "' is not issued, so it cannot be returned.");
        }
        double fine = item.calculateFine(today);
        item.giveBack();
        modified = true;
        return fine;
    }

    // ---- collections based reports
    public synchronized List<String> getUniqueCategories() {
        Set<String> set = new HashSet<>();
        for (LibraryItem i : items.values()) set.add(i.getCategory());
        List<String> list = new ArrayList<>(set);
        Collections.sort(list);
        return list;
    }

    public synchronized Map<String, Integer> countByCategory() {
        Map<String, Integer> map = new TreeMap<>();
        for (LibraryItem i : items.values()) map.merge(i.getCategory(), 1, Integer::sum);
        return map;
    }

    public synchronized int countIssued() {
        int c = 0;
        for (LibraryItem i : items.values()) if (i.isIssued()) c++;
        return c;
    }

    public synchronized List<LibraryItem> getOverdue(LocalDate today) {
        List<LibraryItem> list = new ArrayList<>();
        for (LibraryItem i : viewAll()) if (i.getOverdueDays(today) > 0) list.add(i);
        return list;
    }

    // ---- support for file handling and threads
    public synchronized void loadAll(Collection<LibraryItem> loaded) {
        items.clear();
        for (LibraryItem i : loaded) items.put(i.getItemId(), i);
        modified = false;
    }
    public synchronized List<LibraryItem> snapshot() { return viewAll(); }
    public synchronized boolean isModified() { return modified; }
    public synchronized void markSaved() { modified = false; }
}
