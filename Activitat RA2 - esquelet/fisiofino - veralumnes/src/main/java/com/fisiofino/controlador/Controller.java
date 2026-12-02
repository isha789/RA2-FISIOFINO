
package com.fisiofino.controlador;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

import com.fisiofino.LectorXML;
import com.fisiofino.database.GestioPacients;
import com.fisiofino.model.MalaltiaPacient;
import com.fisiofino.model.Pacient;
import com.fisiofino.vista.MenuView;

public class Controller {

    private final MenuView vista;
    private final GestioPacients gestiopacients;

    public Controller(MenuView vista, GestioPacients gestiopacients) {
        this.vista = vista;
        this.gestiopacients = gestiopacients;
    }

    // MAIN MENU
    public void inicia() {

        vista.mostraBenvinguda();

        boolean sortir = false;

        while (!sortir) {

            vista.MenuOpcions();

            try {

                String opcio = vista.demanaOpcio();

                if (opcio == null) {
                    break;
                }

                switch (opcio.toUpperCase()) {

                    case "1":
                        carregarXml();
                        break;

                    case "2":
                        consultarInfoPersonal();
                        break;

                    case "3":
                        consultarInfoMedica();
                        break;

                    case "4":
                        consultarTots();
                        break;

                    case "5":
                        modificarEstat();
                        break;

                    case "X":
                        sortir = true;
                        break;

                    default:
                        vista.mostraError("Opció no vàlida");
                }

            } catch (IOException e) {

                vista.mostraError(
                        "Error de lectura: " + e.getMessage());

                sortir = true;

            } catch (Exception e) {

                vista.mostraError(e.toString());
            }
        }

        vista.mostraMissatge("Fins aviat!");
    }

    // OPTION 1: LOAD XML
    private void carregarXml() throws Exception {

        Path xmlFile = Path.of("pacientes_bluebutton.xml");

        if (!Files.exists(xmlFile)) {
            xmlFile = Path.of(
                    "src/main/resources/pacientes_bluebutton.xml");
        }

        if (!Files.exists(xmlFile)) {
            vista.mostraError("XML file not found.");
            return;
        }

        List<Pacient> pacients =
                LectorXML.llegirPacients(xmlFile);

        List<MalaltiaPacient> malalties =
                LectorXML.llegirMalalties(xmlFile);

        int patientsInserted = 0;
        int diseasesInserted = 0;
        int diagnosesInserted = 0;

        // Insert patients
        for (Pacient p : pacients) {

            Pacient existing =
                    gestiopacients.findBydniNie(p.getNif());

            if (existing == null) {

                int id = gestiopacients.CreatePatient(p);

                if (id > 0) {
                    patientsInserted++;
                }
            }
        }

        // Insert diseases and patient diagnoses
        for (MalaltiaPacient mp : malalties) {

            boolean exists = gestiopacients.findMalaltia(
                    mp.getSnomedCode());

            if (!exists) {

                boolean created =
                        gestiopacients.CreateMalaltia(mp);

                if (created) {
                    diseasesInserted++;
                }
            }

            boolean diagnosisCreated =
                    gestiopacients.CreateMalaltiaPacient(mp);

            if (diagnosisCreated) {
                diagnosesInserted++;
            }
        }

        vista.mostraMissatge(
                "XML loaded successfully!");

        vista.mostraMissatge(
                "Patients inserted: " + patientsInserted);

        vista.mostraMissatge(
                "Diseases inserted: " + diseasesInserted);

        vista.mostraMissatge(
                "Diagnoses inserted: " + diagnosesInserted);
    }

    // OPTION 2: SEARCH PATIENT BY DNI
    private void consultarInfoPersonal()
            throws IOException, SQLException {

        vista.mostraMissatge("Enter patient DNI/NIE:");

        String dni = vista.demanaOpcio();

        if (dni == null || dni.trim().isEmpty()) {
            vista.mostraError("DNI is required.");
            return;
        }

        Pacient p = gestiopacients.findBydniNie(dni.trim());

        if (p == null) {

            vista.mostraMissatge("Patient not found.");

        } else {

            vista.mostraMissatge(p.toString());
        }
    }

    // OPTION 3: SEARCH PATIENT DISEASES
    private void consultarInfoMedica()
            throws IOException, SQLException {

        vista.mostraMissatge("Enter patient DNI/NIE:");

        String dni = vista.demanaOpcio();

        if (dni == null || dni.trim().isEmpty()) {
            vista.mostraError("DNI is required.");
            return;
        }

        List<MalaltiaPacient> malalties =
                gestiopacients.findDiseaseBydniNie(dni.trim());

        if (malalties.isEmpty()) {

            vista.mostraMissatge("No diseases found.");

        } else {

            for (MalaltiaPacient mp : malalties) {

                vista.mostraMissatge(mp.toString());
                vista.mostraMissatge("--------------------");
            }
        }
    }

    // OPTION 4: LIST ALL PATIENTS
    private void consultarTots() throws SQLException {

        List<Pacient> pacients =
                gestiopacients.findAllPacients();

        if (pacients.isEmpty()) {

            vista.mostraMissatge("No patients found.");

        } else {

            for (Pacient p : pacients) {

                vista.mostraMissatge(p.toString());
                vista.mostraMissatge("--------------------");
            }
        }
    }

    // OPTION 5: UPDATE DISEASE STATUS
  
private void modificarEstat()
        throws IOException, SQLException {

    String dni = vista.demana("Enter patient DNI/NIE: ");

    if (dni == null || dni.isEmpty()) {
        vista.mostraError("DNI is required.");
        return;
    }

    Pacient p = gestiopacients.findBydniNie(dni);

    if (p == null) {
        vista.mostraMissatge("Patient not found.");
        return;
    }

    String snomedCode =
            vista.demana("Enter SNOMED code: ");

    if (snomedCode == null || snomedCode.isEmpty()) {
        vista.mostraError("SNOMED code is required.");
        return;
    }

    String status =
            vista.demana("Enter new status: ");

    if (status == null || status.isEmpty()) {
        vista.mostraError("Status is required.");
        return;
    }

    boolean modified = gestiopacients.updateStatus(
            p.getIdPatient(),
            snomedCode,
            status);

    if (modified) {
        vista.mostraMissatge("Status updated successfully!");
    } else {
        vista.mostraMissatge("Diagnosis not found.");
    }
}

}

