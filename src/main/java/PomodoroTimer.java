import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import javax.sound.sampled.*;

public class PomodoroTimer extends JFrame {
    // Configuraciones de tiempo
    private long workDuration = 25 * 60; // 25 min en segundos
    private long breakDuration = 5 * 60;  // 5 min en segundos
    private long timeRemaining = workDuration;
    
    private boolean isRunning = false;
    private boolean isBreak = false;
    private Timer timer;

    // UI Components
    private JLabel label;
    private JButton startStopButton;
    private JCheckBox autoRunCheck;
    
    // Archivos y Rutas (Adaptado a Linux/Ubuntu)
    private String homeDir = System.getProperty("user.home");
    private String statsFolder = homeDir + "/Pomodoro/Stats";
    private String statsFile = statsFolder + "/pomodoro_stats.properties";
    private String alarmSoundPath = homeDir + "/Pomodoro/alarmapomodoro.wav";

    public PomodoroTimer() {
        setTitle("Temporizador Pomodoro");
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new FlowLayout());

        // Asegurar carpetas
        new File(statsFolder).mkdirs();

        // Etiqueta de tiempo
        label = new JLabel(formatTime(timeRemaining));
        label.setFont(new Font("Helvetica", Font.BOLD, 48));
        add(label);

        // Botón Inicio
        startStopButton = new JButton("Iniciar");
        startStopButton.addActionListener(e -> startStop());
        add(startStopButton);

        // Botón Reiniciar
        JButton resetButton = new JButton("Reiniciar");
        resetButton.addActionListener(e -> reset());
        add(resetButton);

        // Botón Estadísticas
        JButton statsButton = new JButton("Mostrar Estadísticas");
        statsButton.addActionListener(e -> showStats());
        add(statsButton);

        // Checkbox Autorun
        autoRunCheck = new JCheckBox("Autorun");
        add(autoRunCheck);

        // Timer de Swing (ejecuta cada 1000ms)
        timer = new Timer(1000, e -> runTimer());
        
        setVisible(true);
    }

    private String formatTime(long totalSeconds) {
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    private void startStop() {
        if (isRunning) {
            timer.stop();
            isRunning = false;
            startStopButton.setText("Iniciar");
        } else {
            timer.start();
            isRunning = true;
            startStopButton.setText("Detener");
        }
    }

    private void reset() {
        timer.stop();
        isRunning = false;
        isBreak = false;
        timeRemaining = workDuration;
        label.setText(formatTime(timeRemaining));
        startStopButton.setText("Iniciar");
    }

    private void runTimer() {
        if (timeRemaining > 0) {
            timeRemaining--;
            label.setText(formatTime(timeRemaining));
        } else {
            timer.stop();
            isRunning = false;
            playAlarm();
            
            if (!isBreak) {
                updateStats(workDuration);
                timeRemaining = breakDuration;
                isBreak = true;
                startStopButton.setText("Empezar Descanso");
            } else {
                timeRemaining = workDuration;
                isBreak = false;
                startStopButton.setText("Empezar Trabajo");
            }
            
            label.setText(formatTime(timeRemaining));
            
            if (autoRunCheck.isSelected()) {
                startStop();
            }
        }
    }

    private void playAlarm() {
        try {
            File soundFile = new File(alarmSoundPath);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.start();
        } catch (Exception e) {
            System.err.println("Error al reproducir sonido: " + e.getMessage());
        }
    }

    private void updateStats(long durationSeconds) {
        Properties props = new Properties();
        File file = new File(statsFile);
        
        try {
            if (file.exists()) {
                props.load(new FileInputStream(file));
            }
            
            String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            long currentDaily = Long.parseLong(props.getProperty(today, "0"));
            props.setProperty(today, String.valueOf(currentDaily + durationSeconds));
            
            props.store(new FileOutputStream(file), "Estadísticas Pomodoro");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showStats() {
        Properties props = new Properties();
        try {
            File file = new File(statsFile);
            if (file.exists()) props.load(new FileInputStream(file));
            
            String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            String totalToday = props.getProperty(today, "0");
            
            JOptionPane.showMessageDialog(this, 
                "Segundos estudiados hoy: " + totalToday + "\n" +
                "(Puedes extender esta lógica para sumar semanas/meses)", 
                "Estadísticas", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PomodoroTimer());
    }
}