package com.bodyweightplanner.dao;

import com.bodyweightplanner.model.WorkoutSchedule;
import java.util.List;

public interface WorkoutScheduleDAO {
    boolean insert(WorkoutSchedule schedule);
    WorkoutSchedule getById(int id);
    List<WorkoutSchedule> getAllByUser(int userId);
    List<WorkoutSchedule> getSchedulesByUserAndDay(int userId, String hari);
    boolean update(WorkoutSchedule schedule);
    boolean updateStatusSelesai(int scheduleId, boolean status);
    boolean delete(int id);
}
