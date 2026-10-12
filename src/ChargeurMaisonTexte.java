import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ChargeurMaisonTexte implements ChargeurMaison {
    private String chemin;

    private String nomMaison;
    private String idDepart;
    private String idSortie;
    private List<String[]> defsSalles = new ArrayList<>();
    private List<String[]> defsPortes = new ArrayList<>();
    private Maison maison;
    private Salle salleDepart;
    private Salle salleSortie;

    public ChargeurMaisonTexte(String chemin) {
        this.chemin = chemin;
    }

    public ChargeurMaisonTexte() {
        this(null);
    }

    public Maison charger(String chemin) {
        this.chemin = chemin;

    }
}