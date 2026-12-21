
package com.sos.inventory.model.filetransfer.profile.source;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
    "expectedCount",
    "raiseErrorIf"
})
public class CheckResultSetCount {

    /**
     * A non-negative integer (digits only). Or a single variable reference such as ${VAR}.
     * (Required)
     * 
     */
    @JsonProperty("expectedCount")
    @JsonPropertyDescription("A non-negative integer (digits only). Or a single variable reference such as ${VAR}.")
    private String expectedCount;
    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("raiseErrorIf")
    @JsonPropertyDescription("Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.")
    private String raiseErrorIf;

    /**
     * No args constructor for use in serialization
     * 
     */
    public CheckResultSetCount() {
    }

    /**
     * 
     * @param raiseErrorIf
     * @param expectedCount
     */
    public CheckResultSetCount(String expectedCount, String raiseErrorIf) {
        super();
        this.expectedCount = expectedCount;
        this.raiseErrorIf = raiseErrorIf;
    }

    /**
     * A non-negative integer (digits only). Or a single variable reference such as ${VAR}.
     * (Required)
     * 
     */
    @JsonProperty("expectedCount")
    public String getExpectedCount() {
        return expectedCount;
    }

    /**
     * A non-negative integer (digits only). Or a single variable reference such as ${VAR}.
     * (Required)
     * 
     */
    @JsonProperty("expectedCount")
    public void setExpectedCount(String expectedCount) {
        this.expectedCount = expectedCount;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("raiseErrorIf")
    public String getRaiseErrorIf() {
        return raiseErrorIf;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("raiseErrorIf")
    public void setRaiseErrorIf(String raiseErrorIf) {
        this.raiseErrorIf = raiseErrorIf;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this).append("expectedCount", expectedCount).append("raiseErrorIf", raiseErrorIf).toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(raiseErrorIf).append(expectedCount).toHashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof CheckResultSetCount) == false) {
            return false;
        }
        CheckResultSetCount rhs = ((CheckResultSetCount) other);
        return new EqualsBuilder().append(raiseErrorIf, rhs.raiseErrorIf).append(expectedCount, rhs.expectedCount).isEquals();
    }

}
