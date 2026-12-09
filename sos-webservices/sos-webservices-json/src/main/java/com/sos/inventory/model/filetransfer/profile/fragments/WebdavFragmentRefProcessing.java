
package com.sos.inventory.model.filetransfer.profile.fragments;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


/**
 * WebDAV processing options.
 * <p>
 * 
 * 
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
    "postProcessing"
})
public class WebdavFragmentRefProcessing {

    @JsonProperty("postProcessing")
    private WebdavFragmentRefPostProcessing postProcessing;

    /**
     * No args constructor for use in serialization
     * 
     */
    public WebdavFragmentRefProcessing() {
    }

    /**
     * 
     * @param postProcessing
     */
    public WebdavFragmentRefProcessing(WebdavFragmentRefPostProcessing postProcessing) {
        super();
        this.postProcessing = postProcessing;
    }

    @JsonProperty("postProcessing")
    public WebdavFragmentRefPostProcessing getPostProcessing() {
        return postProcessing;
    }

    @JsonProperty("postProcessing")
    public void setPostProcessing(WebdavFragmentRefPostProcessing postProcessing) {
        this.postProcessing = postProcessing;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this).append("postProcessing", postProcessing).toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(postProcessing).toHashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof WebdavFragmentRefProcessing) == false) {
            return false;
        }
        WebdavFragmentRefProcessing rhs = ((WebdavFragmentRefProcessing) other);
        return new EqualsBuilder().append(postProcessing, rhs.postProcessing).isEquals();
    }

}
