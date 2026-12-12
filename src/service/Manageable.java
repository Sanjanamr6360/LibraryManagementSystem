package service;

import exceptions.DuplicateItemException;
import exceptions.ItemNotFoundException;
import java.util.List;

/** Generic interface describing the basic CRUD contract of the system. */
public interface Manageable<T> {
    void add(T item) throws DuplicateItemException;
    List<T> viewAll();
    T search(int id) throws ItemNotFoundException;
    void update(T item) throws ItemNotFoundException;
    void delete(int id) throws ItemNotFoundException;
}
