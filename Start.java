package foodmanagementsystem;

import foodmanagementsystem.gui.FoodGUI;
import javax.swing.SwingUtilities;

public class Start {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(FoodGUI::new);
    }
}
