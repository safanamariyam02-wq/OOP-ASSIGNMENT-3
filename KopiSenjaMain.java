import javax.swing.SwingUtilities;
import javax.swing.UIManager;

// MAIN CLASS - opens the Kopi Senja window.
public class KopiSenjaMain {

    public static void main(String[] args) {
        // Use the same Java look on Windows and Mac, so the colours are the same.
        try {
            UIManager.put("swing.boldMetal", Boolean.FALSE);
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Using the default look.");
        }

        // Swing windows must be created on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> new KopiSenjaGUI().setVisible(true));
    }
}
