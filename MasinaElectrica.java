public class MasinaElectrica extends Masina {
    private int autonomieBaterie;

    public MasinaElectrica(String numar, String marca, double pret, int autonomie) {
        super(numar, marca, pret);
        this.autonomieBaterie = autonomie;
    }

    public int getAutonomieBaterie()
    {
        return autonomieBaterie;
    }
}