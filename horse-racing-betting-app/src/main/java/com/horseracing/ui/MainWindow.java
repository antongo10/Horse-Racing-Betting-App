package com.horseracing.ui;

import com.horseracing.domain.*;
import com.horseracing.persistence.StorageService;
import com.horseracing.service.OddsService;
import com.horseracing.service.PayoutCalculator;
import com.horseracing.simulation.RaceResult;
import com.horseracing.simulation.RaceSimulator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainWindow extends JFrame {
    private final StorageService storage;
    private final User user;
    private Race currentRace;
    private Map<Horse, Double> currentOdds;

    private final JComboBox<Horse> horseCombo = new JComboBox<>();
    private final JComboBox<BetType> betTypeCombo = new JComboBox<>(BetType.values());
    private final JTextField stakeField = new JTextField("10.00", 8);
    private final JTextArea outputArea = new JTextArea(10, 40);
    private final JLabel balanceLabel = new JLabel();

    private final OddsService oddsService = new OddsService();
    private final RaceSimulator simulator = new RaceSimulator();
    private final PayoutCalculator payoutCalculator = new PayoutCalculator();

    public MainWindow() {
        super("Horse Racing Betting App (MVP)");
        this.storage = new StorageService(new java.io.File("."));
        this.user = storage.loadUserOrDefault("Player1");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        setResizable(false);

        JPanel top = new JPanel(new GridBagLayout());
        top.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row; top.add(new JLabel("Balance:"), gbc);
        gbc.gridx = 1; balanceLabel.setText(user.getBalance().toString()); top.add(balanceLabel, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; top.add(new JLabel("Horse:"), gbc);
        gbc.gridx = 1; top.add(horseCombo, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; top.add(new JLabel("Bet Type:"), gbc);
        gbc.gridx = 1; top.add(betTypeCombo, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; top.add(new JLabel("Stake (USD):"), gbc);
        gbc.gridx = 1; top.add(stakeField, gbc);

        row++;
        JButton placeBetBtn = new JButton("Place & Run Race");
        placeBetBtn.addActionListener(this::onPlaceBet);
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2; top.add(placeBetBtn, gbc);

        add(top, BorderLayout.NORTH);

        outputArea.setEditable(false);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        JButton newRaceBtn = new JButton("New Race");
        newRaceBtn.addActionListener(e -> setupRace());
        add(newRaceBtn, BorderLayout.SOUTH);

        setupRace();
        pack();
        setLocationRelativeTo(null);
    }

    private void setupRace() {
        List<Horse> horses = new ArrayList<>();
        horses.add(new Horse("Thunderbolt", 17.0, 0.9, 0.3));
        horses.add(new Horse("Sunrise", 16.5, 0.95, 0.2));
        horses.add(new Horse("Midnight", 16.8, 0.85, 0.4));
        horses.add(new Horse("Comet", 17.2, 0.8, 0.5));
        horses.add(new Horse("Riptide", 16.2, 0.9, 0.3));
        horses.add(new Horse("Aurora", 16.9, 0.88, 0.25));

        currentRace = new Race("Daily Derby", 1600, horses, Instant.now());
        currentOdds = oddsService.calculateOdds(currentRace);

        horseCombo.removeAllItems();
        for (Horse h : currentRace.getEntrants()) {
            horseCombo.addItem(h);
        }

        outputArea.setText("New race: " + currentRace.getName() + "\n");
        outputArea.append("Odds (decimal):\n");
        for (Map.Entry<Horse, Double> e : currentOdds.entrySet()) {
            outputArea.append(" - " + e.getKey().getName() + ": " + e.getValue() + "\n");
        }
    }

    private void onPlaceBet(ActionEvent e) {
        Horse selectedHorse = (Horse) horseCombo.getSelectedItem();
        BetType betType = (BetType) betTypeCombo.getSelectedItem();
        if (selectedHorse == null || betType == null) return;
        BigDecimal stake;
        try {
            stake = new BigDecimal(stakeField.getText().trim());
            if (stake.compareTo(BigDecimal.ZERO) <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid stake amount.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (user.getBalance().compareTo(stake) < 0) {
            JOptionPane.showMessageDialog(this, "Insufficient balance.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double odds = currentOdds.getOrDefault(selectedHorse, 2.0);
        Bet bet = new Bet(currentRace.getId(), selectedHorse, betType, stake, odds);

        // debit stake
        user.debit(stake);
        updateBalanceLabel();

        // run race
        RaceResult result = simulator.simulate(currentRace);
        outputArea.append("\nRace finished! Order:\n");
        int pos = 1;
        for (Horse h : result.getFinishingOrder()) {
            outputArea.append(pos + ". " + h.getName() + "\n");
            pos++;
        }

        // payout
        BigDecimal profit = payoutCalculator.calculateProfit(bet, result);
        if (profit.compareTo(BigDecimal.ZERO) > 0) {
            user.credit(stake.add(profit)); // credit back stake + profit
            outputArea.append("You WON! Payout: $" + stake.add(profit) + "\n");
        } else {
            outputArea.append("You lost. Better luck next time!\n");
        }
        updateBalanceLabel();

        // persist
        storage.saveUser(user);
        List<Bet> bets = storage.loadBets();
        bets.add(bet);
        storage.saveBets(bets);
    }

    private void updateBalanceLabel() {
        balanceLabel.setText(user.getBalance().toString());
    }
}