
package com.sos.inventory.model.filetransfer.profile.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


/**
 * Rename
 * <p>
 * Rename rule. Usable by any profile.
 * 
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
    "search",
    "replace"
})
public class Rename {

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("search")
    @JsonPropertyDescription("Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.")
    private String search;
    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("replace")
    @JsonPropertyDescription("Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.")
    private String replace;

    /**
     * No args constructor for use in serialization
     * 
     */
    public Rename() {
    }

    /**
     * 
     * @param search
     * @param replace
     */
    public Rename(String search, String replace) {
        super();
        this.search = search;
        this.replace = replace;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("search")
    public String getSearch() {
        return search;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("search")
    public void setSearch(String search) {
        this.search = search;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("replace")
    public String getReplace() {
        return replace;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("replace")
    public void setReplace(String replace) {
        this.replace = replace;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this).append("search", search).append("replace", replace).toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(replace).append(search).toHashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof Rename) == false) {
            return false;
        }
        Rename rhs = ((Rename) other);
        return new EqualsBuilder().append(replace, rhs.replace).append(search, rhs.search).isEquals();
    }

}
