package com.example.pms.model;

public class Credential {

    private int credentialId;        // Needed for UPDATE and DELETE by ID
    private String websiteName;
    private String accountUsername;
    private String encryptedPassword;
    private String notes;

    public Credential(String websiteName, String accountUsername, String encryptedPassword, String notes) {
        this.websiteName       = websiteName;
        this.accountUsername   = accountUsername;
        this.encryptedPassword = encryptedPassword;
        this.notes             = notes;
    }

    public int    getCredentialId()      { return credentialId; }
    public void   setCredentialId(int id){ this.credentialId = id; }

    public String getWebsiteName()       { return websiteName; }
    public String getAccountUsername()   { return accountUsername; }
    public String getEncryptedPassword() { return encryptedPassword; }
    public String getNotes()             { return notes; }
}
