
package com.sos.inventory.model.filetransfer.fragments.protocol.sftp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


/**
 * Password authentication.
 * <p>
 * 
 * 
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
    "password"
})
public class SftpAuthPassword {

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("password")
    @JsonPropertyDescription("Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.")
    private String password;

    /**
     * No args constructor for use in serialization
     * 
     */
    public SftpAuthPassword() {
    }

    /**
     * 
     * @param password
     */
    public SftpAuthPassword(String password) {
        super();
        this.password = password;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("password")
    public String getPassword() {
        return password;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("password")
    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this).append("password", password).toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(password).toHashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof SftpAuthPassword) == false) {
            return false;
        }
        SftpAuthPassword rhs = ((SftpAuthPassword) other);
        return new EqualsBuilder().append(password, rhs.password).isEquals();
    }

}
