

public abstract class Masina implements Comparable<Masina> {
    protected String numarInmatriculare;
    protected String marca;
    protected double pretPeZi;
    protected boolean disponibila;

    public Masina(String numarInmatriculare, String marca, double pretPeZi) {
        this.numarInmatriculare = numarInmatriculare;
        this.marca = marca;
        this.pretPeZi = pretPeZi;
        this.disponibila = true;
    }

    public String getNumarInmatriculare() { return numarInmatriculare; }

    public double getPretPeZi() { return pretPeZi; }
    
    public String getMarca() { return marca; }

    

    public boolean isDisponibila() { return disponibila; }
    
    public void setDisponibila(boolean disponibila) { this.disponibila = disponibila; }

    @Override
    public int compareTo(Masina o) {
        return Double.compare(this.pretPeZi, o.pretPeZi);
    }

    @Override
    public String toString() {
        return marca + " (" + numarInmatriculare + ") - " + pretPeZi + " RON/zi";
    }

}