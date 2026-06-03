public class Client extends Persoana {
    private String numarPermis;

    public Client(String nume, String cnp, String numarPermis) {
        super(nume, cnp);
        this.numarPermis = numarPermis;
    }

    public String getNumarPermis() { return numarPermis; }
}