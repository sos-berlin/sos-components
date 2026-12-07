
package com.sos.inventory.model.filetransfer.profile.source;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


/**
 * Polling
 * <p>
 * 
 * 
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonPropertyOrder({
    "interval",
    "timeout",
    "minFiles",
    "waitForSourceFolder",
    "server",
    "serverDuration",
    "forever"
})
public class Polling {

    /**
     * Duration in seconds, human-readable format (e.g. 30s, 1m, 1h 30m). Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("interval")
    private String interval;
    /**
     * Duration expressed in minutes/hours. Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("timeout")
    private String timeout;
    /**
     * A non-negative integer (digits only). Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("minFiles")
    private String minFiles;
    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("waitForSourceFolder")
    private String waitForSourceFolder;
    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("server")
    private String server;
    /**
     * Duration in seconds, human-readable format (e.g. 30s, 1m, 1h 30m). Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("serverDuration")
    private String serverDuration;
    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("forever")
    private String forever;

    /**
     * No args constructor for use in serialization
     * 
     */
    public Polling() {
    }

    /**
     * 
     * @param server
     * @param waitForSourceFolder
     * @param interval
     * @param minFiles
     * @param forever
     * @param serverDuration
     * @param timeout
     */
    public Polling(String interval, String timeout, String minFiles, String waitForSourceFolder, String server, String serverDuration, String forever) {
        super();
        this.interval = interval;
        this.timeout = timeout;
        this.minFiles = minFiles;
        this.waitForSourceFolder = waitForSourceFolder;
        this.server = server;
        this.serverDuration = serverDuration;
        this.forever = forever;
    }

    /**
     * Duration in seconds, human-readable format (e.g. 30s, 1m, 1h 30m). Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("interval")
    public String getInterval() {
        return interval;
    }

    /**
     * Duration in seconds, human-readable format (e.g. 30s, 1m, 1h 30m). Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("interval")
    public void setInterval(String interval) {
        this.interval = interval;
    }

    /**
     * Duration expressed in minutes/hours. Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("timeout")
    public String getTimeout() {
        return timeout;
    }

    /**
     * Duration expressed in minutes/hours. Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("timeout")
    public void setTimeout(String timeout) {
        this.timeout = timeout;
    }

    /**
     * A non-negative integer (digits only). Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("minFiles")
    public String getMinFiles() {
        return minFiles;
    }

    /**
     * A non-negative integer (digits only). Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("minFiles")
    public void setMinFiles(String minFiles) {
        this.minFiles = minFiles;
    }

    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("waitForSourceFolder")
    public String getWaitForSourceFolder() {
        return waitForSourceFolder;
    }

    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("waitForSourceFolder")
    public void setWaitForSourceFolder(String waitForSourceFolder) {
        this.waitForSourceFolder = waitForSourceFolder;
    }

    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("server")
    public String getServer() {
        return server;
    }

    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("server")
    public void setServer(String server) {
        this.server = server;
    }

    /**
     * Duration in seconds, human-readable format (e.g. 30s, 1m, 1h 30m). Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("serverDuration")
    public String getServerDuration() {
        return serverDuration;
    }

    /**
     * Duration in seconds, human-readable format (e.g. 30s, 1m, 1h 30m). Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("serverDuration")
    public void setServerDuration(String serverDuration) {
        this.serverDuration = serverDuration;
    }

    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("forever")
    public String getForever() {
        return forever;
    }

    /**
     * Fixed values: true, false. Or a single variable reference such as ${VAR}.
     * <p>
     * 
     * 
     */
    @JsonProperty("forever")
    public void setForever(String forever) {
        this.forever = forever;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this).append("interval", interval).append("timeout", timeout).append("minFiles", minFiles).append("waitForSourceFolder", waitForSourceFolder).append("server", server).append("serverDuration", serverDuration).append("forever", forever).toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(server).append(waitForSourceFolder).append(interval).append(minFiles).append(forever).append(serverDuration).append(timeout).toHashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof Polling) == false) {
            return false;
        }
        Polling rhs = ((Polling) other);
        return new EqualsBuilder().append(server, rhs.server).append(waitForSourceFolder, rhs.waitForSourceFolder).append(interval, rhs.interval).append(minFiles, rhs.minFiles).append(forever, rhs.forever).append(serverDuration, rhs.serverDuration).append(timeout, rhs.timeout).isEquals();
    }

}
