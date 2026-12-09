
package com.sos.joc.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
    "sslCertificateExpiration",
    "signingCertificateExpiration"
})
public class CertificateProperties {

    /**
     * non negative integer
     * <p>
     * 
     * 
     */
    @JsonProperty("sslCertificateExpiration")
    private Integer sslCertificateExpiration;
    /**
     * non negative integer
     * <p>
     * 
     * 
     */
    @JsonProperty("signingCertificateExpiration")
    private Integer signingCertificateExpiration;

    /**
     * non negative integer
     * <p>
     * 
     * 
     */
    @JsonProperty("sslCertificateExpiration")
    public Integer getSslCertificateExpiration() {
        return sslCertificateExpiration;
    }

    /**
     * non negative integer
     * <p>
     * 
     * 
     */
    @JsonProperty("sslCertificateExpiration")
    public void setSslCertificateExpiration(Integer sslCertificateExpiration) {
        this.sslCertificateExpiration = sslCertificateExpiration;
    }

    /**
     * non negative integer
     * <p>
     * 
     * 
     */
    @JsonProperty("signingCertificateExpiration")
    public Integer getSigningCertificateExpiration() {
        return signingCertificateExpiration;
    }

    /**
     * non negative integer
     * <p>
     * 
     * 
     */
    @JsonProperty("signingCertificateExpiration")
    public void setSigningCertificateExpiration(Integer signingCertificateExpiration) {
        this.signingCertificateExpiration = signingCertificateExpiration;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this).append("sslCertificateExpiration", sslCertificateExpiration).append("signingCertificateExpiration", signingCertificateExpiration).toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(signingCertificateExpiration).append(sslCertificateExpiration).toHashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof CertificateProperties) == false) {
            return false;
        }
        CertificateProperties rhs = ((CertificateProperties) other);
        return new EqualsBuilder().append(signingCertificateExpiration, rhs.signingCertificateExpiration).append(sslCertificateExpiration, rhs.sslCertificateExpiration).isEquals();
    }

}
