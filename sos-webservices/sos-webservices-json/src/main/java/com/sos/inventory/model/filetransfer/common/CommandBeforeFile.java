
package com.sos.inventory.model.filetransfer.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
    "command",
    "enableForSkippedTransfer"
})
public class CommandBeforeFile {

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * 
     */
    @JsonProperty("command")
    @JsonPropertyDescription("Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.")
    private String command;
    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * 
     */
    @JsonProperty("enableForSkippedTransfer")
    @JsonPropertyDescription("Fixed values: true, false. Or a single variable reference such as ${VAR}.")
    private String enableForSkippedTransfer;

    /**
     * No args constructor for use in serialization
     * 
     */
    public CommandBeforeFile() {
    }

    /**
     * 
     * @param enableForSkippedTransfer
     * @param command
     */
    public CommandBeforeFile(String command, String enableForSkippedTransfer) {
        super();
        this.command = command;
        this.enableForSkippedTransfer = enableForSkippedTransfer;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * 
     */
    @JsonProperty("command")
    public String getCommand() {
        return command;
    }

    /**
     * Any non-empty string. May contain variable references such as ${VAR} that are resolved at runtime.
     * 
     */
    @JsonProperty("command")
    public void setCommand(String command) {
        this.command = command;
    }

    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * 
     */
    @JsonProperty("enableForSkippedTransfer")
    public String getEnableForSkippedTransfer() {
        return enableForSkippedTransfer;
    }

    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * 
     */
    @JsonProperty("enableForSkippedTransfer")
    public void setEnableForSkippedTransfer(String enableForSkippedTransfer) {
        this.enableForSkippedTransfer = enableForSkippedTransfer;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this).append("command", command).append("enableForSkippedTransfer", enableForSkippedTransfer).toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(enableForSkippedTransfer).append(command).toHashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof CommandBeforeFile) == false) {
            return false;
        }
        CommandBeforeFile rhs = ((CommandBeforeFile) other);
        return new EqualsBuilder().append(enableForSkippedTransfer, rhs.enableForSkippedTransfer).append(command, rhs.command).isEquals();
    }

}
