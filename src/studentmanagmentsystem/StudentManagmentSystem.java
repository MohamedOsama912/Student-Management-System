/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package studentmanagmentsystem;
import gui.LoginFrame;
import javax.swing.SwingUtilities;


/**
 *
 * @author XPRISTO
 */

public class StudentManagmentSystem {

    /**
     * @param args the command line arguments
     */
     public static void main(String[] args) {
       SwingUtilities.invokeLater(() -> new LoginFrame());
    }
    
}
