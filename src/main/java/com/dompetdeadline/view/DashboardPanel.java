package com.dompetdeadline.view;

import com.dompetdeadline.model.*;
import com.dompetdeadline.service.*;
import com.dompetdeadline.util.*;

import javax.swing.*;
import java.awt.*;
import java.time.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final AppService service;
    private final Runnable onRefresh;

    private final JLabel balance = new JLabel();
    private final JLabel income = new JLabel();
    private final JLabel expense = new JLabel();
    private final JLabel active = new JLabel();
    private final JLabel activeCost = new JLabel();
    private final JLabel deadlineList = new JLabel();

    public DashboardPanel(
        AppService service,
        Runnable onRefresh
    ) {

        this.service = service;
        this.onRefresh = onRefresh;

        setOpaque(false);

        setBorder(
            BorderFactory.createEmptyBorder(
                28,
                28,
                28,
                28
            )
        );

        setLayout(
            new BorderLayout(
                0,
                20
            )
        );

        add(
            header(),
            BorderLayout.NORTH
        );

        add(
            body(),
            BorderLayout.CENTER
        );
    }

    private JPanel header() {

        JPanel p =
            new JPanel(
                new BorderLayout()
            );

        p.setOpaque(false);

        JLabel title =
            new JLabel(
                "Welcome back!"
            );

        title.setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                28
            )
        );

        title.setForeground(
            AppTheme.textColor()
        );

        JLabel s =
            new JLabel(
                "Let's keep your money and deadlines under control."
            );

        s.setForeground(
            AppTheme.mutedColor()
        );

        JPanel x =
            new JPanel();

        x.setOpaque(false);

        x.setLayout(
            new BoxLayout(
                x,
                BoxLayout.Y_AXIS
            )
        );

        x.add(title);

        x.add(
            Box.createVerticalStrut(5)
        );

        x.add(s);

        p.add(
            x,
            BorderLayout.WEST
        );

        JButton b =
            AppUtils.button(
                "Cek Deadline",
                AppTheme.YELLOW
            );

        b.addActionListener(
            e -> onRefresh.run()
        );

        p.add(
            b,
            BorderLayout.EAST
        );

        return p;
    }

    private JPanel body() {

        JPanel p =
            new JPanel(
                new BorderLayout(
                    0,
                    18
                )
            );

        p.setOpaque(false);

        JPanel cards =
            new JPanel(
                new GridLayout(
                    1,
                    4,
                    14,
                    0
                )
            );

        cards.setOpaque(false);

        cards.add(
            statCard(
                "Saldo Bulan Ini",
                balance,
                AppTheme.YELLOW
            )
        );

        cards.add(
            statCard(
                "Pemasukan",
                income,
                AppTheme.GREEN
            )
        );

        cards.add(
            statCard(
                "Pengeluaran",
                expense,
                AppTheme.PEACH
            )
        );

        cards.add(
            statCard(
                "Tugas Aktif",
                active,
                AppTheme.BLUE
            )
        );

        p.add(
            cards,
            BorderLayout.NORTH
        );

        JPanel lower =
            new JPanel(
                new GridLayout(
                    1,
                    2,
                    14,
                    0
                )
            );

        lower.setOpaque(false);

        lower.add(
            deadlineCard()
        );

        lower.add(
            tipCard()
        );

        p.add(
            lower,
            BorderLayout.CENTER
        );

        return p;
    }

    private JPanel statCard(
        String title,
        JLabel value,
        Color accent
    ) {

        RoundedPanel r =
            new RoundedPanel(
                22,
                AppTheme.cardColor()
            );

        r.setLayout(
            new BorderLayout(
                0,
                8
            )
        );

        r.setBorder(
            AppTheme.cardBorder()
        );

        JLabel t =
            new JLabel(title);

        t.setForeground(
            AppTheme.mutedColor()
        );

        t.setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                12
            )
        );

        value.setForeground(
            AppTheme.textColor()
        );

        value.setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                22
            )
        );

        r.add(
            t,
            BorderLayout.NORTH
        );

        r.add(
            value,
            BorderLayout.CENTER
        );

        JPanel line =
            new JPanel();

        line.setBackground(
            accent
        );

        line.setPreferredSize(
            new Dimension(
                0,
                5
            )
        );

        r.add(
            line,
            BorderLayout.SOUTH
        );

        return r;
    }

    private JPanel deadlineCard() {

        RoundedPanel r =
            new RoundedPanel(
                22,
                AppTheme.cardColor()
            );

        r.setLayout(
            new BorderLayout(
                0,
                12
            )
        );

        r.setBorder(
            AppTheme.cardBorder()
        );

        JLabel h =
            new JLabel(
                "Deadline Terdekat"
            );

        h.setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                18
            )
        );

        h.setForeground(
            AppTheme.textColor()
        );

        r.add(
            h,
            BorderLayout.NORTH
        );

        JPanel top =
            new JPanel();

        top.setOpaque(false);

        top.setLayout(
            new BoxLayout(
                top,
                BoxLayout.Y_AXIS
            )
        );

        activeCost.setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                14
            )
        );

        activeCost.setForeground(
            AppTheme.isDarkMode()
                ? AppTheme.YELLOW
                : AppTheme.YELLOW_DARK
        );

        top.add(activeCost);

        top.add(
            Box.createVerticalStrut(8)
        );

        top.add(deadlineList);

        r.add(
            top,
            BorderLayout.CENTER
        );

        deadlineList.setVerticalAlignment(
            SwingConstants.TOP
        );

        deadlineList.setForeground(
            AppTheme.textColor()
        );

        deadlineList.setFont(
            new Font(
                "SansSerif",
                Font.PLAIN,
                14
            )
        );

        return r;
    }

    private JPanel tipCard() {

        Color tipBackground =
            AppTheme.isDarkMode()
                ? Color.decode("#3A3348")
                : AppTheme.LAVENDER;

        RoundedPanel r =
            new RoundedPanel(
                22,
                tipBackground
            );

        r.setLayout(
            new BorderLayout()
        );

        r.setBorder(
            BorderFactory.createEmptyBorder(
                24,
                24,
                24,
                24
            )
        );

        JLabel h =
            new JLabel(
                "Tiny habit"
            );

        h.setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                18
            )
        );

        h.setForeground(
            AppTheme.textColor()
        );

        JTextArea a =
            new JTextArea(
                "Catat pengeluaran yang berkaitan\n" +
                "dengan tugas kuliah supaya kamu\n" +
                "bisa tahu biaya sebenarnya setiap tugas.\n\n" +
                "Konsisten sedikit demi sedikit =\n" +
                "lebih tenang di akhir bulan."
            );

        a.setOpaque(false);

        a.setEditable(false);

        a.setFont(
            new Font(
                "SansSerif",
                Font.PLAIN,
                15
            )
        );

        a.setForeground(
            AppTheme.textColor()
        );

        r.add(
            h,
            BorderLayout.NORTH
        );

        r.add(
            a,
            BorderLayout.CENTER
        );

        return r;
    }

    public void refresh() {

        new SwingWorker<Object[], Void>() {

            protected Object[] doInBackground()
                throws Exception {

                return new Object[]{
                    service.currentMonthSummary(),
                    service.upcoming(3)
                };
            }

            @SuppressWarnings("unchecked")
            protected void done() {

                try {

                    Object[] a =
                        get();

                    AppService.MonthlySummary s =
                        (AppService.MonthlySummary) a[0];

                    balance.setText(
                        AppUtils.money(
                            s.getBalance()
                        )
                    );

                    income.setText(
                        AppUtils.money(
                            s.getIncome()
                        )
                    );

                    expense.setText(
                        AppUtils.money(
                            s.getExpense()
                        )
                    );

                    active.setText(
                        String.valueOf(
                            s.getActiveTasks()
                        )
                    );

                    activeCost.setText(
                        "Biaya tugas aktif: " +
                        AppUtils.money(
                            s.getActiveTaskCost()
                        )
                    );

                    StringBuilder b =
                        new StringBuilder(
                            "<html>"
                        );

                    for (
                        Task t :
                        (List<Task>) a[1]
                    ) {

                        long hours =
                            Duration.between(
                                LocalDateTime.now(),
                                t.getDueDate()
                            ).toHours();

                        String when =
                            hours < 24
                                ? Math.max(
                                    1,
                                    hours
                                ) + " jam lagi"
                                : Math.max(
                                    1,
                                    hours / 24
                                ) + " hari lagi";

                        b.append("<b>")
                            .append(t.getTitle())
                            .append("</b><br>")
                            .append(t.getCourse())
                            .append(" - ")
                            .append(when)
                            .append(" - <span style='color:")
                            .append(
                                AppTheme.isDarkMode()
                                    ? "#F6C85F"
                                    : "#D36B5D"
                            )
                            .append("'>")
                            .append(t.getPriority())
                            .append("</span><br><br>");
                    }

                    if (b.length() == 6) {

                        b.append(
                            "Belum ada deadline aktif."
                        );
                    }

                    b.append("</html>");

                    deadlineList.setText(
                        b.toString()
                    );

                    deadlineList.setForeground(
                        AppTheme.textColor()
                    );

                } catch (Exception e) {

                    e.printStackTrace();

                    Throwable cause =
                        e.getCause();

                    if (cause != null) {
                        cause.printStackTrace();
                    }

                    AppUtils.error(
                        DashboardPanel.this,
                        "Gagal memuat dashboard: " +
                        e.getMessage()
                    );
                }
            }

        }.execute();
    }
}