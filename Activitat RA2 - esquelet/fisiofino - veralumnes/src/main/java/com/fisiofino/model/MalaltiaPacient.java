package com.fisiofino.model;

public class MalaltiaPacient {

/**************** HAS DE COMPLETAR EL CODI **************/
/****** ATRIBUTS DE CLASSE ******************************/
private int idDiagnosis;
private int idPatient;
private String nif;
private String givenName;
private String familyName;
private String snomedCode;
private String nameDisease;
private String status;
private String treatment;
/****** GETTERS I SETTERS *******************************/

public int getIdDiagnosis() {
    return idDiagnosis;
}

public void setIdDiagnosis(int idDiagnosis) {
    this.idDiagnosis = idDiagnosis;
}

public int getIdPatient() {
    return idPatient;
}

public void setIdPatient(int idPatient) {
    this.idPatient = idPatient;
}
public String getGivenName() {
    return givenName;
}
public String getNif() {
    return nif;
}

public void setNif(String nif) {
    this.nif = nif;
}

public void setGivenName(String givenName) {
    this.givenName = givenName;
}
public String getFamilyName() {
    return familyName;
}

public void setFamilyName(String familyName) {
    this.familyName = familyName;
}
public String getSnomedCode() {
    return snomedCode;
}

public void setSnomedCode(String snomedCode) {
    this.snomedCode = snomedCode;
}
public String getNameDisease() {
    return nameDisease;
}

public void setNameDisease(String nameDisease) {
    this.nameDisease = nameDisease;
}
public String getStatus() {
    return status;
}

public void setStatus(String status) {
    this.status = status;
}
public String getTreatment() {
    return treatment;
}

public void setTreatment(String treatment) {
    this.treatment = treatment;
}

/****** CONSTRUCTORS ************************************/
public MalaltiaPacient() {

}
public MalaltiaPacient(int idDiagnosis, int idPatient,
        String nif, String givenName, String familyName,
        String snomedCode, String nameDisease,
        String status, String treatment) {

    this.idDiagnosis = idDiagnosis;
    this.idPatient = idPatient;
    this.nif = nif;
    this.givenName = givenName;
    this.familyName = familyName;
    this.snomedCode = snomedCode;
    this.nameDisease = nameDisease;
    this.status = status;
    this.treatment = treatment;
}

/****** TO STRING ***************************************/

@Override
public String toString() {
    return "Diagnosis ID: " + idDiagnosis
            + "\nPatient ID: " + idPatient
            + "\nNIF: " + nif
            + "\nName: " + givenName
            + "\nSurname: " + familyName
            + "\nSNOMED Code: " + snomedCode
            + "\nDisease: " + nameDisease
            + "\nStatus: " + status
            + "\nTreatment: " + treatment;
}
}
