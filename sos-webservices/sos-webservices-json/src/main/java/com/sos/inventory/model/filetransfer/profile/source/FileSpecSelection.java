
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
    "fileSpec",
    "directory",
    "excludedDirectories",
    "recursive"
})
public class FileSpecSelection {

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("fileSpec")
    @JsonPropertyDescription("Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.")
    private String fileSpec;
    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("directory")
    @JsonPropertyDescription("Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.")
    private String directory;
    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * 
     */
    @JsonProperty("excludedDirectories")
    @JsonPropertyDescription("Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.")
    private String excludedDirectories;
    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * 
     */
    @JsonProperty("recursive")
    @JsonPropertyDescription("Fixed values: true, false. Or a single variable reference such as ${VAR}.")
    private String recursive;

    /**
     * No args constructor for use in serialization
     * 
     */
    public FileSpecSelection() {
    }

    /**
     * 
     * @param excludedDirectories
     * @param directory
     * @param recursive
     * @param fileSpec
     */
    public FileSpecSelection(String fileSpec, String directory, String excludedDirectories, String recursive) {
        super();
        this.fileSpec = fileSpec;
        this.directory = directory;
        this.excludedDirectories = excludedDirectories;
        this.recursive = recursive;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("fileSpec")
    public String getFileSpec() {
        return fileSpec;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("fileSpec")
    public void setFileSpec(String fileSpec) {
        this.fileSpec = fileSpec;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("directory")
    public String getDirectory() {
        return directory;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * (Required)
     * 
     */
    @JsonProperty("directory")
    public void setDirectory(String directory) {
        this.directory = directory;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * 
     */
    @JsonProperty("excludedDirectories")
    public String getExcludedDirectories() {
        return excludedDirectories;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * 
     */
    @JsonProperty("excludedDirectories")
    public void setExcludedDirectories(String excludedDirectories) {
        this.excludedDirectories = excludedDirectories;
    }

    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * 
     */
    @JsonProperty("recursive")
    public String getRecursive() {
        return recursive;
    }

    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * 
     */
    @JsonProperty("recursive")
    public void setRecursive(String recursive) {
        this.recursive = recursive;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this).append("fileSpec", fileSpec).append("directory", directory).append("excludedDirectories", excludedDirectories).append("recursive", recursive).toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(excludedDirectories).append(directory).append(recursive).append(fileSpec).toHashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof FileSpecSelection) == false) {
            return false;
        }
        FileSpecSelection rhs = ((FileSpecSelection) other);
        return new EqualsBuilder().append(excludedDirectories, rhs.excludedDirectories).append(directory, rhs.directory).append(recursive, rhs.recursive).append(fileSpec, rhs.fileSpec).isEquals();
    }

}
