public class Angajat extends Persoana {
    private double salariu;
    private String functie;

    public Angajat(String nume, String cnp, double salariu, String functie) {
        super(nume, cnp);
        this.salariu = salariu;
        this.functie = functie;
    }
}