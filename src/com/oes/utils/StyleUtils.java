package com.oes.utils;

import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.border.EmptyBorder;
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatClientProperties;

public class StyleUtils {

    // Modern Dark Mode Color Palette (Elegant Indigo Theme)
    public static final Color PRIMARY_COLOR = new Color(0x818CF8); // Soft Indigo for contrast
    public static final Color ON_PRIMARY = new Color(0xFFFFFF);
    public static final Color PRIMARY_CONTAINER = new Color(0x4F46E5); // Deep Indigo for buttons/bars
    public static final Color ON_PRIMARY_CONTAINER = new Color(0xFFFFFF);
    
    public static final Color SURFACE = new Color(0x121212); // Deep Space
    public static final Color SURFACE_CONTAINER_LOW = new Color(0x1E1E1E); 
    public static final Color SURFACE_CONTAINER_LOWEST = new Color(0x282828); // Cards
    
    public static final Color ON_SURFACE = new Color(0xE0E0E0); // Off-white
    public static final Color ON_SURFACE_VARIANT = new Color(0xA0A0A0); // Grey Text
    
    public static final Color SECONDARY_CONTAINER = new Color(0xCBE7F5);
    public static final Color ON_SECONDARY_CONTAINER = new Color(0x4E6874);
    
    // Default system font (if custom fonts fail)
    public static final Font DISPLAY_FONT = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    
    public static final Color SUCCESS_COLOR = new Color(0x10B981);
    public static final Color WARNING_COLOR = new Color(0xEF4444);

    public static void applyCardStyle(javax.swing.JComponent component) {
        component.setBackground(SURFACE_CONTAINER_LOWEST);
        component.putClientProperty(FlatClientProperties.STYLE, "arc: 12");
        component.setBorder(new EmptyBorder(16, 16, 16, 16));
    }
    
    public static void applyPrimaryButtonStyle(javax.swing.JButton button) {
        button.setBackground(PRIMARY_CONTAINER);
        button.setForeground(ON_PRIMARY);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.putClientProperty(FlatClientProperties.STYLE, "arc: 6; margin: 8, 16, 8, 16");
        button.setFocusPainted(false);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(PRIMARY_COLOR);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(PRIMARY_CONTAINER);
            }
        });
    }
    
    public static void applySecondaryButtonStyle(javax.swing.JButton button) {
        button.setBackground(SURFACE_CONTAINER_LOW);
        button.setForeground(ON_SURFACE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.putClientProperty(FlatClientProperties.STYLE, "arc: 6; margin: 8, 16, 8, 16");
        button.setFocusPainted(false);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(new Color(0xE1E3E4));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(SURFACE_CONTAINER_LOW);
            }
        });
    }

    public static void applySidebarStyle(javax.swing.JPanel panel) {
        panel.setBackground(PRIMARY_CONTAINER);
    }

    public static void applySidebarButtonStyle(javax.swing.JButton button) {
        button.setBackground(PRIMARY_CONTAINER);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.putClientProperty(FlatClientProperties.STYLE, "arc: 6; margin: 10, 16, 10, 16; borderWidth: 0");
        button.setFocusPainted(false);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(PRIMARY_COLOR);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(PRIMARY_CONTAINER);
            }
        });
    }
}
