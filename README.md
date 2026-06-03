## Setup

sudo dnf install mariadb-server

start:
sudo systemctl start mariadb


CREATE DATABASE rent_a_car;
CREATE USER 'adm'@'localhost' IDENTIFIED BY '1234';
GRANT ALL PRIVILEGES ON rent_a_car.* TO 'adm'@'localhost';
FLUSH PRIVILEGES;

javac *.java
<!-- run -->
java -cp ".:mysql-connector-j-8.3.0.jar" Main


----

```
sudo sql

USE rent_a_car;

CREATE TABLE masini (
    numar_inmatriculare VARCHAR(20) PRIMARY KEY,
    marca VARCHAR(50) NOT NULL,
    pret_pe_zi DOUBLE NOT NULL,
    disponibila BOOLEAN DEFAULT TRUE,
    tip_masina VARCHAR(20) NOT NULL,
    autonomie_baterie INT,
    consum_combustibil DOUBLE
);

CREATE TABLE persoane (
    cnp VARCHAR(13) PRIMARY KEY,
    nume VARCHAR(100) NOT NULL,
    tip_persoana VARCHAR(20) NOT NULL,
    salariu DOUBLE,
    functie VARCHAR(50),
    numar_permis VARCHAR(20)
);

USE rent_a_car;

CREATE TABLE contracte (
    id INT AUTO_INCREMENT PRIMARY KEY,
    client_cnp VARCHAR(13) NOT NULL,
    masina_numar VARCHAR(20) NOT NULL,
    angajat_cnp VARCHAR(13) NOT NULL,
    zile INT NOT NULL,
    cost_total DOUBLE NOT NULL,
    FOREIGN KEY (client_cnp) REFERENCES persoane(cnp),
    FOREIGN KEY (masina_numar) REFERENCES masini(numar_inmatriculare),
    FOREIGN KEY (angajat_cnp) REFERENCES persoane(cnp)
);


USE rent_a_car;

CREATE TABLE daune (
    id INT AUTO_INCREMENT PRIMARY KEY,
    masina_numar VARCHAR(20) NOT NULL,
    cost_reparatie DOUBLE NOT NULL,
    descriere VARCHAR(255),
    FOREIGN KEY (masina_numar) REFERENCES masini(numar_inmatriculare)
);
```