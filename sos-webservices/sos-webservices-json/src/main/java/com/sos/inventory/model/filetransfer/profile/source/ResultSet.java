
package com.sos.inventory.model.filetransfer.profile.source;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


/**
 * Result Set
 * <p>
 * 
 * 
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
    "file",
    "countCheck"
})
public class ResultSet {

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * 
     */
    @JsonProperty("file")
    @JsonPropertyDescription("Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.")
    private String file;
    @JsonProperty("countCheck")
    private CheckResultSetCount countCheck;

    /**
     * No args constructor for use in serialization
     * 
     */
    public ResultSet() {
    }

    /**
     * 
     * @param file
     * @param countCheck
     */
    public ResultSet(String file, CheckResultSetCount countCheck) {
        super();
        this.file = file;
        this.countCheck = countCheck;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * 
     */
    @JsonProperty("file")
    public String getFile() {
        return file;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * 
     */
    @JsonProperty("file")
    public void setFile(String file) {
        this.file = file;
    }

    @JsonProperty("countCheck")
    public CheckResultSetCount getCountCheck() {
        return countCheck;
    }

    @JsonProperty("countCheck")
    public void setCountCheck(CheckResultSetCount countCheck) {
        this.countCheck = countCheck;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this).append("file", file).append("countCheck", countCheck).toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(countCheck).append(file).toHashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof ResultSet) == false) {
            return false;
        }
        ResultSet rhs = ((ResultSet) other);
        return new EqualsBuilder().append(countCheck, rhs.countCheck).append(file, rhs.file).isEquals();
    }

}
