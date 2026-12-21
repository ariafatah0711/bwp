package com.bodyweightplanner.dao;

import com.bodyweightplanner.model.Workout;
import java.util.List;

public interface WorkoutDAO {
    boolean insert(Workout workout);
    Workout getById(int id);
    List<Workout> getAll();
    List<Workout> getByKategori(String kategori);
    List<Workout> getByTingkatKesulitan(String tingkatKesulitan);
    boolean update(Workout workout);
    boolean delete(int id);
}
