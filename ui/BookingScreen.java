package com.ticket.ui;

import com.ticket.dao.BookingDAO;
import com.ticket.module.Booking;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class BookingScreen extends JFrame {
    private JTextField nameField;
    private JComboBox<String> seatBox;
    private JComboBox<String> modeBox, fromBox, toBox;
    private JButton bookBtn;

    public BookingScreen() {
        setTitle("Ticket Booking");
        setSize(450, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Colors
        Color bgColor = new Color(245, 248, 252);
        Color panelColor = Color.WHITE;
        Color headerColor = new Color(30, 144, 255);
        Color buttonColor = new Color(0, 123, 255);
        Color buttonHoverColor = new Color(0, 102, 204);
        Color borderColor = new Color(200, 200, 200);

        getContentPane().setBackground(bgColor);

        // Header Label - full width with padding & shadow
        JLabel titleLabel = new JLabel("Book Your Ticket", JLabel.CENTER);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(headerColor);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setPreferredSize(new Dimension(450, 60));
        titleLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, new Color(0, 80, 170)));

        // Card panel for inputs with padding and drop shadow effect
        JPanel panel = new JPanel();
        panel.setBackground(panelColor);
        panel.setBorder(new EmptyBorder(30, 45, 30, 45));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(true);

        // Create input fields with consistent spacing & style
        panel.add(createFieldPanel("Name:", nameField = new JTextField()));
        panel.add(Box.createVerticalStrut(20));
        panel.add(createFieldPanel("Mode of Transport:", modeBox = new JComboBox<>(new String[]{"Train", "Bus", "Flight"})));
        panel.add(Box.createVerticalStrut(20));
        panel.add(createFieldPanel("From:", fromBox = new JComboBox<>(new String[]{"Greater Noida", "Delhi", "Mumbai", "Kanpur", "Agra", "Kolkata", "Patna"})));
        panel.add(Box.createVerticalStrut(20));
        panel.add(createFieldPanel("To:", toBox = new JComboBox<>(new String[]{"Agra", "Kanpur", "Lucknow", "Bangalore", "Chennai", "Kolkata"})));
        panel.add(Box.createVerticalStrut(20));
        panel.add(createFieldPanel("Available Seats:", seatBox = new JComboBox<>()));
        panel.add(Box.createVerticalStrut(30));

        // Book Button
        bookBtn = new JButton("Book Ticket");
        bookBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        bookBtn.setBackground(buttonColor);
        bookBtn.setForeground(Color.WHITE);
        bookBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        bookBtn.setFocusPainted(false);
        bookBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bookBtn.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        bookBtn.setEnabled(false);

        // Hover effect on button
        bookBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                bookBtn.setBackground(buttonHoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                bookBtn.setBackground(buttonColor);
            }
        });

        bookBtn.addActionListener(this::handleBooking);

        panel.add(bookBtn);

        add(titleLabel, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);

        // Listeners to update seats and validate form
        ActionListener updateSeatsAndValidate = e -> {
            loadAvailableSeats();
            validateBookingForm();
        };
        modeBox.addActionListener(updateSeatsAndValidate);
        fromBox.addActionListener(updateSeatsAndValidate);
        toBox.addActionListener(updateSeatsAndValidate);
        nameField.getDocument().addDocumentListener(new SimpleDocumentListener(this::validateBookingForm) {});

        setVisible(true);

        loadAvailableSeats();
        validateBookingForm();
    }

    private JPanel createFieldPanel(String labelText, JComponent inputField) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        label.setPreferredSize(new Dimension(150, 30));

        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        if (inputField instanceof JTextField) {
            ((JTextField) inputField).setColumns(15);
            ((JTextField) inputField).setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
            ));
        } else if (inputField instanceof JComboBox) {
            ((JComboBox<?>) inputField).setMaximumRowCount(6);
            ((JComboBox<?>) inputField).setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        }

        JPanel fieldPanel = new JPanel(new BorderLayout(10, 0));
        fieldPanel.setBackground(Color.WHITE);
        fieldPanel.add(label, BorderLayout.WEST);
        fieldPanel.add(inputField, BorderLayout.CENTER);
        return fieldPanel;
    }

    private void loadAvailableSeats() {
        seatBox.removeAllItems();

        String mode = (String) modeBox.getSelectedItem();
        String from = (String) fromBox.getSelectedItem();
        String to = (String) toBox.getSelectedItem();

        if (mode != null && from != null && to != null && !from.equals(to)) {
            Booking tempBooking = new Booking();
            tempBooking.setMode(mode);
            tempBooking.setFrom(from);
            tempBooking.setTo(to);

            List<String> availableSeats = new BookingDAO().getAvailableSeats(tempBooking);

            if (availableSeats.isEmpty()) {
                seatBox.addItem("No seats available");
                seatBox.setEnabled(false);
            } else {
                for (String seat : availableSeats) {
                    seatBox.addItem(seat);
                }
                seatBox.setEnabled(true);
            }
        } else {
            seatBox.addItem("Select valid route");
            seatBox.setEnabled(false);
        }
    }

    private void handleBooking(ActionEvent e) {
        String name = nameField.getText().trim();
        String mode = (String) modeBox.getSelectedItem();
        String from = (String) fromBox.getSelectedItem();
        String to = (String) toBox.getSelectedItem();
        String seat = (String) seatBox.getSelectedItem();

        if (!validateName(name)) {
            showError("Please enter a valid name using only letters and spaces.");
            return;
        }
        if (mode == null || from == null || to == null || from.equals(to)) {
            showError("Please select a valid route.");
            return;
        }
        if (seat == null || !seatBox.isEnabled() || seat.equals("No seats available") || seat.equals("Select valid route")) {
            showError("Please select an available seat before booking.");
            return;
        }

        int seatNumber;
        try {
            seatNumber = Integer.parseInt(seat);
        } catch (NumberFormatException ex) {
            showError("Invalid seat selection.");
            return;
        }

        int distance = calculateDistance(from, to);
        double fare = calculateFare(mode, distance);

        Booking booking = new Booking();
        booking.setName(name);
        booking.setMode(mode);
        booking.setFrom(from);
        booking.setTo(to);
        booking.setSeatNo(seatNumber);
        booking.setDistance(distance);
        booking.setFare(fare);

        boolean saved = new BookingDAO().saveBooking(booking);
        if (saved) {
            JOptionPane.showMessageDialog(this, "Booking successful! Your seat " + seatNumber + " is confirmed.");
            loadAvailableSeats();
            validateBookingForm();
        } else {
            showError("Unable to save booking. Please try again.");
        }
    }

    private boolean validateName(String name) {
        return name != null && !name.isEmpty() && name.matches("[a-zA-Z\\s]+");
    }

    private void validateBookingForm() {
        String name = nameField.getText().trim();
        String from = (String) fromBox.getSelectedItem();
        String to = (String) toBox.getSelectedItem();
        String seat = (String) seatBox.getSelectedItem();

        boolean enabled = validateName(name)
                && from != null && to != null && !from.equals(to)
                && seat != null && seatBox.isEnabled()
                && !seat.equals("No seats available") && !seat.equals("Select valid route");

        bookBtn.setEnabled(enabled);
    }

    private int calculateDistance(String from, String to) {
        if (from.equals(to)) {
            return 0;
        }

        switch (from + "->" + to) {
            case "Greater Noida->Delhi":
            case "Delhi->Greater Noida":
                return 50;
            case "Mumbai->Kolkata":
            case "Kolkata->Mumbai":
                return 2100;
            case "Agra->Kanpur":
            case "Kanpur->Agra":
                return 200;
            case "Delhi->Mumbai":
            case "Mumbai->Delhi":
                return 1400;
            case "Delhi->Kolkata":
            case "Kolkata->Delhi":
                return 1500;
            case "Lucknow->Bangalore":
            case "Bangalore->Lucknow":
                return 1650;
            case "Mumbai->Chennai":
            case "Chennai->Mumbai":
                return 1330;
            default:
                return 300; // Default distance for unspecified routes
        }
    }

    private double calculateFare(String mode, int distance) {
        switch (mode) {
            case "Train":
                return distance * 0.75;
            case "Bus":
                return distance * 0.65;
            case "Flight":
                return distance * 2.5;
            default:
                return distance * 1.0;
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Booking Error", JOptionPane.ERROR_MESSAGE);
    }

    // DocumentListener helper
    private abstract static class SimpleDocumentListener implements javax.swing.event.DocumentListener {
        private final Runnable onChange;
        public SimpleDocumentListener(Runnable onChange) { this.onChange = onChange; }
        public void insertUpdate(javax.swing.event.DocumentEvent e) { onChange.run(); }
        public void removeUpdate(javax.swing.event.DocumentEvent e) { onChange.run(); }
        public void changedUpdate(javax.swing.event.DocumentEvent e) { onChange.run(); }
    }
}
