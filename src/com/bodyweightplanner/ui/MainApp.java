package com.bodyweightplanner.ui;

import com.bodyweightplanner.dao.FoodDAO;
import com.bodyweightplanner.dao.MealPlanDAO;
import com.bodyweightplanner.dao.UserDAO;
import com.bodyweightplanner.dao.WorkoutDAO;
import com.bodyweightplanner.dao.WorkoutScheduleDAO;
import com.bodyweightplanner.dao.impl.FoodDAOImpl;
import com.bodyweightplanner.dao.impl.MealPlanDAOImpl;
import com.bodyweightplanner.dao.impl.UserDAOImpl;
import com.bodyweightplanner.dao.impl.WorkoutDAOImpl;
import com.bodyweightplanner.dao.impl.WorkoutScheduleDAOImpl;
import com.bodyweightplanner.model.Food;
import com.bodyweightplanner.model.GoalType;
import com.bodyweightplanner.model.MealPlan;
import com.bodyweightplanner.model.MealPlanItem;
import com.bodyweightplanner.model.User;
import com.bodyweightplanner.model.Workout;
import com.bodyweightplanner.model.WorkoutSchedule;
import com.bodyweightplanner.service.NutritionService;
import com.bodyweightplanner.service.ReportService;
import com.bodyweightplanner.service.UserService;
import com.bodyweightplanner.service.WorkoutService;
import com.bodyweightplanner.util.KoneksiDB;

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
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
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
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Antarmuka utama (GUI Java Swing) aplikasi desktop Bodyweight Planner.
 * Terintegrasi penuh dengan PostgreSQL melalui seluruh DAO dan Service.
 */
public class MainApp extends JFrame {

    private static final String CARD_DASHBOARD = "DASHBOARD";
    private static final String CARD_USERS = "USERS";
    private static final String CARD_FOODS = "FOODS";
    private static final String CARD_MEAL_PLAN = "MEAL_PLAN";
    private static final String CARD_WORKOUTS = "WORKOUTS";
    private static final String CARD_SCHEDULES = "SCHEDULES";
    private static final String CARD_REPORTS = "REPORTS";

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
    private static final String[] WAKTU_MAKAN = {
            "Sarapan", "Makan Siang", "Makan Malam", "Camilan"
    };
    private static final String[] TINGKAT_AKTIVITAS = {
            "Sedentari", "Ringan", "Sedang", "Berat", "Sangat Berat"
    };
    private static final String[] KATEGORI_WORKOUT = {
            "STRENGTH", "CARDIO", "CORE", "FLEXIBILITY"
    };
    private static final String[] LEVEL_WORKOUT = {
            "PEMULA", "MENENGAH", "LANJUTAN"
    };

    // Polymorphism: penggunaan interface DAO sebagai tipe variabel
    private final UserDAO userDAO = new UserDAOImpl();
    private final FoodDAO foodDAO = new FoodDAOImpl();
    private final MealPlanDAO mealPlanDAO = new MealPlanDAOImpl();
    private final WorkoutDAO workoutDAO = new WorkoutDAOImpl();
    private final WorkoutScheduleDAO scheduleDAO = new WorkoutScheduleDAOImpl();

    private final UserService userService = new UserService(userDAO);
    private final NutritionService nutritionService = new NutritionService(mealPlanDAO);
    private final WorkoutService workoutService = new WorkoutService(workoutDAO, scheduleDAO);
    private final ReportService reportService = new ReportService();

    private final NumberFormat rupiahFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    // Data cache dari database
    private List<User> cachedUsers = new ArrayList<>();
    private List<Food> cachedFoods = new ArrayList<>();
    private List<Workout> cachedWorkouts = new ArrayList<>();
    private List<ReportService.MealDetailRow> cachedMealDetails = new ArrayList<>();
    private List<WorkoutSchedule> cachedSchedules = new ArrayList<>();

    private User activeUser;
    private LocalDate activeDate = LocalDate.now();
    private MealPlan activeMealPlan;
    private boolean dbOnline = false;

    // Sidebar
    private final List<JButton> navButtons = new ArrayList<>();
    private JLabel dbStatusLabel;
    private JLabel sidebarUserLabel;

    // Dashboard
    private JComboBox<UserComboItem> cbDashUser;
    private JLabel dashHeaderSubLabel;
    private JLabel dashKaloriValueLabel;
    private JLabel dashKaloriSubLabel;
    private JLabel dashBudgetValueLabel;
    private JLabel dashBudgetSubLabel;
    private JLabel dashWorkoutValueLabel;
    private JLabel dashWorkoutSubLabel;
    private JPanel dashOverBudgetBanner;
    private DefaultTableModel dashWorkoutTableModel;

    // Users CRUD
    private int selectedUserId = -1;
    private JTextField txtUserSearch;
    private JTextField txtUserNama;
    private JTextField txtUserBerat;
    private JTextField txtUserTinggi;
    private JTextField txtUserUmur;
    private JComboBox<String> cbUserGender;
    private JComboBox<String> cbUserAktivitas;
    private JTextField txtUserBudget;
    private JComboBox<String> cbUserGoal;
    private JLabel lblUserKaloriInfo;
    private DefaultTableModel userTableModel;
    private JTable userTable;

    // Foods CRUD
    private int selectedFoodId = -1;
    private JTextField txtFoodSearch;
    private JTextField txtFoodNama;
    private JTextField txtFoodHarga;
    private JTextField txtFoodKalori;
    private JTextField txtFoodProtein;
    private JTextField txtFoodKarbo;
    private JTextField txtFoodLemak;
    private JTextField txtFoodSatuan;
    private DefaultTableModel foodTableModel;
    private JTable foodTable;

    // Meal Plan & Budget
    private JComboBox<UserComboItem> cbMealUser;
    private JTextField txtMealDate;
    private JComboBox<Food> cbMealFood;
    private JComboBox<String> cbMealWaktu;
    private JSpinner spMealPorsi;
    private DefaultTableModel mealTableModel;
    private JTable mealTable;
    private JLabel lblMealKalori;
    private JLabel lblMealBiaya;
    private JLabel lblMealStatus;
    private JPanel mealWarningBanner;

    // Workouts CRUD
    private int selectedWorkoutId = -1;
    private JTextField txtWorkoutSearch;
    private JComboBox<String> cbWorkoutFilterKat;
    private JTextField txtWorkoutNama;
    private JComboBox<String> cbWorkoutKategori;
    private JComboBox<String> cbWorkoutLevel;
    private JTextField txtWorkoutAlat;
    private JTextField txtWorkoutKalori;
    private DefaultTableModel workoutMasterTableModel;
    private JTable workoutMasterTable;

    // Workout Schedules CRUD
    private int selectedScheduleId = -1;
    private JComboBox<UserComboItem> cbSchedUser;
    private JComboBox<String> cbSchedFilterHari;
    private JComboBox<String> cbSchedHari;
    private JComboBox<Workout> cbSchedWorkout;
    private JSpinner spSchedSet;
    private JSpinner spSchedRep;
    private JSpinner spSchedDurasi;
    private DefaultTableModel scheduleTableModel;
    private JTable scheduleTable;
    private boolean updatingScheduleTable = false;

    // Reports (SQL JOIN)
    private JTextField txtRepNutriSearch;
    private JComboBox<String> cbRepNutriGoal;
    private DefaultTableModel repNutriTableModel;
    private JTextField txtRepWorkSearch;
    private JComboBox<String> cbRepWorkHari;
    private JComboBox<String> cbRepWorkStatus;
    private DefaultTableModel repWorkTableModel;

    public MainApp() {
        super("Bodyweight Planner - Aplikasi Desktop Java Swing & PostgreSQL");
        initFrame();
        connectAndLoadAll();
    }

    private void initFrame() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                KoneksiDB.closeConnection();
                dispose();
                System.exit(0);
            }
        });

        setSize(1200, 740);
        setMinimumSize(new Dimension(1024, 650));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        contentPanel.setBackground(CONTENT_BG);
        contentPanel.add(createDashboardPanel(), CARD_DASHBOARD);
        contentPanel.add(createUsersPanel(), CARD_USERS);
        contentPanel.add(createFoodsPanel(), CARD_FOODS);
        contentPanel.add(createMealPlanPanel(), CARD_MEAL_PLAN);
        contentPanel.add(createWorkoutsPanel(), CARD_WORKOUTS);
        contentPanel.add(createSchedulesPanel(), CARD_SCHEDULES);
        contentPanel.add(createReportsPanel(), CARD_REPORTS);
        add(contentPanel, BorderLayout.CENTER);

        switchCard(CARD_DASHBOARD, 0);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(240, 0));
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
        sidebar.add(Box.createVerticalStrut(22));

        addNavButton(sidebar, "Dashboard Ringkasan", CARD_DASHBOARD, 0);
        sidebar.add(Box.createVerticalStrut(6));
        addNavButton(sidebar, "1. Data User & Kalori", CARD_USERS, 1);
        sidebar.add(Box.createVerticalStrut(6));
        addNavButton(sidebar, "2. Katalog Makanan", CARD_FOODS, 2);
        sidebar.add(Box.createVerticalStrut(6));
        addNavButton(sidebar, "3. Rencana Makan", CARD_MEAL_PLAN, 3);
        sidebar.add(Box.createVerticalStrut(6));
        addNavButton(sidebar, "4. Katalog Workout", CARD_WORKOUTS, 4);
        sidebar.add(Box.createVerticalStrut(6));
        addNavButton(sidebar, "5. Jadwal Workout", CARD_SCHEDULES, 5);
        sidebar.add(Box.createVerticalStrut(6));
        addNavButton(sidebar, "6. Laporan (SQL JOIN)", CARD_REPORTS, 6);

        sidebar.add(Box.createVerticalGlue());

        JButton btnReconnect = new JButton("Refresh / Cek DB");
        btnReconnect.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnReconnect.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btnReconnect.addActionListener(e -> connectAndLoadAll());
        sidebar.add(btnReconnect);
        sidebar.add(Box.createVerticalStrut(10));

        sidebarUserLabel = new JLabel("User Aktif: -");
        sidebarUserLabel.setForeground(SIDEBAR_TEXT);
        sidebarUserLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sidebarUserLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        dbStatusLabel = new JLabel("DB: Memeriksa...");
        dbStatusLabel.setForeground(new Color(255, 213, 128));
        dbStatusLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        dbStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(sidebarUserLabel);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(dbStatusLabel);

        return sidebar;
    }

    private void addNavButton(JPanel sidebar, String text, String cardName, int index) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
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
        if (dbOnline) {
            if (CARD_DASHBOARD.equals(cardName)) {
                refreshDashboard();
            } else if (CARD_MEAL_PLAN.equals(cardName)) {
                refreshMealPlanTable();
            } else if (CARD_SCHEDULES.equals(cardName)) {
                refreshScheduleTable();
            } else if (CARD_REPORTS.equals(cardName)) {
                refreshReports();
            }
        }
    }

    private void connectAndLoadAll() {
        dbOnline = KoneksiDB.testConnection();
        if (dbOnline) {
            dbStatusLabel.setText("DB: Terhubung (PostgreSQL)");
            dbStatusLabel.setForeground(new Color(134, 239, 172));
            reloadUsersAndSelectors();
            reloadFoods();
            reloadWorkouts();
            refreshMealPlanTable();
            refreshScheduleTable();
            refreshDashboard();
            refreshReports();
        } else {
            dbStatusLabel.setText("DB: Tidak Terhubung");
            dbStatusLabel.setForeground(new Color(252, 165, 165));
            showError(
                    "Koneksi Database Gagal",
                    "Tidak dapat terhubung ke PostgreSQL (" + KoneksiDB.getUrl() + ").\n"
                            + "Pastikan PostgreSQL/Docker aktif, schema.sql sudah dijalankan,\n"
                            + "dan db.properties sesuai konfigurasi lokal Anda."
            );
        }
    }

    private void syncActiveUserToSelectors() {
        if (activeUser == null) {
            sidebarUserLabel.setText("User Aktif: (Belum ada)");
            return;
        }
        sidebarUserLabel.setText("User: " + activeUser.getNama() + " (" + activeUser.getTipeGoal() + ")");
        selectUserInCombo(cbDashUser, activeUser.getId());
        selectUserInCombo(cbMealUser, activeUser.getId());
        selectUserInCombo(cbSchedUser, activeUser.getId());
    }

    private boolean syncingCombos = false;

    private void reloadUsersAndSelectors() {
        if (!dbOnline) {
            return;
        }
        try {
            int keepId = activeUser != null ? activeUser.getId() : -1;
            cachedUsers = userService.getAllUsers();
            syncingCombos = true;
            cbDashUser.removeAllItems();
            cbMealUser.removeAllItems();
            cbSchedUser.removeAllItems();
            activeUser = null;

            for (User u : cachedUsers) {
                UserComboItem item = new UserComboItem(u);
                cbDashUser.addItem(item);
                cbMealUser.addItem(item);
                cbSchedUser.addItem(item);
                if (u.getId() == keepId) {
                    activeUser = u;
                }
            }
            if (activeUser == null && !cachedUsers.isEmpty()) {
                activeUser = cachedUsers.get(0);
            }
            syncActiveUserToSelectors();
            syncingCombos = false;
            refreshUserTable();
        } catch (SQLException ex) {
            syncingCombos = false;
            showError("Gagal Memuat Data User", "Terjadi kesalahan saat membaca tabel users: " + ex.getMessage());
        }
    }

    private void selectUserInCombo(JComboBox<UserComboItem> combo, int userId) {
        if (combo == null) {
            return;
        }
        for (int i = 0; i < combo.getItemCount(); i++) {
            UserComboItem item = combo.getItemAt(i);
            if (item != null && item.user.getId() == userId) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void onActiveUserChanged(JComboBox<UserComboItem> source) {
        if (syncingCombos) {
            return;
        }
        UserComboItem selected = (UserComboItem) source.getSelectedItem();
        if (selected == null) {
            return;
        }
        activeUser = selected.user;
        syncingCombos = true;
        syncActiveUserToSelectors();
        syncingCombos = false;
        refreshMealPlanTable();
        refreshScheduleTable();
        refreshDashboard();
    }

    // =========================================================================
    // HALAMAN 0: DASHBOARD RINGKASAN
    // =========================================================================
    private JPanel createDashboardPanel() {
        JPanel panel = createBasePagePanel();

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        dashHeaderSubLabel = new JLabel("Memuat data...");
        north.add(createPageHeader("Dashboard Ringkasan Harian", dashHeaderSubLabel), BorderLayout.WEST);

        JPanel userPick = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        userPick.setOpaque(false);
        userPick.add(new JLabel("User Aktif:"));
        cbDashUser = new JComboBox<>();
        cbDashUser.setPreferredSize(new Dimension(210, 28));
        cbDashUser.addActionListener(e -> onActiveUserChanged(cbDashUser));
        userPick.add(cbDashUser);
        north.add(userPick, BorderLayout.EAST);

        panel.add(north, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);

        JPanel topStack = new JPanel();
        topStack.setOpaque(false);
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));

        JPanel kpiGrid = new JPanel(new GridLayout(1, 3, 14, 0));
        kpiGrid.setOpaque(false);

        dashKaloriValueLabel = new JLabel("-");
        dashKaloriSubLabel = new JLabel("-");
        kpiGrid.add(createKpiCard("Sisa Kuota Kalori", dashKaloriValueLabel, dashKaloriSubLabel));

        dashBudgetValueLabel = new JLabel("-");
        dashBudgetSubLabel = new JLabel("-");
        kpiGrid.add(createKpiCard("Sisa Budget Makan", dashBudgetValueLabel, dashBudgetSubLabel));

        dashWorkoutValueLabel = new JLabel("-");
        dashWorkoutSubLabel = new JLabel("-");
        kpiGrid.add(createKpiCard("Progres Workout Hari Ini", dashWorkoutValueLabel, dashWorkoutSubLabel));

        topStack.add(kpiGrid);

        dashOverBudgetBanner = createWarningBanner(
                "PERINGATAN: Total biaya rencana makan hari ini melebihi budget harian user! Sesuaikan di menu Rencana Makan."
        );
        dashOverBudgetBanner.setVisible(false);
        topStack.add(Box.createVerticalStrut(10));
        topStack.add(dashOverBudgetBanner);

        center.add(topStack, BorderLayout.NORTH);

        JPanel tableCard = createCardPanel(new BorderLayout(0, 10));
        JLabel tableTitle = new JLabel("Jadwal Workout Hari Ini (" + getTodayIndonesianName() + ")");
        tableTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        tableCard.add(tableTitle, BorderLayout.NORTH);

        dashWorkoutTableModel = new DefaultTableModel(
                new String[]{"Gerakan", "Set", "Repetisi", "Durasi (mnt)", "Kalori Terbakar", "Status"}, 0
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
        JButton b1 = new JButton("Kelola User");
        b1.addActionListener(e -> switchCard(CARD_USERS, 1));
        JButton b2 = new JButton("Rencana Makan");
        b2.addActionListener(e -> switchCard(CARD_MEAL_PLAN, 3));
        JButton b3 = new JButton("Jadwal Workout");
        b3.addActionListener(e -> switchCard(CARD_SCHEDULES, 5));
        JButton b4 = new JButton("Lihat Laporan JOIN");
        b4.addActionListener(e -> switchCard(CARD_REPORTS, 6));
        quickNav.add(b1);
        quickNav.add(b2);
        quickNav.add(b3);
        quickNav.add(b4);
        tableCard.add(quickNav, BorderLayout.SOUTH);

        center.add(tableCard, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private void refreshDashboard() {
        if (!dbOnline || activeUser == null) {
            dashHeaderSubLabel.setText("Belum ada data user atau koneksi database belum aktif.");
            dashKaloriValueLabel.setText("-");
            dashBudgetValueLabel.setText("-");
            dashWorkoutValueLabel.setText("-");
            dashOverBudgetBanner.setVisible(false);
            dashWorkoutTableModel.setRowCount(0);
            return;
        }

        try {
            dashHeaderSubLabel.setText(
                    "User: " + activeUser.getNama()
                            + " | Goal: " + activeUser.getTipeGoal()
                            + " | Tanggal: " + activeDate
            );

            MealPlan plan = mealPlanDAO.findByUserAndDate(activeUser.getId(), activeDate);
            double totalKalori = plan != null ? plan.getTotalKalori() : 0.0;
            double totalBiaya = plan != null ? plan.getTotalBiaya() : 0.0;
            double sisaKalori = activeUser.getTargetKaloriHarian() - totalKalori;
            double sisaBudget = activeUser.getBudgetMakanHarian() - totalBiaya;

            dashKaloriValueLabel.setText(Math.round(sisaKalori) + " kkal");
            dashKaloriValueLabel.setForeground(sisaKalori >= 0 ? SUCCESS_COLOR : DANGER_COLOR);
            dashKaloriSubLabel.setText("Terpakai " + Math.round(totalKalori) + " / "
                    + Math.round(activeUser.getTargetKaloriHarian()) + " kkal");

            boolean overBudget = sisaBudget < 0;
            dashBudgetValueLabel.setText(formatRupiah(sisaBudget));
            dashBudgetValueLabel.setForeground(overBudget ? DANGER_COLOR : SUCCESS_COLOR);
            dashBudgetSubLabel.setText("Terpakai " + formatRupiah(totalBiaya) + " / "
                    + formatRupiah(activeUser.getBudgetMakanHarian()));
            dashOverBudgetBanner.setVisible(overBudget);

            String today = getTodayIndonesianName();
            List<WorkoutSchedule> todayList = workoutService.getSchedulesByUserAndDay(activeUser.getId(), today);
            dashWorkoutTableModel.setRowCount(0);
            int done = 0;
            for (WorkoutSchedule ws : todayList) {
                if (ws.isStatusSelesai()) {
                    done++;
                }
                dashWorkoutTableModel.addRow(new Object[]{
                        ws.getNamaWorkout(),
                        ws.getJumlahSet(),
                        ws.getRepetisi(),
                        ws.getDurasiMenit(),
                        Math.round(ws.getKaloriPerSesi()) + " kkal",
                        ws.isStatusSelesai() ? "Selesai" : "Belum"
                });
            }
            dashWorkoutValueLabel.setText(done + " / " + todayList.size() + " Latihan");
            dashWorkoutValueLabel.setForeground((!todayList.isEmpty() && done == todayList.size())
                    ? SUCCESS_COLOR : new Color(33, 41, 57));
            dashWorkoutSubLabel.setText("Total kalori terbakar selesai: "
                    + Math.round(workoutService.calculateTotalCaloriesBurned(activeUser.getId())) + " kkal");
        } catch (SQLException ex) {
            showError("Gagal Memuat Dashboard", ex.getMessage());
        }
    }

    // =========================================================================
    // HALAMAN 1: DATA USER & KALKULATOR KALORI (CRUD)
    // =========================================================================
    private JPanel createUsersPanel() {
        JPanel panel = createBasePagePanel();
        panel.add(createPageHeader(
                "Kelola Data User & Kalkulator Kalori",
                new JLabel("CRUD tabel users dengan perhitungan otomatis BMR/TDEE via UserService.")
        ), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        JPanel formCard = createCardPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtUserNama = new JTextField(16);
        txtUserBerat = new JTextField(8);
        txtUserTinggi = new JTextField(8);
        txtUserUmur = new JTextField(6);
        cbUserGender = new JComboBox<>(new String[]{"L", "P"});
        cbUserAktivitas = new JComboBox<>(TINGKAT_AKTIVITAS);
        cbUserAktivitas.setSelectedItem("Sedang");
        txtUserBudget = new JTextField(10);
        cbUserGoal = new JComboBox<>(new String[]{"Bulking", "Cutting", "Maintain"});

        addGridField(formCard, gbc, 0, 0, "Nama:", txtUserNama);
        addGridField(formCard, gbc, 2, 0, "Berat (kg):", txtUserBerat);
        addGridField(formCard, gbc, 4, 0, "Tinggi (cm):", txtUserTinggi);
        addGridField(formCard, gbc, 0, 1, "Umur:", txtUserUmur);
        addGridField(formCard, gbc, 2, 1, "Gender:", cbUserGender);
        addGridField(formCard, gbc, 4, 1, "Aktivitas:", cbUserAktivitas);
        addGridField(formCard, gbc, 0, 2, "Budget (Rp):", txtUserBudget);
        addGridField(formCard, gbc, 2, 2, "Goal:", cbUserGoal);

        lblUserKaloriInfo = new JLabel("Target kalori dihitung otomatis saat Tambah/Ubah.");
        lblUserKaloriInfo.setForeground(MUTED_TEXT);
        gbc.gridx = 4;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        formCard.add(lblUserKaloriInfo, gbc);
        gbc.gridwidth = 1;

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        btnRow.setOpaque(false);
        JButton btnAdd = primaryButton("Tambah User");
        btnAdd.addActionListener(e -> handleAddUser());
        JButton btnUpdate = new JButton("Ubah Terpilih");
        btnUpdate.addActionListener(e -> handleUpdateUser());
        JButton btnDelete = new JButton("Hapus Terpilih");
        btnDelete.addActionListener(e -> handleDeleteUser());
        JButton btnClear = new JButton("Reset Form");
        btnClear.addActionListener(e -> clearUserForm());
        btnRow.add(btnAdd);
        btnRow.add(btnUpdate);
        btnRow.add(btnDelete);
        btnRow.add(btnClear);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 6;
        formCard.add(btnRow, gbc);

        center.add(formCard, BorderLayout.NORTH);

        JPanel tableCard = createCardPanel(new BorderLayout(0, 8));
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Cari Nama:"));
        txtUserSearch = new JTextField(20);
        JButton btnSearch = new JButton("Cari");
        btnSearch.addActionListener(e -> refreshUserTable());
        JButton btnResetSearch = new JButton("Reset");
        btnResetSearch.addActionListener(e -> {
            txtUserSearch.setText("");
            refreshUserTable();
        });
        searchBar.add(txtUserSearch);
        searchBar.add(btnSearch);
        searchBar.add(btnResetSearch);
        tableCard.add(searchBar, BorderLayout.NORTH);

        userTableModel = new DefaultTableModel(
                new String[]{"ID", "Nama", "Berat", "Tinggi", "Umur", "JK", "Aktivitas", "Goal", "Target Kalori", "Budget"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(userTableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userTable.setRowHeight(25);
        userTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && userTable.getSelectedRow() >= 0) {
                fillUserFormFromRow(userTable.getSelectedRow());
            }
        });
        tableCard.add(new JScrollPane(userTable), BorderLayout.CENTER);

        center.add(tableCard, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private void refreshUserTable() {
        userTableModel.setRowCount(0);
        String kw = txtUserSearch == null ? "" : txtUserSearch.getText().trim().toLowerCase();
        for (User u : cachedUsers) {
            if (!kw.isEmpty() && !u.getNama().toLowerCase().contains(kw)) {
                continue;
            }
            userTableModel.addRow(new Object[]{
                    u.getId(),
                    u.getNama(),
                    u.getBeratBadan() + " kg",
                    u.getTinggiBadan() + " cm",
                    u.getUmur(),
                    u.getJenisKelamin(),
                    u.getTingkatAktivitas(),
                    u.getTipeGoal().getDbValue(),
                    Math.round(u.getTargetKaloriHarian()) + " kkal",
                    formatRupiah(u.getBudgetMakanHarian())
            });
        }
    }

    private void fillUserFormFromRow(int row) {
        int id = (int) userTableModel.getValueAt(row, 0);
        for (User u : cachedUsers) {
            if (u.getId() == id) {
                selectedUserId = u.getId();
                txtUserNama.setText(u.getNama());
                txtUserBerat.setText(String.valueOf(u.getBeratBadan()));
                txtUserTinggi.setText(String.valueOf(u.getTinggiBadan()));
                txtUserUmur.setText(String.valueOf(u.getUmur()));
                cbUserGender.setSelectedItem(u.getJenisKelamin());
                cbUserAktivitas.setSelectedItem(u.getTingkatAktivitas());
                txtUserBudget.setText(String.valueOf((long) u.getBudgetMakanHarian()));
                cbUserGoal.setSelectedItem(u.getTipeGoal().getDbValue());
                lblUserKaloriInfo.setText("Target Kalori Saat Ini: " + Math.round(u.getTargetKaloriHarian()) + " kkal");
                break;
            }
        }
    }

    private void clearUserForm() {
        selectedUserId = -1;
        txtUserNama.setText("");
        txtUserBerat.setText("");
        txtUserTinggi.setText("");
        txtUserUmur.setText("");
        txtUserBudget.setText("");
        cbUserGender.setSelectedIndex(0);
        cbUserAktivitas.setSelectedItem("Sedang");
        cbUserGoal.setSelectedIndex(0);
        lblUserKaloriInfo.setText("Target kalori dihitung otomatis saat Tambah/Ubah.");
        userTable.clearSelection();
    }

    private void handleAddUser() {
        if (!ensureDbOnline()) {
            return;
        }
        try {
            User user = buildUserFromForm(0);
            userService.registerUser(user);
            activeUser = user;
            reloadUsersAndSelectors();
            refreshDashboard();
            refreshReports();
            clearUserForm();
            showInfo("Berhasil", "User '" + user.getNama() + "' ditambahkan.\nTarget kalori otomatis: "
                    + Math.round(user.getTargetKaloriHarian()) + " kkal.");
        } catch (IllegalArgumentException ex) {
            showWarn("Validasi User", ex.getMessage());
        } catch (SQLException ex) {
            showError("Gagal Menyimpan User", ex.getMessage());
        }
    }

    private void handleUpdateUser() {
        if (!ensureDbOnline()) {
            return;
        }
        if (selectedUserId <= 0) {
            showWarn("Pilih Data", "Pilih salah satu baris user di tabel terlebih dahulu.");
            return;
        }
        try {
            User user = buildUserFromForm(selectedUserId);
            userService.updateUserProfile(user);
            reloadUsersAndSelectors();
            refreshDashboard();
            refreshReports();
            showInfo("Berhasil", "Profil user '" + user.getNama() + "' diperbarui.\nTarget kalori baru: "
                    + Math.round(user.getTargetKaloriHarian()) + " kkal.");
        } catch (IllegalArgumentException ex) {
            showWarn("Validasi User", ex.getMessage());
        } catch (SQLException ex) {
            showError("Gagal Mengubah User", ex.getMessage());
        }
    }

    private void handleDeleteUser() {
        if (!ensureDbOnline()) {
            return;
        }
        if (selectedUserId <= 0) {
            showWarn("Pilih Data", "Pilih user yang ingin dihapus terlebih dahulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus user terpilih? Rencana makan & jadwal workout milik user ini juga akan terhapus (CASCADE).",
                "Konfirmasi Hapus User",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (userService.deleteUser(selectedUserId)) {
                clearUserForm();
                reloadUsersAndSelectors();
                refreshMealPlanTable();
                refreshScheduleTable();
                refreshDashboard();
                refreshReports();
                showInfo("Berhasil", "Data user berhasil dihapus.");
            } else {
                showWarn("Tidak Ditemukan", "User tidak ditemukan di database.");
            }
        } catch (SQLException ex) {
            showError("Gagal Menghapus User", ex.getMessage());
        }
    }

    private User buildUserFromForm(int id) {
        String nama = txtUserNama.getText().trim();
        double berat = parsePositiveDouble(txtUserBerat.getText(), "Berat badan");
        double tinggi = parsePositiveDouble(txtUserTinggi.getText(), "Tinggi badan");
        int age = parsePositiveInt(txtUserUmur.getText(), "Umur");
        double budget = parseNonNegativeDouble(txtUserBudget.getText(), "Budget makan harian");
        String jk = (String) cbUserGender.getSelectedItem();
        String aktivitas = (String) cbUserAktivitas.getSelectedItem();
        GoalType goal = GoalType.fromString((String) cbUserGoal.getSelectedItem());

        User u = new User(nama, berat, tinggi, age, jk, aktivitas, budget, goal);
        if (id > 0) {
            u.setId(id);
        }
        return u;
    }

    // =========================================================================
    // HALAMAN 2: KATALOG MAKANAN (CRUD)
    // =========================================================================
    private JPanel createFoodsPanel() {
        JPanel panel = createBasePagePanel();
        panel.add(createPageHeader(
                "Katalog Makanan Lokal",
                new JLabel("CRUD tabel foods dengan validasi nilai nutrisi dan proteksi FK saat hapus.")
        ), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        JPanel formCard = createCardPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtFoodNama = new JTextField(16);
        txtFoodHarga = new JTextField(10);
        txtFoodKalori = new JTextField(8);
        txtFoodProtein = new JTextField(6);
        txtFoodKarbo = new JTextField(6);
        txtFoodLemak = new JTextField(6);
        txtFoodSatuan = new JTextField(12);

        addGridField(formCard, gbc, 0, 0, "Nama:", txtFoodNama);
        addGridField(formCard, gbc, 2, 0, "Harga (Rp):", txtFoodHarga);
        addGridField(formCard, gbc, 4, 0, "Satuan:", txtFoodSatuan);
        addGridField(formCard, gbc, 0, 1, "Kalori:", txtFoodKalori);
        addGridField(formCard, gbc, 2, 1, "Protein (g):", txtFoodProtein);
        addGridField(formCard, gbc, 4, 1, "Karbo (g):", txtFoodKarbo);
        addGridField(formCard, gbc, 0, 2, "Lemak (g):", txtFoodLemak);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        btnRow.setOpaque(false);
        JButton btnAdd = primaryButton("Tambah Makanan");
        btnAdd.addActionListener(e -> handleAddFood());
        JButton btnUpdate = new JButton("Ubah Terpilih");
        btnUpdate.addActionListener(e -> handleUpdateFood());
        JButton btnDelete = new JButton("Hapus Terpilih");
        btnDelete.addActionListener(e -> handleDeleteFood());
        JButton btnClear = new JButton("Reset Form");
        btnClear.addActionListener(e -> clearFoodForm());
        btnRow.add(btnAdd);
        btnRow.add(btnUpdate);
        btnRow.add(btnDelete);
        btnRow.add(btnClear);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 6;
        formCard.add(btnRow, gbc);

        center.add(formCard, BorderLayout.NORTH);

        JPanel tableCard = createCardPanel(new BorderLayout(0, 8));
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Cari Makanan:"));
        txtFoodSearch = new JTextField(20);
        JButton btnSearch = new JButton("Cari");
        btnSearch.addActionListener(e -> refreshFoodTable());
        JButton btnResetSearch = new JButton("Reset");
        btnResetSearch.addActionListener(e -> {
            txtFoodSearch.setText("");
            refreshFoodTable();
        });
        searchBar.add(txtFoodSearch);
        searchBar.add(btnSearch);
        searchBar.add(btnResetSearch);
        tableCard.add(searchBar, BorderLayout.NORTH);

        foodTableModel = new DefaultTableModel(
                new String[]{"ID", "Nama Makanan", "Harga", "Kalori", "Protein", "Karbo", "Lemak", "Satuan Porsi"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        foodTable = new JTable(foodTableModel);
        foodTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        foodTable.setRowHeight(25);
        foodTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && foodTable.getSelectedRow() >= 0) {
                fillFoodFormFromRow(foodTable.getSelectedRow());
            }
        });
        tableCard.add(new JScrollPane(foodTable), BorderLayout.CENTER);

        center.add(tableCard, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private void reloadFoods() {
        if (!dbOnline) {
            return;
        }
        cachedFoods = foodDAO.getAll();
        cbMealFood.removeAllItems();
        for (Food f : cachedFoods) {
            cbMealFood.addItem(f);
        }
        refreshFoodTable();
    }

    private void refreshFoodTable() {
        foodTableModel.setRowCount(0);
        String kw = txtFoodSearch == null ? "" : txtFoodSearch.getText().trim().toLowerCase();
        for (Food f : cachedFoods) {
            if (!kw.isEmpty() && !f.getNamaMakanan().toLowerCase().contains(kw)) {
                continue;
            }
            foodTableModel.addRow(new Object[]{
                    f.getId(),
                    f.getNamaMakanan(),
                    formatRupiah(f.getHargaEstimasi()),
                    f.getKalori() + " kkal",
                    f.getProtein() + " g",
                    f.getKarbo() + " g",
                    f.getLemak() + " g",
                    f.getSatuanPorsi()
            });
        }
    }

    private void fillFoodFormFromRow(int row) {
        int id = (int) foodTableModel.getValueAt(row, 0);
        for (Food f : cachedFoods) {
            if (f.getId() == id) {
                selectedFoodId = f.getId();
                txtFoodNama.setText(f.getNamaMakanan());
                txtFoodHarga.setText(String.valueOf((long) f.getHargaEstimasi()));
                txtFoodKalori.setText(String.valueOf(f.getKalori()));
                txtFoodProtein.setText(String.valueOf(f.getProtein()));
                txtFoodKarbo.setText(String.valueOf(f.getKarbo()));
                txtFoodLemak.setText(String.valueOf(f.getLemak()));
                txtFoodSatuan.setText(f.getSatuanPorsi());
                break;
            }
        }
    }

    private void clearFoodForm() {
        selectedFoodId = -1;
        txtFoodNama.setText("");
        txtFoodHarga.setText("");
        txtFoodKalori.setText("");
        txtFoodProtein.setText("");
        txtFoodKarbo.setText("");
        txtFoodLemak.setText("");
        txtFoodSatuan.setText("");
        foodTable.clearSelection();
    }

    private void handleAddFood() {
        if (!ensureDbOnline()) {
            return;
        }
        try {
            Food food = buildFoodFromForm(0);
            if (foodDAO.insert(food)) {
                reloadFoods();
                clearFoodForm();
                showInfo("Berhasil", "Makanan '" + food.getNamaMakanan() + "' ditambahkan ke katalog.");
            } else {
                showError("Gagal Menambah", "Data makanan gagal disimpan ke database.");
            }
        } catch (IllegalArgumentException ex) {
            showWarn("Validasi Makanan", ex.getMessage());
        }
    }

    private void handleUpdateFood() {
        if (!ensureDbOnline()) {
            return;
        }
        if (selectedFoodId <= 0) {
            showWarn("Pilih Data", "Pilih makanan di tabel yang ingin diubah.");
            return;
        }
        try {
            Food food = buildFoodFromForm(selectedFoodId);
            if (foodDAO.update(food)) {
                reloadFoods();
                refreshMealPlanTable();
                refreshDashboard();
                showInfo("Berhasil", "Data makanan berhasil diperbarui.");
            } else {
                showError("Gagal Mengubah", "Makanan gagal diperbarui di database.");
            }
        } catch (IllegalArgumentException ex) {
            showWarn("Validasi Makanan", ex.getMessage());
        }
    }

    private void handleDeleteFood() {
        if (!ensureDbOnline()) {
            return;
        }
        if (selectedFoodId <= 0) {
            showWarn("Pilih Data", "Pilih makanan di tabel yang ingin dihapus.");
            return;
        }
        if (foodDAO.delete(selectedFoodId)) {
            clearFoodForm();
            reloadFoods();
            showInfo("Berhasil", "Data makanan berhasil dihapus.");
        } else {
            showWarn(
                    "Tidak Dapat Dihapus",
                    "Makanan gagal dihapus karena masih dipakai di rencana makan user (Foreign Key RESTRICT) atau tidak ditemukan."
            );
        }
    }

    private Food buildFoodFromForm(int id) {
        String nama = txtFoodNama.getText().trim();
        double harga = parseNonNegativeDouble(txtFoodHarga.getText(), "Harga estimasi");
        double kalori = parseNonNegativeDouble(txtFoodKalori.getText(), "Kalori");
        double protein = parseNonNegativeDouble(txtFoodProtein.getText(), "Protein");
        double karbo = parseNonNegativeDouble(txtFoodKarbo.getText(), "Karbohidrat");
        double lemak = parseNonNegativeDouble(txtFoodLemak.getText(), "Lemak");
        String satuan = txtFoodSatuan.getText().trim();

        Food f = new Food(nama, harga, kalori, protein, karbo, lemak, satuan);
        if (id > 0) {
            f.setId(id);
        }
        return f;
    }

    // =========================================================================
    // HALAMAN 3: RENCANA MAKAN & VALIDASI BUDGET
    // =========================================================================
    private JPanel createMealPlanPanel() {
        JPanel panel = createBasePagePanel();
        panel.add(createPageHeader(
                "Rencana Makan & Validasi Budget",
                new JLabel("Menggunakan MealPlanDAO & NutritionService untuk hitung total kalori, biaya, dan peringatan over-budget.")
        ), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);

        JPanel topStack = new JPanel();
        topStack.setOpaque(false);
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));

        JPanel contextBar = createCardPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        contextBar.add(new JLabel("User:"));
        cbMealUser = new JComboBox<>();
        cbMealUser.setPreferredSize(new Dimension(200, 26));
        cbMealUser.addActionListener(e -> onActiveUserChanged(cbMealUser));
        contextBar.add(cbMealUser);
        contextBar.add(new JLabel("Tanggal (YYYY-MM-DD):"));
        txtMealDate = new JTextField(activeDate.toString(), 10);
        JButton btnLoadDate = new JButton("Muat Tanggal");
        btnLoadDate.addActionListener(e -> handleChangeMealDate());
        contextBar.add(txtMealDate);
        contextBar.add(btnLoadDate);
        topStack.add(contextBar);
        topStack.add(Box.createVerticalStrut(8));

        JPanel formCard = createCardPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        cbMealFood = new JComboBox<>();
        cbMealFood.setPreferredSize(new Dimension(250, 26));
        cbMealWaktu = new JComboBox<>(WAKTU_MAKAN);
        spMealPorsi = new JSpinner(new SpinnerNumberModel(1.0, 0.5, 10.0, 0.5));
        spMealPorsi.setPreferredSize(new Dimension(60, 26));
        JButton btnAdd = primaryButton("Tambah Item");
        btnAdd.addActionListener(e -> handleAddMealItem());
        JButton btnUpdate = new JButton("Ubah Item Terpilih");
        btnUpdate.addActionListener(e -> handleUpdateMealItem());
        JButton btnDel = new JButton("Hapus Item");
        btnDel.addActionListener(e -> handleDeleteMealItem());

        formCard.add(new JLabel("Makanan:"));
        formCard.add(cbMealFood);
        formCard.add(new JLabel("Waktu:"));
        formCard.add(cbMealWaktu);
        formCard.add(new JLabel("Porsi:"));
        formCard.add(spMealPorsi);
        formCard.add(btnAdd);
        formCard.add(btnUpdate);
        formCard.add(btnDel);
        topStack.add(formCard);

        mealWarningBanner = createWarningBanner(
                "PERINGATAN OVER BUDGET: Total biaya rencana makan melebihi budget harian user!"
        );
        mealWarningBanner.setVisible(false);
        topStack.add(Box.createVerticalStrut(8));
        topStack.add(mealWarningBanner);

        center.add(topStack, BorderLayout.NORTH);

        JPanel tableCard = createCardPanel(new BorderLayout(0, 8));
        mealTableModel = new DefaultTableModel(
                new String[]{"ID", "Waktu Makan", "Nama Makanan", "Satuan", "Porsi", "Subtotal Kalori", "Subtotal Harga"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        mealTable = new JTable(mealTableModel);
        mealTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        mealTable.setRowHeight(25);
        mealTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && mealTable.getSelectedRow() >= 0) {
                ReportService.MealDetailRow d = cachedMealDetails.get(mealTable.getSelectedRow());
                cbMealWaktu.setSelectedItem(d.waktuMakan);
                spMealPorsi.setValue(d.jumlahPorsi);
                for (int i = 0; i < cbMealFood.getItemCount(); i++) {
                    if (cbMealFood.getItemAt(i).getId() == d.foodId) {
                        cbMealFood.setSelectedIndex(i);
                        break;
                    }
                }
            }
        });
        tableCard.add(new JScrollPane(mealTable), BorderLayout.CENTER);

        JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 4));
        summary.setOpaque(false);
        lblMealKalori = new JLabel("-");
        lblMealKalori.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblMealBiaya = new JLabel("-");
        lblMealBiaya.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblMealStatus = new JLabel("-");
        lblMealStatus.setFont(new Font("SansSerif", Font.BOLD, 13));
        summary.add(lblMealKalori);
        summary.add(lblMealBiaya);
        summary.add(lblMealStatus);
        tableCard.add(summary, BorderLayout.SOUTH);

        center.add(tableCard, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private void handleChangeMealDate() {
        try {
            activeDate = LocalDate.parse(txtMealDate.getText().trim());
            refreshMealPlanTable();
            refreshDashboard();
        } catch (DateTimeParseException ex) {
            showWarn("Format Tanggal", "Gunakan format tanggal YYYY-MM-DD (contoh: " + LocalDate.now() + ").");
        }
    }

    private void refreshMealPlanTable() {
        mealTableModel.setRowCount(0);
        cachedMealDetails = new ArrayList<>();
        activeMealPlan = null;

        if (!dbOnline || activeUser == null) {
            lblMealKalori.setText("Total Kalori: -");
            lblMealBiaya.setText("Total Biaya: -");
            lblMealStatus.setText("Status: -");
            mealWarningBanner.setVisible(false);
            return;
        }

        try {
            activeMealPlan = mealPlanDAO.findByUserAndDate(activeUser.getId(), activeDate);
            double totalKal = 0.0;
            double totalBiaya = 0.0;

            if (activeMealPlan != null) {
                cachedMealDetails = reportService.getMealDetails(activeMealPlan.getId());
                for (ReportService.MealDetailRow d : cachedMealDetails) {
                    mealTableModel.addRow(new Object[]{
                            d.itemId,
                            d.waktuMakan,
                            d.namaMakanan,
                            d.satuanPorsi,
                            d.jumlahPorsi,
                            Math.round(d.subtotalKalori) + " kkal",
                            formatRupiah(d.subtotalHarga)
                    });
                }
                totalKal = activeMealPlan.getTotalKalori();
                totalBiaya = activeMealPlan.getTotalBiaya();
            }

            lblMealKalori.setText("Total Kalori: " + Math.round(totalKal) + " / "
                    + Math.round(activeUser.getTargetKaloriHarian()) + " kkal");
            lblMealBiaya.setText("Total Biaya: " + formatRupiah(totalBiaya) + " / "
                    + formatRupiah(activeUser.getBudgetMakanHarian()));

            boolean over = totalBiaya > activeUser.getBudgetMakanHarian();
            mealWarningBanner.setVisible(over);
            if (over) {
                lblMealStatus.setText("OVER BUDGET (" + formatRupiah(totalBiaya - activeUser.getBudgetMakanHarian()) + ")");
                lblMealStatus.setForeground(DANGER_COLOR);
            } else {
                lblMealStatus.setText("Aman (Sisa " + formatRupiah(activeUser.getBudgetMakanHarian() - totalBiaya) + ")");
                lblMealStatus.setForeground(SUCCESS_COLOR);
            }
        } catch (SQLException ex) {
            showError("Gagal Memuat Rencana Makan", ex.getMessage());
        }
    }

    private void handleAddMealItem() {
        if (!ensureDbOnline() || activeUser == null) {
            return;
        }
        Food food = (Food) cbMealFood.getSelectedItem();
        if (food == null) {
            showWarn("Pilih Makanan", "Tambahkan data makanan di katalog terlebih dahulu.");
            return;
        }
        String waktu = (String) cbMealWaktu.getSelectedItem();
        double porsi = ((Number) spMealPorsi.getValue()).doubleValue();

        try {
            MealPlan plan = nutritionService.getOrCreateMealPlan(activeUser.getId(), activeDate);
            nutritionService.addFoodToMealPlan(plan.getId(), food.getId(), waktu, porsi);
            refreshMealPlanTable();
            refreshDashboard();
            refreshReports();

            if (nutritionService.isOverBudget(plan.getId(), activeUser.getBudgetMakanHarian())) {
                showWarn("Peringatan Budget", nutritionService.getBudgetWarningMessage(
                        plan.getId(), activeUser.getBudgetMakanHarian()));
            }
        } catch (IllegalArgumentException | SQLException ex) {
            showError("Gagal Menambah Menu", ex.getMessage());
        }
    }

    private void handleUpdateMealItem() {
        if (!ensureDbOnline() || activeMealPlan == null) {
            return;
        }
        int row = mealTable.getSelectedRow();
        if (row < 0) {
            showWarn("Pilih Item", "Pilih baris menu yang ingin diubah.");
            return;
        }
        try {
            ReportService.MealDetailRow existing = cachedMealDetails.get(row);
            String waktu = (String) cbMealWaktu.getSelectedItem();
            double porsi = ((Number) spMealPorsi.getValue()).doubleValue();
            MealPlanItem item = new MealPlanItem(existing.itemId, activeMealPlan.getId(), existing.foodId, waktu, porsi);
            nutritionService.updateFoodItem(item);
            refreshMealPlanTable();
            refreshDashboard();
            refreshReports();
        } catch (IllegalArgumentException | SQLException ex) {
            showError("Gagal Mengubah Menu", ex.getMessage());
        }
    }

    private void handleDeleteMealItem() {
        if (!ensureDbOnline() || activeMealPlan == null) {
            return;
        }
        int row = mealTable.getSelectedRow();
        if (row < 0) {
            showWarn("Pilih Item", "Pilih baris menu yang ingin dihapus.");
            return;
        }
        try {
            ReportService.MealDetailRow target = cachedMealDetails.get(row);
            nutritionService.removeFoodFromMealPlan(activeMealPlan.getId(), target.itemId);
            refreshMealPlanTable();
            refreshDashboard();
            refreshReports();
        } catch (IllegalArgumentException | SQLException ex) {
            showError("Gagal Menghapus Menu", ex.getMessage());
        }
    }

    // =========================================================================
    // HALAMAN 4: KATALOG WORKOUT (CRUD)
    // =========================================================================
    private JPanel createWorkoutsPanel() {
        JPanel panel = createBasePagePanel();
        panel.add(createPageHeader(
                "Katalog Gerakan Workout",
                new JLabel("CRUD tabel workouts dengan filter kategori & proteksi FK saat hapus.")
        ), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        JPanel formCard = createCardPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtWorkoutNama = new JTextField(16);
        cbWorkoutKategori = new JComboBox<>(KATEGORI_WORKOUT);
        cbWorkoutLevel = new JComboBox<>(LEVEL_WORKOUT);
        txtWorkoutAlat = new JTextField("Tanpa Alat", 14);
        txtWorkoutKalori = new JTextField(8);

        addGridField(formCard, gbc, 0, 0, "Nama Gerakan:", txtWorkoutNama);
        addGridField(formCard, gbc, 2, 0, "Kategori:", cbWorkoutKategori);
        addGridField(formCard, gbc, 4, 0, "Level:", cbWorkoutLevel);
        addGridField(formCard, gbc, 0, 1, "Alat:", txtWorkoutAlat);
        addGridField(formCard, gbc, 2, 1, "Kalori/Sesi:", txtWorkoutKalori);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        btnRow.setOpaque(false);
        JButton btnAdd = primaryButton("Tambah Workout");
        btnAdd.addActionListener(e -> handleAddWorkout());
        JButton btnUpdate = new JButton("Ubah Terpilih");
        btnUpdate.addActionListener(e -> handleUpdateWorkout());
        JButton btnDelete = new JButton("Hapus Terpilih");
        btnDelete.addActionListener(e -> handleDeleteWorkout());
        JButton btnClear = new JButton("Reset Form");
        btnClear.addActionListener(e -> clearWorkoutForm());
        btnRow.add(btnAdd);
        btnRow.add(btnUpdate);
        btnRow.add(btnDelete);
        btnRow.add(btnClear);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 6;
        formCard.add(btnRow, gbc);
        center.add(formCard, BorderLayout.NORTH);

        JPanel tableCard = createCardPanel(new BorderLayout(0, 8));
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterBar.setOpaque(false);
        filterBar.add(new JLabel("Cari:"));
        txtWorkoutSearch = new JTextField(16);
        filterBar.add(txtWorkoutSearch);
        filterBar.add(new JLabel("Kategori:"));
        cbWorkoutFilterKat = new JComboBox<>(new String[]{"Semua", "STRENGTH", "CARDIO", "CORE", "FLEXIBILITY"});
        cbWorkoutFilterKat.addActionListener(e -> refreshWorkoutMasterTable());
        filterBar.add(cbWorkoutFilterKat);
        JButton btnFilter = new JButton("Terapkan");
        btnFilter.addActionListener(e -> refreshWorkoutMasterTable());
        filterBar.add(btnFilter);
        tableCard.add(filterBar, BorderLayout.NORTH);

        workoutMasterTableModel = new DefaultTableModel(
                new String[]{"ID", "Nama Gerakan", "Kategori", "Kesulitan", "Alat", "Kalori Terbakar"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        workoutMasterTable = new JTable(workoutMasterTableModel);
        workoutMasterTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        workoutMasterTable.setRowHeight(25);
        workoutMasterTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && workoutMasterTable.getSelectedRow() >= 0) {
                fillWorkoutFormFromRow(workoutMasterTable.getSelectedRow());
            }
        });
        tableCard.add(new JScrollPane(workoutMasterTable), BorderLayout.CENTER);

        center.add(tableCard, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private void reloadWorkouts() {
        if (!dbOnline) {
            return;
        }
        cachedWorkouts = workoutService.getAllWorkouts();
        cbSchedWorkout.removeAllItems();
        for (Workout w : cachedWorkouts) {
            cbSchedWorkout.addItem(w);
        }
        refreshWorkoutMasterTable();
    }

    private void refreshWorkoutMasterTable() {
        workoutMasterTableModel.setRowCount(0);
        String kw = txtWorkoutSearch == null ? "" : txtWorkoutSearch.getText().trim().toLowerCase();
        String kat = cbWorkoutFilterKat == null ? "Semua" : (String) cbWorkoutFilterKat.getSelectedItem();

        for (Workout w : cachedWorkouts) {
            if (!kw.isEmpty() && !w.getNamaWorkout().toLowerCase().contains(kw)) {
                continue;
            }
            if (kat != null && !"Semua".equals(kat) && !kat.equalsIgnoreCase(w.getKategori())) {
                continue;
            }
            workoutMasterTableModel.addRow(new Object[]{
                    w.getId(),
                    w.getNamaWorkout(),
                    w.getKategori(),
                    w.getTingkatKesulitan(),
                    w.getAlatDibutuhkan(),
                    Math.round(w.getKaloriPerSesi()) + " kkal"
            });
        }
    }

    private void fillWorkoutFormFromRow(int row) {
        int id = (int) workoutMasterTableModel.getValueAt(row, 0);
        for (Workout w : cachedWorkouts) {
            if (w.getId() == id) {
                selectedWorkoutId = w.getId();
                txtWorkoutNama.setText(w.getNamaWorkout());
                cbWorkoutKategori.setSelectedItem(w.getKategori());
                cbWorkoutLevel.setSelectedItem(w.getTingkatKesulitan());
                txtWorkoutAlat.setText(w.getAlatDibutuhkan());
                txtWorkoutKalori.setText(String.valueOf(w.getKaloriPerSesi()));
                break;
            }
        }
    }

    private void clearWorkoutForm() {
        selectedWorkoutId = -1;
        txtWorkoutNama.setText("");
        cbWorkoutKategori.setSelectedIndex(0);
        cbWorkoutLevel.setSelectedIndex(0);
        txtWorkoutAlat.setText("Tanpa Alat");
        txtWorkoutKalori.setText("");
        workoutMasterTable.clearSelection();
    }

    private void handleAddWorkout() {
        if (!ensureDbOnline()) {
            return;
        }
        try {
            Workout w = buildWorkoutFromForm(0);
            if (workoutService.addWorkout(w)) {
                reloadWorkouts();
                clearWorkoutForm();
                showInfo("Berhasil", "Gerakan '" + w.getNamaWorkout() + "' ditambahkan ke katalog.");
            } else {
                showError("Gagal Menambah", "Data workout gagal disimpan.");
            }
        } catch (IllegalArgumentException ex) {
            showWarn("Validasi Workout", ex.getMessage());
        }
    }

    private void handleUpdateWorkout() {
        if (!ensureDbOnline()) {
            return;
        }
        if (selectedWorkoutId <= 0) {
            showWarn("Pilih Data", "Pilih gerakan workout yang ingin diubah.");
            return;
        }
        try {
            Workout w = buildWorkoutFromForm(selectedWorkoutId);
            if (workoutService.updateWorkout(w)) {
                reloadWorkouts();
                refreshScheduleTable();
                refreshReports();
                showInfo("Berhasil", "Data workout berhasil diperbarui.");
            } else {
                showError("Gagal Mengubah", "Data workout gagal diperbarui.");
            }
        } catch (IllegalArgumentException ex) {
            showWarn("Validasi Workout", ex.getMessage());
        }
    }

    private void handleDeleteWorkout() {
        if (!ensureDbOnline()) {
            return;
        }
        if (selectedWorkoutId <= 0) {
            showWarn("Pilih Data", "Pilih gerakan workout yang ingin dihapus.");
            return;
        }
        if (workoutService.deleteWorkout(selectedWorkoutId)) {
            clearWorkoutForm();
            reloadWorkouts();
            showInfo("Berhasil", "Gerakan workout berhasil dihapus.");
        } else {
            showWarn(
                    "Tidak Dapat Dihapus",
                    "Gerakan gagal dihapus karena masih dipakai di jadwal latihan user (Foreign Key RESTRICT) atau tidak ditemukan."
            );
        }
    }

    private Workout buildWorkoutFromForm(int id) {
        String nama = txtWorkoutNama.getText().trim();
        String kategori = (String) cbWorkoutKategori.getSelectedItem();
        String level = (String) cbWorkoutLevel.getSelectedItem();
        String alat = txtWorkoutAlat.getText().trim();
        double kalori = parseNonNegativeDouble(txtWorkoutKalori.getText(), "Kalori per sesi");

        Workout w = new Workout(nama, kategori, level, alat, kalori, "");
        if (id > 0) {
            w.setId(id);
        }
        return w;
    }

    // =========================================================================
    // HALAMAN 5: JADWAL WORKOUT MINGGUAN (CRUD)
    // =========================================================================
    private JPanel createSchedulesPanel() {
        JPanel panel = createBasePagePanel();
        panel.add(createPageHeader(
                "Jadwal Workout Mingguan",
                new JLabel("CRUD tabel workout_schedules via WorkoutService & centang status selesai langsung ke PostgreSQL.")
        ), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);

        JPanel topStack = new JPanel();
        topStack.setOpaque(false);
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));

        JPanel contextBar = createCardPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        contextBar.add(new JLabel("User:"));
        cbSchedUser = new JComboBox<>();
        cbSchedUser.setPreferredSize(new Dimension(200, 26));
        cbSchedUser.addActionListener(e -> onActiveUserChanged(cbSchedUser));
        contextBar.add(cbSchedUser);

        contextBar.add(new JLabel("Filter Hari:"));
        String[] filterDays = new String[HARI_MINGGUAN.length + 1];
        filterDays[0] = "Semua Hari";
        System.arraycopy(HARI_MINGGUAN, 0, filterDays, 1, HARI_MINGGUAN.length);
        cbSchedFilterHari = new JComboBox<>(filterDays);
        cbSchedFilterHari.addActionListener(e -> refreshScheduleTable());
        contextBar.add(cbSchedFilterHari);

        JButton btnAuto = new JButton("Rekomendasi Pemula (3 Hari)");
        btnAuto.addActionListener(e -> handleGenerateBeginnerSchedule());
        contextBar.add(btnAuto);
        topStack.add(contextBar);
        topStack.add(Box.createVerticalStrut(8));

        JPanel formCard = createCardPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        cbSchedHari = new JComboBox<>(HARI_MINGGUAN);
        cbSchedHari.setSelectedItem(getTodayIndonesianName());
        cbSchedWorkout = new JComboBox<>();
        cbSchedWorkout.setPreferredSize(new Dimension(230, 26));
        spSchedSet = new JSpinner(new SpinnerNumberModel(3, 1, 20, 1));
        spSchedRep = new JSpinner(new SpinnerNumberModel(12, 0, 100, 1));
        spSchedDurasi = new JSpinner(new SpinnerNumberModel(15, 1, 180, 5));

        JButton btnAdd = primaryButton("Tambah Jadwal");
        btnAdd.addActionListener(e -> handleAddSchedule());
        JButton btnUpdate = new JButton("Ubah Terpilih");
        btnUpdate.addActionListener(e -> handleUpdateSchedule());
        JButton btnDel = new JButton("Hapus");
        btnDel.addActionListener(e -> handleDeleteSchedule());

        formCard.add(new JLabel("Hari:"));
        formCard.add(cbSchedHari);
        formCard.add(new JLabel("Gerakan:"));
        formCard.add(cbSchedWorkout);
        formCard.add(new JLabel("Set:"));
        formCard.add(spSchedSet);
        formCard.add(new JLabel("Rep:"));
        formCard.add(spSchedRep);
        formCard.add(new JLabel("Durasi:"));
        formCard.add(spSchedDurasi);
        formCard.add(btnAdd);
        formCard.add(btnUpdate);
        formCard.add(btnDel);
        topStack.add(formCard);

        center.add(topStack, BorderLayout.NORTH);

        JPanel tableCard = createCardPanel(new BorderLayout(0, 8));
        scheduleTableModel = new DefaultTableModel(
                new String[]{"ID", "Hari", "Gerakan", "Set", "Repetisi", "Durasi (mnt)", "Kalori", "Selesai"}, 0
        ) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 7) {
                    return Boolean.class;
                }
                if (columnIndex == 0 || columnIndex == 3 || columnIndex == 4 || columnIndex == 5) {
                    return Integer.class;
                }
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7;
            }
        };

        scheduleTableModel.addTableModelListener(e -> {
            if (updatingScheduleTable || e.getColumn() != 7 || e.getFirstRow() < 0) {
                return;
            }
            int row = e.getFirstRow();
            WorkoutSchedule ws = cachedSchedules.get(row);
            boolean selesai = Boolean.TRUE.equals(scheduleTableModel.getValueAt(row, 7));
            if (workoutService.updateStatusSelesai(ws.getId(), selesai)) {
                ws.setStatusSelesai(selesai);
                refreshDashboard();
                refreshReports();
            } else {
                showError("Gagal Update Status", "Status selesai gagal disimpan ke database.");
                refreshScheduleTable();
            }
        });

        scheduleTable = new JTable(scheduleTableModel);
        scheduleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scheduleTable.setRowHeight(25);
        scheduleTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && scheduleTable.getSelectedRow() >= 0) {
                WorkoutSchedule ws = cachedSchedules.get(scheduleTable.getSelectedRow());
                selectedScheduleId = ws.getId();
                cbSchedHari.setSelectedItem(toTitleCase(ws.getHariLatihan()));
                spSchedSet.setValue(ws.getJumlahSet());
                spSchedRep.setValue(ws.getRepetisi());
                spSchedDurasi.setValue(ws.getDurasiMenit());
                for (int i = 0; i < cbSchedWorkout.getItemCount(); i++) {
                    if (cbSchedWorkout.getItemAt(i).getId() == ws.getWorkoutId()) {
                        cbSchedWorkout.setSelectedIndex(i);
                        break;
                    }
                }
            }
        });
        tableCard.add(new JScrollPane(scheduleTable), BorderLayout.CENTER);
        center.add(tableCard, BorderLayout.CENTER);

        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private void refreshScheduleTable() {
        updatingScheduleTable = true;
        try {
            scheduleTableModel.setRowCount(0);
            cachedSchedules = new ArrayList<>();
            selectedScheduleId = -1;

            if (!dbOnline || activeUser == null) {
                return;
            }

            String filterHari = (String) cbSchedFilterHari.getSelectedItem();
            if (filterHari == null || "Semua Hari".equals(filterHari)) {
                cachedSchedules = workoutService.getSchedulesByUser(activeUser.getId());
            } else {
                cachedSchedules = workoutService.getSchedulesByUserAndDay(activeUser.getId(), filterHari);
            }

            for (WorkoutSchedule ws : cachedSchedules) {
                scheduleTableModel.addRow(new Object[]{
                        ws.getId(),
                        toTitleCase(ws.getHariLatihan()),
                        ws.getNamaWorkout(),
                        ws.getJumlahSet(),
                        ws.getRepetisi(),
                        ws.getDurasiMenit(),
                        Math.round(ws.getKaloriPerSesi()) + " kkal",
                        ws.isStatusSelesai()
                });
            }
        } finally {
            updatingScheduleTable = false;
        }
    }

    private void handleAddSchedule() {
        if (!ensureDbOnline() || activeUser == null) {
            return;
        }
        Workout w = (Workout) cbSchedWorkout.getSelectedItem();
        if (w == null) {
            showWarn("Pilih Workout", "Data katalog workout masih kosong.");
            return;
        }
        try {
            WorkoutSchedule ws = new WorkoutSchedule(
                    activeUser.getId(),
                    w.getId(),
                    (String) cbSchedHari.getSelectedItem(),
                    ((Number) spSchedSet.getValue()).intValue(),
                    ((Number) spSchedRep.getValue()).intValue(),
                    ((Number) spSchedDurasi.getValue()).intValue()
            );
            if (workoutService.addSchedule(ws)) {
                refreshScheduleTable();
                refreshDashboard();
                refreshReports();
            } else {
                showError("Gagal Menambah Jadwal", "Jadwal workout gagal disimpan.");
            }
        } catch (IllegalArgumentException ex) {
            showWarn("Validasi Jadwal", ex.getMessage());
        }
    }

    private void handleUpdateSchedule() {
        if (!ensureDbOnline() || activeUser == null) {
            return;
        }
        if (selectedScheduleId <= 0) {
            showWarn("Pilih Data", "Pilih jadwal di tabel yang ingin diubah.");
            return;
        }
        Workout w = (Workout) cbSchedWorkout.getSelectedItem();
        if (w == null) {
            return;
        }
        try {
            int row = scheduleTable.getSelectedRow();
            boolean currentDone = row >= 0 && cachedSchedules.get(row).isStatusSelesai();
            WorkoutSchedule ws = new WorkoutSchedule(
                    selectedScheduleId,
                    activeUser.getId(),
                    w.getId(),
                    (String) cbSchedHari.getSelectedItem(),
                    ((Number) spSchedSet.getValue()).intValue(),
                    ((Number) spSchedRep.getValue()).intValue(),
                    ((Number) spSchedDurasi.getValue()).intValue(),
                    currentDone
            );
            if (workoutService.updateSchedule(ws)) {
                refreshScheduleTable();
                refreshDashboard();
                refreshReports();
                showInfo("Berhasil", "Jadwal workout berhasil diperbarui.");
            } else {
                showError("Gagal Mengubah Jadwal", "Perubahan gagal disimpan.");
            }
        } catch (IllegalArgumentException ex) {
            showWarn("Validasi Jadwal", ex.getMessage());
        }
    }

    private void handleDeleteSchedule() {
        if (!ensureDbOnline()) {
            return;
        }
        if (selectedScheduleId <= 0) {
            showWarn("Pilih Data", "Pilih jadwal di tabel yang ingin dihapus.");
            return;
        }
        if (workoutService.deleteSchedule(selectedScheduleId)) {
            refreshScheduleTable();
            refreshDashboard();
            refreshReports();
        } else {
            showError("Gagal Menghapus", "Jadwal gagal dihapus dari database.");
        }
    }

    private void handleGenerateBeginnerSchedule() {
        if (!ensureDbOnline() || activeUser == null) {
            return;
        }
        List<WorkoutSchedule> added = workoutService.generateBeginnerSchedule(activeUser.getId());
        refreshScheduleTable();
        refreshDashboard();
        refreshReports();
        showInfo("Rekomendasi Dibuat", added.size() + " jadwal latihan PEMULA (Senin, Rabu, Jumat) ditambahkan.");
    }

    // =========================================================================
    // HALAMAN 6: LAPORAN SQL JOIN
    // =========================================================================
    private JPanel createReportsPanel() {
        JPanel panel = createBasePagePanel();
        panel.add(createPageHeader(
                "Laporan Terpadu (SQL JOIN)",
                new JLabel("Laporan multi-tabel: JOIN users + meal_plans + meal_plan_items + foods dan JOIN users + workout_schedules + workouts.")
        ), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        // Tab 1: Laporan Nutrisi & Budget
        JPanel tabNutri = createCardPanel(new BorderLayout(0, 8));
        JPanel f1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        f1.setOpaque(false);
        f1.add(new JLabel("Cari User:"));
        txtRepNutriSearch = new JTextField(16);
        f1.add(txtRepNutriSearch);
        f1.add(new JLabel("Goal:"));
        cbRepNutriGoal = new JComboBox<>(new String[]{"Semua Goal", "Bulking", "Cutting", "Maintain"});
        f1.add(cbRepNutriGoal);
        JButton b1 = primaryButton("Tampilkan");
        b1.addActionListener(e -> refreshNutritionReport());
        f1.add(b1);
        tabNutri.add(f1, BorderLayout.NORTH);

        repNutriTableModel = new DefaultTableModel(
                new String[]{"User", "Goal", "Tanggal", "Jml Item", "Total Kalori", "Target Kalori", "Total Biaya", "Budget", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable t1 = new JTable(repNutriTableModel);
        t1.setRowHeight(25);
        tabNutri.add(new JScrollPane(t1), BorderLayout.CENTER);
        tabs.addTab("Laporan Nutrisi & Budget (4 Tabel JOIN)", tabNutri);

        // Tab 2: Laporan Workout
        JPanel tabWork = createCardPanel(new BorderLayout(0, 8));
        JPanel f2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        f2.setOpaque(false);
        f2.add(new JLabel("Cari User/Gerakan:"));
        txtRepWorkSearch = new JTextField(16);
        f2.add(txtRepWorkSearch);
        f2.add(new JLabel("Hari:"));
        String[] hOpt = new String[HARI_MINGGUAN.length + 1];
        hOpt[0] = "Semua Hari";
        System.arraycopy(HARI_MINGGUAN, 0, hOpt, 1, HARI_MINGGUAN.length);
        cbRepWorkHari = new JComboBox<>(hOpt);
        f2.add(cbRepWorkHari);
        f2.add(new JLabel("Status:"));
        cbRepWorkStatus = new JComboBox<>(new String[]{"Semua Status", "Selesai", "Belum"});
        f2.add(cbRepWorkStatus);
        JButton b2 = primaryButton("Tampilkan");
        b2.addActionListener(e -> refreshWorkoutReport());
        f2.add(b2);
        tabWork.add(f2, BorderLayout.NORTH);

        repWorkTableModel = new DefaultTableModel(
                new String[]{"User", "Hari", "Gerakan", "Kategori", "Level", "Set", "Rep", "Durasi", "Kalori", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable t2 = new JTable(repWorkTableModel);
        t2.setRowHeight(25);
        tabWork.add(new JScrollPane(t2), BorderLayout.CENTER);
        tabs.addTab("Laporan Jadwal Workout (3 Tabel JOIN)", tabWork);

        panel.add(tabs, BorderLayout.CENTER);
        return panel;
    }

    private void refreshReports() {
        refreshNutritionReport();
        refreshWorkoutReport();
    }

    private void refreshNutritionReport() {
        repNutriTableModel.setRowCount(0);
        if (!dbOnline) {
            return;
        }
        try {
            List<ReportService.NutritionReportRow> rows = reportService.getNutritionReport(
                    txtRepNutriSearch.getText(),
                    (String) cbRepNutriGoal.getSelectedItem()
            );
            for (ReportService.NutritionReportRow r : rows) {
                repNutriTableModel.addRow(new Object[]{
                        r.namaUser,
                        r.tipeGoal,
                        r.tanggal.toString(),
                        r.jumlahItem,
                        Math.round(r.totalKalori) + " kkal",
                        Math.round(r.targetKalori) + " kkal",
                        formatRupiah(r.totalBiaya),
                        formatRupiah(r.budgetHarian),
                        r.statusBudget
                });
            }
        } catch (SQLException ex) {
            showError("Gagal Memuat Laporan Nutrisi", ex.getMessage());
        }
    }

    private void refreshWorkoutReport() {
        repWorkTableModel.setRowCount(0);
        if (!dbOnline) {
            return;
        }
        try {
            List<ReportService.WorkoutReportRow> rows = reportService.getWorkoutReport(
                    txtRepWorkSearch.getText(),
                    (String) cbRepWorkHari.getSelectedItem(),
                    (String) cbRepWorkStatus.getSelectedItem()
            );
            for (ReportService.WorkoutReportRow r : rows) {
                repWorkTableModel.addRow(new Object[]{
                        r.namaUser,
                        r.hari,
                        r.namaGerakan,
                        r.kategori,
                        r.level,
                        r.jumlahSet,
                        r.repetisi,
                        r.durasiMenit + " mnt",
                        Math.round(r.kaloriTerbakar) + " kkal",
                        r.selesai ? "Selesai" : "Belum"
                });
            }
        } catch (SQLException ex) {
            showError("Gagal Memuat Laporan Workout", ex.getMessage());
        }
    }

    // =========================================================================
    // HELPER UI & VALIDASI
    // =========================================================================
    private boolean ensureDbOnline() {
        if (!dbOnline) {
            showWarn("Database Offline", "Hubungkan aplikasi ke PostgreSQL terlebih dahulu (klik 'Refresh / Cek DB').");
            return false;
        }
        return true;
    }

    private double parsePositiveDouble(String raw, String field) {
        try {
            double val = Double.parseDouble(raw.trim());
            if (val <= 0) {
                throw new IllegalArgumentException(field + " harus lebih dari 0.");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(field + " harus berupa angka yang valid.");
        }
    }

    private double parseNonNegativeDouble(String raw, String field) {
        try {
            double val = Double.parseDouble(raw.trim());
            if (val < 0) {
                throw new IllegalArgumentException(field + " tidak boleh negatif.");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(field + " harus berupa angka yang valid.");
        }
    }

    private int parsePositiveInt(String raw, String field) {
        try {
            int val = Integer.parseInt(raw.trim());
            if (val <= 0) {
                throw new IllegalArgumentException(field + " harus berupa bilangan bulat > 0.");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(field + " harus berupa bilangan bulat yang valid.");
        }
    }

    private void showInfo(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void showWarn(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(SIDEBAR_ACTIVE);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        return btn;
    }

    private JPanel createBasePagePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));
        return panel;
    }

    private JPanel createPageHeader(String title, JLabel subtitleLabel) {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(new Color(24, 32, 48));

        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitleLabel.setForeground(MUTED_TEXT);

        header.add(titleLabel);
        header.add(Box.createVerticalStrut(3));
        header.add(subtitleLabel);
        return header;
    }

    private JPanel createCardPanel(java.awt.LayoutManager layout) {
        JPanel card = new JPanel(layout);
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(12, 14, 12, 14)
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
        card.add(Box.createVerticalStrut(6));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(subLabel);
        return card;
    }

    private JPanel createWarningBanner(String message) {
        JPanel banner = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        banner.setBackground(WARNING_BG);
        banner.setBorder(BorderFactory.createLineBorder(DANGER_COLOR, 1));
        JLabel lbl = new JLabel(message);
        lbl.setForeground(DANGER_COLOR);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        banner.add(lbl);
        return banner;
    }

    private void addGridField(JPanel panel, GridBagConstraints gbc, int col, int row, String label, Component input) {
        gbc.gridx = col;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = col + 1;
        gbc.weightx = 1.0;
        panel.add(input, gbc);
    }

    private String formatRupiah(double amount) {
        long rounded = Math.round(amount);
        if (rounded < 0) {
            return "-Rp " + rupiahFormat.format(Math.abs(rounded));
        }
        return "Rp " + rupiahFormat.format(rounded);
    }

    private static String toTitleCase(String text) {
        if (text == null || text.isBlank()) {
            return text;
        }
        String lower = text.trim().toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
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

    private static class UserComboItem {
        final User user;

        UserComboItem(User user) {
            this.user = user;
        }

        @Override
        public String toString() {
            return user.getNama() + " (" + user.getTipeGoal().getDbValue() + ")";
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fallback ke Look & Feel default
        }

        SwingUtilities.invokeLater(() -> {
            MainApp app = new MainApp();
            app.setVisible(true);
        });
    }
}
