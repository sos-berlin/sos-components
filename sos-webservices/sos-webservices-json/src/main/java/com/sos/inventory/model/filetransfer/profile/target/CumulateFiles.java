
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
    "delete",
    "filename",
    "separator"
})
public class CumulateFiles {

    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * 
     */
    @JsonProperty("delete")
    @JsonPropertyDescription("Fixed values: true, false. Or a single variable reference such as ${VAR}.")
    private String delete;
    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("filename")
    @JsonPropertyDescription("Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.")
    private String filename;
    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("separator")
    @JsonPropertyDescription("Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.")
    private String separator;

    /**
     * No args constructor for use in serialization
     * 
     */
    public CumulateFiles() {
    }

    /**
     * 
     * @param filename
     * @param delete
     * @param separator
     */
    public CumulateFiles(String delete, String filename, String separator) {
        super();
        this.delete = delete;
        this.filename = filename;
        this.separator = separator;
    }

    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * 
     */
    @JsonProperty("delete")
    public String getDelete() {
        return delete;
    }

    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * 
     */
    @JsonProperty("delete")
    public void setDelete(String delete) {
        this.delete = delete;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("filename")
    public String getFilename() {
        return filename;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("filename")
    public void setFilename(String filename) {
        this.filename = filename;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("separator")
    public String getSeparator() {
        return separator;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("separator")
    public void setSeparator(String separator) {
        this.separator = separator;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this).append("delete", delete).append("filename", filename).append("separator", separator).toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(filename).append(delete).append(separator).toHashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof CumulateFiles) == false) {
            return false;
        }
        CumulateFiles rhs = ((CumulateFiles) other);
        return new EqualsBuilder().append(filename, rhs.filename).append(delete, rhs.delete).append(separator, rhs.separator).isEquals();
    }

}
