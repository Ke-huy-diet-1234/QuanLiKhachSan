package ui;

import javax.swing.*;
import java.awt.*;

public class test {
   public static void icon(JFrame jFrame) {
       ImageIcon originalIcon = new ImageIcon(test.class.getResource("/assets/batman2.png"));
       Image resizedImage = originalIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
       ImageIcon resizedIcon = new ImageIcon(resizedImage);


       jFrame.setIconImage(resizedIcon.getImage());
   }
}
