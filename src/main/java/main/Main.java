package main;

import Pokemon.MoveRegistry;

import javax.swing.JFrame;

public class Main {
    public static void main(String[] args) {
//        System.setProperty("sun.java2d.opengl", "true");

        JFrame window = new JFrame();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.setTitle("Pokemon");

        GamePanel gamePanel = new GamePanel();
        window.add(gamePanel);

        window.pack(); // Tự động co giãn cửa sổ vừa với main.GamePanel
        window.setLocationRelativeTo(null); // Hiển thị ở giữa màn hình
        window.setVisible(true);

        gamePanel.startGameThread();
    }
}