package com.sos.joc.classes.publish.util;

import java.io.IOException;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.sos.commons.util.SOSCollection;
import com.sos.commons.util.SOSPathUtils;
import com.sos.inventory.model.filetransfer.AFileTransfer;
import com.sos.inventory.model.filetransfer.FileTransferProfile;
import com.sos.inventory.model.filetransfer.settings.Settings;
import com.sos.inventory.model.job.Environment;
import com.sos.joc.Globals;
import com.sos.joc.classes.filetransfer.FileTransferHelper;

public class FileTransferJobResourceUtils {

    private static final Logger LOGGER = LoggerFactory.getLogger(FileTransferJobResourceUtils.class);

    private static final String JOBRESOURCE_ARG_NAME_SETTINGS = "settings";
    private static final String JOBRESOURCE_ARG_NAME_PROFILE = "profile";

    public static com.sos.sign.model.filetransfer.FileTransferJobResource toSignedFileTransferJobResource(String objectPath, String json)
            throws JsonParseException, JsonMappingException, IOException {
        com.sos.sign.model.filetransfer.FileTransferJobResource signed = new com.sos.sign.model.filetransfer.FileTransferJobResource();
        signed.setPath(SOSPathUtils.getBaseName(objectPath));

        // convert to clear metadata (version, title, documentation) ...
        FileTransferProfile ft = FileTransferHelper.toFileTransferProfile(json);
        ft.setVersion(null);
        ft.setTitle(null);
        ft.setDocumentationName(null);
        clearMetadata(ft.getSettings());

        Environment vars = new Environment();
        vars.setAdditionalProperty(JOBRESOURCE_ARG_NAME_SETTINGS, "toFile( '" + Globals.objectMapper.writeValueAsString(ft) + "', '*.json' )");
        vars.setAdditionalProperty(JOBRESOURCE_ARG_NAME_PROFILE, "\"" + signed.getPath() + "\"");
        signed.setVariables(vars);

        Environment env = new Environment();
        env.setAdditionalProperty(JOBRESOURCE_ARG_NAME_SETTINGS.toUpperCase(), "$" + JOBRESOURCE_ARG_NAME_SETTINGS);
        env.setAdditionalProperty(JOBRESOURCE_ARG_NAME_PROFILE.toUpperCase(), "$" + JOBRESOURCE_ARG_NAME_PROFILE);
        signed.setEnv(env);

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug(String.format("[toSignedFileTransferJobResource]%s", Globals.objectMapper.writeValueAsString(signed)));
        }

        return signed;
    }

    private static void clearMetadata(Settings settings) {
        if (settings == null) {
            return;
        }
        // Includes
        if (settings.getCredentialStoreFragments() != null) {
            clearMetadata(settings.getCredentialStoreFragments().getAdditionalProperties());
        }
        if (settings.getDecryptionFragments() != null) {
            clearMetadata(settings.getDecryptionFragments().getAdditionalProperties());
        }
        if (settings.getMailFragments() != null) {
            clearMetadata(settings.getMailFragments().getAdditionalProperties());
        }
        if (settings.getHttpProxyFragments() != null) {
            clearMetadata(settings.getHttpProxyFragments().getAdditionalProperties());
        }
        if (settings.getSocksProxyFragments() != null) {
            clearMetadata(settings.getSocksProxyFragments().getAdditionalProperties());
        }
        // Protocol fragments
        if (settings.getAzureBlobStorageFragments() != null) {
            clearMetadata(settings.getAzureBlobStorageFragments().getAdditionalProperties());
        }
        if (settings.getFtpFragments() != null) {
            clearMetadata(settings.getFtpFragments().getAdditionalProperties());
        }
        if (settings.getHttpFragments() != null) {
            clearMetadata(settings.getHttpFragments().getAdditionalProperties());
        }
        if (settings.getJumpFragments() != null) {
            clearMetadata(settings.getJumpFragments().getAdditionalProperties());
        }
        if (settings.getSftpFragments() != null) {
            clearMetadata(settings.getSftpFragments().getAdditionalProperties());
        }
        if (settings.getSmbFragments() != null) {
            clearMetadata(settings.getSmbFragments().getAdditionalProperties());
        }
        if (settings.getWebdavFragments() != null) {
            clearMetadata(settings.getWebdavFragments().getAdditionalProperties());
        }
    }

    private static void clearMetadata(Map<String, ? extends AFileTransfer> map) {
        if (SOSCollection.isEmpty(map)) {
            return;
        }
        map.values().forEach(e -> {
            e.setVersion(null);
            e.setTitle(null);
            e.setDocumentationName(null);
        });
    }
}
