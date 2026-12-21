package com.sos.joc.classes.inventory.validators;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.sos.commons.hibernate.exception.SOSHibernateException;
import com.sos.commons.util.SOSCollection;
import com.sos.commons.util.SOSPathUtils;
import com.sos.commons.util.SOSString;
import com.sos.inventory.model.filetransfer.FileTransferProfile;
import com.sos.inventory.model.filetransfer.fragments.protocol.AProtocolFragment;
import com.sos.inventory.model.filetransfer.fragments.protocol.AzureBlobStorageFragment;
import com.sos.inventory.model.filetransfer.fragments.protocol.FtpFragment;
import com.sos.inventory.model.filetransfer.fragments.protocol.HttpFragment;
import com.sos.inventory.model.filetransfer.fragments.protocol.JumpFragment;
import com.sos.inventory.model.filetransfer.fragments.protocol.SftpFragment;
import com.sos.inventory.model.filetransfer.fragments.protocol.SmbFragment;
import com.sos.inventory.model.filetransfer.fragments.protocol.WebdavFragment;
import com.sos.inventory.model.filetransfer.profile.Profile;
import com.sos.inventory.model.filetransfer.profile.fragments.Fragment;
import com.sos.joc.classes.filetransfer.FileTransferHelper;
import com.sos.joc.db.inventory.DBItemInventoryConfiguration;
import com.sos.joc.db.inventory.InventoryDBLayer;
import com.sos.joc.exceptions.JocConfigurationException;
import com.sos.joc.model.common.IConfigurationObject;
import com.sos.joc.model.inventory.common.ConfigurationType;

public class FileTransferValidator {

    /** Currently nothing to do, validated by the schema. May be extended later.
     * 
     * @param configPath
     * @param config
     * @throws Exception */
    public static void validateCredentialStoreFragment(String configPath, IConfigurationObject config) throws Exception {

    }

    /** Currently nothing to do, validated by the schema. May be extended later.
     * 
     * @param configPath
     * @param config
     * @throws Exception */
    public static void validateDecryptionFragment(String configPath, IConfigurationObject config) throws Exception {

    }

    /** Currently nothing to do, validated by the schema. May be extended later.
     * 
     * @param configPath
     * @param config
     * @throws Exception */
    public static void validateMailFragment(String configPath, IConfigurationObject config) throws Exception {

    }

    /** Currently nothing to do, validated by the schema. May be extended later.
     * 
     * @param configPath
     * @param config
     * @throws Exception */
    public static void validateHttpProxyFragment(String configPath, IConfigurationObject config) throws Exception {

    }

    /** Currently nothing to do, validated by the schema. May be extended later.
     * 
     * @param configPath
     * @param config
     * @throws Exception */
    public static void validateSocksProxyFragment(String configPath, IConfigurationObject config) throws Exception {

    }

    public static void validateAzureBlobStorageFragment(String configPath, IConfigurationObject config, InventoryDBLayer dbLayer) throws Exception {
        AzureBlobStorageFragment f = (AzureBlobStorageFragment) config;

        checkCommonProtocolFragmentNames(dbLayer, ConfigurationType.FT_FRAGMENT_AZURE_BLOB_STORAGE, configPath, f);
        checkName(dbLayer, ConfigurationType.FT_FRAGMENT_JUMP, f.getJumpFragmentName());
        checkName(dbLayer, ConfigurationType.FT_FRAGMENT_HTTP_PROXY, f.getHttpProxyFragmentName());
    }

    public static void validateFtpFragment(String configPath, IConfigurationObject config, InventoryDBLayer dbLayer) throws Exception {
        FtpFragment f = (FtpFragment) config;

        checkCommonProtocolFragmentNames(dbLayer, ConfigurationType.FT_FRAGMENT_FTP, configPath, f);
        checkName(dbLayer, ConfigurationType.FT_FRAGMENT_JUMP, f.getJumpFragmentName());
        checkName(dbLayer, ConfigurationType.FT_FRAGMENT_HTTP_PROXY, f.getHttpProxyFragmentName());
        checkName(dbLayer, ConfigurationType.FT_FRAGMENT_SOCKS_PROXY, f.getSocksProxyFragmentName());
    }

    public static void validateHttpFragment(String configPath, IConfigurationObject config, InventoryDBLayer dbLayer) throws Exception {
        HttpFragment f = (HttpFragment) config;

        checkCommonProtocolFragmentNames(dbLayer, ConfigurationType.FT_FRAGMENT_HTTP, configPath, f);
        checkName(dbLayer, ConfigurationType.FT_FRAGMENT_JUMP, f.getJumpFragmentName());
        checkName(dbLayer, ConfigurationType.FT_FRAGMENT_HTTP_PROXY, f.getHttpProxyFragmentName());
    }

    public static void validateJumpFragment(String configPath, IConfigurationObject config, InventoryDBLayer dbLayer) throws Exception {
        JumpFragment f = (JumpFragment) config;

        // JumpFragment alternative names - SFTP fragment names
        checkCommonProtocolFragmentNames(dbLayer, ConfigurationType.FT_FRAGMENT_SFTP, configPath, f);
        checkName(dbLayer, ConfigurationType.FT_FRAGMENT_HTTP_PROXY, f.getHttpProxyFragmentName());
        checkName(dbLayer, ConfigurationType.FT_FRAGMENT_SOCKS_PROXY, f.getSocksProxyFragmentName());
    }

    public static void validateSftpFragment(String configPath, IConfigurationObject config, InventoryDBLayer dbLayer) throws Exception {
        SftpFragment f = (SftpFragment) config;

        checkCommonProtocolFragmentNames(dbLayer, ConfigurationType.FT_FRAGMENT_SFTP, configPath, f);
        checkName(dbLayer, ConfigurationType.FT_FRAGMENT_JUMP, f.getJumpFragmentName());
        checkName(dbLayer, ConfigurationType.FT_FRAGMENT_HTTP_PROXY, f.getHttpProxyFragmentName());
        checkName(dbLayer, ConfigurationType.FT_FRAGMENT_SOCKS_PROXY, f.getSocksProxyFragmentName());
    }

    public static void validateSmbFragment(String configPath, IConfigurationObject config, InventoryDBLayer dbLayer) throws Exception {
        SmbFragment f = (SmbFragment) config;

        checkCommonProtocolFragmentNames(dbLayer, ConfigurationType.FT_FRAGMENT_SMB, configPath, f);
    }

    public static void validateWebdavFragment(String configPath, IConfigurationObject config, InventoryDBLayer dbLayer) throws Exception {
        WebdavFragment f = (WebdavFragment) config;

        checkCommonProtocolFragmentNames(dbLayer, ConfigurationType.FT_FRAGMENT_WEBDAV, configPath, f);
        checkName(dbLayer, ConfigurationType.FT_FRAGMENT_JUMP, f.getJumpFragmentName());
        checkName(dbLayer, ConfigurationType.FT_FRAGMENT_HTTP_PROXY, f.getHttpProxyFragmentName());
    }

    public static void validateJobResource(String configPath, IConfigurationObject config, InventoryDBLayer dbLayer)
            throws JocConfigurationException {

        FileTransferProfile ftP = (FileTransferProfile) config;
        Profile p = ftP.getProfile();
        if (p == null) {
            return;
        }

        // 1) Alternative profile name
        checkAlternativeNames(dbLayer, ConfigurationType.FT_PROFILE, configPath, Collections.singletonList(p.getAlternativeProfileName()), null);

        // 2) Source
        if (p.getSource() == null) {  // Redundant to schema validation, but kept as a safety net.
            throw new JocConfigurationException("Missing source");
        }
        checkProfileFragment(dbLayer, "source", p.getSource().getFragment());

        // 3) Target
        if (p.getTarget() != null) {
            checkProfileFragment(dbLayer, "target", p.getTarget().getFragment());
        }

        // 4) Notification triggers
        if (p.getNotificationTriggers() != null) {
            if (p.getNotificationTriggers().getOnError() != null) {
                checkName(dbLayer, ConfigurationType.FT_FRAGMENT_MAIL, p.getNotificationTriggers().getOnError().getMailFragmentName());
            }
            if (p.getNotificationTriggers().getOnSuccess() != null) {
                checkName(dbLayer, ConfigurationType.FT_FRAGMENT_MAIL, p.getNotificationTriggers().getOnSuccess().getMailFragmentName());
            }
            if (p.getNotificationTriggers().getOnEmptyFiles() != null) {
                checkName(dbLayer, ConfigurationType.FT_FRAGMENT_MAIL, p.getNotificationTriggers().getOnEmptyFiles().getMailFragmentName());
            }
        }
    }

    private static void checkProfileFragment(InventoryDBLayer dbLayer, String sourceOrTarget, Fragment f) throws JocConfigurationException {
        if (FileTransferHelper.isLocal(f)) {

        }
        // Referenced protocol fragments
        else if (FileTransferHelper.isSftp(f)) {
            checkName(dbLayer, ConfigurationType.FT_FRAGMENT_SFTP, sourceOrTarget, f.getSftp().getName());
        } else if (FileTransferHelper.isSmb(f)) {
            checkName(dbLayer, ConfigurationType.FT_FRAGMENT_SMB, sourceOrTarget, f.getSmb().getName());
        } else if (FileTransferHelper.isFtp(f)) {
            checkName(dbLayer, ConfigurationType.FT_FRAGMENT_FTP, sourceOrTarget, f.getFtp().getName());
        } else if (FileTransferHelper.isWebdav(f)) {
            checkName(dbLayer, ConfigurationType.FT_FRAGMENT_WEBDAV, sourceOrTarget, f.getWebdav().getName());
        } else if (FileTransferHelper.isHttp(f)) {
            checkName(dbLayer, ConfigurationType.FT_FRAGMENT_HTTP, sourceOrTarget, f.getHttp().getName());
        } else if (FileTransferHelper.isAzureBlobStorage(f)) {
            checkName(dbLayer, ConfigurationType.FT_FRAGMENT_AZURE_BLOB_STORAGE, sourceOrTarget, f.getAzureBlobStorage().getName());
        } else {
            throw new JocConfigurationException("Not supported " + sourceOrTarget + ".fragment: " + SOSString.toString(f));
        }
    }

    private static void checkCommonProtocolFragmentNames(InventoryDBLayer dbLayer, ConfigurationType alternativeNameType, String configPath,
            AProtocolFragment f) throws JocConfigurationException {
        checkName(dbLayer, ConfigurationType.FT_FRAGMENT_CREDENTIAL_STORE, f.getCredentialStoreFragmentName());
        checkName(dbLayer, ConfigurationType.FT_FRAGMENT_DECRYPTION, f.getDecryptionFragmentName());

        checkAlternativeNames(dbLayer, alternativeNameType, configPath, f.getAlternativeFragmentNames(), f);
    }

    private static void checkAlternativeNames(InventoryDBLayer dbLayer, ConfigurationType type, String configPath, List<String> alternativeNames,
            AProtocolFragment f) throws JocConfigurationException {
        if (SOSCollection.isEmpty(alternativeNames)) {
            return;
        }

        // Empty or variable reference: skip lookup.
        List<String> filtered = alternativeNames.stream().filter(a -> !SOSString.isEmpty(a) && !a.startsWith("${")).toList();
        if (SOSCollection.isEmpty(filtered)) {
            return;
        }

        boolean checkName = true;
        if (f != null && f instanceof JumpFragment) {
            checkName = false; // for jump fragments, alternative names are SFTP fragment names
        }

        if (checkName && !SOSString.isEmpty(configPath)) {
            String currentName = SOSPathUtils.getName(configPath);
            String equalName = filtered.stream().filter(a -> a.equalsIgnoreCase(currentName)).findFirst().orElse(null);

            if (equalName != null) {
                String err = "The current configuration name and the alternative name are identical: " + equalName;
                if (!equalName.equals(currentName)) {
                    err = "The current configuration name (" + currentName + ") and the alternative name (" + equalName
                            + ") are identical except for case";
                }
                throw new JocConfigurationException(err);
            }
        }

        List<DBItemInventoryConfiguration> r;
        try {
            if (filtered.size() == 1) {
                r = dbLayer.getConfigurationByName(filtered.get(0), type.intValue());
            } else {
                r = dbLayer.getConfigurationByNames(filtered, type.intValue());
            }
        } catch (SOSHibernateException e) {
            throw new JocConfigurationException(e.toString());
        }
        Set<String> found = r.stream().map(c -> c.getName().toLowerCase()).collect(Collectors.toSet());
        List<String> missing = filtered.stream().filter(n -> !found.contains(n.toLowerCase())).toList();

        if (!SOSCollection.isEmpty(missing)) {
            throw new JocConfigurationException("The following assigned alternative name(s) were not found: " + String.join(", ", missing));
        }
    }

    private static void checkName(InventoryDBLayer dbLayer, ConfigurationType type, String name) throws JocConfigurationException {
        checkName(dbLayer, type, "", name);
    }

    private static void checkName(InventoryDBLayer dbLayer, ConfigurationType type, String propertyPrefix, String name)
            throws JocConfigurationException {
        if (SOSString.isEmpty(name) || name.startsWith("${")) {
            // Empty or variable reference: skip lookup.
            return;
        }

        if (SOSCollection.isEmpty(dbLayer.getConfigurationByName(name, type.intValue()))) {
            throw new JocConfigurationException("The assigned " + FileTransferHelper.getFragmentLabel(propertyPrefix, type)
                    + " name  does not exist: " + name);
        }
    }
}
