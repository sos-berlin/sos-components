
package com.sos.inventory.model.filetransfer.fragments.protocol.ftp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


/**
 * Optional FTP keep-alive settings. Omit the property to disable keep-alive.
 * <p>
 * 
 * 
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
    "timeout"
})
public class FtpKeepAlive {

    /**
     * Duration in milliseconds or human-readable format (e.g. 500ms, 30s). Or a single variable reference such as ${VAR}.
     * (Required)
     * 
     */
    @JsonProperty("timeout")
    @JsonPropertyDescription("Duration in milliseconds or human-readable format (e.g. 500ms, 30s). Or a single variable reference such as ${VAR}.")
    private String timeout;

    /**
     * No args constructor for use in serialization
     * 
     */
    public FtpKeepAlive() {
    }

    /**
     * 
     * @param timeout
     */
    public FtpKeepAlive(String timeout) {
        super();
        this.timeout = timeout;
    }

    /**
     * Duration in milliseconds or human-readable format (e.g. 500ms, 30s). Or a single variable reference such as ${VAR}.
     * (Required)
     * 
     */
    @JsonProperty("timeout")
    public String getTimeout() {
        return timeout;
    }

    /**
     * Duration in milliseconds or human-readable format (e.g. 500ms, 30s). Or a single variable reference such as ${VAR}.
     * (Required)
     * 
     */
    @JsonProperty("timeout")
    public void setTimeout(String timeout) {
        this.timeout = timeout;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this).append("timeout", timeout).toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(timeout).toHashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof FtpKeepAlive) == false) {
            return false;
        }
        FtpKeepAlive rhs = ((FtpKeepAlive) other);
        return new EqualsBuilder().append(timeout, rhs.timeout).isEquals();
    }

}
