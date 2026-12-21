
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
    "disableForSkippedTransfer"
})
public class CommandAfterFile {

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
    @JsonProperty("disableForSkippedTransfer")
    @JsonPropertyDescription("Fixed values: true, false. Or a single variable reference such as ${VAR}.")
    private String disableForSkippedTransfer;

    /**
     * No args constructor for use in serialization
     * 
     */
    public CommandAfterFile() {
    }

    /**
     * 
     * @param command
     * @param disableForSkippedTransfer
     */
    public CommandAfterFile(String command, String disableForSkippedTransfer) {
        super();
        this.command = command;
        this.disableForSkippedTransfer = disableForSkippedTransfer;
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
    @JsonProperty("disableForSkippedTransfer")
    public String getDisableForSkippedTransfer() {
        return disableForSkippedTransfer;
    }

    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * 
     */
    @JsonProperty("disableForSkippedTransfer")
    public void setDisableForSkippedTransfer(String disableForSkippedTransfer) {
        this.disableForSkippedTransfer = disableForSkippedTransfer;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this).append("command", command).append("disableForSkippedTransfer", disableForSkippedTransfer).toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(command).append(disableForSkippedTransfer).toHashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof CommandAfterFile) == false) {
            return false;
        }
        CommandAfterFile rhs = ((CommandAfterFile) other);
        return new EqualsBuilder().append(command, rhs.command).append(disableForSkippedTransfer, rhs.disableForSkippedTransfer).isEquals();
    }

}
