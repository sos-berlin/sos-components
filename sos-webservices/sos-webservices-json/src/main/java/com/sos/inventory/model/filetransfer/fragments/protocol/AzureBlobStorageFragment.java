
package com.sos.inventory.model.filetransfer.fragments.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.sos.inventory.model.filetransfer.fragments.protocol.azure.AzureBSAuthentication;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


/**
 * Azure - Connection and authentication settings for the Azure Blob Storage protocol fragments.
 * <p>
 * 
 * 
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
    "authentication"
})
public class AzureBlobStorageFragment
    extends AHttpFragment
{

    /**
     * Azure Blob Storage authentication. Provide either 'sharedKey' or 'sasToken'.
     * (Required)
     * 
     */
    @JsonProperty("authentication")
    @JsonPropertyDescription("Azure Blob Storage authentication. Provide either 'sharedKey' or 'sasToken'.")
    private AzureBSAuthentication authentication;

    /**
     * No args constructor for use in serialization
     * 
     */
    public AzureBlobStorageFragment() {
    }

    /**
     * 
     * @param authentication
     */
    public AzureBlobStorageFragment(AzureBSAuthentication authentication) {
        super();
        this.authentication = authentication;
    }

    /**
     * Azure Blob Storage authentication. Provide either 'sharedKey' or 'sasToken'.
     * (Required)
     * 
     */
    @JsonProperty("authentication")
    public AzureBSAuthentication getAuthentication() {
        return authentication;
    }

    /**
     * Azure Blob Storage authentication. Provide either 'sharedKey' or 'sasToken'.
     * (Required)
     * 
     */
    @JsonProperty("authentication")
    public void setAuthentication(AzureBSAuthentication authentication) {
        this.authentication = authentication;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this).appendSuper(super.toString()).append("authentication", authentication).toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().appendSuper(super.hashCode()).append(authentication).toHashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof AzureBlobStorageFragment) == false) {
            return false;
        }
        AzureBlobStorageFragment rhs = ((AzureBlobStorageFragment) other);
        return new EqualsBuilder().appendSuper(super.equals(other)).append(authentication, rhs.authentication).isEquals();
    }

}
