package com.dompetdeadline.view;

import com.dompetdeadline.model.*;
import com.dompetdeadline.service.AppService;
import com.dompetdeadline.util.*;

import javax.swing.*;
import java.awt.*;
import java.time.*;
import java.util.List;
import java.util.Locale;

public class StatisticsPanel extends JPanel {

    private final AppService service;
    private final BarChart chart = new BarChart();
    private final JComboBox<String> month = new JComboBox<>();

    public StatisticsPanel(AppService service) {
        this.service = service;

        setOpaque(false);
        setBorder(
            BorderFactory.createEmptyBorder(
                28, 28, 28, 28
            )
        );
        setLayout(new BorderLayout(0, 16));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(
            new BoxLayout(textPanel, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel("Statistik Pengeluaran");
        title.setFont(
            new Font("SansSerif", Font.BOLD, 28)
        );
        title.setForeground(AppTheme.textColor());

        JLabel subtitle = new JLabel(
            "Lihat pengeluaran per kategori untuk bulan yang dipilih."
        );
        subtitle.setForeground(AppTheme.mutedColor());

        textPanel.add(title);
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);

        month.setPreferredSize(
            new Dimension(170, 38)
        );

        header.add(month, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        RoundedPanel card =
            new RoundedPanel(
                22,
                AppTheme.cardColor()
            );

        card.setLayout(new BorderLayout());
        card.setBorder(AppTheme.cardBorder());

        card.add(chart, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);

        for (int i = 0; i < 12; i++) {
            YearMonth ym =
                YearMonth.now().minusMonths(i);

            month.addItem(
                ym.getMonth().getDisplayName(
                    java.time.format.TextStyle.FULL,
                    new Locale("id", "ID")
                )
                + " "
                + ym.getYear()
            );
        }

        month.addActionListener(e -> refresh());
    }

    public void refresh() {
        YearMonth ym =
            YearMonth.now().minusMonths(
                month.getSelectedIndex() < 0
                    ? 0
                    : month.getSelectedIndex()
            );

        new SwingWorker<
            List<AppService.CategoryExpense>,
            Void
        >() {

            @Override
            protected List<AppService.CategoryExpense>
            doInBackground() throws Exception {
                return service.categoryExpenses(ym);
            }

            @Override
            protected void done() {
                try {
                    chart.setData(get());
                } catch (Exception e) {
                    AppUtils.error(
                        StatisticsPanel.this,
                        "Gagal memuat statistik: "
                        + e.getMessage()
                    );
                }
            }
        }.execute();
    }

    private static class BarChart extends JPanel {

        private List<AppService.CategoryExpense> data =
            java.util.Collections.emptyList();

        BarChart() {
            setOpaque(false);
            setPreferredSize(
                new Dimension(600, 300)
            );
        }

        void setData(
            List<AppService.CategoryExpense> data
        ) {
            this.data =
                new java.util.ArrayList<>(data);

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 =
                (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int w = getWidth();
            int h = getHeight();

            int left = 70;
            int bottom = 50;
            int top = 20;
            int right = 20;

            /*
             * Sumbu chart.
             */
            g2.setColor(AppTheme.mutedColor());

            g2.drawLine(
                left,
                h - bottom,
                w - right,
                h - bottom
            );

            g2.drawLine(
                left,
                top,
                left,
                h - bottom
            );

            /*
             * Jika belum ada data.
             */
            if (data.isEmpty()) {
                g2.setFont(
                    new Font(
                        "SansSerif",
                        Font.PLAIN,
                        14
                    )
                );

                g2.setColor(
                    AppTheme.mutedColor()
                );

                g2.drawString(
                    "Belum ada pengeluaran pada bulan ini.",
                    left + 20,
                    h / 2
                );

                g2.dispose();
                return;
            }

            /*
             * Cari nilai terbesar.
             */
            long max = 1;

            for (
                AppService.CategoryExpense e : data
            ) {
                max = Math.max(
                    max,
                    e.getAmount()
                );
            }

            int n = data.size();
            int gap = 16;

            int usable =
                w - left - right;

            int bw =
                Math.max(
                    18,
                    (usable - gap * (n + 1)) / n
                );

            /*
             * Gambar setiap batang.
             */
            for (int i = 0; i < n; i++) {

                AppService.CategoryExpense e =
                    data.get(i);

                int x =
                    left
                    + gap
                    + i * (bw + gap);

                int bh =
                    (int) (
                        (h - bottom - top - 35)
                        * (
                            e.getAmount()
                            / (double) max
                        )
                    );

                int y =
                    h - bottom - bh;

                /*
                 * Batang.
                 */
                g2.setColor(
                    AppTheme.YELLOW
                );

                g2.fillRoundRect(
                    x,
                    y,
                    bw,
                    bh,
                    14,
                    14
                );

                /*
                 * Nilai uang.
                 */
                g2.setColor(
                    AppTheme.textColor()
                );

                g2.setFont(
                    new Font(
                        "SansSerif",
                        Font.BOLD,
                        11
                    )
                );

                String value =
                    AppUtils.money(
                        e.getAmount()
                    );

                int tw =
                    g2.getFontMetrics()
                       .stringWidth(value);

                g2.drawString(
                    value,
                    x + (bw - tw) / 2,
                    Math.max(
                        top + 12,
                        y - 6
                    )
                );

                /*
                 * Nama kategori.
                 */
                String name =
                    e.getCategory();

                if (name.length() > 12) {
                    name =
                        name.substring(0, 11)
                        + "...";
                }

                tw =
                    g2.getFontMetrics()
                       .stringWidth(name);

                g2.drawString(
                    name,
                    x + (bw - tw) / 2,
                    h - bottom + 20
                );
            }

            g2.dispose();
        }
    }
}