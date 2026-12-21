
package com.sos.inventory.model.filetransfer.fragments.protocol.common.ssl;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
    "disableCertificateHostnameVerification"
})
public class Untrusted {

    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * 
     */
    @JsonProperty("disableCertificateHostnameVerification")
    @JsonPropertyDescription("Fixed values: true, false. Or a single variable reference such as ${VAR}.")
    private String disableCertificateHostnameVerification;

    /**
     * No args constructor for use in serialization
     * 
     */
    public Untrusted() {
    }

    /**
     * 
     * @param disableCertificateHostnameVerification
     */
    public Untrusted(String disableCertificateHostnameVerification) {
        super();
        this.disableCertificateHostnameVerification = disableCertificateHostnameVerification;
    }

    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * 
     */
    @JsonProperty("disableCertificateHostnameVerification")
    public String getDisableCertificateHostnameVerification() {
        return disableCertificateHostnameVerification;
    }

    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * 
     */
    @JsonProperty("disableCertificateHostnameVerification")
    public void setDisableCertificateHostnameVerification(String disableCertificateHostnameVerification) {
        this.disableCertificateHostnameVerification = disableCertificateHostnameVerification;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this).append("disableCertificateHostnameVerification", disableCertificateHostnameVerification).toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(disableCertificateHostnameVerification).toHashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof Untrusted) == false) {
            return false;
        }
        Untrusted rhs = ((Untrusted) other);
        return new EqualsBuilder().append(disableCertificateHostnameVerification, rhs.disableCertificateHostnameVerification).isEquals();
    }

}
