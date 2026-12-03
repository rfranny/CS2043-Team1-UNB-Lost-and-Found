package lostandfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

import lostandfound.model.ItemReport;
import lostandfound.model.ReportType;

public class ReportCard {
	
public static JPanel create(ItemReport report) {
    	
        Color navy = new Color(0x17324D);
        boolean found = report.getType() == ReportType.FOUND;

        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(Color.WHITE);
        
        card.setBorder(BorderFactory.createCompoundBorder(
        		
            BorderFactory.createLineBorder(new Color(0xD5DDE5)),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
            
        ));

        String icon;
        Color tileColor;

        switch (report.getCategory().name()) {
        
            case "KEYS":
                icon = "🔑";
                tileColor = new Color(0xDDF4F1);
                break;
            case "ELECTRONICS":
                icon = "💻";
                tileColor = new Color(0xE8E5FA);
                break;
            case "CLOTHING":
                icon = "👕";
                tileColor = new Color(0xE1F3E6);
                break;
            default:
                icon = "📦";
                tileColor = new Color(0xFFF0D5);
                break;
                
        }

        JLabel thumbnail = new JLabel(icon, JLabel.CENTER);
        Font iconFont = new Font("Segoe UI Emoji", Font.PLAIN, 24);
        
        if (iconFont.canDisplayUpTo(icon) != -1) {
            iconFont = new Font(Font.DIALOG, Font.PLAIN, 24);
        }
        
        thumbnail.setFont(iconFont);
        thumbnail.setOpaque(true);
        thumbnail.setBackground(tileColor);
        thumbnail.setPreferredSize(new java.awt.Dimension(46, 46));
        card.add(thumbnail, BorderLayout.WEST);

        JLabel name = new JLabel();
        name.putClientProperty("html.disable", true);
        name.setText(report.getName());
        name.setFont(name.getFont().deriveFont(Font.BOLD, 16f));
        name.setForeground(navy);

        JLabel details = new JLabel();
        details.putClientProperty("html.disable", true);
        details.setText(report.getLocation() + "  ·  "
                + report.getCategory() + "  ·  " + report.getStatus());
        details.setForeground(new Color(0x526270));

        JPanel text = new JPanel(new java.awt.GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        text.add(name);
        text.add(details);
        card.add(text, BorderLayout.CENTER);

        JLabel badge = new JLabel(found ? "Found" : "Lost");
        badge.setOpaque(true);
        badge.setBackground(found ? new Color(0xDCF3E3) : new Color(0xFFF0CC));
        badge.setForeground(found ? new Color(0x205C38) : new Color(0x724B08));
        badge.setBorder(BorderFactory.createEmptyBorder(3, 9, 3, 9));

        JPanel badgeHolder = new JPanel(new java.awt.GridBagLayout());
        badgeHolder.setOpaque(false);
        badgeHolder.add(badge);
        card.add(badgeHolder, BorderLayout.EAST);

        return card;
    }

}
