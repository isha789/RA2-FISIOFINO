package com.fisiofino.database;

import java.sql.Date;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.fisiofino.model.MalaltiaPacient;
import com.fisiofino.model.Pacient;

public class GestioPacients {

//Apartat 1: Insercions a partir del XML
    public int CreatePatient(Pacient p) throws SQLException {

       // int idPacient = 0;

             // Check whether the patient already exists
        Pacient existing = findBydniNie(p.getNif());

        if (existing != null) {
            return existing.getIdPatient();
        }

        String sql = "INSERT INTO public.patient "
                + "(given_name, family_name, nif, birth_date, "
                + "gender, address, city, postal_code, "
                + "country, telephone, email) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "RETURNING id_patient";

        try (Connection con = Connexio.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getGivenName());
            ps.setString(2, p.getFamilyName());
            ps.setString(3, p.getNif());

            if (p.getBirthDate() != null) {
                ps.setDate(4, Date.valueOf(p.getBirthDate()));
            } else {
                ps.setNull(4, java.sql.Types.DATE);
            }

            ps.setString(5, p.getGender());
            ps.setString(6, p.getAddress());
            ps.setString(7, p.getCity());
            ps.setString(8, p.getPostalCode());
            ps.setString(9, p.getCountry());
            ps.setString(10, p.getTelephone());
            ps.setString(11, p.getEmail());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    int idPacient = rs.getInt("id_patient");
                    p.setIdPatient(idPacient);
                    return idPacient;
                }
            }
        }

        return 0;
    }


    public boolean CreateMalaltia(MalaltiaPacient mp) throws SQLException {

      //  boolean malaltiaCreada = false;

           if (findMalaltia(mp.getSnomedCode())) {
            return false;
        }

        String sql = "INSERT INTO public.disease "
                + "(snomed_code, name_disease) VALUES (?, ?) "
                + "ON CONFLICT (snomed_code) DO NOTHING";

        try (Connection con = Connexio.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, mp.getSnomedCode());
            ps.setString(2, mp.getNameDisease());

            return ps.executeUpdate() > 0;
        }
        
       // return malaltiaCreada;
    }    

    public boolean CreateMalaltiaPacient(MalaltiaPacient mp) throws SQLException {

       // boolean malaltiaPacientCreada = false;
      // Find the patient ID using the DNI
        Pacient p = findBydniNie(mp.getNif());

        if (p == null) {
            return false;
        }

        // Check that the disease exists
        if (!findMalaltia(mp.getSnomedCode())) {
            return false;
        }

        // Avoid inserting the same status twice
      
        // Avoid duplicate active diagnoses
      
String checkSql = "SELECT 1 FROM public.patient_disease "
        + "WHERE id_patient = ? AND snomed_code = ?";

try (Connection con = Connexio.getConnection();
     PreparedStatement ps = con.prepareStatement(checkSql)) {

    ps.setInt(1, p.getIdPatient());
    ps.setString(2, mp.getSnomedCode());

    try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
            return false;
        }
    }
}

        String sql = "INSERT INTO public.patient_disease "
                + "(id_patient, snomed_code, status, treatment) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = Connexio.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, p.getIdPatient());
            ps.setString(2, mp.getSnomedCode());
            ps.setString(3, mp.getStatus());
            ps.setString(4, mp.getTreatment());

            boolean created = ps.executeUpdate() > 0;

            if (created) {
                mp.setIdPatient(p.getIdPatient());
            }

            return created;
        }
        
      //  return malaltiaPacientCreada;
    }    

//Apartat 2: Cerca de pacient per DNI
    public Pacient findBydniNie(String dni_nie) throws SQLException {
            
        //Pacient p = null;
           String sql = "SELECT * FROM public.patient WHERE nif = ?";

        try (Connection con = Connexio.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, dni_nie);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
    Pacient p = new Pacient();

    p.setIdPatient(rs.getInt("id_patient"));
    p.setGivenName(rs.getString("given_name"));
    p.setFamilyName(rs.getString("family_name"));
    p.setNif(rs.getString("nif"));

    Date birthDate = rs.getDate("birth_date");
    if (birthDate != null) {
        p.setBirthDate(birthDate.toLocalDate());
    }

    p.setGender(rs.getString("gender"));
    p.setAddress(rs.getString("address"));
    p.setCity(rs.getString("city"));
    p.setPostalCode(rs.getString("postal_code"));
    p.setCountry(rs.getString("country"));
    p.setTelephone(rs.getString("telephone"));
    p.setEmail(rs.getString("email"));

    return p;
}
            }
        }

        return null;
       

       // return  p;
    }

//Apartat 3: Malalties del pacient
    public List<MalaltiaPacient> findDiseaseBydniNie(String dni_nie) throws SQLException {
        List<MalaltiaPacient> malaltiespacient = new ArrayList<MalaltiaPacient>();

         String sql = "SELECT pd.id_diagnosis, "
                + "p.id_patient, p.nif, "
                + "p.given_name, p.family_name, "
                + "d.snomed_code, d.name_disease, "
                + "pd.status, pd.treatment "
                + "FROM public.patient p "
                + "JOIN public.patient_disease pd "
                + "ON p.id_patient = pd.id_patient "
                + "JOIN public.disease d "
                + "ON pd.snomed_code = d.snomed_code "
                + "WHERE p.nif = ?";

        try (Connection con = Connexio.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, dni_nie);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    MalaltiaPacient mp = new MalaltiaPacient();

                    mp.setIdDiagnosis(
                            rs.getInt("id_diagnosis"));

                    mp.setIdPatient(
                            rs.getInt("id_patient"));

                    mp.setNif(rs.getString("nif"));

                    mp.setGivenName(
                            rs.getString("given_name"));

                    mp.setFamilyName(
                            rs.getString("family_name"));

                    mp.setSnomedCode(
                            rs.getString("snomed_code"));

                    mp.setNameDisease(
                            rs.getString("name_disease"));

                    mp.setStatus(rs.getString("status"));

                    mp.setTreatment(
                            rs.getString("treatment"));

                    malaltiespacient.add(mp);
                }
            }
        }

        return malaltiespacient;   

      //  return malaltiespacient;
    }

//Apartat 4: Llistar tots els pacients
    public List<Pacient> findAllPacients () throws SQLException {
        List<Pacient> pacients = new ArrayList<>();

           String sql = "SELECT * FROM public.patient "
                + "ORDER BY id_patient";

        try (Connection con = Connexio.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

               Pacient p = new Pacient();

p.setIdPatient(rs.getInt("id_patient"));
p.setGivenName(rs.getString("given_name"));
p.setFamilyName(rs.getString("family_name"));
p.setNif(rs.getString("nif"));

Date birthDate = rs.getDate("birth_date");
if (birthDate != null) {
    p.setBirthDate(birthDate.toLocalDate());
}

p.setGender(rs.getString("gender"));
p.setAddress(rs.getString("address"));
p.setCity(rs.getString("city"));
p.setPostalCode(rs.getString("postal_code"));
p.setCountry(rs.getString("country"));
p.setTelephone(rs.getString("telephone"));
p.setEmail(rs.getString("email"));

pacients.add(p);
            }
        }

        return pacients;
        
       // return pacients;
    }

//Apartat 5: Modificar l'estat d'una malaltia d'un pacient
    public boolean updateStatus (int idPacient, String snomedCode, String status) throws SQLException {
       // boolean modificat = false;

          String sql = "UPDATE public.patient_disease "
                + "SET status = ? "
                + "WHERE id_patient = ? AND snomed_code = ?";

        try (Connection con = Connexio.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, idPacient);
            ps.setString(3, snomedCode);

            return ps.executeUpdate() > 0;
        }

      //  return  modificat;
    }

// funcions i mètodes accesoris i necessaris per saber si s'ha d'insertar o modificar    
    public boolean findMalaltia (String SnomedCode) throws SQLException {
             String sql = "SELECT 1 FROM public.disease "
                + "WHERE snomed_code = ?";

        try (Connection con = Connexio.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, SnomedCode);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean findMalaltiaPacient (String dniPacient, String SnomedCode, String status) throws SQLException {
       // boolean esMalaltiaPacient = false;

         String sql = "SELECT 1 FROM public.patient_disease pd "
                + "JOIN public.patient p "
                + "ON pd.id_patient = p.id_patient "
                + "WHERE p.nif = ? "
                + "AND pd.snomed_code = ? "
                + "AND pd.status = ?";

        try (Connection con = Connexio.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, dniPacient);
            ps.setString(2, SnomedCode);
            ps.setString(3, status);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
