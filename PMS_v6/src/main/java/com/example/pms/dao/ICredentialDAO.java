package com.example.pms.dao;

import com.example.pms.model.Credential;
import java.util.List;


public interface ICredentialDAO {
    boolean            addCredential(Credential credential, int userId);
    boolean            updateCredential(Credential credential);
    boolean            deleteCredential(int credentialId);
    List<Credential>   getCredentialsByUser(int userId);
    boolean            credentialExists(int userId, String websiteName, String accountUsername);
}


