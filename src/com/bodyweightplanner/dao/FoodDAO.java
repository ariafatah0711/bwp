package com.bodyweightplanner.dao;

import com.bodyweightplanner.model.Food;
import java.util.List;

public interface FoodDAO {
    boolean insert(Food food);
    Food getById(int id);
    List<Food> getAll();
    boolean update(Food food);
    boolean delete(int id);
}