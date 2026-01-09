package com.ruralaid.dao;

import java.util.List;
import java.util.Optional;

public interface CrudOperations<T> {
    T create(T entity);

    Optional<T> findById(long id);

    List<T> findAll();

    T update(T entity);

    boolean delete(long id);
}
