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
import com.bodyweightplanner.ui.components.AlertBanner;
import com.bodyweightplanner.ui.components.KpiCard;
import com.bodyweightplanner.ui.components.RoundedPanel;
import com.bodyweightplanner.ui.components.SidebarNavButton;
import com.bodyweightplanner.ui.components.StatusBadgeRenderer;
import com.bodyweightplanner.ui.components.UIHelper;
import com.bodyweightplanner.ui.theme.AppTheme;
import com.bodyweightplanner.util.KoneksiDB;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Antarmuka utama (GUI Java Swing + FlatLaf) aplikasi desktop Bodyweight Planner.
 * Memanfaatkan komponen modular reusable di {@code ui.theme} dan {@code ui.components}.
 */
public class MainApp extends JFrame {

    private static final String CARD_DASHBOARD = "DASHBOARD";
    private static final String CARD_USERS = "USERS";
    private static final String CARD_FOODS = "FOODS";
    private static final String CARD_MEAL_PLAN = "MEAL_PLAN";
    private static final String CARD_WORKOUTS = "WORKOUTS";
    private static final String CARD_SCHEDULES = "SCHEDULES";
    private static final String CARD_REPORTS = "REPORTS";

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

    private final StatusBadgeRenderer badgeRenderer = new StatusBadgeRenderer();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    // State cache
    private List<User> cachedUsers = new ArrayList<>();
    private List<Food> cachedFoods = new ArrayList<>();
    private List<Workout> cachedWorkouts = new ArrayList<>();
    private List<ReportService.MealDetailRow> cachedMealDetails = new ArrayList<>();
    private List<WorkoutSchedule> cachedSchedules = new ArrayList<>();

    private User activeUser;
    private LocalDate activeDate = LocalDate.now();
    private MealPlan activeMealPlan;
    private boolean dbOnline = false;
    private boolean syncingCombos = false;

    // Sidebar
    private final List<SidebarNavButton> navButtons = new ArrayList<>();
    private JLabel dbStatusLabel;
    private JLabel sidebarUserLabel;

    // Dashboard
    private JComboBox<UserComboItem> cbDashUser;
    private JLabel dashHeaderSubLabel;
    private KpiCard kpiKalori;
    private KpiCard kpiBudget;
    private KpiCard kpiWorkout;
    private AlertBanner dashOverBudgetBanner;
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
    private AlertBanner mealWarningBanner;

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
        super("Bodyweight Planner");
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

        setSize(1240, 760);
        setMinimumSize(new Dimension(1040, 660));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        contentPanel.setBackground(AppTheme.BG_APP);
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
        sidebar.setBackground(AppTheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(252, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(22, 16, 18, 16));

        // Brand Header
        RoundedPanel brandBadge = new RoundedPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        brandBadge.setBackground(AppTheme.PRIMARY);
        brandBadge.withBorderColor(null);
        brandBadge.withCornerRadius(10);
        brandBadge.setPreferredSize(new Dimension(36, 36));
        brandBadge.setMaximumSize(new Dimension(36, 36));
        JLabel badgeText = new JLabel("BP");
        badgeText.setFont(AppTheme.FONT_BODY_BOLD);
        badgeText.setForeground(Color.WHITE);
        brandBadge.setBorder(new EmptyBorder(8, 0, 0, 0));
        brandBadge.add(badgeText);

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel appTitle = new JLabel("Bodyweight");
        appTitle.setForeground(Color.WHITE);
        appTitle.setFont(AppTheme.FONT_BRAND);
        JLabel appSub = new JLabel("Nutrition & Workout");
        appSub.setForeground(AppTheme.SIDEBAR_MUTED);
        appSub.setFont(AppTheme.FONT_TINY);
        brandText.add(appTitle);
        brandText.add(appSub);

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        brandRow.add(brandBadge);
        brandRow.add(brandText);
        sidebar.add(brandRow);
        sidebar.add(Box.createVerticalStrut(20));

        JLabel menuHeader = new JLabel("MENU UTAMA");
        menuHeader.setForeground(AppTheme.SIDEBAR_MUTED);
        menuHeader.setFont(AppTheme.FONT_TINY);
        menuHeader.setBorder(new EmptyBorder(0, 12, 6, 0));
        menuHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(menuHeader);

        addNavButton(sidebar, "Dashboard Ringkasan", CARD_DASHBOARD, 0);
        sidebar.add(Box.createVerticalStrut(4));
        addNavButton(sidebar, "1.  Data User & Kalori", CARD_USERS, 1);
        sidebar.add(Box.createVerticalStrut(4));
        addNavButton(sidebar, "2.  Katalog Makanan", CARD_FOODS, 2);
        sidebar.add(Box.createVerticalStrut(4));
        addNavButton(sidebar, "3.  Rencana Makan", CARD_MEAL_PLAN, 3);
        sidebar.add(Box.createVerticalStrut(4));
        addNavButton(sidebar, "4.  Katalog Workout", CARD_WORKOUTS, 4);
        sidebar.add(Box.createVerticalStrut(4));
        addNavButton(sidebar, "5.  Jadwal Workout", CARD_SCHEDULES, 5);
        sidebar.add(Box.createVerticalStrut(12));

        JSeparator sep = new JSeparator();
        sep.setForeground(AppTheme.SIDEBAR_DIVIDER);
        sep.setBackground(AppTheme.SIDEBAR_DIVIDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(sep);
        sidebar.add(Box.createVerticalStrut(12));

        JLabel repHeader = new JLabel("ANALITIK");
        repHeader.setForeground(AppTheme.SIDEBAR_MUTED);
        repHeader.setFont(AppTheme.FONT_TINY);
        repHeader.setBorder(new EmptyBorder(0, 12, 6, 0));
        repHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(repHeader);

        addNavButton(sidebar, "6.  Laporan (SQL JOIN)", CARD_REPORTS, 6);

        sidebar.add(Box.createVerticalGlue());

        // Footer status card di sidebar
        RoundedPanel statusCard = new RoundedPanel();
        statusCard.setBackground(AppTheme.SIDEBAR_HOVER);
        statusCard.withBorderColor(AppTheme.SIDEBAR_DIVIDER);
        statusCard.withCornerRadius(10);
        statusCard.setLayout(new BoxLayout(statusCard, BoxLayout.Y_AXIS));
        statusCard.setBorder(new EmptyBorder(12, 12, 12, 12));
        statusCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));

        sidebarUserLabel = new JLabel("User: -");
        sidebarUserLabel.setForeground(Color.WHITE);
        sidebarUserLabel.setFont(AppTheme.FONT_SMALL_BOLD);
        sidebarUserLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        dbStatusLabel = new JLabel("DB: Memeriksa...");
        dbStatusLabel.setForeground(new Color(253, 224, 71));
        dbStatusLabel.setFont(AppTheme.FONT_TINY);
        dbStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnReconnect = new JButton("Refresh Koneksi DB");
        btnReconnect.setFont(AppTheme.FONT_TINY);
        btnReconnect.putClientProperty("FlatLaf.style",
                "background: #334155; hoverBackground: #475569; pressedBackground: #1E293B; "
                        + "foreground: #FFFFFF; borderColor: #475569; borderWidth: 1; arc: 8; margin: 5,10,5,10");
        btnReconnect.setFocusPainted(false);
        btnReconnect.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnReconnect.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnReconnect.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        btnReconnect.addActionListener(e -> connectAndLoadAll());

        statusCard.add(sidebarUserLabel);
        statusCard.add(Box.createVerticalStrut(4));
        statusCard.add(dbStatusLabel);
        statusCard.add(Box.createVerticalStrut(10));
        statusCard.add(btnReconnect);

        sidebar.add(statusCard);
        return sidebar;
    }

    private void addNavButton(JPanel sidebar, String text, String cardName, int index) {
        SidebarNavButton btn = new SidebarNavButton(text);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> switchCard(cardName, index));
        navButtons.add(btn);
        sidebar.add(btn);
    }

    private void switchCard(String cardName, int activeIndex) {
        cardLayout.show(contentPanel, cardName);
        for (int i = 0; i < navButtons.size(); i++) {
            navButtons.get(i).setActive(i == activeIndex);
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
            dbStatusLabel.setForeground(new Color(110, 231, 183));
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
            UIHelper.showError(
                    this,
                    "Koneksi Database Gagal",
                    "Tidak dapat terhubung ke PostgreSQL (" + KoneksiDB.getUrl() + ").\n"
                            + "Pastikan PostgreSQL/Docker aktif, schema.sql sudah dijalankan,\n"
                            + "dan .env / db.properties sesuai konfigurasi lokal Anda."
            );
        }
    }

    private void syncActiveUserToSelectors() {
        if (activeUser == null) {
            sidebarUserLabel.setText("User: (Belum ada)");
            return;
        }
        sidebarUserLabel.setText(activeUser.getNama() + "  |  " + activeUser.getTipeGoal());
        selectUserInCombo(cbDashUser, activeUser.getId());
        selectUserInCombo(cbMealUser, activeUser.getId());
        selectUserInCombo(cbSchedUser, activeUser.getId());
    }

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
            UIHelper.showError(this, "Gagal Memuat Data User", ex.getMessage());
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
        JPanel panel = UIHelper.createPagePanel();

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        dashHeaderSubLabel = new JLabel("Memuat data...");
        north.add(UIHelper.createPageHeader("Dashboard Ringkasan Harian", dashHeaderSubLabel), BorderLayout.WEST);

        JPanel userPick = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        userPick.setOpaque(false);
        JLabel lblUserPick = new JLabel("User Aktif:");
        lblUserPick.setFont(AppTheme.FONT_SMALL_BOLD);
        lblUserPick.setForeground(AppTheme.TEXT_SECONDARY);
        userPick.add(lblUserPick);
        cbDashUser = new JComboBox<>();
        cbDashUser.setPreferredSize(new Dimension(210, 32));
        cbDashUser.addActionListener(e -> onActiveUserChanged(cbDashUser));
        userPick.add(cbDashUser);
        north.add(userPick, BorderLayout.EAST);
        panel.add(north, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);

        JPanel topStack = new JPanel();
        topStack.setOpaque(false);
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));

        JPanel kpiGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        kpiGrid.setOpaque(false);
        kpiKalori = new KpiCard("Sisa Kuota Kalori", AppTheme.PRIMARY);
        kpiBudget = new KpiCard("Sisa Budget Makan", AppTheme.ACCENT_BLUE);
        kpiWorkout = new KpiCard("Progres Workout Hari Ini", AppTheme.ACCENT_AMBER);
        kpiGrid.add(kpiKalori);
        kpiGrid.add(kpiBudget);
        kpiGrid.add(kpiWorkout);
        topStack.add(kpiGrid);

        dashOverBudgetBanner = new AlertBanner(
                "PERINGATAN: Total biaya rencana makan hari ini melebihi budget harian user! Sesuaikan menu di halaman Rencana Makan.",
                AppTheme.DANGER,
                AppTheme.DANGER_SOFT
        );
        dashOverBudgetBanner.setVisible(false);
        topStack.add(Box.createVerticalStrut(12));
        topStack.add(dashOverBudgetBanner);
        center.add(topStack, BorderLayout.NORTH);

        RoundedPanel tableCard = UIHelper.createCard(new BorderLayout(0, 12));
        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        JLabel tableTitle = new JLabel("Jadwal Workout Hari Ini (" + AppTheme.getTodayIndonesianName() + ")");
        tableTitle.setFont(AppTheme.FONT_SECTION);
        tableTitle.setForeground(AppTheme.TEXT_PRIMARY);
        tableHeader.add(tableTitle, BorderLayout.WEST);

        JPanel quickNav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        quickNav.setOpaque(false);
        JButton b1 = UIHelper.createSecondaryButton("Kelola User");
        b1.addActionListener(e -> switchCard(CARD_USERS, 1));
        JButton b2 = UIHelper.createSecondaryButton("Rencana Makan");
        b2.addActionListener(e -> switchCard(CARD_MEAL_PLAN, 3));
        JButton b3 = UIHelper.createSecondaryButton("Jadwal Workout");
        b3.addActionListener(e -> switchCard(CARD_SCHEDULES, 5));
        JButton b4 = UIHelper.createPrimaryButton("Laporan JOIN");
        b4.addActionListener(e -> switchCard(CARD_REPORTS, 6));
        quickNav.add(b1);
        quickNav.add(b2);
        quickNav.add(b3);
        quickNav.add(b4);
        tableHeader.add(quickNav, BorderLayout.EAST);
        tableCard.add(tableHeader, BorderLayout.NORTH);

        dashWorkoutTableModel = new DefaultTableModel(
                new String[]{"Gerakan", "Set", "Repetisi", "Durasi (mnt)", "Kalori Terbakar", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable dashTable = new JTable(dashWorkoutTableModel);
        tableCard.add(UIHelper.wrapTable(dashTable), BorderLayout.CENTER);
        dashTable.getColumnModel().getColumn(5).setCellRenderer(badgeRenderer);

        center.add(tableCard, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private void refreshDashboard() {
        if (!dbOnline || activeUser == null) {
            dashHeaderSubLabel.setText("Belum ada data user atau koneksi database belum aktif.");
            kpiKalori.updateMetric("-", "Menunggu koneksi DB", AppTheme.TEXT_MUTED, 0, AppTheme.PRIMARY);
            kpiBudget.updateMetric("-", "Menunggu koneksi DB", AppTheme.TEXT_MUTED, 0, AppTheme.ACCENT_BLUE);
            kpiWorkout.updateMetric("-", "Menunggu koneksi DB", AppTheme.TEXT_MUTED, 0, AppTheme.ACCENT_AMBER);
            dashOverBudgetBanner.setVisible(false);
            dashWorkoutTableModel.setRowCount(0);
            return;
        }

        try {
            dashHeaderSubLabel.setText(
                    "User: " + activeUser.getNama()
                            + "  |  Goal: " + activeUser.getTipeGoal()
                            + "  |  Tanggal: " + activeDate
            );

            MealPlan plan = mealPlanDAO.findByUserAndDate(activeUser.getId(), activeDate);
            double totalKalori = plan != null ? plan.getTotalKalori() : 0.0;
            double totalBiaya = plan != null ? plan.getTotalBiaya() : 0.0;
            double targetKal = activeUser.getTargetKaloriHarian();
            double budget = activeUser.getBudgetMakanHarian();
            double sisaKalori = targetKal - totalKalori;
            double sisaBudget = budget - totalBiaya;

            int pctKal = targetKal > 0 ? (int) Math.round((totalKalori / targetKal) * 100.0) : 0;
            kpiKalori.updateMetric(
                    Math.round(sisaKalori) + " kkal",
                    "Terpakai " + Math.round(totalKalori) + " / " + Math.round(targetKal) + " kkal (" + pctKal + "%)",
                    sisaKalori >= 0 ? AppTheme.PRIMARY_HOVER : AppTheme.DANGER,
                    pctKal,
                    sisaKalori >= 0 ? AppTheme.PRIMARY : AppTheme.DANGER
            );

            boolean overBudget = sisaBudget < 0;
            int pctBudget = budget > 0 ? (int) Math.round((totalBiaya / budget) * 100.0) : (totalBiaya > 0 ? 100 : 0);
            kpiBudget.updateMetric(
                    AppTheme.formatRupiah(sisaBudget),
                    "Terpakai " + AppTheme.formatRupiah(totalBiaya) + " / " + AppTheme.formatRupiah(budget) + " (" + pctBudget + "%)",
                    overBudget ? AppTheme.DANGER : AppTheme.ACCENT_BLUE,
                    pctBudget,
                    overBudget ? AppTheme.DANGER : AppTheme.ACCENT_BLUE
            );
            dashOverBudgetBanner.setVisible(overBudget);

            String today = AppTheme.getTodayIndonesianName();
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
            int pctWork = todayList.isEmpty() ? 0 : (int) Math.round((done * 100.0) / todayList.size());
            boolean allDone = !todayList.isEmpty() && done == todayList.size();
            kpiWorkout.updateMetric(
                    done + " / " + todayList.size() + " Latihan",
                    "Kalori terbakar selesai: " + Math.round(workoutService.calculateTotalCaloriesBurned(activeUser.getId())) + " kkal",
                    allDone ? AppTheme.PRIMARY_HOVER : AppTheme.TEXT_PRIMARY,
                    pctWork,
                    allDone ? AppTheme.PRIMARY : AppTheme.ACCENT_AMBER
            );
        } catch (SQLException ex) {
            UIHelper.showError(this, "Gagal Memuat Dashboard", ex.getMessage());
        }
    }

    // =========================================================================
    // HALAMAN 1: DATA USER & KALKULATOR KALORI (CRUD)
    // =========================================================================
    private JPanel createUsersPanel() {
        JPanel panel = UIHelper.createPagePanel();
        panel.add(UIHelper.createPageHeader(
                "Kelola Data User & Kalkulator Kalori",
                new JLabel("CRUD tabel users dengan perhitungan otomatis BMR/TDEE via UserService.")
        ), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        RoundedPanel formCard = UIHelper.createCard(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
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

        UIHelper.addGridField(formCard, gbc, 0, 0, "Nama", txtUserNama);
        UIHelper.addGridField(formCard, gbc, 2, 0, "Berat (kg)", txtUserBerat);
        UIHelper.addGridField(formCard, gbc, 4, 0, "Tinggi (cm)", txtUserTinggi);
        UIHelper.addGridField(formCard, gbc, 0, 1, "Umur", txtUserUmur);
        UIHelper.addGridField(formCard, gbc, 2, 1, "Gender", cbUserGender);
        UIHelper.addGridField(formCard, gbc, 4, 1, "Aktivitas", cbUserAktivitas);
        UIHelper.addGridField(formCard, gbc, 0, 2, "Budget (Rp)", txtUserBudget);
        UIHelper.addGridField(formCard, gbc, 2, 2, "Goal", cbUserGoal);

        lblUserKaloriInfo = new JLabel("Target kalori dihitung otomatis saat Tambah/Ubah.");
        lblUserKaloriInfo.setForeground(AppTheme.PRIMARY_HOVER);
        lblUserKaloriInfo.setFont(AppTheme.FONT_SMALL_BOLD);
        gbc.gridx = 4;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        formCard.add(lblUserKaloriInfo, gbc);
        gbc.gridwidth = 1;

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnRow.setOpaque(false);
        JButton btnAdd = UIHelper.createPrimaryButton("Tambah User");
        btnAdd.addActionListener(e -> handleAddUser());
        JButton btnUpdate = UIHelper.createSecondaryButton("Ubah Terpilih");
        btnUpdate.addActionListener(e -> handleUpdateUser());
        JButton btnDelete = UIHelper.createDangerButton("Hapus Terpilih");
        btnDelete.addActionListener(e -> handleDeleteUser());
        JButton btnClear = UIHelper.createSecondaryButton("Reset Form");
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

        RoundedPanel tableCard = UIHelper.createCard(new BorderLayout(0, 10));
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Cari Nama:"));
        txtUserSearch = new JTextField(22);
        JButton btnSearch = UIHelper.createPrimaryButton("Cari");
        btnSearch.addActionListener(e -> refreshUserTable());
        JButton btnResetSearch = UIHelper.createSecondaryButton("Reset");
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
        userTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && userTable.getSelectedRow() >= 0) {
                fillUserFormFromRow(userTable.getSelectedRow());
            }
        });
        tableCard.add(UIHelper.wrapTable(userTable), BorderLayout.CENTER);
        userTable.getColumnModel().getColumn(0).setPreferredWidth(44);
        userTable.getColumnModel().getColumn(1).setPreferredWidth(145);
        userTable.getColumnModel().getColumn(7).setPreferredWidth(100);
        userTable.getColumnModel().getColumn(7).setCellRenderer(badgeRenderer);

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
                    AppTheme.formatRupiah(u.getBudgetMakanHarian())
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
                lblUserKaloriInfo.setText("Target Kalori: " + Math.round(u.getTargetKaloriHarian()) + " kkal");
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
            UIHelper.showInfo(this, "Berhasil", "User '" + user.getNama() + "' ditambahkan.\nTarget kalori otomatis: "
                    + Math.round(user.getTargetKaloriHarian()) + " kkal.");
        } catch (IllegalArgumentException ex) {
            UIHelper.showWarn(this, "Validasi User", ex.getMessage());
        } catch (SQLException ex) {
            UIHelper.showError(this, "Gagal Menyimpan User", ex.getMessage());
        }
    }

    private void handleUpdateUser() {
        if (!ensureDbOnline()) {
            return;
        }
        if (selectedUserId <= 0) {
            UIHelper.showWarn(this, "Pilih Data", "Pilih salah satu baris user di tabel terlebih dahulu.");
            return;
        }
        try {
            User user = buildUserFromForm(selectedUserId);
            userService.updateUserProfile(user);
            reloadUsersAndSelectors();
            refreshDashboard();
            refreshReports();
            UIHelper.showInfo(this, "Berhasil", "Profil user '" + user.getNama() + "' diperbarui.\nTarget kalori baru: "
                    + Math.round(user.getTargetKaloriHarian()) + " kkal.");
        } catch (IllegalArgumentException ex) {
            UIHelper.showWarn(this, "Validasi User", ex.getMessage());
        } catch (SQLException ex) {
            UIHelper.showError(this, "Gagal Mengubah User", ex.getMessage());
        }
    }

    private void handleDeleteUser() {
        if (!ensureDbOnline()) {
            return;
        }
        if (selectedUserId <= 0) {
            UIHelper.showWarn(this, "Pilih Data", "Pilih user yang ingin dihapus terlebih dahulu.");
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
                UIHelper.showInfo(this, "Berhasil", "Data user berhasil dihapus.");
            } else {
                UIHelper.showWarn(this, "Tidak Ditemukan", "User tidak ditemukan di database.");
            }
        } catch (SQLException ex) {
            UIHelper.showError(this, "Gagal Menghapus User", ex.getMessage());
        }
    }

    private User buildUserFromForm(int id) {
        String nama = txtUserNama.getText().trim();
        double berat = UIHelper.parsePositiveDouble(txtUserBerat.getText(), "Berat badan");
        double tinggi = UIHelper.parsePositiveDouble(txtUserTinggi.getText(), "Tinggi badan");
        int age = UIHelper.parsePositiveInt(txtUserUmur.getText(), "Umur");
        double budget = UIHelper.parseNonNegativeDouble(txtUserBudget.getText(), "Budget makan harian");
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
        JPanel panel = UIHelper.createPagePanel();
        panel.add(UIHelper.createPageHeader(
                "Katalog Makanan Lokal",
                new JLabel("CRUD tabel foods dengan validasi nilai nutrisi dan proteksi FK saat hapus.")
        ), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        RoundedPanel formCard = UIHelper.createCard(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtFoodNama = new JTextField(16);
        txtFoodHarga = new JTextField(10);
        txtFoodKalori = new JTextField(8);
        txtFoodProtein = new JTextField(6);
        txtFoodKarbo = new JTextField(6);
        txtFoodLemak = new JTextField(6);
        txtFoodSatuan = new JTextField(12);

        UIHelper.addGridField(formCard, gbc, 0, 0, "Nama", txtFoodNama);
        UIHelper.addGridField(formCard, gbc, 2, 0, "Harga (Rp)", txtFoodHarga);
        UIHelper.addGridField(formCard, gbc, 4, 0, "Satuan", txtFoodSatuan);
        UIHelper.addGridField(formCard, gbc, 0, 1, "Kalori", txtFoodKalori);
        UIHelper.addGridField(formCard, gbc, 2, 1, "Protein (g)", txtFoodProtein);
        UIHelper.addGridField(formCard, gbc, 4, 1, "Karbo (g)", txtFoodKarbo);
        UIHelper.addGridField(formCard, gbc, 0, 2, "Lemak (g)", txtFoodLemak);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnRow.setOpaque(false);
        JButton btnAdd = UIHelper.createPrimaryButton("Tambah Makanan");
        btnAdd.addActionListener(e -> handleAddFood());
        JButton btnUpdate = UIHelper.createSecondaryButton("Ubah Terpilih");
        btnUpdate.addActionListener(e -> handleUpdateFood());
        JButton btnDelete = UIHelper.createDangerButton("Hapus Terpilih");
        btnDelete.addActionListener(e -> handleDeleteFood());
        JButton btnClear = UIHelper.createSecondaryButton("Reset Form");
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

        RoundedPanel tableCard = UIHelper.createCard(new BorderLayout(0, 10));
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Cari Makanan:"));
        txtFoodSearch = new JTextField(22);
        JButton btnSearch = UIHelper.createPrimaryButton("Cari");
        btnSearch.addActionListener(e -> refreshFoodTable());
        JButton btnResetSearch = UIHelper.createSecondaryButton("Reset");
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
        foodTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && foodTable.getSelectedRow() >= 0) {
                fillFoodFormFromRow(foodTable.getSelectedRow());
            }
        });
        tableCard.add(UIHelper.wrapTable(foodTable), BorderLayout.CENTER);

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
                    AppTheme.formatRupiah(f.getHargaEstimasi()),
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
                UIHelper.showInfo(this, "Berhasil", "Makanan '" + food.getNamaMakanan() + "' ditambahkan ke katalog.");
            } else {
                UIHelper.showError(this, "Gagal Menambah", "Data makanan gagal disimpan ke database.");
            }
        } catch (IllegalArgumentException ex) {
            UIHelper.showWarn(this, "Validasi Makanan", ex.getMessage());
        }
    }

    private void handleUpdateFood() {
        if (!ensureDbOnline()) {
            return;
        }
        if (selectedFoodId <= 0) {
            UIHelper.showWarn(this, "Pilih Data", "Pilih makanan di tabel yang ingin diubah.");
            return;
        }
        try {
            Food food = buildFoodFromForm(selectedFoodId);
            if (foodDAO.update(food)) {
                reloadFoods();
                refreshMealPlanTable();
                refreshDashboard();
                UIHelper.showInfo(this, "Berhasil", "Data makanan berhasil diperbarui.");
            } else {
                UIHelper.showError(this, "Gagal Mengubah", "Makanan gagal diperbarui di database.");
            }
        } catch (IllegalArgumentException ex) {
            UIHelper.showWarn(this, "Validasi Makanan", ex.getMessage());
        }
    }

    private void handleDeleteFood() {
        if (!ensureDbOnline()) {
            return;
        }
        if (selectedFoodId <= 0) {
            UIHelper.showWarn(this, "Pilih Data", "Pilih makanan di tabel yang ingin dihapus.");
            return;
        }
        if (foodDAO.delete(selectedFoodId)) {
            clearFoodForm();
            reloadFoods();
            UIHelper.showInfo(this, "Berhasil", "Data makanan berhasil dihapus.");
        } else {
            UIHelper.showWarn(
                    this,
                    "Tidak Dapat Dihapus",
                    "Makanan gagal dihapus karena masih dipakai di rencana makan user (Foreign Key RESTRICT) atau tidak ditemukan."
            );
        }
    }

    private Food buildFoodFromForm(int id) {
        String nama = txtFoodNama.getText().trim();
        double harga = UIHelper.parseNonNegativeDouble(txtFoodHarga.getText(), "Harga estimasi");
        double kalori = UIHelper.parseNonNegativeDouble(txtFoodKalori.getText(), "Kalori");
        double protein = UIHelper.parseNonNegativeDouble(txtFoodProtein.getText(), "Protein");
        double karbo = UIHelper.parseNonNegativeDouble(txtFoodKarbo.getText(), "Karbohidrat");
        double lemak = UIHelper.parseNonNegativeDouble(txtFoodLemak.getText(), "Lemak");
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
        JPanel panel = UIHelper.createPagePanel();
        panel.add(UIHelper.createPageHeader(
                "Rencana Makan & Validasi Budget",
                new JLabel("MealPlanDAO & NutritionService menghitung total kalori, biaya, dan peringatan over-budget.")
        ), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        JPanel topStack = new JPanel();
        topStack.setOpaque(false);
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));

        RoundedPanel contextBar = UIHelper.createCard(new FlowLayout(FlowLayout.LEFT, 10, 2));
        contextBar.add(new JLabel("User:"));
        cbMealUser = new JComboBox<>();
        cbMealUser.setPreferredSize(new Dimension(200, 30));
        cbMealUser.addActionListener(e -> onActiveUserChanged(cbMealUser));
        contextBar.add(cbMealUser);
        contextBar.add(new JLabel("Tanggal (YYYY-MM-DD):"));
        txtMealDate = new JTextField(activeDate.toString(), 11);
        JButton btnLoadDate = UIHelper.createSecondaryButton("Muat Tanggal");
        btnLoadDate.addActionListener(e -> handleChangeMealDate());
        contextBar.add(txtMealDate);
        contextBar.add(btnLoadDate);
        topStack.add(contextBar);
        topStack.add(Box.createVerticalStrut(10));

        RoundedPanel formCard = UIHelper.createCard(new BorderLayout(0, 8));
        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        inputRow.setOpaque(false);
        cbMealFood = new JComboBox<>();
        cbMealFood.setPreferredSize(new Dimension(280, 30));
        cbMealWaktu = new JComboBox<>(WAKTU_MAKAN);
        spMealPorsi = new JSpinner(new SpinnerNumberModel(1.0, 0.5, 10.0, 0.5));
        spMealPorsi.setPreferredSize(new Dimension(70, 30));
        inputRow.add(new JLabel("Makanan:"));
        inputRow.add(cbMealFood);
        inputRow.add(new JLabel("Waktu:"));
        inputRow.add(cbMealWaktu);
        inputRow.add(new JLabel("Porsi:"));
        inputRow.add(spMealPorsi);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setOpaque(false);
        JButton btnAdd = UIHelper.createPrimaryButton("Tambah Item");
        btnAdd.addActionListener(e -> handleAddMealItem());
        JButton btnUpdate = UIHelper.createSecondaryButton("Ubah Terpilih");
        btnUpdate.addActionListener(e -> handleUpdateMealItem());
        JButton btnDel = UIHelper.createDangerButton("Hapus Item");
        btnDel.addActionListener(e -> handleDeleteMealItem());
        btnRow.add(btnAdd);
        btnRow.add(btnUpdate);
        btnRow.add(btnDel);

        formCard.add(inputRow, BorderLayout.NORTH);
        formCard.add(btnRow, BorderLayout.SOUTH);
        topStack.add(formCard);

        mealWarningBanner = new AlertBanner(
                "PERINGATAN OVER BUDGET: Total biaya rencana makan melebihi budget harian user!",
                AppTheme.DANGER,
                AppTheme.DANGER_SOFT
        );
        mealWarningBanner.setVisible(false);
        topStack.add(Box.createVerticalStrut(10));
        topStack.add(mealWarningBanner);
        center.add(topStack, BorderLayout.NORTH);

        RoundedPanel tableCard = UIHelper.createCard(new BorderLayout(0, 10));
        mealTableModel = new DefaultTableModel(
                new String[]{"ID", "Waktu Makan", "Nama Makanan", "Satuan", "Porsi", "Subtotal Kalori", "Subtotal Harga"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        mealTable = new JTable(mealTableModel);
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
        tableCard.add(UIHelper.wrapTable(mealTable), BorderLayout.CENTER);
        mealTable.getColumnModel().getColumn(0).setPreferredWidth(44);
        mealTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        mealTable.getColumnModel().getColumn(2).setPreferredWidth(175);
        mealTable.getColumnModel().getColumn(3).setPreferredWidth(175);

        JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEFT, 22, 4));
        summary.setOpaque(false);
        lblMealKalori = new JLabel("-");
        lblMealKalori.setFont(AppTheme.FONT_BODY_BOLD);
        lblMealBiaya = new JLabel("-");
        lblMealBiaya.setFont(AppTheme.FONT_BODY_BOLD);
        lblMealStatus = new JLabel("-");
        lblMealStatus.setFont(AppTheme.FONT_BODY_BOLD);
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
            UIHelper.showWarn(this, "Format Tanggal", "Gunakan format tanggal YYYY-MM-DD (contoh: " + LocalDate.now() + ").");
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
                            AppTheme.formatRupiah(d.subtotalHarga)
                    });
                }
                totalKal = activeMealPlan.getTotalKalori();
                totalBiaya = activeMealPlan.getTotalBiaya();
            }

            lblMealKalori.setText("Total Kalori: " + Math.round(totalKal) + " / "
                    + Math.round(activeUser.getTargetKaloriHarian()) + " kkal");
            lblMealBiaya.setText("Total Biaya: " + AppTheme.formatRupiah(totalBiaya) + " / "
                    + AppTheme.formatRupiah(activeUser.getBudgetMakanHarian()));

            boolean over = totalBiaya > activeUser.getBudgetMakanHarian();
            mealWarningBanner.setVisible(over);
            if (over) {
                lblMealStatus.setText("OVER BUDGET (" + AppTheme.formatRupiah(totalBiaya - activeUser.getBudgetMakanHarian()) + ")");
                lblMealStatus.setForeground(AppTheme.DANGER);
            } else {
                lblMealStatus.setText("Budget Aman (Sisa " + AppTheme.formatRupiah(activeUser.getBudgetMakanHarian() - totalBiaya) + ")");
                lblMealStatus.setForeground(AppTheme.PRIMARY_HOVER);
            }
        } catch (SQLException ex) {
            UIHelper.showError(this, "Gagal Memuat Rencana Makan", ex.getMessage());
        }
    }

    private void handleAddMealItem() {
        if (!ensureDbOnline() || activeUser == null) {
            return;
        }
        Food food = (Food) cbMealFood.getSelectedItem();
        if (food == null) {
            UIHelper.showWarn(this, "Pilih Makanan", "Tambahkan data makanan di katalog terlebih dahulu.");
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
                UIHelper.showWarn(this, "Peringatan Budget", nutritionService.getBudgetWarningMessage(
                        plan.getId(), activeUser.getBudgetMakanHarian()));
            }
        } catch (IllegalArgumentException | SQLException ex) {
            UIHelper.showError(this, "Gagal Menambah Menu", ex.getMessage());
        }
    }

    private void handleUpdateMealItem() {
        if (!ensureDbOnline() || activeMealPlan == null) {
            return;
        }
        int row = mealTable.getSelectedRow();
        if (row < 0) {
            UIHelper.showWarn(this, "Pilih Item", "Pilih baris menu yang ingin diubah.");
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
            UIHelper.showError(this, "Gagal Mengubah Menu", ex.getMessage());
        }
    }

    private void handleDeleteMealItem() {
        if (!ensureDbOnline() || activeMealPlan == null) {
            return;
        }
        int row = mealTable.getSelectedRow();
        if (row < 0) {
            UIHelper.showWarn(this, "Pilih Item", "Pilih baris menu yang ingin dihapus.");
            return;
        }
        try {
            ReportService.MealDetailRow target = cachedMealDetails.get(row);
            nutritionService.removeFoodFromMealPlan(activeMealPlan.getId(), target.itemId);
            refreshMealPlanTable();
            refreshDashboard();
            refreshReports();
        } catch (IllegalArgumentException | SQLException ex) {
            UIHelper.showError(this, "Gagal Menghapus Menu", ex.getMessage());
        }
    }

    // =========================================================================
    // HALAMAN 4: KATALOG WORKOUT (CRUD)
    // =========================================================================
    private JPanel createWorkoutsPanel() {
        JPanel panel = UIHelper.createPagePanel();
        panel.add(UIHelper.createPageHeader(
                "Katalog Gerakan Workout",
                new JLabel("CRUD tabel workouts dengan filter kategori & proteksi FK saat hapus.")
        ), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        RoundedPanel formCard = UIHelper.createCard(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtWorkoutNama = new JTextField(16);
        cbWorkoutKategori = new JComboBox<>(KATEGORI_WORKOUT);
        cbWorkoutLevel = new JComboBox<>(LEVEL_WORKOUT);
        txtWorkoutAlat = new JTextField("Tanpa Alat", 14);
        txtWorkoutKalori = new JTextField(8);

        UIHelper.addGridField(formCard, gbc, 0, 0, "Nama Gerakan", txtWorkoutNama);
        UIHelper.addGridField(formCard, gbc, 2, 0, "Kategori", cbWorkoutKategori);
        UIHelper.addGridField(formCard, gbc, 4, 0, "Level", cbWorkoutLevel);
        UIHelper.addGridField(formCard, gbc, 0, 1, "Alat", txtWorkoutAlat);
        UIHelper.addGridField(formCard, gbc, 2, 1, "Kalori/Sesi", txtWorkoutKalori);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnRow.setOpaque(false);
        JButton btnAdd = UIHelper.createPrimaryButton("Tambah Workout");
        btnAdd.addActionListener(e -> handleAddWorkout());
        JButton btnUpdate = UIHelper.createSecondaryButton("Ubah Terpilih");
        btnUpdate.addActionListener(e -> handleUpdateWorkout());
        JButton btnDelete = UIHelper.createDangerButton("Hapus Terpilih");
        btnDelete.addActionListener(e -> handleDeleteWorkout());
        JButton btnClear = UIHelper.createSecondaryButton("Reset Form");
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

        RoundedPanel tableCard = UIHelper.createCard(new BorderLayout(0, 10));
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterBar.setOpaque(false);
        filterBar.add(new JLabel("Cari:"));
        txtWorkoutSearch = new JTextField(18);
        filterBar.add(txtWorkoutSearch);
        filterBar.add(new JLabel("Kategori:"));
        cbWorkoutFilterKat = new JComboBox<>(new String[]{"Semua", "STRENGTH", "CARDIO", "CORE", "FLEXIBILITY"});
        cbWorkoutFilterKat.addActionListener(e -> refreshWorkoutMasterTable());
        filterBar.add(cbWorkoutFilterKat);
        JButton btnFilter = UIHelper.createPrimaryButton("Terapkan");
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
        workoutMasterTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && workoutMasterTable.getSelectedRow() >= 0) {
                fillWorkoutFormFromRow(workoutMasterTable.getSelectedRow());
            }
        });
        tableCard.add(UIHelper.wrapTable(workoutMasterTable), BorderLayout.CENTER);
        workoutMasterTable.getColumnModel().getColumn(3).setCellRenderer(badgeRenderer);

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
                UIHelper.showInfo(this, "Berhasil", "Gerakan '" + w.getNamaWorkout() + "' ditambahkan ke katalog.");
            } else {
                UIHelper.showError(this, "Gagal Menambah", "Data workout gagal disimpan.");
            }
        } catch (IllegalArgumentException ex) {
            UIHelper.showWarn(this, "Validasi Workout", ex.getMessage());
        }
    }

    private void handleUpdateWorkout() {
        if (!ensureDbOnline()) {
            return;
        }
        if (selectedWorkoutId <= 0) {
            UIHelper.showWarn(this, "Pilih Data", "Pilih gerakan workout yang ingin diubah.");
            return;
        }
        try {
            Workout w = buildWorkoutFromForm(selectedWorkoutId);
            if (workoutService.updateWorkout(w)) {
                reloadWorkouts();
                refreshScheduleTable();
                refreshReports();
                UIHelper.showInfo(this, "Berhasil", "Data workout berhasil diperbarui.");
            } else {
                UIHelper.showError(this, "Gagal Mengubah", "Data workout gagal diperbarui.");
            }
        } catch (IllegalArgumentException ex) {
            UIHelper.showWarn(this, "Validasi Workout", ex.getMessage());
        }
    }

    private void handleDeleteWorkout() {
        if (!ensureDbOnline()) {
            return;
        }
        if (selectedWorkoutId <= 0) {
            UIHelper.showWarn(this, "Pilih Data", "Pilih gerakan workout yang ingin dihapus.");
            return;
        }
        if (workoutService.deleteWorkout(selectedWorkoutId)) {
            clearWorkoutForm();
            reloadWorkouts();
            UIHelper.showInfo(this, "Berhasil", "Gerakan workout berhasil dihapus.");
        } else {
            UIHelper.showWarn(
                    this,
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
        double kalori = UIHelper.parseNonNegativeDouble(txtWorkoutKalori.getText(), "Kalori per sesi");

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
        JPanel panel = UIHelper.createPagePanel();
        panel.add(UIHelper.createPageHeader(
                "Jadwal Workout Mingguan",
                new JLabel("CRUD tabel workout_schedules via WorkoutService & centang status selesai ke PostgreSQL.")
        ), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        JPanel topStack = new JPanel();
        topStack.setOpaque(false);
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));

        RoundedPanel contextBar = UIHelper.createCard(new FlowLayout(FlowLayout.LEFT, 10, 2));
        contextBar.add(new JLabel("User:"));
        cbSchedUser = new JComboBox<>();
        cbSchedUser.setPreferredSize(new Dimension(200, 30));
        cbSchedUser.addActionListener(e -> onActiveUserChanged(cbSchedUser));
        contextBar.add(cbSchedUser);

        contextBar.add(new JLabel("Filter Hari:"));
        String[] filterDays = new String[HARI_MINGGUAN.length + 1];
        filterDays[0] = "Semua Hari";
        System.arraycopy(HARI_MINGGUAN, 0, filterDays, 1, HARI_MINGGUAN.length);
        cbSchedFilterHari = new JComboBox<>(filterDays);
        cbSchedFilterHari.addActionListener(e -> refreshScheduleTable());
        contextBar.add(cbSchedFilterHari);

        JButton btnAuto = UIHelper.createSecondaryButton("Rekomendasi Pemula (3 Hari)");
        btnAuto.addActionListener(e -> handleGenerateBeginnerSchedule());
        contextBar.add(btnAuto);
        topStack.add(contextBar);
        topStack.add(Box.createVerticalStrut(10));

        RoundedPanel formCard = UIHelper.createCard(new BorderLayout(0, 8));
        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        inputRow.setOpaque(false);
        cbSchedHari = new JComboBox<>(HARI_MINGGUAN);
        cbSchedHari.setSelectedItem(AppTheme.getTodayIndonesianName());
        cbSchedWorkout = new JComboBox<>();
        cbSchedWorkout.setPreferredSize(new Dimension(260, 30));
        spSchedSet = new JSpinner(new SpinnerNumberModel(3, 1, 20, 1));
        spSchedSet.setPreferredSize(new Dimension(60, 30));
        spSchedRep = new JSpinner(new SpinnerNumberModel(12, 0, 100, 1));
        spSchedRep.setPreferredSize(new Dimension(60, 30));
        spSchedDurasi = new JSpinner(new SpinnerNumberModel(15, 1, 180, 5));
        spSchedDurasi.setPreferredSize(new Dimension(65, 30));
        inputRow.add(new JLabel("Hari:"));
        inputRow.add(cbSchedHari);
        inputRow.add(new JLabel("Gerakan:"));
        inputRow.add(cbSchedWorkout);
        inputRow.add(new JLabel("Set:"));
        inputRow.add(spSchedSet);
        inputRow.add(new JLabel("Rep:"));
        inputRow.add(spSchedRep);
        inputRow.add(new JLabel("Durasi (mnt):"));
        inputRow.add(spSchedDurasi);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setOpaque(false);
        JButton btnAdd = UIHelper.createPrimaryButton("Tambah Jadwal");
        btnAdd.addActionListener(e -> handleAddSchedule());
        JButton btnUpdate = UIHelper.createSecondaryButton("Ubah Terpilih");
        btnUpdate.addActionListener(e -> handleUpdateSchedule());
        JButton btnDel = UIHelper.createDangerButton("Hapus Jadwal");
        btnDel.addActionListener(e -> handleDeleteSchedule());
        btnRow.add(btnAdd);
        btnRow.add(btnUpdate);
        btnRow.add(btnDel);

        formCard.add(inputRow, BorderLayout.NORTH);
        formCard.add(btnRow, BorderLayout.SOUTH);
        topStack.add(formCard);
        center.add(topStack, BorderLayout.NORTH);

        RoundedPanel tableCard = UIHelper.createCard(new BorderLayout(0, 10));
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
                UIHelper.showError(this, "Gagal Update Status", "Status selesai gagal disimpan ke database.");
                refreshScheduleTable();
            }
        });

        scheduleTable = new JTable(scheduleTableModel);
        scheduleTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && scheduleTable.getSelectedRow() >= 0) {
                WorkoutSchedule ws = cachedSchedules.get(scheduleTable.getSelectedRow());
                selectedScheduleId = ws.getId();
                cbSchedHari.setSelectedItem(AppTheme.toTitleCase(ws.getHariLatihan()));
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
        tableCard.add(UIHelper.wrapTable(scheduleTable), BorderLayout.CENTER);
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
                        AppTheme.toTitleCase(ws.getHariLatihan()),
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
            UIHelper.showWarn(this, "Pilih Workout", "Data katalog workout masih kosong.");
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
                UIHelper.showError(this, "Gagal Menambah Jadwal", "Jadwal workout gagal disimpan.");
            }
        } catch (IllegalArgumentException ex) {
            UIHelper.showWarn(this, "Validasi Jadwal", ex.getMessage());
        }
    }

    private void handleUpdateSchedule() {
        if (!ensureDbOnline() || activeUser == null) {
            return;
        }
        if (selectedScheduleId <= 0) {
            UIHelper.showWarn(this, "Pilih Data", "Pilih jadwal di tabel yang ingin diubah.");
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
                UIHelper.showInfo(this, "Berhasil", "Jadwal workout berhasil diperbarui.");
            } else {
                UIHelper.showError(this, "Gagal Mengubah Jadwal", "Perubahan gagal disimpan.");
            }
        } catch (IllegalArgumentException ex) {
            UIHelper.showWarn(this, "Validasi Jadwal", ex.getMessage());
        }
    }

    private void handleDeleteSchedule() {
        if (!ensureDbOnline()) {
            return;
        }
        if (selectedScheduleId <= 0) {
            UIHelper.showWarn(this, "Pilih Data", "Pilih jadwal di tabel yang ingin dihapus.");
            return;
        }
        if (workoutService.deleteSchedule(selectedScheduleId)) {
            refreshScheduleTable();
            refreshDashboard();
            refreshReports();
        } else {
            UIHelper.showError(this, "Gagal Menghapus", "Jadwal gagal dihapus dari database.");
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
        UIHelper.showInfo(this, "Rekomendasi Dibuat", added.size() + " jadwal latihan PEMULA (Senin, Rabu, Jumat) ditambahkan.");
    }

    // =========================================================================
    // HALAMAN 6: LAPORAN SQL JOIN
    // =========================================================================
    private JPanel createReportsPanel() {
        JPanel panel = UIHelper.createPagePanel();
        panel.add(UIHelper.createPageHeader(
                "Laporan Terpadu (SQL JOIN)",
                new JLabel("Laporan multi-tabel: 4-tabel JOIN Nutrisi & Budget dan 3-tabel JOIN Jadwal Workout.")
        ), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(AppTheme.FONT_BODY_BOLD);

        // Tab 1: Nutrisi & Budget
        RoundedPanel tabNutri = UIHelper.createCard(new BorderLayout(0, 10));
        JPanel f1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        f1.setOpaque(false);
        f1.add(new JLabel("Cari User:"));
        txtRepNutriSearch = new JTextField(16);
        f1.add(txtRepNutriSearch);
        f1.add(new JLabel("Goal:"));
        cbRepNutriGoal = new JComboBox<>(new String[]{"Semua Goal", "Bulking", "Cutting", "Maintain"});
        f1.add(cbRepNutriGoal);
        JButton b1 = UIHelper.createPrimaryButton("Tampilkan");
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
        tabNutri.add(UIHelper.wrapTable(t1), BorderLayout.CENTER);
        t1.getColumnModel().getColumn(0).setPreferredWidth(110);
        t1.getColumnModel().getColumn(1).setPreferredWidth(92);
        t1.getColumnModel().getColumn(1).setCellRenderer(badgeRenderer);
        t1.getColumnModel().getColumn(2).setPreferredWidth(98);
        t1.getColumnModel().getColumn(3).setPreferredWidth(62);
        t1.getColumnModel().getColumn(4).setPreferredWidth(84);
        t1.getColumnModel().getColumn(5).setPreferredWidth(88);
        t1.getColumnModel().getColumn(6).setPreferredWidth(100);
        t1.getColumnModel().getColumn(7).setPreferredWidth(100);
        t1.getColumnModel().getColumn(8).setPreferredWidth(120);
        t1.getColumnModel().getColumn(8).setCellRenderer(badgeRenderer);
        tabs.addTab("Nutrisi & Budget (4 Tabel JOIN)", tabNutri);

        // Tab 2: Jadwal Workout
        RoundedPanel tabWork = UIHelper.createCard(new BorderLayout(0, 10));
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
        JButton b2 = UIHelper.createPrimaryButton("Tampilkan");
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
        tabWork.add(UIHelper.wrapTable(t2), BorderLayout.CENTER);
        t2.getColumnModel().getColumn(4).setCellRenderer(badgeRenderer);
        t2.getColumnModel().getColumn(9).setCellRenderer(badgeRenderer);
        tabs.addTab("Jadwal Workout (3 Tabel JOIN)", tabWork);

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
                        AppTheme.formatRupiah(r.totalBiaya),
                        AppTheme.formatRupiah(r.budgetHarian),
                        r.statusBudget
                });
            }
        } catch (SQLException ex) {
            UIHelper.showError(this, "Gagal Memuat Laporan Nutrisi", ex.getMessage());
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
            UIHelper.showError(this, "Gagal Memuat Laporan Workout", ex.getMessage());
        }
    }

    private boolean ensureDbOnline() {
        if (!dbOnline) {
            UIHelper.showWarn(this, "Database Offline", "Hubungkan aplikasi ke PostgreSQL terlebih dahulu (klik 'Refresh Koneksi DB').");
            return false;
        }
        return true;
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
        AppTheme.setup();
        SwingUtilities.invokeLater(() -> {
            MainApp app = new MainApp();
            app.setVisible(true);
        });
    }
}
