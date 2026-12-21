package com.sos.yade.engine.commons.arguments.loaders.json;

import com.sos.commons.util.loggers.base.ISOSLogger;
import com.sos.inventory.model.filetransfer.FileTransferProfile;
import com.sos.inventory.model.filetransfer.common.RetryOnConnectionError;

public class YADEJsonGeneralHelper {

    protected static void parse(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, FileTransferProfile ftP) throws Exception {

    }

    public static void parseSystemPropertyFiles(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, String systemPropertyFile) {
        argsLoader.setListStringArgumentValue(argsLoader.getClientArgs().getSystemPropertyFiles(), systemPropertyFile);
    }

    public static void parseRetryOnConnectionError(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader,
            RetryOnConnectionError retryOnConnectionError) throws Exception {
        if (retryOnConnectionError == null) {
            return;
        }

        argsLoader.setIntegerArgumentValue(argsLoader.getArgs().getConnectionErrorRetryCountMax(), retryOnConnectionError.getRetryCountMax());
        argsLoader.setStringArgumentValue(argsLoader.getArgs().getConnectionErrorRetryInterval(), retryOnConnectionError.getRetryInterval());
    }

    public static String getLogPrefix(boolean isSource) {
        return "[" + (isSource ? "Source" : "Target") + "]";
    }

}
