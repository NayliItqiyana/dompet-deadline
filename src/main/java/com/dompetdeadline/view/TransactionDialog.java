package com.dompetdeadline.view;

import com.dompetdeadline.model.*;
import com.dompetdeadline.repository.*;
import com.dompetdeadline.util.*;

import javax.swing.*;
import java.awt.*;
import java.time.*;
import java.util.*;

public class TransactionDialog extends JDialog {

    interface SaveHandler {
        void save(Transaction t);
    }

    private final JTextField date = new JTextField();
    private final JTextField amount = new JTextField();
    private final JTextField note = new JTextField();

    private final JComboBox<TransactionType> type =
            new JComboBox<>(TransactionType.values());

    private final JComboBox<Category> category =
            new JComboBox<>();

    private final JComboBox<TaskItem> task =
            new JComboBox<>();

    private final Transaction existing;

    public TransactionDialog(
            Frame owner,
            Transaction existing,
            CategoryRepository cr,
            TaskRepository tr,
            SaveHandler handler
    ) {
        super(
                owner,
                existing == null
                        ? "Tambah Transaksi"
                        : "Edit Transaksi",
                true
        );

        this.existing = existing;

        setSize(480, 560);
        setLocationRelativeTo(owner);

        setLayout(new BorderLayout());

        getContentPane().setBackground(
                AppTheme.backgroundColor()
        );

        // =========================
        // FORM
        // =========================
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        form.setBorder(
                BorderFactory.createEmptyBorder(
                        24, 28, 10, 28
                )
        );

        GridBagConstraints g =
                new GridBagConstraints();

        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.insets = new Insets(5, 0, 5, 0);

        int y = 0;

        String[] labels = {
                "Tanggal (dd/MM/yyyy)",
                "Jenis",
                "Jumlah (rupiah)",
                "Kategori",
                "Tugas terkait",
                "Catatan"
        };

        JComponent[] fields = {
                date,
                type,
                amount,
                category,
                task,
                note
        };

        for (int i = 0; i < labels.length; i++) {

            g.gridx = 0;
            g.gridy = y++;

            JLabel label =
                    AppUtils.label(labels[i]);

            label.setForeground(
                    AppTheme.textColor()
            );

            form.add(label, g);

            g.gridy = y++;

            JComponent field = fields[i];

            // Text fields
            if (field instanceof JTextField) {
                field.setBackground(
                        AppTheme.cardColor()
                );

                field.setForeground(
                        AppTheme.textColor()
                );
            }

            // Combo boxes
            if (field instanceof JComboBox) {
                field.setBackground(
                        AppTheme.cardColor()
                );

                field.setForeground(
                        AppTheme.textColor()
                );
            }

            form.add(field, g);
        }

        add(form, BorderLayout.CENTER);

        // =========================
        // BUTTON AREA
        // =========================
        JPanel actions =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT
                        )
                );

        actions.setOpaque(false);

        JButton cancel =
                AppUtils.button(
                        "Batal",
                        AppTheme.cardColor()
                );

        JButton save =
                AppUtils.button(
                        "Simpan",
                        AppTheme.YELLOW
                );

        cancel.setForeground(
                AppTheme.textColor()
        );

        save.setForeground(
                AppTheme.TEXT
        );

        cancel.addActionListener(
                e -> dispose()
        );

        save.addActionListener(e -> {

            try {

                if (
                        date.getText()
                                .trim()
                                .isEmpty()
                                || amount.getText()
                                .trim()
                                .isEmpty()
                ) {
                    throw new IllegalArgumentException(
                            "Tanggal dan jumlah wajib diisi."
                    );
                }

                long val =
                        AppUtils.parseMoney(
                                amount.getText()
                        );

                if (val <= 0) {
                    throw new IllegalArgumentException(
                            "Jumlah harus lebih besar dari 0."
                    );
                }

                LocalDate d =
                        AppUtils.date(
                                date.getText()
                        );

                Category c =
                        (Category)
                                category.getSelectedItem();

                if (c == null) {
                    throw new IllegalArgumentException(
                            "Kategori wajib dipilih."
                    );
                }

                TaskItem ti =
                        (TaskItem)
                                task.getSelectedItem();

                Integer tid =
                        ti == null || ti.id == 0
                                ? null
                                : ti.id;

                Transaction t =
                        existing == null
                                ? new Transaction()
                                : existing;

                t.setDate(d);

                t.setType(
                        (TransactionType)
                                type.getSelectedItem()
                );

                t.setAmount(val);

                t.setCategoryId(
                        c.getId()
                );

                t.setTaskId(tid);

                t.setNote(
                        note.getText().trim()
                );

                handler.save(t);

                dispose();

            } catch (Exception ex) {

                AppUtils.error(
                        this,
                        ex.getMessage()
                );
            }
        });

        actions.add(cancel);
        actions.add(save);

        add(
                actions,
                BorderLayout.SOUTH
        );

        // =========================
        // TYPE CHANGE
        // =========================
        type.addActionListener(
                e -> {
                    if (isShowing()) {
                        reloadCategories(cr);
                    }
                }
        );

        // =========================
        // LOAD DATA
        // =========================
        load(cr, tr);
    }

    private void load(
            CategoryRepository cr,
            TaskRepository tr
    ) {

        try {

            reloadCategories(cr);

            for (Task t : tr.findAll()) {
                task.addItem(
                        new TaskItem(
                                t.getId(),
                                t.getTitle()
                        )
                );
            }

            task.insertItemAt(
                    new TaskItem(
                            0,
                            "Tidak ada"
                    ),
                    0
            );

            if (existing != null) {

                date.setText(
                        AppUtils.DATE.format(
                                existing.getDate()
                        )
                );

                type.setSelectedItem(
                        existing.getType()
                );

                amount.setText(
                        String.valueOf(
                                existing.getAmount()
                        )
                );

                note.setText(
                        existing.getNote() == null
                                ? ""
                                : existing.getNote()
                );

                selectCategory(
                        existing.getCategoryId()
                );

                if (existing.getTaskId() != null) {
                    selectTask(
                            existing.getTaskId()
                    );
                }

            } else {

                date.setText(
                        AppUtils.DATE.format(
                                LocalDate.now()
                        )
                );
            }

        } catch (Exception e) {

            AppUtils.error(
                    this,
                    "Gagal memuat data form: "
                            + e.getMessage()
            );
        }
    }

    private void reloadCategories(
            CategoryRepository cr
    ) {

        int selected =
                existing == null
                        ? 0
                        : existing.getCategoryId();

        category.removeAllItems();

        try {

            TransactionType selectedType =
                    (TransactionType)
                            type.getSelectedItem();

            for (Category c : cr.findAll()) {

                if (c.getType() == selectedType) {
                    category.addItem(c);
                }
            }

            if (selected > 0) {
                selectCategory(selected);
            }

        } catch (Exception e) {

            AppUtils.error(
                    this,
                    "Gagal memuat kategori: "
                            + e.getMessage()
            );
        }
    }

    private void selectCategory(int id) {

        for (int i = 0;
             i < category.getItemCount();
             i++) {

            if (
                    category
                            .getItemAt(i)
                            .getId() == id
            ) {
                category.setSelectedIndex(i);
                break;
            }
        }
    }

    private void selectTask(int id) {

        for (int i = 0;
             i < task.getItemCount();
             i++) {

            if (
                    task
                            .getItemAt(i)
                            .id == id
            ) {
                task.setSelectedIndex(i);
                break;
            }
        }
    }

    private static class TaskItem {

        int id;
        String title;

        TaskItem(
                int id,
                String title
        ) {
            this.id = id;
            this.title = title;
        }

        @Override
        public String toString() {
            return title;
        }
    }
}