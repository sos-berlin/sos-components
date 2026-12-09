
package com.sos.inventory.model.filetransfer.profile.fragments;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.sos.inventory.model.filetransfer.common.HttpHeaders;
import com.sos.inventory.model.filetransfer.profile.common.Rename;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


/**
 * WebDAV Protocol Fragment Reference
 * <p>
 * 
 * 
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
    "httpHeaders",
    "rename",
    "processing"
})
public class WebdavFragmentRef
    extends FragmentRefBase
{

    /**
     * HTTP Headers
     * <p>
     * 
     * 
     */
    @JsonProperty("httpHeaders")
    private HttpHeaders httpHeaders;
    /**
     * Rename
     * <p>
     * Rename rule. Usable by any profile.
     * 
     */
    @JsonProperty("rename")
    @JsonPropertyDescription("Rename rule. Usable by any profile.")
    private Rename rename;
    /**
     * WebDAV processing options.
     * <p>
     * 
     * 
     */
    @JsonProperty("processing")
    private WebdavFragmentRefProcessing processing;

    /**
     * No args constructor for use in serialization
     * 
     */
    public WebdavFragmentRef() {
    }

    /**
     * 
     * @param rename
     * @param processing
     * @param httpHeaders
     */
    public WebdavFragmentRef(HttpHeaders httpHeaders, Rename rename, WebdavFragmentRefProcessing processing) {
        super();
        this.httpHeaders = httpHeaders;
        this.rename = rename;
        this.processing = processing;
    }

    /**
     * HTTP Headers
     * <p>
     * 
     * 
     */
    @JsonProperty("httpHeaders")
    public HttpHeaders getHttpHeaders() {
        return httpHeaders;
    }

    /**
     * HTTP Headers
     * <p>
     * 
     * 
     */
    @JsonProperty("httpHeaders")
    public void setHttpHeaders(HttpHeaders httpHeaders) {
        this.httpHeaders = httpHeaders;
    }

    /**
     * Rename
     * <p>
     * Rename rule. Usable by any profile.
     * 
     */
    @JsonProperty("rename")
    public Rename getRename() {
        return rename;
    }

    /**
     * Rename
     * <p>
     * Rename rule. Usable by any profile.
     * 
     */
    @JsonProperty("rename")
    public void setRename(Rename rename) {
        this.rename = rename;
    }

    /**
     * WebDAV processing options.
     * <p>
     * 
     * 
     */
    @JsonProperty("processing")
    public WebdavFragmentRefProcessing getProcessing() {
        return processing;
    }

    /**
     * WebDAV processing options.
     * <p>
     * 
     * 
     */
    @JsonProperty("processing")
    public void setProcessing(WebdavFragmentRefProcessing processing) {
        this.processing = processing;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this).appendSuper(super.toString()).append("httpHeaders", httpHeaders).append("rename", rename).append("processing", processing).toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().appendSuper(super.hashCode()).append(processing).append(httpHeaders).append(rename).toHashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof WebdavFragmentRef) == false) {
            return false;
        }
        WebdavFragmentRef rhs = ((WebdavFragmentRef) other);
        return new EqualsBuilder().appendSuper(super.equals(other)).append(processing, rhs.processing).append(httpHeaders, rhs.httpHeaders).append(rename, rhs.rename).isEquals();
    }

}
