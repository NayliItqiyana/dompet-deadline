package com.dompetdeadline.view;

import com.dompetdeadline.model.*;
import com.dompetdeadline.util.*;

import javax.swing.*;
import java.awt.*;
import java.time.*;

public class TaskDialog extends JDialog {

    interface SaveHandler {
        void save(Task t);
    }

    private final JTextField title = new JTextField();
    private final JTextField course = new JTextField();
    private final JTextField due = new JTextField();

    private final JComboBox<Priority> priority =
            new JComboBox<>(Priority.values());

    private final JCheckBox done =
            new JCheckBox("Tugas sudah selesai");

    private final Task existing;

    public TaskDialog(
            Frame owner,
            Task existing,
            SaveHandler handler
    ) {
        super(
                owner,
                existing == null ? "Tambah Tugas" : "Edit Tugas",
                true
        );

        this.existing = existing;

        setSize(500, 500);
        setLocationRelativeTo(owner);

        getContentPane().setBackground(AppTheme.backgroundColor());
        getContentPane().setLayout(new BorderLayout());

        // =========================
        // FORM
        // =========================
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(
                BorderFactory.createEmptyBorder(24, 28, 10, 28)
        );

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.insets = new Insets(6, 0, 6, 0);

        int y = 0;

        JComponent[] fields = {
                title,
                course,
                due,
                priority,
                done
        };

        String[] labels = {
                "Judul",
                "Mata Kuliah",
                "Deadline (dd/MM/yyyy HH:mm)",
                "Prioritas",
                "Status"
        };

        for (int i = 0; i < labels.length; i++) {

            g.gridx = 0;
            g.gridy = y++;

            JLabel label = AppUtils.label(labels[i]);
            label.setForeground(AppTheme.textColor());

            form.add(label, g);

            g.gridy = y++;

            JComponent field = fields[i];

            // Pastikan komponen form mengikuti tema
            if (field instanceof JTextField) {
                field.setBackground(AppTheme.cardColor());
                field.setForeground(AppTheme.textColor());
            }

            if (field instanceof JComboBox) {
                field.setBackground(AppTheme.cardColor());
                field.setForeground(AppTheme.textColor());
            }

            if (field instanceof JCheckBox) {
                JCheckBox checkBox = (JCheckBox) field;
                checkBox.setOpaque(false);
                checkBox.setForeground(AppTheme.textColor());
            }

            form.add(field, g);
        }

        add(form, BorderLayout.CENTER);

        // =========================
        // BUTTON AREA
        // =========================
        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        actions.setOpaque(false);

        JButton cancel = AppUtils.button(
                "Batal",
                AppTheme.cardColor()
        );

        JButton save = AppUtils.button(
                "Simpan",
                AppTheme.YELLOW
        );

        cancel.setForeground(AppTheme.textColor());
        save.setForeground(AppTheme.TEXT);

        cancel.addActionListener(e -> dispose());

        save.addActionListener(e -> {

            try {

                if (
                        title.getText().trim().isEmpty()
                                || course.getText().trim().isEmpty()
                ) {
                    throw new IllegalArgumentException(
                            "Judul dan mata kuliah wajib diisi."
                    );
                }

                LocalDateTime dt =
                        AppUtils.dateTime(due.getText());

                Task task =
                        existing == null
                                ? new Task()
                                : existing;

                task.setTitle(
                        title.getText().trim()
                );

                task.setCourse(
                        course.getText().trim()
                );

                task.setDueDate(dt);

                task.setPriority(
                        (Priority) priority.getSelectedItem()
                );

                task.setCompleted(
                        done.isSelected()
                );

                handler.save(task);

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

        add(actions, BorderLayout.SOUTH);

        // =========================
        // LOAD EXISTING DATA
        // =========================
        if (existing != null) {

            title.setText(
                    existing.getTitle()
            );

            course.setText(
                    existing.getCourse()
            );

            due.setText(
                    AppUtils.DATE_TIME.format(
                            existing.getDueDate()
                    )
            );

            priority.setSelectedItem(
                    existing.getPriority()
            );

            done.setSelected(
                    existing.isCompleted()
            );

        } else {

            due.setText(
                    AppUtils.DATE_TIME.format(
                            LocalDateTime.now().plusDays(1)
                    )
            );
        }
    }
}