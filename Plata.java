public class Plata {
    private double suma;
    private String metodaPlata;
    private long timestamp;

    public Plata(double suma, String metodaPlata) {
        this.suma = suma;
        this.metodaPlata = metodaPlata;
        this.timestamp = System.currentTimeMillis();
    }
    
    public double getSuma() { return suma; }
}