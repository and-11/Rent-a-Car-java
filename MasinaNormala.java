public class MasinaNormala extends Masina {
    private double consumCombustibil;

    public MasinaNormala(String numar, String marca, double pret, double consum) {
        super(numar, marca, pret);
        this.consumCombustibil = consum;
    }

    public double getConsumCombustibil()
    {
        return consumCombustibil;
    }
}