import java.util.Optional;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        MasinaRepository masinaRepo = MasinaRepository.getInstance();
        PersoanaRepository persoanaRepo = PersoanaRepository.getInstance();
        ContractRepository contractRepo = ContractRepository.getInstance();
        DaunaRepository daunaRepo = DaunaRepository.getInstance();

        boolean running = true;

        System.out.println("=== BUN VENIT IN APLICATIA RENT-A-CAR ===");

        while (running) {
            System.out.println("\n--- MENIU PRINCIPAL ---");
            System.out.println("1 - Adauga o masina noua in sistem");
            System.out.println("2 - Cauta si afiseaza o masina");
            System.out.println("3 - Sterge o masina");
            System.out.println("4 - Adauga un client nou");
            System.out.println("5 - Cauta si afiseaza o persoana (Client/Angajat)");
            System.out.println("6 - Adauga un angajat nou");
            System.out.println("7 - Creaza un contract de inchiriere");
            System.out.println("8 - Inregistreaza o dauna");
            System.out.println("9 - Afiseaza toate masinile");
            System.out.println("0 - Iesire din program");
            System.out.print("\nIntrodu numarul actiunii dorite: ");

            String optiune = scanner.nextLine();

            switch (optiune) {
                case "0":
                    running = false;
                    System.out.println("Aplicatia se inchide. La revedere!");
                    break;

                case "1":
                    System.out.print("Numar inmatriculare: ");
                    String nr = scanner.nextLine();
                    System.out.print("Marca masinii: ");
                    String marca = scanner.nextLine();
                    System.out.print("Pret inchiriere pe zi: ");
                    double pret = Double.parseDouble(scanner.nextLine());
                    System.out.print("Este electrica? (da/nu): ");
                    String tip = scanner.nextLine();

                    if (tip.equalsIgnoreCase("da")) {
                        System.out.print("Autonomie baterie (km): ");
                        int auto = Integer.parseInt(scanner.nextLine());
                        masinaRepo.create(new MasinaElectrica(nr, marca, pret, auto));
                    } else {
                        System.out.print("Consum combustibil (litri/100km): ");
                        double consum = Double.parseDouble(scanner.nextLine());
                        masinaRepo.create(new MasinaNormala(nr, marca, pret, consum));
                    }
                    break;

                case "2":
                    System.out.print("Introdu numarul de inmatriculare cautat: ");
                    String nrCautat = scanner.nextLine();
                    Optional<Masina> m = masinaRepo.read(nrCautat);
                    
                    if (m.isPresent()) {
                        System.out.println("Gasit: " + m.get().getMarca() + " | Pret: " + m.get().getPretPeZi() + " RON | Disponibila: " + m.get().isDisponibila());
                    } else {
                        System.out.println("Eroare: Masina nu a fost gasita in baza de date.");
                    }
                    break;

                case "3":
                    System.out.print("Introdu numarul masinii pe care vrei sa o stergi: ");
                    masinaRepo.delete(scanner.nextLine());
                    break;

                case "4":
                    System.out.print("CNP client: ");
                    String cnp = scanner.nextLine();
                    System.out.print("Nume complet client: ");
                    String nume = scanner.nextLine();
                    System.out.print("Numar permis conducere: ");
                    String permis = scanner.nextLine();
                    persoanaRepo.create(new Client(nume, cnp, permis));
                    break;

                case "5":
                    System.out.print("Introdu CNP-ul cautat: ");
                    String cnpCautat = scanner.nextLine();
                    Optional<Persoana> p = persoanaRepo.read(cnpCautat);
                    
                    if (p.isPresent()) {
                        System.out.println("Gasit: " + p.get().getNume() + " (CNP: " + p.get().getCnp() + ")");
                    } else {
                        System.out.println("Eroare: Persoana nu a fost gasita.");
                    }
                    break;

                case "6":
                    System.out.print("CNP angajat: ");
                    String cnpAngajat = scanner.nextLine();
                    System.out.print("Nume complet angajat: ");
                    String numeAngajat = scanner.nextLine();
                    System.out.print("Salariu: ");
                    double salariu = Double.parseDouble(scanner.nextLine());
                    System.out.print("Functie (ex: Agent): ");
                    String functie = scanner.nextLine();
                    persoanaRepo.create(new Angajat(numeAngajat, cnpAngajat, salariu, functie));
                    break;

                case "7":
                    System.out.println("--- Creare Contract ---");
                    System.out.print("Introdu CNP-ul clientului: ");
                    String cnpC = scanner.nextLine();
                    System.out.print("Introdu CNP-ul angajatului care face contractul: ");
                    String cnpA = scanner.nextLine();
                    System.out.print("Introdu numarul de inmatriculare al masinii: ");
                    String nrM = scanner.nextLine();
                    System.out.print("Numar de zile inchiriere: ");
                    int zile = Integer.parseInt(scanner.nextLine());

                    Optional<Persoana> clientOpt = persoanaRepo.read(cnpC);
                    Optional<Persoana> angajatOpt = persoanaRepo.read(cnpA);
                    Optional<Masina> masinaOpt = masinaRepo.read(nrM);

                    if (clientOpt.isPresent() && angajatOpt.isPresent() && masinaOpt.isPresent()) {
                        Client client = (Client) clientOpt.get();
                        Angajat angajat = (Angajat) angajatOpt.get();
                        Masina masina = masinaOpt.get();

                        ContractInchiriere contract = new ContractInchiriere(client, masina, angajat, zile);
                        contractRepo.create(contract);
                    } else {
                        System.out.println("Eroare: Clientul, Angajatul sau Masina nu exista! Adauga-i mai intai in sistem.");
                    }
                    break;

                case "8":
                    System.out.print("Introdu numarul masinii avariate: ");
                    String nrDauna = scanner.nextLine();
                    Optional<Masina> masinaDauna = masinaRepo.read(nrDauna);

                    if (masinaDauna.isPresent()) {
                        System.out.print("Cost estimat reparatie: ");
                        double cost = Double.parseDouble(scanner.nextLine());
                        System.out.print("Descriere dauna (ex: parbriz spart): ");
                        String descriere = scanner.nextLine();

                        Dauna dauna = new Dauna(masinaDauna.get(), cost, descriere);
                        daunaRepo.create(dauna);
                    } else {
                        System.out.println("Eroare: Masina specificata nu exista in sistem!");
                    }
                    break;

                case "9":
                    System.out.println("--- Lista tuturor masinilor ---");
                    // Deoarece readAll returneaza o Lista, trebuie sa importi java.util.List la inceputul fisierului Main daca nu exista deja
                    java.util.List<Masina> listaMasini = masinaRepo.readAll();
                    
                    if (listaMasini.isEmpty()) {
                        System.out.println("Nu exista nicio masina in baza de date.");
                    } else {
                        for (Masina masinaDB : listaMasini) {
                            String stare = masinaDB.isDisponibila() ? "Disponibila" : "Inchiriata";
                            System.out.println("- " + masinaDB.getNumarInmatriculare() + " | " + 
                                               masinaDB.getMarca() + " | " + 
                                               masinaDB.getPretPeZi() + " RON/zi | Stare: " + stare);
                        }
                    }
                    break;
                default:
                    System.out.println("Optiune invalida! Te rog sa introduci un numar de la 0 la 8.");
            }
        }
        
        scanner.close();
    }
}