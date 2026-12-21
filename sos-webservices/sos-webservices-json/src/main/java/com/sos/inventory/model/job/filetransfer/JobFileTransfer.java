
package com.sos.inventory.model.job.filetransfer;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


/**
 * job file transfer
 * <p>
 * 
 * 
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
    "profileName"
})
public class JobFileTransfer {

    /**
     * string without < and >
     * <p>
     * 
     * (Required)
     * 
     */
    @JsonProperty("profileName")
    private String profileName;

    /**
     * No args constructor for use in serialization
     * 
     */
    public JobFileTransfer() {
    }

    /**
     * 
     * @param profileName
     */
    public JobFileTransfer(String profileName) {
        super();
        this.profileName = profileName;
    }

    /**
     * string without < and >
     * <p>
     * 
     * (Required)
     * 
     */
    @JsonProperty("profileName")
    public String getProfileName() {
        return profileName;
    }

    /**
     * string without < and >
     * <p>
     * 
     * (Required)
     * 
     */
    @JsonProperty("profileName")
    public void setProfileName(String profileName) {
        this.profileName = profileName;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this).append("profileName", profileName).toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(profileName).toHashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof JobFileTransfer) == false) {
            return false;
        }
        JobFileTransfer rhs = ((JobFileTransfer) other);
        return new EqualsBuilder().append(profileName, rhs.profileName).isEquals();
    }

}
