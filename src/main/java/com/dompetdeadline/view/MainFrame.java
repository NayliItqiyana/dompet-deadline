package com.dompetdeadline.view;

import com.dompetdeadline.model.*;
import com.dompetdeadline.repository.*;
import com.dompetdeadline.service.*;
import com.dompetdeadline.util.*;

import javax.swing.*;
import java.awt.*;
import java.time.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);

    private final AppService service;
    private final TransactionRepository txRepo;
    private final TaskRepository taskRepo;
    private final CategoryRepository categoryRepo;
    private final BudgetRepository budgetRepo;

    private final DashboardPanel dashboard;
    private final TransactionsPanel transactions;
    private final TasksPanel tasks;
    private final CategoriesPanel categories;
    private final StatisticsPanel statistics;
    private final BudgetsPanel budgets;

    private final Set<Integer> notified = new HashSet<>();

    public MainFrame() throws Exception {

        DatabaseManager.initialize();

        txRepo = new TransactionRepository();
        taskRepo = new TaskRepository();
        categoryRepo = new CategoryRepository();
        budgetRepo = new BudgetRepository();

        service = new AppService(
            txRepo,
            taskRepo
        );

        setTitle(
            "Dompet Deadline - Keuangan & Deadline Mahasiswa"
        );

        setDefaultCloseOperation(
            JFrame.EXIT_ON_CLOSE
        );

        setMinimumSize(
            new Dimension(1080, 720)
        );

        setSize(
            1240,
            780
        );

        setLocationRelativeTo(null);

        setIconImage(createIcon());

        dashboard =
            new DashboardPanel(
                service,
                this::refreshAll
            );

        transactions =
            new TransactionsPanel(
                txRepo,
                categoryRepo,
                taskRepo,
                this::refreshAll
            );

        tasks =
            new TasksPanel(
                taskRepo,
                this::refreshAll
            );

        categories =
            new CategoriesPanel(
                categoryRepo,
                this::refreshAll
            );

        statistics =
            new StatisticsPanel(
                service
            );

        budgets =
            new BudgetsPanel(
                budgetRepo,
                categoryRepo,
                this::refreshAll
            );

        content.setOpaque(false);

        content.add(
            dashboard,
            "dashboard"
        );

        content.add(
            transactions,
            "transactions"
        );

        content.add(
            tasks,
            "tasks"
        );

        content.add(
            categories,
            "categories"
        );

        content.add(
            statistics,
            "statistics"
        );

        content.add(
            budgets,
            "budgets"
        );

        setContentPane(
            buildRoot()
        );

        showPage("dashboard");

        startReminderTimer();
    }

    private Image createIcon() {

        BufferedImageFactory f =
            new BufferedImageFactory();

        return f.image();
    }

    private JPanel buildRoot() {

        JPanel root =
            new JPanel(
                new BorderLayout()
            );

        root.setBackground(
            AppTheme.backgroundColor()
        );

        root.add(
            buildSidebar(),
            BorderLayout.WEST
        );

        root.add(
            content,
            BorderLayout.CENTER
        );

        return root;
    }

    private JPanel buildSidebar() {

        JPanel side =
            new JPanel();

        side.setBackground(
            AppTheme.cardColor()
        );

        side.setPreferredSize(
            new Dimension(235, 0)
        );

        side.setBorder(
            BorderFactory.createEmptyBorder(
                24,
                18,
                24,
                18
            )
        );

        side.setLayout(
            new BoxLayout(
                side,
                BoxLayout.Y_AXIS
            )
        );

        JLabel brand =
            new JLabel(
                "Dompet Deadline"
            );

        brand.setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                20
            )
        );

        brand.setForeground(
            AppTheme.textColor()
        );

        side.add(brand);

        JLabel sub =
            new JLabel(
                "student money + tasks"
            );

        sub.setForeground(
            AppTheme.mutedColor()
        );

        sub.setBorder(
            BorderFactory.createEmptyBorder(
                4,
                30,
                24,
                0
            )
        );

        side.add(sub);

        addNav(
            side,
            "Dashboard",
            "dashboard"
        );

        addNav(
            side,
            "Keuangan",
            "transactions"
        );

        addNav(
            side,
            "Tugas",
            "tasks"
        );

        addNav(
            side,
            "Kategori",
            "categories"
        );

        addNav(
            side,
            "Statistik",
            "statistics"
        );

        addNav(
            side,
            "Anggaran",
            "budgets"
        );

        JButton themeButton =
            new JButton(
                AppTheme.isDarkMode()
                    ? "Light Mode"
                    : "Dark Mode"
            );

        themeButton.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        themeButton.setMaximumSize(
            new Dimension(
                Integer.MAX_VALUE,
                44
            )
        );

        themeButton.setHorizontalAlignment(
            SwingConstants.LEFT
        );

        themeButton.setFocusPainted(false);

        themeButton.setBorder(
            BorderFactory.createEmptyBorder(
                10,
                14,
                10,
                10
            )
        );

        themeButton.setBackground(
            AppTheme.cardColor()
        );

        themeButton.setForeground(
            AppTheme.textColor()
        );

        themeButton.setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                13
            )
        );

        themeButton.addActionListener(
            e -> toggleTheme()
        );

        side.add(
            Box.createVerticalStrut(10)
        );

        side.add(
            themeButton
        );

        side.add(
            Box.createVerticalGlue()
        );

        JLabel hint =
            new JLabel(
                "<html>Keep your money & deadlines<br>under control.</html>"
            );

        hint.setForeground(
            AppTheme.mutedColor()
        );

        hint.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        side.add(hint);

        return side;
    }

    private void addNav(
        JPanel side,
        String text,
        String key
    ) {

        JButton b =
            new JButton(text);

        b.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        b.setMaximumSize(
            new Dimension(
                Integer.MAX_VALUE,
                44
            )
        );

        b.setHorizontalAlignment(
            SwingConstants.LEFT
        );

        b.setBorder(
            BorderFactory.createEmptyBorder(
                10,
                14,
                10,
                10
            )
        );

        b.setFocusPainted(false);

        b.setBackground(
            AppTheme.cardColor()
        );

        b.setForeground(
            AppTheme.textColor()
        );

        b.setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                13
            )
        );

        b.addActionListener(
            e -> showPage(key)
        );

        side.add(
            Box.createVerticalStrut(6)
        );

        side.add(b);
    }

    private void showPage(String key) {

        cards.show(
            content,
            key
        );

        if (key.equals("dashboard")) {
            dashboard.refresh();
        }

        if (key.equals("transactions")) {
            transactions.refresh();
        }

        if (key.equals("tasks")) {
            tasks.refresh();
        }

        if (key.equals("categories")) {
            categories.refresh();
        }

        if (key.equals("statistics")) {
            statistics.refresh();
        }

        if (key.equals("budgets")) {
            budgets.refresh();
        }
    }

    private void refreshAll() {

        dashboard.refresh();
        transactions.refresh();
        tasks.refresh();
        categories.refresh();
        statistics.refresh();
        budgets.refresh();
    }

    private void toggleTheme() {

        AppTheme.toggle();

        dispose();

        SwingUtilities.invokeLater(() -> {

            try {

                AppTheme.install();

                MainFrame frame =
                    new MainFrame();

                frame.setVisible(true);

                AppTheme.refreshComponentTree(
                    frame.getContentPane()
                );

                SwingUtilities.updateComponentTreeUI(
                    frame
                );

                frame.revalidate();
                frame.repaint();

            } catch (Exception ex) {

                ex.printStackTrace();

                AppUtils.error(
                    null,
                    "Gagal mengubah tema:\n" +
                    ex.getMessage()
                );
            }
        });
    }

    private void startReminderTimer() {

        javax.swing.Timer t =
            new javax.swing.Timer(
                60_000,
                e -> checkReminders()
            );

        t.setInitialDelay(2_000);

        t.start();
    }

    private void checkReminders() {

        new SwingWorker<List<Task>, Void>() {

            protected List<Task> doInBackground()
                throws Exception {

                return service.dueWithin24Hours();
            }

            protected void done() {

                try {

                    for (Task task : get()) {

                        if (
                            notified.add(
                                task.getId()
                            )
                        ) {
                            notifyTask(task);
                        }
                    }

                } catch (Exception ex) {
                    // ignore reminder errors
                }
            }

        }.execute();
    }

    private void notifyTask(Task task) {

        String msg =
            task.getTitle() +
            " - deadline " +
            AppUtils.DATE_TIME.format(
                task.getDueDate()
            );

        if (SystemTray.isSupported()) {

            try {

                SystemTray tray =
                    SystemTray.getSystemTray();

                TrayIcon icon =
                    new TrayIcon(
                        createIcon(),
                        "Dompet Deadline"
                    );

                icon.setImageAutoSize(true);

                tray.add(icon);

                icon.displayMessage(
                    "Deadline mendekat",
                    msg,
                    TrayIcon.MessageType.WARNING
                );

                new javax.swing.Timer(
                    8000,
                    e -> tray.remove(icon)
                ).start();

                return;

            } catch (Exception ignored) {
            }
        }

        AppUtils.info(
            this,
            "Deadline mendekat!\n\n" +
            msg
        );
    }

    private static class BufferedImageFactory {

        Image image() {

            java.awt.image.BufferedImage b =
                new java.awt.image.BufferedImage(
                    32,
                    32,
                    java.awt.image.BufferedImage.TYPE_INT_ARGB
                );

            Graphics2D g =
                b.createGraphics();

            g.setColor(
                AppTheme.YELLOW
            );

            g.fillOval(
                2,
                2,
                28,
                28
            );

            g.setColor(
                AppTheme.TEXT
            );

            g.drawString(
                "D",
                11,
                21
            );

            g.dispose();

            return b;
        }
    }
}