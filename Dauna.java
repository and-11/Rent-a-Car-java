public class Dauna {
    private int id;
    private Masina masina;
    private double costReparatie;
    private String descriere;

    public Dauna(Masina masina, double costReparatie, String descriere) {
        this.masina = masina;
        this.costReparatie = costReparatie;
        this.descriere = descriere;
    }

    public Dauna(int id, Masina masina, double costReparatie, String descriere) {
        this.id = id;
        this.masina = masina;
        this.costReparatie = costReparatie;
        this.descriere = descriere;
    }

    public int getId() { return id; }
    public Masina getMasina() { return masina; }
    public double getCostReparatie() { return costReparatie; }
    public String getDescriere() { return descriere; }
}