package com.bodyweightplanner.ui;

import com.bodyweightplanner.config.DatabaseConnection;
import com.bodyweightplanner.dao.FoodDAO;
import com.bodyweightplanner.dao.impl.FoodDAOImpl;
import com.bodyweightplanner.model.Food;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Antarmuka utama (GUI) aplikasi desktop Bodyweight Planner.
 *
 * Memuat katalog makanan dari PostgreSQL melalui FoodDAOImpl saat koneksi tersedia,
 * dengan fallback ke data preview bawaan bila mode offline.
 */
public class MainApp extends JFrame {

    private static final String CARD_DASHBOARD = "DASHBOARD";
    private static final String CARD_PROFILE = "PROFILE";
    private static final String CARD_MEAL_PLAN = "MEAL_PLAN";
    private static final String CARD_WORKOUT = "WORKOUT";

    private static final Color SIDEBAR_BG = new Color(28, 37, 54);
    private static final Color SIDEBAR_ACTIVE = new Color(47, 107, 255);
    private static final Color SIDEBAR_TEXT = new Color(230, 236, 245);
    private static final Color CONTENT_BG = new Color(245, 247, 251);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(220, 226, 235);
    private static final Color SUCCESS_COLOR = new Color(22, 130, 72);
    private static final Color DANGER_COLOR = new Color(198, 40, 40);
    private static final Color WARNING_BG = new Color(255, 238, 238);
    private static final Color MUTED_TEXT = new Color(100, 112, 130);

    private static final String[] HARI_MINGGUAN = {
            "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"
    };

    private final NumberFormat rupiahFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    // State aplikasi
    private String userName = "Mahasiswa Contoh";
    private double beratBadan = 65.0;
    private double tinggiBadan = 170.0;
    private int umur = 21;
    private String jenisKelamin = "L";
    private String tingkatAktivitas = "Sedang";
    private double budgetMakanHarian = 35000.0;
    private String tipeGoal = "Bulking";
    private double targetKaloriHarian = 2780.0;

    private final List<FoodCatalogItem> foodCatalog = new ArrayList<>();
    private final List<MealEntry> mealEntries = new ArrayList<>();
    private final List<WorkoutCatalogItem> workoutCatalog = new ArrayList<>();
    private final List<ScheduleEntry> scheduleEntries = new ArrayList<>();

    // Komponen Sidebar
    private final List<JButton> navButtons = new ArrayList<>();
    private JLabel dbStatusLabel;
    private JLabel sidebarUserLabel;

    // Komponen Dashboard
    private JLabel dashHeaderSubLabel;
    private JLabel dashKaloriValueLabel;
    private JLabel dashKaloriSubLabel;
    private JLabel dashBudgetValueLabel;
    private JLabel dashBudgetSubLabel;
    private JLabel dashWorkoutValueLabel;
    private JLabel dashWorkoutSubLabel;
    private JPanel dashOverBudgetBanner;
    private DefaultTableModel dashWorkoutTableModel;

    // Komponen Step 1 (Profil & Kalori)
    private JTextField txtNama;
    private JTextField txtBerat;
    private JTextField txtTinggi;
    private JTextField txtUmur;
    private JComboBox<String> cbGender;
    private JComboBox<String> cbAktivitas;
    private JTextField txtBudget;
    private JComboBox<String> cbGoal;
    private JLabel lblHasilKalori;

    // Komponen Step 2 (Rencana Makan & Budget)
    private JComboBox<FoodCatalogItem> cbFoods;
    private JComboBox<String> cbWaktuMakan;
    private JSpinner spPorsi;
    private DefaultTableModel mealTableModel;
    private JTable mealTable;
    private JLabel lblTotalKaloriMakan;
    private JLabel lblTotalBiayaMakan;
    private JLabel lblStatusBudgetMakan;
    private JPanel mealWarningBanner;

    // Komponen Step 3 (Jadwal Workout)
    private JComboBox<String> cbFilterHari;
    private JComboBox<String> cbHariInput;
    private JComboBox<WorkoutCatalogItem> cbWorkouts;
    private JSpinner spSet;
    private JSpinner spRepetisi;
    private JSpinner spDurasi;
    private DefaultTableModel workoutTableModel;
    private JTable workoutTable;
    private boolean updatingWorkoutTable = false;

    public MainApp() {
        super("Bodyweight Planner - Manajemen Nutrisi & Workout");
        initSeedPreviewData();
        initFrame();
        refreshAllViews();
        checkDatabaseConnectionAsync();
    }

    private void initSeedPreviewData() {
        loadFoodCatalog();

        // Sample meal plan items hari ini (aman walau jumlah item katalog bervariasi)
        if (!foodCatalog.isEmpty()) {
            FoodCatalogItem nasi = findFoodByNameOrIndex("Nasi Putih", 0);
            FoodCatalogItem telur = findFoodByNameOrIndex("Telur Ayam Rebus", 1);
            FoodCatalogItem tempe = findFoodByNameOrIndex("Tempe Goreng", 2);
            FoodCatalogItem ayam = findFoodByNameOrIndex("Dada Ayam Panggang", 4);
            FoodCatalogItem kangkung = findFoodByNameOrIndex("Tumis Kangkung", 6);
            FoodCatalogItem oatmeal = findFoodByNameOrIndex("Oatmeal", 8);

            mealEntries.add(new MealEntry("Sarapan", oatmeal, 1.0));
            mealEntries.add(new MealEntry("Sarapan", telur, 2.0));
            mealEntries.add(new MealEntry("Makan Siang", nasi, 1.0));
            mealEntries.add(new MealEntry("Makan Siang", ayam, 1.0));
            mealEntries.add(new MealEntry("Makan Malam", tempe, 1.0));
            mealEntries.add(new MealEntry("Makan Malam", kangkung, 1.0));
        }

        // Master workouts (sesuai database/schema.sql)
        workoutCatalog.add(new WorkoutCatalogItem(1, "Push-up", "Upper Body", "Pemula", "Tanpa Alat", 75));
        workoutCatalog.add(new WorkoutCatalogItem(2, "Bodyweight Squat", "Lower Body", "Pemula", "Tanpa Alat", 90));
        workoutCatalog.add(new WorkoutCatalogItem(3, "Plank", "Core", "Pemula", "Matras / Tanpa Alat", 45));
        workoutCatalog.add(new WorkoutCatalogItem(4, "Walking Lunges", "Lower Body", "Pemula", "Tanpa Alat", 85));
        workoutCatalog.add(new WorkoutCatalogItem(5, "Jumping Jacks", "Cardio", "Pemula", "Tanpa Alat", 110));
        workoutCatalog.add(new WorkoutCatalogItem(6, "Burpees", "Full Body", "Menengah", "Tanpa Alat", 140));
        workoutCatalog.add(new WorkoutCatalogItem(7, "Mountain Climbers", "Core", "Menengah", "Tanpa Alat", 100));
        workoutCatalog.add(new WorkoutCatalogItem(8, "Crunch / Sit-up", "Core", "Pemula", "Matras / Tanpa Alat", 60));
        workoutCatalog.add(new WorkoutCatalogItem(9, "Pull-up", "Upper Body", "Lanjutan", "Pull-up Bar", 120));
        workoutCatalog.add(new WorkoutCatalogItem(10, "Dumbbell Bicep Curl", "Upper Body", "Pemula", "Dumbbell Ringan", 65));

        // Sample jadwal workout mingguan
        String todayName = getTodayIndonesianName();
        scheduleEntries.add(new ScheduleEntry(todayName, workoutCatalog.get(0), 3, 12, 15, true));
        scheduleEntries.add(new ScheduleEntry(todayName, workoutCatalog.get(1), 3, 15, 15, false));
        scheduleEntries.add(new ScheduleEntry(todayName, workoutCatalog.get(2), 3, 0, 10, false));
        if (!"Rabu".equals(todayName)) {
            scheduleEntries.add(new ScheduleEntry("Rabu", workoutCatalog.get(4), 4, 30, 20, false));
        }
    }

    private void loadFoodCatalog() {
        foodCatalog.clear();
        boolean loadedFromDb = false;

        if (DatabaseConnection.getInstance().testConnection()) {
            try {
                FoodDAO foodDAO = new FoodDAOImpl();
                List<Food> dbFoods = foodDAO.getAll();
                if (dbFoods != null && !dbFoods.isEmpty()) {
                    for (Food f : dbFoods) {
                        foodCatalog.add(new FoodCatalogItem(
                                f.getId(),
                                f.getNamaMakanan(),
                                f.getHargaEstimasi(),
                                f.getKalori(),
                                f.getProtein(),
                                f.getKarbo(),
                                f.getLemak(),
                                f.getSatuanPorsi()
                        ));
                    }
                    loadedFromDb = true;
                }
            } catch (Exception ignored) {
                // Fallback ke data seed bila terjadi kendala baca DB
            }
        }

        if (!loadedFromDb) {
            loadDefaultFoodSeed();
        }
    }

    private void loadDefaultFoodSeed() {
        foodCatalog.add(new FoodCatalogItem(1, "Nasi Putih", 4000, 175, 4.0, 38.0, 0.5, "1 centong (150g)"));
        foodCatalog.add(new FoodCatalogItem(2, "Telur Ayam Rebus", 3000, 78, 6.3, 0.6, 5.3, "1 butir"));
        foodCatalog.add(new FoodCatalogItem(3, "Tempe Goreng", 2500, 118, 9.5, 7.0, 6.5, "2 potong (60g)"));
        foodCatalog.add(new FoodCatalogItem(4, "Tahu Putih Kukus", 2000, 76, 8.0, 1.9, 4.8, "2 potong (100g)"));
        foodCatalog.add(new FoodCatalogItem(5, "Dada Ayam Panggang", 12000, 165, 31.0, 0.0, 3.6, "1 potong (100g)"));
        foodCatalog.add(new FoodCatalogItem(6, "Ikan Tongkol Balado", 9000, 145, 22.0, 3.5, 4.8, "1 potong (100g)"));
        foodCatalog.add(new FoodCatalogItem(7, "Tumis Kangkung", 4000, 65, 2.6, 5.5, 3.8, "1 porsi (100g)"));
        foodCatalog.add(new FoodCatalogItem(8, "Pisang Cavendish", 3500, 105, 1.3, 27.0, 0.4, "1 buah sedang"));
        foodCatalog.add(new FoodCatalogItem(9, "Oatmeal", 5000, 150, 5.0, 27.0, 3.0, "1 mangkuk (40g kering)"));
        foodCatalog.add(new FoodCatalogItem(10, "Susu UHT Low Fat", 7500, 130, 8.0, 12.0, 5.0, "1 kotak (250ml)"));
        foodCatalog.add(new FoodCatalogItem(11, "Roti Gandum", 4500, 138, 5.6, 24.0, 2.2, "2 lembar"));
        foodCatalog.add(new FoodCatalogItem(12, "Kacang Tanah Rebus", 4000, 160, 7.0, 6.0, 13.0, "1 genggam (50g)"));
    }

    private FoodCatalogItem findFoodByNameOrIndex(String name, int fallbackIndex) {
        for (FoodCatalogItem item : foodCatalog) {
            if (item.nama.equalsIgnoreCase(name)) {
                return item;
            }
        }
        if (!foodCatalog.isEmpty()) {
            int safeIndex = Math.min(Math.max(fallbackIndex, 0), foodCatalog.size() - 1);
            return foodCatalog.get(safeIndex);
        }
        return null;
    }

    private void initFrame() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                DatabaseConnection.getInstance().closeConnection();
                dispose();
                System.exit(0);
            }
        });

        setSize(1080, 680);
        setMinimumSize(new Dimension(920, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        contentPanel.setBackground(CONTENT_BG);
        contentPanel.add(createDashboardPanel(), CARD_DASHBOARD);
        contentPanel.add(createProfilePanel(), CARD_PROFILE);
        contentPanel.add(createMealPlanPanel(), CARD_MEAL_PLAN);
        contentPanel.add(createWorkoutPanel(), CARD_WORKOUT);
        add(contentPanel, BorderLayout.CENTER);

        switchCard(CARD_DASHBOARD, 0);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20, 16, 20, 16));

        JLabel appTitle = new JLabel("Bodyweight Planner");
        appTitle.setForeground(Color.WHITE);
        appTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        appTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel appSub = new JLabel("Nutrisi & Workout Harian");
        appSub.setForeground(new Color(165, 178, 201));
        appSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        appSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(appTitle);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(appSub);
        sidebar.add(Box.createVerticalStrut(24));

        addNavButton(sidebar, "Dashboard Ringkasan", CARD_DASHBOARD, 0);
        sidebar.add(Box.createVerticalStrut(8));
        addNavButton(sidebar, "1. Profil & Kalori", CARD_PROFILE, 1);
        sidebar.add(Box.createVerticalStrut(8));
        addNavButton(sidebar, "2. Rencana Makan", CARD_MEAL_PLAN, 2);
        sidebar.add(Box.createVerticalStrut(8));
        addNavButton(sidebar, "3. Jadwal Workout", CARD_WORKOUT, 3);

        sidebar.add(Box.createVerticalGlue());

        sidebarUserLabel = new JLabel();
        sidebarUserLabel.setForeground(SIDEBAR_TEXT);
        sidebarUserLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sidebarUserLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        dbStatusLabel = new JLabel("DB: Memeriksa koneksi...");
        dbStatusLabel.setForeground(new Color(255, 213, 128));
        dbStatusLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        dbStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(sidebarUserLabel);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(dbStatusLabel);

        return sidebar;
    }

    private void addNavButton(JPanel sidebar, String text, String cardName, int index) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setForeground(SIDEBAR_TEXT);
        btn.setBackground(SIDEBAR_BG);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 12, 8, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> switchCard(cardName, index));
        navButtons.add(btn);
        sidebar.add(btn);
    }

    private void switchCard(String cardName, int activeIndex) {
        cardLayout.show(contentPanel, cardName);
        for (int i = 0; i < navButtons.size(); i++) {
            JButton btn = navButtons.get(i);
            if (i == activeIndex) {
                btn.setBackground(SIDEBAR_ACTIVE);
                btn.setForeground(Color.WHITE);
            } else {
                btn.setBackground(SIDEBAR_BG);
                btn.setForeground(SIDEBAR_TEXT);
            }
        }
        refreshDashboard();
    }

    // =========================================================================
    // STEP 4: DASHBOARD RINGKASAN
    // =========================================================================
    private JPanel createDashboardPanel() {
        JPanel panel = createBasePagePanel();

        dashHeaderSubLabel = new JLabel();
        panel.add(createPageHeader("Dashboard Ringkasan Harian", dashHeaderSubLabel), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);

        JPanel topStack = new JPanel();
        topStack.setOpaque(false);
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));

        JPanel kpiGrid = new JPanel(new GridLayout(1, 3, 14, 0));
        kpiGrid.setOpaque(false);

        dashKaloriValueLabel = new JLabel();
        dashKaloriSubLabel = new JLabel();
        kpiGrid.add(createKpiCard("Sisa Kuota Kalori", dashKaloriValueLabel, dashKaloriSubLabel));

        dashBudgetValueLabel = new JLabel();
        dashBudgetSubLabel = new JLabel();
        kpiGrid.add(createKpiCard("Sisa Budget Makan", dashBudgetValueLabel, dashBudgetSubLabel));

        dashWorkoutValueLabel = new JLabel();
        dashWorkoutSubLabel = new JLabel();
        kpiGrid.add(createKpiCard("Progres Workout Hari Ini", dashWorkoutValueLabel, dashWorkoutSubLabel));

        topStack.add(kpiGrid);

        dashOverBudgetBanner = createWarningBanner(
                "Peringatan: Total biaya rencana makan hari ini melebihi budget harian Anda. "
                        + "Silakan sesuaikan menu di tab Rencana Makan."
        );
        dashOverBudgetBanner.setVisible(false);
        topStack.add(Box.createVerticalStrut(10));
        topStack.add(dashOverBudgetBanner);

        center.add(topStack, BorderLayout.NORTH);

        JPanel tableCard = createCardPanel(new BorderLayout(0, 10));
        JLabel tableTitle = new JLabel("Daftar Workout Hari Ini (" + getTodayIndonesianName() + ")");
        tableTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        tableCard.add(tableTitle, BorderLayout.NORTH);

        dashWorkoutTableModel = new DefaultTableModel(
                new String[]{"Gerakan", "Kategori", "Set", "Repetisi", "Durasi (mnt)", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable dashTable = new JTable(dashWorkoutTableModel);
        dashTable.setRowHeight(26);
        tableCard.add(new JScrollPane(dashTable), BorderLayout.CENTER);

        JPanel quickNav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        quickNav.setOpaque(false);
        JButton btnKeProfil = new JButton("Ubah Profil");
        btnKeProfil.addActionListener(e -> switchCard(CARD_PROFILE, 1));
        JButton btnKeMakan = new JButton("Atur Menu Makan");
        btnKeMakan.addActionListener(e -> switchCard(CARD_MEAL_PLAN, 2));
        JButton btnKeWorkout = new JButton("Atur Jadwal Workout");
        btnKeWorkout.addActionListener(e -> switchCard(CARD_WORKOUT, 3));
        quickNav.add(btnKeProfil);
        quickNav.add(btnKeMakan);
        quickNav.add(btnKeWorkout);
        tableCard.add(quickNav, BorderLayout.SOUTH);

        center.add(tableCard, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // STEP 1: PROFIL & HITUNG KALORI
    // =========================================================================
    private JPanel createProfilePanel() {
        JPanel panel = createBasePagePanel();
        JLabel sub = new JLabel("Step 1 - Isi data fisik, target kebugaran, dan budget makan harian.");
        panel.add(createPageHeader("Profil & Hitung Kebutuhan Kalori", sub), BorderLayout.NORTH);

        JPanel formCard = createCardPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNama = new JTextField(userName, 20);
        txtBerat = new JTextField(String.valueOf(beratBadan), 20);
        txtTinggi = new JTextField(String.valueOf(tinggiBadan), 20);
        txtUmur = new JTextField(String.valueOf(umur), 20);
        cbGender = new JComboBox<>(new String[]{"L", "P"});
        cbGender.setSelectedItem(jenisKelamin);
        cbAktivitas = new JComboBox<>(new String[]{"Sedentari", "Ringan", "Sedang", "Berat", "Sangat Berat"});
        cbAktivitas.setSelectedItem(tingkatAktivitas);
        txtBudget = new JTextField(String.valueOf((long) budgetMakanHarian), 20);
        cbGoal = new JComboBox<>(new String[]{"Bulking", "Cutting", "Maintain"});
        cbGoal.setSelectedItem(tipeGoal);

        addFormRow(formCard, gbc, 0, "Nama Lengkap", txtNama);
        addFormRow(formCard, gbc, 1, "Berat Badan (kg)", txtBerat);
        addFormRow(formCard, gbc, 2, "Tinggi Badan (cm)", txtTinggi);
        addFormRow(formCard, gbc, 3, "Umur (tahun)", txtUmur);
        addFormRow(formCard, gbc, 4, "Jenis Kelamin (L/P)", cbGender);
        addFormRow(formCard, gbc, 5, "Tingkat Aktivitas", cbAktivitas);
        addFormRow(formCard, gbc, 6, "Budget Makan Harian (Rp)", txtBudget);
        addFormRow(formCard, gbc, 7, "Target Goal", cbGoal);

        JButton btnHitung = new JButton("Hitung & Simpan Profil");
        btnHitung.setBackground(SIDEBAR_ACTIVE);
        btnHitung.setForeground(Color.WHITE);
        btnHitung.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnHitung.addActionListener(e -> handleSaveProfile());

        lblHasilKalori = new JLabel();
        lblHasilKalori.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblHasilKalori.setForeground(SUCCESS_COLOR);

        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 8, 6, 8);
        formCard.add(btnHitung, gbc);

        gbc.gridy = 9;
        gbc.insets = new Insets(6, 8, 6, 8);
        formCard.add(lblHasilKalori, gbc);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(formCard, BorderLayout.NORTH);
        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    private void handleSaveProfile() {
        try {
            String nama = txtNama.getText().trim();
            double berat = Double.parseDouble(txtBerat.getText().trim());
            double tinggi = Double.parseDouble(txtTinggi.getText().trim());
            int age = Integer.parseInt(txtUmur.getText().trim());
            double budget = Double.parseDouble(txtBudget.getText().trim());

            if (nama.isEmpty() || berat <= 0 || tinggi <= 0 || age <= 0 || budget < 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Pastikan nama terisi dan berat, tinggi, umur (> 0) serta budget (>= 0) valid.",
                        "Validasi Profil",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            String gender = (String) cbGender.getSelectedItem();
            String aktivitas = (String) cbAktivitas.getSelectedItem();
            String goal = (String) cbGoal.getSelectedItem();

            double bmr = (10.0 * berat) + (6.25 * tinggi) - (5.0 * age) + ("L".equals(gender) ? 5.0 : -161.0);
            double tdee = bmr * getActivityMultiplier(aktivitas);
            double target = adjustCaloriesForGoal(tdee, goal);

            this.userName = nama;
            this.beratBadan = berat;
            this.tinggiBadan = tinggi;
            this.umur = age;
            this.jenisKelamin = gender;
            this.tingkatAktivitas = aktivitas;
            this.budgetMakanHarian = budget;
            this.tipeGoal = goal;
            this.targetKaloriHarian = Math.round(target);

            refreshAllViews();
            JOptionPane.showMessageDialog(
                    this,
                    "Profil tersimpan! Target kalori harian: " + (long) targetKaloriHarian + " kkal (" + tipeGoal + ").",
                    "Profil Diperbarui",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Format angka pada berat, tinggi, umur, atau budget tidak valid.",
                    "Kesalahan Input",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================================================
    // STEP 2: RENCANA MAKAN & CEK BUDGET
    // =========================================================================
    private JPanel createMealPlanPanel() {
        JPanel panel = createBasePagePanel();
        JLabel sub = new JLabel("Step 2 - Pilih makanan lokal ke slot makan dan cek batas budget harian.");
        panel.add(createPageHeader("Rencana Makan & Validasi Budget", sub), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        JPanel formCard = createCardPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        cbFoods = new JComboBox<>(foodCatalog.toArray(new FoodCatalogItem[0]));
        cbWaktuMakan = new JComboBox<>(new String[]{"Sarapan", "Makan Siang", "Makan Malam", "Camilan"});
        spPorsi = new JSpinner(new SpinnerNumberModel(1.0, 0.5, 10.0, 0.5));
        spPorsi.setPreferredSize(new Dimension(65, 26));

        JButton btnTambah = new JButton("Tambah ke Rencana");
        btnTambah.setBackground(SIDEBAR_ACTIVE);
        btnTambah.setForeground(Color.WHITE);
        btnTambah.addActionListener(e -> handleAddMealItem());

        JButton btnHapus = new JButton("Hapus Terpilih");
        btnHapus.addActionListener(e -> handleDeleteMealItem());

        formCard.add(new JLabel("Makanan:"));
        formCard.add(cbFoods);
        formCard.add(new JLabel("Waktu:"));
        formCard.add(cbWaktuMakan);
        formCard.add(new JLabel("Porsi:"));
        formCard.add(spPorsi);
        formCard.add(btnTambah);
        formCard.add(btnHapus);

        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.add(formCard);

        mealWarningBanner = createWarningBanner(
                "Peringatan Budget: Total biaya menu hari ini sudah melebihi budget makan harian Anda!"
        );
        mealWarningBanner.setVisible(false);
        topSection.add(Box.createVerticalStrut(8));
        topSection.add(mealWarningBanner);

        center.add(topSection, BorderLayout.NORTH);

        JPanel tableCard = createCardPanel(new BorderLayout(0, 10));
        mealTableModel = new DefaultTableModel(
                new String[]{"Waktu Makan", "Nama Makanan", "Satuan", "Porsi", "Total Kalori", "Total Harga"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        mealTable = new JTable(mealTableModel);
        mealTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        mealTable.setRowHeight(26);
        tableCard.add(new JScrollPane(mealTable), BorderLayout.CENTER);

        JPanel summaryBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 4));
        summaryBar.setOpaque(false);
        lblTotalKaloriMakan = new JLabel();
        lblTotalKaloriMakan.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTotalBiayaMakan = new JLabel();
        lblTotalBiayaMakan.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblStatusBudgetMakan = new JLabel();
        lblStatusBudgetMakan.setFont(new Font("SansSerif", Font.BOLD, 13));
        summaryBar.add(lblTotalKaloriMakan);
        summaryBar.add(lblTotalBiayaMakan);
        summaryBar.add(lblStatusBudgetMakan);
        tableCard.add(summaryBar, BorderLayout.SOUTH);

        center.add(tableCard, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private void handleAddMealItem() {
        FoodCatalogItem food = (FoodCatalogItem) cbFoods.getSelectedItem();
        if (food == null) {
            return;
        }
        String waktu = (String) cbWaktuMakan.getSelectedItem();
        double porsi = ((Number) spPorsi.getValue()).doubleValue();

        mealEntries.add(new MealEntry(waktu, food, porsi));
        refreshAllViews();

        double totalBiaya = calculateTotalMealCost();
        if (totalBiaya > budgetMakanHarian) {
            JOptionPane.showMessageDialog(
                    this,
                    "Total biaya makan (" + formatRupiah(totalBiaya) + ") melebihi budget harian Anda ("
                            + formatRupiah(budgetMakanHarian) + ")!",
                    "Peringatan Melebihi Budget",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void handleDeleteMealItem() {
        int selectedRow = mealTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris makanan yang ingin dihapus terlebih dahulu.");
            return;
        }
        mealEntries.remove(selectedRow);
        refreshAllViews();
    }

    // =========================================================================
    // STEP 3: JADWAL WORKOUT MINGGUAN
    // =========================================================================
    private JPanel createWorkoutPanel() {
        JPanel panel = createBasePagePanel();
        JLabel sub = new JLabel("Step 3 - Susun jadwal latihan Senin-Minggu dan centang status selesai.");
        panel.add(createPageHeader("Jadwal Workout Mingguan", sub), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        JPanel formCard = createCardPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        cbHariInput = new JComboBox<>(HARI_MINGGUAN);
        cbHariInput.setSelectedItem(getTodayIndonesianName());
        cbWorkouts = new JComboBox<>(workoutCatalog.toArray(new WorkoutCatalogItem[0]));
        spSet = new JSpinner(new SpinnerNumberModel(3, 1, 20, 1));
        spRepetisi = new JSpinner(new SpinnerNumberModel(12, 0, 100, 1));
        spDurasi = new JSpinner(new SpinnerNumberModel(15, 1, 180, 5));

        JButton btnTambah = new JButton("Tambah Jadwal");
        btnTambah.setBackground(SIDEBAR_ACTIVE);
        btnTambah.setForeground(Color.WHITE);
        btnTambah.addActionListener(e -> handleAddWorkoutSchedule());

        JButton btnHapus = new JButton("Hapus Terpilih");
        btnHapus.addActionListener(e -> handleDeleteWorkoutSchedule());

        formCard.add(new JLabel("Hari:"));
        formCard.add(cbHariInput);
        formCard.add(new JLabel("Gerakan:"));
        formCard.add(cbWorkouts);
        formCard.add(new JLabel("Set:"));
        formCard.add(spSet);
        formCard.add(new JLabel("Rep:"));
        formCard.add(spRepetisi);
        formCard.add(new JLabel("Durasi(m):"));
        formCard.add(spDurasi);
        formCard.add(btnTambah);
        formCard.add(btnHapus);

        center.add(formCard, BorderLayout.NORTH);

        JPanel tableCard = createCardPanel(new BorderLayout(0, 10));
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterBar.setOpaque(false);
        filterBar.add(new JLabel("Filter Hari:"));
        String[] filterOptions = new String[HARI_MINGGUAN.length + 1];
        filterOptions[0] = "Semua Hari";
        System.arraycopy(HARI_MINGGUAN, 0, filterOptions, 1, HARI_MINGGUAN.length);
        cbFilterHari = new JComboBox<>(filterOptions);
        cbFilterHari.addActionListener(e -> refreshWorkoutTable());
        filterBar.add(cbFilterHari);
        tableCard.add(filterBar, BorderLayout.NORTH);

        workoutTableModel = new DefaultTableModel(
                new String[]{"Hari", "Gerakan", "Alat", "Set", "Repetisi", "Durasi (mnt)", "Selesai"}, 0
        ) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 6) {
                    return Boolean.class;
                }
                if (columnIndex == 3 || columnIndex == 4 || columnIndex == 5) {
                    return Integer.class;
                }
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };

        workoutTableModel.addTableModelListener(e -> {
            if (updatingWorkoutTable || e.getColumn() != 6 || e.getFirstRow() < 0) {
                return;
            }
            int row = e.getFirstRow();
            ScheduleEntry entry = getFilteredSchedules().get(row);
            boolean done = Boolean.TRUE.equals(workoutTableModel.getValueAt(row, 6));
            entry.selesai = done;
            refreshDashboard();
        });

        workoutTable = new JTable(workoutTableModel);
        workoutTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        workoutTable.setRowHeight(26);
        tableCard.add(new JScrollPane(workoutTable), BorderLayout.CENTER);

        center.add(tableCard, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private void handleAddWorkoutSchedule() {
        WorkoutCatalogItem workout = (WorkoutCatalogItem) cbWorkouts.getSelectedItem();
        if (workout == null) {
            return;
        }
        String hari = (String) cbHariInput.getSelectedItem();
        int set = ((Number) spSet.getValue()).intValue();
        int rep = ((Number) spRepetisi.getValue()).intValue();
        int durasi = ((Number) spDurasi.getValue()).intValue();

        scheduleEntries.add(new ScheduleEntry(hari, workout, set, rep, durasi, false));
        refreshAllViews();
    }

    private void handleDeleteWorkoutSchedule() {
        int selectedRow = workoutTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris jadwal workout yang ingin dihapus.");
            return;
        }
        List<ScheduleEntry> visible = getFilteredSchedules();
        ScheduleEntry target = visible.get(selectedRow);
        scheduleEntries.remove(target);
        refreshAllViews();
    }

    // =========================================================================
    // REFRESH & PERHITUNGAN VIEW
    // =========================================================================
    private void refreshAllViews() {
        sidebarUserLabel.setText("User: " + userName + " (" + tipeGoal + ")");
        lblHasilKalori.setText(
                "Target Kalori Harian: " + (long) targetKaloriHarian + " kkal | Budget: " + formatRupiah(budgetMakanHarian)
        );
        refreshMealTable();
        refreshWorkoutTable();
        refreshDashboard();
    }

    private void refreshMealTable() {
        mealTableModel.setRowCount(0);
        double totalKalori = 0;
        double totalBiaya = 0;

        for (MealEntry entry : mealEntries) {
            double kal = entry.getTotalKalori();
            double biaya = entry.getTotalHarga();
            totalKalori += kal;
            totalBiaya += biaya;

            mealTableModel.addRow(new Object[]{
                    entry.waktuMakan,
                    entry.food.nama,
                    entry.food.satuanPorsi,
                    entry.jumlahPorsi,
                    Math.round(kal) + " kkal",
                    formatRupiah(biaya)
            });
        }

        lblTotalKaloriMakan.setText("Total Kalori: " + Math.round(totalKalori) + " / " + (long) targetKaloriHarian + " kkal");
        lblTotalBiayaMakan.setText("Total Biaya: " + formatRupiah(totalBiaya) + " / " + formatRupiah(budgetMakanHarian));

        boolean overBudget = totalBiaya > budgetMakanHarian;
        mealWarningBanner.setVisible(overBudget);
        if (overBudget) {
            lblStatusBudgetMakan.setText("Status: MELEBIHI BUDGET (" + formatRupiah(totalBiaya - budgetMakanHarian) + ")");
            lblStatusBudgetMakan.setForeground(DANGER_COLOR);
        } else {
            lblStatusBudgetMakan.setText("Status: Aman (Sisa " + formatRupiah(budgetMakanHarian - totalBiaya) + ")");
            lblStatusBudgetMakan.setForeground(SUCCESS_COLOR);
        }
    }

    private void refreshWorkoutTable() {
        updatingWorkoutTable = true;
        try {
            workoutTableModel.setRowCount(0);
            for (ScheduleEntry entry : getFilteredSchedules()) {
                workoutTableModel.addRow(new Object[]{
                        entry.hari,
                        entry.workout.nama,
                        entry.workout.alat,
                        entry.jumlahSet,
                        entry.repetisi,
                        entry.durasiMenit,
                        entry.selesai
                });
            }
        } finally {
            updatingWorkoutTable = false;
        }
    }

    private void refreshDashboard() {
        double totalKalori = calculateTotalMealCalories();
        double sisaKalori = targetKaloriHarian - totalKalori;
        double totalBiaya = calculateTotalMealCost();
        double sisaBudget = budgetMakanHarian - totalBiaya;

        dashHeaderSubLabel.setText(
                "Halo, " + userName + " | Target: " + tipeGoal + " | Tanggal: " + LocalDate.now()
        );

        dashKaloriValueLabel.setText(Math.round(sisaKalori) + " kkal");
        dashKaloriValueLabel.setForeground(sisaKalori >= 0 ? SUCCESS_COLOR : DANGER_COLOR);
        dashKaloriSubLabel.setText(
                "Terpakai " + Math.round(totalKalori) + " dari " + (long) targetKaloriHarian + " kkal"
        );

        boolean overBudget = sisaBudget < 0;
        dashBudgetValueLabel.setText(formatRupiah(sisaBudget));
        dashBudgetValueLabel.setForeground(overBudget ? DANGER_COLOR : SUCCESS_COLOR);
        dashBudgetSubLabel.setText(
                "Terpakai " + formatRupiah(totalBiaya) + " dari " + formatRupiah(budgetMakanHarian)
        );
        dashOverBudgetBanner.setVisible(overBudget);

        String todayName = getTodayIndonesianName();
        dashWorkoutTableModel.setRowCount(0);
        int totalToday = 0;
        int doneToday = 0;

        for (ScheduleEntry entry : scheduleEntries) {
            if (todayName.equals(entry.hari)) {
                totalToday++;
                if (entry.selesai) {
                    doneToday++;
                }
                dashWorkoutTableModel.addRow(new Object[]{
                        entry.workout.nama,
                        entry.workout.kategori,
                        entry.jumlahSet,
                        entry.repetisi,
                        entry.durasiMenit,
                        entry.selesai ? "Selesai" : "Belum"
                });
            }
        }

        dashWorkoutValueLabel.setText(doneToday + " / " + totalToday + " Latihan");
        dashWorkoutValueLabel.setForeground(
                (totalToday > 0 && doneToday == totalToday) ? SUCCESS_COLOR : new Color(33, 41, 57)
        );
        dashWorkoutSubLabel.setText("Jadwal hari " + todayName);
    }

    private List<ScheduleEntry> getFilteredSchedules() {
        String filter = cbFilterHari == null ? "Semua Hari" : (String) cbFilterHari.getSelectedItem();
        if (filter == null || "Semua Hari".equals(filter)) {
            return scheduleEntries;
        }
        List<ScheduleEntry> filtered = new ArrayList<>();
        for (ScheduleEntry entry : scheduleEntries) {
            if (filter.equals(entry.hari)) {
                filtered.add(entry);
            }
        }
        return filtered;
    }

    private double calculateTotalMealCalories() {
        double sum = 0;
        for (MealEntry entry : mealEntries) {
            sum += entry.getTotalKalori();
        }
        return sum;
    }

    private double calculateTotalMealCost() {
        double sum = 0;
        for (MealEntry entry : mealEntries) {
            sum += entry.getTotalHarga();
        }
        return sum;
    }

    private void checkDatabaseConnectionAsync() {
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return DatabaseConnection.getInstance().testConnection();
            }

            @Override
            protected void done() {
                try {
                    boolean connected = get();
                    if (connected) {
                        dbStatusLabel.setText("DB: Terhubung (PostgreSQL)");
                        dbStatusLabel.setForeground(new Color(134, 239, 172));
                    } else {
                        dbStatusLabel.setText("DB: Mode Preview (Offline)");
                        dbStatusLabel.setForeground(new Color(253, 186, 116));
                    }
                } catch (Exception ex) {
                    dbStatusLabel.setText("DB: Mode Preview (Offline)");
                    dbStatusLabel.setForeground(new Color(253, 186, 116));
                }
            }
        };
        worker.execute();
    }

    // =========================================================================
    // HELPER UI & UTILITAS
    // =========================================================================
    private JPanel createBasePagePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(20, 22, 20, 22));
        return panel;
    }

    private JPanel createPageHeader(String title, JLabel subtitleLabel) {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 21));
        titleLabel.setForeground(new Color(24, 32, 48));

        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitleLabel.setForeground(MUTED_TEXT);

        header.add(titleLabel);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitleLabel);
        return header;
    }

    private JPanel createCardPanel(java.awt.LayoutManager layout) {
        JPanel card = new JPanel(layout);
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(14, 16, 14, 16)
        ));
        return card;
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, JLabel subLabel) {
        JPanel card = createCardPanel(null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        titleLbl.setForeground(MUTED_TEXT);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        subLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subLabel.setForeground(MUTED_TEXT);

        card.add(titleLbl);
        card.add(Box.createVerticalStrut(8));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(subLabel);
        return card;
    }

    private JPanel createWarningBanner(String message) {
        JPanel banner = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        banner.setBackground(WARNING_BG);
        banner.setBorder(BorderFactory.createLineBorder(DANGER_COLOR, 1));
        JLabel lbl = new JLabel(message);
        lbl.setForeground(DANGER_COLOR);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        banner.add(lbl);
        return banner;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component input) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(input, gbc);
    }

    private String formatRupiah(double amount) {
        long rounded = Math.round(amount);
        if (rounded < 0) {
            return "-Rp " + rupiahFormat.format(Math.abs(rounded));
        }
        return "Rp " + rupiahFormat.format(rounded);
    }

    private static double getActivityMultiplier(String aktivitas) {
        if ("Sedentari".equals(aktivitas)) {
            return 1.2;
        }
        if ("Ringan".equals(aktivitas)) {
            return 1.375;
        }
        if ("Berat".equals(aktivitas)) {
            return 1.725;
        }
        if ("Sangat Berat".equals(aktivitas)) {
            return 1.9;
        }
        return 1.55;
    }

    private static double adjustCaloriesForGoal(double tdee, String goal) {
        if ("Bulking".equals(goal)) {
            return tdee + 300.0;
        }
        if ("Cutting".equals(goal)) {
            return Math.max(1200.0, tdee - 400.0);
        }
        return tdee;
    }

    private static String getTodayIndonesianName() {
        DayOfWeek day = LocalDate.now().getDayOfWeek();
        switch (day) {
            case MONDAY:
                return "Senin";
            case TUESDAY:
                return "Selasa";
            case WEDNESDAY:
                return "Rabu";
            case THURSDAY:
                return "Kamis";
            case FRIDAY:
                return "Jumat";
            case SATURDAY:
                return "Sabtu";
            default:
                return "Minggu";
        }
    }

    // =========================================================================
    // INNER PREVIEW MODELS
    // =========================================================================
    private static class FoodCatalogItem {
        final int id;
        final String nama;
        final double harga;
        final double kalori;
        final double protein;
        final double karbo;
        final double lemak;
        final String satuanPorsi;

        FoodCatalogItem(int id, String nama, double harga, double kalori,
                        double protein, double karbo, double lemak, String satuanPorsi) {
            this.id = id;
            this.nama = nama;
            this.harga = harga;
            this.kalori = kalori;
            this.protein = protein;
            this.karbo = karbo;
            this.lemak = lemak;
            this.satuanPorsi = satuanPorsi;
        }

        @Override
        public String toString() {
            return nama + " (" + Math.round(kalori) + " kkal | Rp " + Math.round(harga) + ")";
        }
    }

    private static class MealEntry {
        final String waktuMakan;
        final FoodCatalogItem food;
        final double jumlahPorsi;

        MealEntry(String waktuMakan, FoodCatalogItem food, double jumlahPorsi) {
            this.waktuMakan = waktuMakan;
            this.food = food;
            this.jumlahPorsi = jumlahPorsi;
        }

        double getTotalKalori() {
            return food.kalori * jumlahPorsi;
        }

        double getTotalHarga() {
            return food.harga * jumlahPorsi;
        }
    }

    private static class WorkoutCatalogItem {
        final int id;
        final String nama;
        final String kategori;
        final String kesulitan;
        final String alat;
        final double kaloriTerbakar;

        WorkoutCatalogItem(int id, String nama, String kategori, String kesulitan,
                           String alat, double kaloriTerbakar) {
            this.id = id;
            this.nama = nama;
            this.kategori = kategori;
            this.kesulitan = kesulitan;
            this.alat = alat;
            this.kaloriTerbakar = kaloriTerbakar;
        }

        @Override
        public String toString() {
            return nama + " [" + kategori + " - " + alat + "]";
        }
    }

    private static class ScheduleEntry {
        final String hari;
        final WorkoutCatalogItem workout;
        final int jumlahSet;
        final int repetisi;
        final int durasiMenit;
        boolean selesai;

        ScheduleEntry(String hari, WorkoutCatalogItem workout, int jumlahSet,
                      int repetisi, int durasiMenit, boolean selesai) {
            this.hari = hari;
            this.workout = workout;
            this.jumlahSet = jumlahSet;
            this.repetisi = repetisi;
            this.durasiMenit = durasiMenit;
            this.selesai = selesai;
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Gunakan Look and Feel default bila gagal
        }

        SwingUtilities.invokeLater(() -> {
            MainApp app = new MainApp();
            app.setVisible(true);
        });
    }
}