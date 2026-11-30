import chargement.CarteInvalideException;
import chargement.ChargeurMaisonTexte;
import combat.CombatTourParTour;
import graphique.AccueilPanel;
import graphique.GraphicalView;
import graphique.Symboles;
import graphique.Theme;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import jeu.AdventureGame;
import personnage.Joueur;
import salle.Maison;
import util.Configuration;

/** Point d'entrée de l'interface Swing, indépendant de la version terminal. */
public final class MainGraphique {
    private final JFrame fenetre;
    private final List<Path> maisons;

    private MainGraphique(List<Path> maisons) {
        this.maisons = maisons;
        fenetre = new JFrame("Les Aventures d’Atticus");
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        BufferedImage icone = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D dessin = icone.createGraphics();
        Symboles.dessiner(dessin, "joueur", 2, 2, 60, 0);
        dessin.dispose();
        fenetre.setIconImage(icone);
        fenetre.getContentPane().setBackground(Theme.FOND);

        GraphicsConfiguration ecran = fenetre.getGraphicsConfiguration();
        Rectangle espace = new Rectangle(ecran.getBounds());
        Insets marges = Toolkit.getDefaultToolkit().getScreenInsets(ecran);
        espace.x += marges.left;
        espace.y += marges.top;
        espace.width -= marges.left + marges.right;
        espace.height -= marges.top + marges.bottom;
        fenetre.setMinimumSize(new Dimension(
                Math.min(1000, espace.width), Math.min(700, espace.height)));
        fenetre.setSize(Math.min(1400, espace.width), Math.min(900, espace.height));
        fenetre.setLocation(espace.x + (espace.width - fenetre.getWidth()) / 2,
                espace.y + (espace.height - fenetre.getHeight()) / 2);

        afficherAccueil();
        fenetre.setVisible(true);
    }

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("L’interface graphique nécessite un environnement de bureau avec un écran. "
                    + "Lancez « make run-gui » dans une session graphique, "
                    + "ou « make run » pour jouer dans le terminal.");
            return;
        }
        SwingUtilities.invokeLater(() -> {
            configurerApparence();
            try {
                List<Path> cartes = trouverMaisons();
                if (cartes.isEmpty()) {
                    afficherErreur(null, "Aucune maison disponible dans src/maisons.\n"
                            + "Lancez le jeu depuis le dossier contenant le Makefile.");
                    return;
                }
                new MainGraphique(cartes);
            } catch (IOException e) {
                afficherErreur(null, "Impossible de lire le dossier src/maisons.\n"
                        + "Lancez le jeu depuis le dossier contenant le Makefile.\n\n"
                        + e.getMessage());
            }
        });
    }

    private static List<Path> trouverMaisons() throws IOException {
        try (var fichiers = Files.list(Path.of("src", "maisons"))) {
            return fichiers.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".txt"))
                    .sorted(Comparator.comparingInt(MainGraphique::ordreMaison)
                            .thenComparing(p -> p.getFileName().toString(),
                                    String.CASE_INSENSITIVE_ORDER))
                    .toList();
        }
    }

    private static int ordreMaison(Path chemin) {
        return switch (chemin.getFileName().toString().toLowerCase(Locale.ROOT)) {
            case "maison facile.txt" -> 0;
            case "maison moyenne.txt" -> 1;
            case "maison difficile.txt" -> 2;
            default -> 3;
        };
    }

    private void afficherAccueil() {
        fenetre.setContentPane(new AccueilPanel(maisons, this::commencerPartie));
        fenetre.revalidate();
        fenetre.repaint();
    }

    private void commencerPartie(Path chemin) {
        try {
            // Les objets créés par le chargeur utilisent déjà cette configuration.
            Configuration configuration = new Configuration(20, 10, 10, 2, 0.8);
            Maison maison = new ChargeurMaisonTexte(chemin.toString()).charger(chemin.toString());
            Joueur joueur = new Joueur(maison.getSalleDepart());
            AdventureGame jeu = new AdventureGame(
                    maison, joueur, configuration, new CombatTourParTour());
            String nom = chemin.getFileName().toString().replaceFirst("\\.txt$", "");
            GraphicalView vue = new GraphicalView(maison, jeu, nom, this::afficherAccueil);
            fenetre.setContentPane(vue);
            fenetre.revalidate();
            fenetre.repaint();
            vue.requestFocusInWindow();
        } catch (CarteInvalideException | IllegalArgumentException | IllegalStateException e) {
            afficherErreur(fenetre, "Impossible de commencer cette aventure.\n\n" + e.getMessage());
        }
    }

    private static void configurerApparence() {
        UIManager.put("Panel.background", Theme.PANNEAU);
        UIManager.put("OptionPane.background", Theme.PANNEAU);
        UIManager.put("OptionPane.messageForeground", Theme.TEXTE);
        UIManager.put("Label.foreground", Theme.TEXTE);
        UIManager.put("Button.font", Theme.texte(java.awt.Font.PLAIN, 13));
        UIManager.put("Button.background", Theme.PANNEAU);
        UIManager.put("Button.foreground", Theme.TEXTE);
        UIManager.put("Button.disabledText", Theme.SECONDAIRE);
        UIManager.put("Button.focus", Theme.OR);
        UIManager.put("Label.font", Theme.texte(java.awt.Font.PLAIN, 13));
        UIManager.put("ToolTip.background", Theme.PANNEAU);
        UIManager.put("ToolTip.foreground", Theme.TEXTE);
        UIManager.put("ToolTip.font", Theme.texte(java.awt.Font.PLAIN, 12));
    }

    private static void afficherErreur(JFrame parent, String message) {
        JOptionPane.showMessageDialog(parent, message,
                "Les Aventures d’Atticus", JOptionPane.ERROR_MESSAGE);
    }
}
