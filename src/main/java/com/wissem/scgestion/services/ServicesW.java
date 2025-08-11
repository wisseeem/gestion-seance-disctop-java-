package com.wissem.scgestion.services;

import com.wissem.scgestion.model.Seance;

import java.util.List;

public interface ServicesW<T> {
    void add(T t);
    void update(T t);
    void delete(T t);
    List<T> getAll();
    public List<Seance> getAllByid(int cour_id);
}
