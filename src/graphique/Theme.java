package graphique;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Rectangle;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;

/** Palette et composants de présentation partagés par l'interface Swing. */
public final class Theme {
    public static final Color FOND = new Color(0x101418);
    public static final Color PANNEAU = new Color(0x181e23);
    public static final Color BORDURE = new Color(0x30373c);
    public static final Color TEXTE = new Color(0xede7da);
    public static final Color SECONDAIRE = new Color(0xa3aaa9);
    public static final Color OR = new Color(0xd5ad69);
    public static final Color VERT = new Color(0x83b398);
    public static final Color ROUGE = new Color(0xd47971);

    private Theme() { }

    public static Font texte(int style, int size) {
        return new Font(Font.SANS_SERIF, style, size);
    }

    public static Font titre(int style, int size) {
        return new Font(Font.SERIF, style, size);
    }

    public static JPanel panneau() {
        JPanel panel = new JPanel();
        panel.setBackground(PANNEAU);
        panel.setForeground(TEXTE);
        return panel;
    }

    public static JButton bouton(String texte, boolean primaire) {
        JButton bouton = new JButton(texte) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                boolean survole = getModel().isRollover();
                Color fond = primaire ? OR : PANNEAU;
                if (survole && isEnabled()) {
                    fond = primaire ? new Color(0xe3bf82) : new Color(0x252d34);
                }
                if (getModel().isPressed()) fond = fond.darker();
                if (!isEnabled()) fond = new Color(0x252b30);
                g.setColor(fond);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                if (!primaire || hasFocus()) {
                    g.setColor(hasFocus() ? OR : BORDURE);
                    g.setStroke(new BasicStroke(hasFocus() ? 2f : 1f));
                    g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 11, 11);
                }
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        bouton.setUI(new BasicButtonUI() {
            @Override protected void paintText(Graphics graphics, AbstractButton button,
                    Rectangle rectangle, String text) {
                if (button.isEnabled()) {
                    super.paintText(graphics, button, rectangle, text);
                } else {
                    graphics.setColor(SECONDAIRE);
                    BasicGraphicsUtils.drawStringUnderlineCharAt(graphics, text,
                            button.getDisplayedMnemonicIndex(), rectangle.x,
                            rectangle.y + graphics.getFontMetrics().getAscent());
                }
            }
        });
        bouton.setFont(texte(Font.BOLD, 13));
        bouton.setForeground(primaire ? FOND : TEXTE);
        bouton.setBackground(primaire ? OR : PANNEAU);
        bouton.setContentAreaFilled(false);
        bouton.setOpaque(false);
        bouton.setFocusPainted(false);
        bouton.setBorderPainted(false);
        bouton.setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 16));
        bouton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bouton.setRolloverEnabled(true);
        return bouton;
    }
}
