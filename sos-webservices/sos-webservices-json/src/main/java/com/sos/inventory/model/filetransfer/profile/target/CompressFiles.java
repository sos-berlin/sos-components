
package com.sos.inventory.model.filetransfer.profile.target;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
    "extension"
})
public class CompressFiles {

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * 
     */
    @JsonProperty("extension")
    @JsonPropertyDescription("Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.")
    private String extension;

    /**
     * No args constructor for use in serialization
     * 
     */
    public CompressFiles() {
    }

    /**
     * 
     * @param extension
     */
    public CompressFiles(String extension) {
        super();
        this.extension = extension;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * 
     */
    @JsonProperty("extension")
    public String getExtension() {
        return extension;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * 
     */
    @JsonProperty("extension")
    public void setExtension(String extension) {
        this.extension = extension;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this).append("extension", extension).toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(extension).toHashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof CompressFiles) == false) {
            return false;
        }
        CompressFiles rhs = ((CompressFiles) other);
        return new EqualsBuilder().append(extension, rhs.extension).isEquals();
    }

}
