
package com.sos.inventory.model.filetransfer.fragments.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.sos.inventory.model.filetransfer.fragments.protocol.common.BasicAuthentication;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


/**
 * HTTP - Connection and authentication settings for the HTTP protocol fragments.
 * <p>
 * 
 * 
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
    "authentication"
})
public class HttpFragment
    extends AHttpFragment
{

    @JsonProperty("authentication")
    private BasicAuthentication authentication;

    /**
     * No args constructor for use in serialization
     * 
     */
    public HttpFragment() {
    }

    /**
     * 
     * @param authentication
     */
    public HttpFragment(BasicAuthentication authentication) {
        super();
        this.authentication = authentication;
    }

    @JsonProperty("authentication")
    public BasicAuthentication getAuthentication() {
        return authentication;
    }

    @JsonProperty("authentication")
    public void setAuthentication(BasicAuthentication authentication) {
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
        if ((other instanceof HttpFragment) == false) {
            return false;
        }
        HttpFragment rhs = ((HttpFragment) other);
        return new EqualsBuilder().appendSuper(super.equals(other)).append(authentication, rhs.authentication).isEquals();
    }

}
