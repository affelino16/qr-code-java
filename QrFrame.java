package QrCode;   // ta bort den här raden om dina andra filer inte har någon package-rad

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Ett fönster som visar en QR-kod.
 * Skriv text i fältet och tryck Enter eller "Skapa". "Spara PNG" sparar bilden.
 *
 * Använder bara QrMatrix.generate(String), QrMatrix.getSize() och QrMatrix.getModule(r, c).
 *
 * Kör (med package QrCode, från mappen ovanför):
 *     javac QrCode/*.java && java QrCode.QrFrame
 */
public class QrFrame extends JFrame {

    private static final int QUIET_ZONE = 4;   // vita rutor runt koden

    private final QrPanel panel = new QrPanel();
    private final JTextField input = new JTextField("Hi", 20);
    private final JLabel status = new JLabel(" ");

    public QrFrame() {
        super("QR-kod");

        JButton create = new JButton("Skapa");
        JButton save = new JButton("Spara PNG");

        create.addActionListener(e -> update());
        input.addActionListener(e -> update());   // Enter i textfältet
        save.addActionListener(e -> saveImage());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(input);
        top.add(create);
        top.add(save);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(status);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        update();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);   // mitt på skärmen
    }

    /** Skapar en ny QR-kod från textfältet och ritar om. */
    private void update() {
        String text = input.getText();
        try {
            panel.setMatrix(QrMatrix.generate(text));
            status.setText("\"" + text + "\"");
        } catch (IllegalArgumentException ex) {
            status.setText("För lång text: max 17 bytes (å, ä, ö räknas som 2).");
        }
    }

    /** Låter användaren välja en fil och sparar QR-koden som PNG. */
    private void saveImage() {
        if (panel.getMatrix() == null) {
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("qr.png"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        try {
            ImageIO.write(toImage(panel.getMatrix(), 10), "png", file);
            status.setText("Sparad: " + file.getName());
        } catch (IOException ex) {
            status.setText("Kunde inte spara: " + ex.getMessage());
        }
    }

    /** Ritar matrisen i en bild där varje ruta är scale × scale pixlar. */
    static BufferedImage toImage(QrMatrix m, int scale) {
        int modules = m.getSize() + 2 * QUIET_ZONE;
        BufferedImage img = new BufferedImage(modules * scale, modules * scale, BufferedImage.TYPE_INT_RGB);
        Graphics g = img.getGraphics();
        drawMatrix(g, m, 0, 0, scale);
        g.dispose();
        return img;
    }

    /**
     * Ritar QR-koden med quiet zone. (x, y) är övre vänstra hörnet,
     * scale är antal pixlar per ruta.
     */
    static void drawMatrix(Graphics g, QrMatrix m, int x, int y, int scale) {
        int size = m.getSize();
        int total = (size + 2 * QUIET_ZONE) * scale;

        g.setColor(Color.WHITE);
        g.fillRect(x, y, total, total);

        g.setColor(Color.BLACK);
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (m.getModule(r, c)) {
                    int px = x + (c + QUIET_ZONE) * scale;
                    int py = y + (r + QUIET_ZONE) * scale;
                    g.fillRect(px, py, scale, scale);
                }
            }
        }
    }

    /** Panelen som ritar QR-koden och skalar den efter fönstrets storlek. */
    static class QrPanel extends JPanel {
        private QrMatrix matrix;

        QrPanel() {
            setPreferredSize(new Dimension(420, 420));
            setBackground(Color.WHITE);
        }

        void setMatrix(QrMatrix m) {
            matrix = m;
            repaint();   // be Swing rita om panelen
        }

        QrMatrix getMatrix() {
            return matrix;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (matrix == null) {
                return;
            }
            int modules = matrix.getSize() + 2 * QUIET_ZONE;
            // största heltal pixlar per ruta som får plats; heltal ger skarpa kanter
            int scale = Math.max(1, Math.min(getWidth(), getHeight()) / modules);
            int total = modules * scale;
            int x = (getWidth() - total) / 2;    // centrera
            int y = (getHeight() - total) / 2;
            drawMatrix(g, matrix, x, y, scale);
        }
    }

    public static void main(String[] args) {
        // Swing ska startas på sin egen tråd
        SwingUtilities.invokeLater(() -> new QrFrame().setVisible(true));
    }
}