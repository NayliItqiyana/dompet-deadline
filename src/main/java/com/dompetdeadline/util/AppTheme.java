package com.dompetdeadline.util;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public final class AppTheme {

    public static final Color CREAM =
        Color.decode("#FFFDF7");

    public static final Color BG =
        Color.decode("#FFF9E8");

    public static final Color CARD =
        Color.decode("#FFFDF7");

    public static final Color YELLOW =
        Color.decode("#F6C85F");

    public static final Color YELLOW_DARK =
        Color.decode("#D9A441");

    public static final Color TEXT =
        Color.decode("#3F3A32");

    public static final Color MUTED =
        Color.decode("#7A746B");

    public static final Color PEACH =
        Color.decode("#FFD6BA");

    public static final Color PINK =
        Color.decode("#F6C6D8");

    public static final Color BLUE =
        Color.decode("#BFDFF5");

    public static final Color GREEN =
        Color.decode("#CDE8C8");

    public static final Color LAVENDER =
        Color.decode("#DCCCF6");

    private static boolean darkMode = false;

    private AppTheme() {
    }

    public static void install() {

        try {

            if (darkMode) {
                FlatDarkLaf.setup();
            } else {
                FlatLightLaf.setup();
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }

        applyDefaults();
    }

    private static void applyDefaults() {

        Color panelBackground =
            darkMode
                ? Color.decode("#202020")
                : BG;

        Color cardBackground =
            darkMode
                ? Color.decode("#2B2B2B")
                : CARD;

        Color textColor =
            darkMode
                ? Color.decode("#F5F5F5")
                : TEXT;

        Color mutedColor =
            darkMode
                ? Color.decode("#BDBDBD")
                : MUTED;

        UIManager.put(
            "Panel.background",
            panelBackground
        );

        UIManager.put(
            "Panel.foreground",
            textColor
        );

        UIManager.put(
            "Label.foreground",
            textColor
        );

        UIManager.put(
            "Table.background",
            cardBackground
        );

        UIManager.put(
            "Table.foreground",
            textColor
        );

        UIManager.put(
            "Table.gridColor",
            darkMode
                ? Color.decode("#444444")
                : new Color(235, 226, 205)
        );

        UIManager.put(
            "Table.selectionBackground",
            YELLOW
        );

        UIManager.put(
            "Table.selectionForeground",
            darkMode
                ? Color.BLACK
                : TEXT
        );

        UIManager.put(
            "TextField.background",
            cardBackground
        );

        UIManager.put(
            "TextField.foreground",
            textColor
        );

        UIManager.put(
            "TextArea.background",
            cardBackground
        );

        UIManager.put(
            "TextArea.foreground",
            textColor
        );

        UIManager.put(
            "ComboBox.background",
            cardBackground
        );

        UIManager.put(
            "ComboBox.foreground",
            textColor
        );

        UIManager.put(
            "ComboBox.font",
            new Font(
                "SansSerif",
                Font.PLAIN,
                14
            )
        );

        UIManager.put(
            "TextField.font",
            new Font(
                "SansSerif",
                Font.PLAIN,
                14
            )
        );

        UIManager.put(
            "ScrollPane.border",
            BorderFactory.createEmptyBorder()
        );
    }

    public static boolean isDarkMode() {
        return darkMode;
    }

    public static void toggle() {
        darkMode = !darkMode;
    }

    public static void setDarkMode(boolean dark) {
        darkMode = dark;
    }

    public static Color backgroundColor() {

        return darkMode
            ? Color.decode("#202020")
            : BG;
    }

    public static Color cardColor() {

        return darkMode
            ? Color.decode("#2B2B2B")
            : CARD;
    }

    public static Color textColor() {

        return darkMode
            ? Color.decode("#F5F5F5")
            : TEXT;
    }

    public static Color mutedColor() {

        return darkMode
            ? Color.decode("#BDBDBD")
            : MUTED;
    }

    public static Border cardBorder() {

        Color borderColor =
            darkMode
                ? Color.decode("#444444")
                : new Color(238, 227, 202);

        return new CompoundBorder(
            BorderFactory.createLineBorder(
                borderColor,
                1,
                true
            ),
            BorderFactory.createEmptyBorder(
                16,
                16,
                16,
                16
            )
        );
    }

    public static void refreshComponentTree(
        Component component
    ) {

        if (component == null) {
            return;
        }

        if (component instanceof JPanel) {

            Color current =
                component.getBackground();

            if (isLightBackground(current)) {

                component.setBackground(
                    cardColor()
                );
            }
        }

        if (component instanceof JLabel) {

            Color current =
                component.getForeground();

            if (isLightText(current)
                || isDarkText(current)) {

                component.setForeground(
                    textColor()
                );
            }
        }

        if (component instanceof JButton) {

            JButton button =
                (JButton) component;

            Color background =
                button.getBackground();

            Color foreground =
                button.getForeground();

            if (isLightBackground(background)
                || isDarkBackground(background)) {

                if (!isSpecialButtonColor(background)) {
                    button.setBackground(
                        cardColor()
                    );
                }
            }

            if (isLightText(foreground)
                || isDarkText(foreground)) {

                button.setForeground(
                    textColor()
                );
            }
        }

        if (component instanceof JTextField) {

            component.setBackground(
                cardColor()
            );

            component.setForeground(
                textColor()
            );
        }

        if (component instanceof JTextArea) {

            component.setBackground(
                cardColor()
            );

            component.setForeground(
                textColor()
            );
        }

        if (component instanceof Container) {

            Component[] children =
                ((Container) component)
                    .getComponents();

            for (Component child : children) {

                refreshComponentTree(child);
            }
        }
    }

    private static boolean isLightBackground(
        Color color
    ) {

        if (color == null) {
            return false;
        }

        return color.equals(BG)
            || color.equals(CARD)
            || color.equals(CREAM)
            || color.equals(Color.WHITE)
            || color.getRed() > 240
                && color.getGreen() > 240
                && color.getBlue() > 240;
    }

    private static boolean isDarkBackground(
        Color color
    ) {

        if (color == null) {
            return false;
        }

        return color.equals(
            Color.decode("#202020")
        )
        || color.equals(
            Color.decode("#252525")
        )
        || color.equals(
            Color.decode("#292929")
        )
        || color.equals(
            Color.decode("#2B2B2B")
        )
        || color.equals(
            Color.decode("#2D2D2D")
        )
        || color.equals(
            Color.decode("#303030")
        );
    }

    private static boolean isLightText(
        Color color
    ) {

        if (color == null) {
            return false;
        }

        return color.equals(Color.WHITE)
            || color.equals(
                Color.decode("#F5F5F5")
            )
            || color.equals(
                Color.decode("#BDBDBD")
            );
    }

    private static boolean isDarkText(
        Color color
    ) {

        if (color == null) {
            return false;
        }

        return color.equals(TEXT)
            || color.equals(
                Color.decode("#3F3A32")
            )
            || color.equals(
                Color.decode("#7A746B")
            );
    }

    private static boolean isSpecialButtonColor(
        Color color
    ) {

        if (color == null) {
            return false;
        }

        return color.equals(YELLOW)
            || color.equals(PEACH)
            || color.equals(PINK)
            || color.equals(BLUE)
            || color.equals(GREEN)
            || color.equals(LAVENDER);
    }
}