package com.example.kerberosinspector.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

public class KerberosTicketInfo {

    private String principal;
    private String realm;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime validFrom;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime validUntil;

    private String status;

    // Constructor vacío
    public KerberosTicketInfo() {}

    // Constructor completo
    public KerberosTicketInfo(String principal, String realm,
                               LocalDateTime validFrom, LocalDateTime validUntil,
                               String status) {
        this.principal = principal;
        this.realm = realm;
        this.validFrom = validFrom;
        this.validUntil = validUntil;
        this.status = status;
    }

    // Getters y Setters
    public String getPrincipal() { return principal; }
    public void setPrincipal(String principal) { this.principal = principal; }

    public String getRealm() { return realm; }
    public void setRealm(String realm) { this.realm = realm; }

    public LocalDateTime getValidFrom() { return validFrom; }
    public void setValidFrom(LocalDateTime validFrom) { this.validFrom = validFrom; }

    public LocalDateTime getValidUntil() { return validUntil; }
    public void setValidUntil(LocalDateTime validUntil) { this.validUntil = validUntil; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
