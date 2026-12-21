package com.bodyweightplanner.service;

import com.bodyweightplanner.dao.WorkoutDAO;
import com.bodyweightplanner.dao.WorkoutScheduleDAO;
import com.bodyweightplanner.dao.impl.WorkoutDAOImpl;
import com.bodyweightplanner.dao.impl.WorkoutScheduleDAOImpl;
import com.bodyweightplanner.model.Workout;
import com.bodyweightplanner.model.WorkoutSchedule;

import java.util.ArrayList;
import java.util.List;

public class WorkoutService {
    private final WorkoutDAO workoutDAO;
    private final WorkoutScheduleDAO scheduleDAO;

    // Constructor default untuk penggunaan langsung di MainApp / GUI
    public WorkoutService() {
        this.workoutDAO = new WorkoutDAOImpl();
        this.scheduleDAO = new WorkoutScheduleDAOImpl();
    }

    // Constructor dengan dependency injection (berguna untuk testing)
    public WorkoutService(WorkoutDAO workoutDAO, WorkoutScheduleDAO scheduleDAO) {
        this.workoutDAO = workoutDAO;
        this.scheduleDAO = scheduleDAO;
    }

    // ==========================
    // 1. KATALOG WORKOUT
    // ==========================

    public List<Workout> getAllWorkouts() {
        return workoutDAO.getAll();
    }

    public Workout getWorkoutById(int id) {
        return workoutDAO.getById(id);
    }

    public List<Workout> getWorkoutsByKategori(String kategori) {
        return workoutDAO.getByKategori(kategori);
    }

    public List<Workout> getWorkoutsByTingkatKesulitan(String tingkatKesulitan) {
        return workoutDAO.getByTingkatKesulitan(tingkatKesulitan);
    }

    public boolean addWorkout(Workout workout) {
        if (workout == null) {
            throw new IllegalArgumentException("Data workout tidak boleh null.");
        }
        return workoutDAO.insert(workout);
    }

    public boolean updateWorkout(Workout workout) {
        if (workout == null || workout.getId() <= 0) {
            throw new IllegalArgumentException("Data workout tidak valid untuk diperbarui.");
        }
        return workoutDAO.update(workout);
    }

    public boolean deleteWorkout(int workoutId) {
        if (workoutId <= 0) {
            throw new IllegalArgumentException("ID workout tidak valid.");
        }
        return workoutDAO.delete(workoutId);
    }

    // ==========================
    // 2. JADWAL LATIHAN USER
    // ==========================

    public boolean addSchedule(WorkoutSchedule schedule) {
        validateSchedule(schedule);
        return scheduleDAO.insert(schedule);
    }

    public boolean updateSchedule(WorkoutSchedule schedule) {
        if (schedule == null || schedule.getId() <= 0) {
            throw new IllegalArgumentException("ID jadwal tidak valid untuk diperbarui.");
        }
        validateSchedule(schedule);
        return scheduleDAO.update(schedule);
    }

    public boolean deleteSchedule(int scheduleId) {
        if (scheduleId <= 0) {
            throw new IllegalArgumentException("ID jadwal tidak valid.");
        }
        return scheduleDAO.delete(scheduleId);
    }

    public List<WorkoutSchedule> getSchedulesByUser(int userId) {
        return scheduleDAO.getAllByUser(userId);
    }

    public List<WorkoutSchedule> getSchedulesByUserAndDay(int userId, String hari) {
        return scheduleDAO.getSchedulesByUserAndDay(userId, hari);
    }

    public boolean updateStatusSelesai(int scheduleId, boolean statusSelesai) {
        if (scheduleId <= 0) {
            throw new IllegalArgumentException("ID jadwal tidak valid.");
        }
        return scheduleDAO.updateStatusSelesai(scheduleId, statusSelesai);
    }

    // ==========================
    // 3. LOGIKA BISNIS / PBO
    // ==========================

    /**
     * Menghitung total estimasi kalori yang terbakar dari seluruh jadwal user
     * yang sudah ditandai selesai (status_selesai = true).
     */
    public double calculateTotalCaloriesBurned(int userId) {
        List<WorkoutSchedule> schedules = scheduleDAO.getAllByUser(userId);
        double totalCalories = 0.0;

        for (WorkoutSchedule schedule : schedules) {
            if (schedule.isStatusSelesai()) {
                totalCalories += schedule.getKaloriPerSesi();
            }
        }
        return totalCalories;
    }

    /**
     * Generator rekomendasi jadwal pemula otomatis untuk 3 hari latihan (SENIN, RABU, JUMAT).
     * Mengambil gerakan berlabel PEMULA dari katalog dan menyimpannya ke database.
     */
    public List<WorkoutSchedule> generateBeginnerSchedule(int userId) {
        List<Workout> beginnerWorkouts = workoutDAO.getByTingkatKesulitan("PEMULA");
        List<WorkoutSchedule> generated = new ArrayList<>();

        if (beginnerWorkouts.isEmpty()) {
            System.err.println("Belum ada gerakan kategori PEMULA di katalog workouts.");
            return generated;
        }

        String[] defaultDays = {"SENIN", "RABU", "JUMAT"};
        int defaultSet = 3;
        int defaultRepetisi = 10;
        int defaultDurasiMenit = 20;

        int maxItems = Math.min(beginnerWorkouts.size(), defaultDays.length);
        for (int i = 0; i < maxItems; i++) {
            Workout workout = beginnerWorkouts.get(i);
            WorkoutSchedule schedule = new WorkoutSchedule(
                    userId,
                    workout.getId(),
                    defaultDays[i],
                    defaultSet,
                    defaultRepetisi,
                    defaultDurasiMenit
            );

            if (scheduleDAO.insert(schedule)) {
                schedule.setNamaWorkout(workout.getNamaWorkout());
                schedule.setKaloriPerSesi(workout.getKaloriPerSesi());
                generated.add(schedule);
            }
        }

        return generated;
    }

    private void validateSchedule(WorkoutSchedule schedule) {
        if (schedule == null) {
            throw new IllegalArgumentException("Data jadwal tidak boleh null.");
        }
        if (schedule.getUserId() <= 0) {
            throw new IllegalArgumentException("User ID tidak valid.");
        }
        Workout workout = workoutDAO.getById(schedule.getWorkoutId());
        if (workout == null) {
            throw new IllegalArgumentException(
                    "Workout dengan ID " + schedule.getWorkoutId() + " tidak ditemukan di katalog."
            );
        }
    }
}
