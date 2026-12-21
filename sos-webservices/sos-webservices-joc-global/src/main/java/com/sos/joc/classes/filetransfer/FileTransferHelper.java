package com.sos.joc.classes.filetransfer;

import java.util.Arrays;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sos.commons.hibernate.exception.SOSHibernateException;
import com.sos.inventory.model.filetransfer.FileTransferProfile;
import com.sos.inventory.model.filetransfer.profile.Source;
import com.sos.inventory.model.filetransfer.profile.Target;
import com.sos.inventory.model.filetransfer.profile.fragments.Fragment;
import com.sos.joc.Globals;
import com.sos.joc.model.inventory.common.ConfigurationType;

public class FileTransferHelper {

    private static final String FRAGMENT_LABEL_CREDENTIAL_STORE = "Credential Store Fragment";
    private static final String FRAGMENT_LABEL_DECRYPTION = "Decryption Fragment";
    private static final String FRAGMENT_LABEL_FRAGMENT_MAIL = "Mail Fragment";
    private static final String FRAGMENT_LABEL_HTTP_PROXY = "HTTP Proxy Fragment";
    private static final String FRAGMENT_LABEL_SOCKS_PROXY = "SOCKS Proxy Fragment";
    private static final String FRAGMENT_LABEL_AZURE_BLOB_STORAGE = "Azure Blob Storage Fragment";
    private static final String FRAGMENT_LABEL_FTP = "FTP Fragment";
    private static final String FRAGMENT_LABEL_HTTP = "HTTP Fragment";
    private static final String FRAGMENT_LABEL_JUMP = "Jump Fragment";
    private static final String FRAGMENT_LABEL_SFTP = "SFTP Fragment";
    private static final String FRAGMENT_LABEL_SMB = "SMB Fragment";
    private static final String FRAGMENT_LABEL_WEBDAV = "WebDAV Fragment";

    private static final String PROPERY_NAME_ALTERNATIVE_PROFILE = "alternativeProfileName";
    private static final String PROPERY_NAME_ALTERNATIVE_FRAGMENTS = "alternativeFragmentNames";

    public static final List<ConfigurationType> DEPLOYABLE_OBJECTS = Arrays.asList(ConfigurationType.FT_PROFILE);

    public static final List<ConfigurationType> RELEASABLE_OBJECTS = Arrays
        .asList(
            ConfigurationType.FT_FRAGMENT_CREDENTIAL_STORE,
            ConfigurationType.FT_FRAGMENT_DECRYPTION,
            ConfigurationType.FT_FRAGMENT_MAIL,
            ConfigurationType.FT_FRAGMENT_HTTP_PROXY,
            ConfigurationType.FT_FRAGMENT_SOCKS_PROXY,
            ConfigurationType.FT_FRAGMENT_AZURE_BLOB_STORAGE,
            ConfigurationType.FT_FRAGMENT_FTP,
            ConfigurationType.FT_FRAGMENT_HTTP,
            ConfigurationType.FT_FRAGMENT_JUMP,
            ConfigurationType.FT_FRAGMENT_SFTP,
            ConfigurationType.FT_FRAGMENT_SMB,
            ConfigurationType.FT_FRAGMENT_WEBDAV);

    public static final List<Integer> REFERENCING_OBJECTS = Arrays
        .asList(
            ConfigurationType.FT_PROFILE.intValue(),
            ConfigurationType.FT_FRAGMENT_AZURE_BLOB_STORAGE.intValue(),
            ConfigurationType.FT_FRAGMENT_FTP.intValue(),
            ConfigurationType.FT_FRAGMENT_HTTP.intValue(),
            ConfigurationType.FT_FRAGMENT_JUMP.intValue(),
            ConfigurationType.FT_FRAGMENT_SFTP.intValue(),
            ConfigurationType.FT_FRAGMENT_SMB.intValue(),
            ConfigurationType.FT_FRAGMENT_WEBDAV.intValue());

    public static FileTransferProfile toFileTransferProfile(String json) throws JsonProcessingException {
        // return Globals.objectMapper.readValue(extractJson(json), FileTransferProfile.class);
        return Globals.objectMapper.readValue(json, FileTransferProfile.class);
    }

    public static String getFragmentLabel(ConfigurationType fileTransferType) {
        return getFragmentLabel("", fileTransferType);
    }

    public static String getFragmentLabel(String prefix, ConfigurationType fileTransferType) {
        switch (fileTransferType) {
        case FT_FRAGMENT_CREDENTIAL_STORE:
            return prefix + FRAGMENT_LABEL_CREDENTIAL_STORE;
        case FT_FRAGMENT_DECRYPTION:
            return prefix + FRAGMENT_LABEL_DECRYPTION;
        case FT_FRAGMENT_MAIL:
            return prefix + FRAGMENT_LABEL_FRAGMENT_MAIL;
        case FT_FRAGMENT_HTTP_PROXY:
            return prefix + FRAGMENT_LABEL_HTTP_PROXY;
        case FT_FRAGMENT_SOCKS_PROXY:
            return prefix + FRAGMENT_LABEL_SOCKS_PROXY;
        case FT_FRAGMENT_AZURE_BLOB_STORAGE:
            return prefix + FRAGMENT_LABEL_AZURE_BLOB_STORAGE;
        case FT_FRAGMENT_FTP:
            return prefix + FRAGMENT_LABEL_FTP;
        case FT_FRAGMENT_HTTP:
            return prefix + FRAGMENT_LABEL_HTTP;
        case FT_FRAGMENT_JUMP:
            return prefix + FRAGMENT_LABEL_JUMP;
        case FT_FRAGMENT_SFTP:
            return prefix + FRAGMENT_LABEL_SFTP;
        case FT_FRAGMENT_SMB:
            return prefix + FRAGMENT_LABEL_SMB;
        case FT_FRAGMENT_WEBDAV:
            return prefix + FRAGMENT_LABEL_WEBDAV;
        default:
            return null;
        }
    }

    public static String getPropertyNameAlternative(ConfigurationType fileTransferType) throws SOSHibernateException {
        switch (fileTransferType) {
        case FT_PROFILE:
            return PROPERY_NAME_ALTERNATIVE_PROFILE;
        case FT_FRAGMENT_SFTP:
        case FT_FRAGMENT_JUMP:
        case FT_FRAGMENT_SMB:
        case FT_FRAGMENT_FTP:
        case FT_FRAGMENT_HTTP:
        case FT_FRAGMENT_WEBDAV:
        case FT_FRAGMENT_AZURE_BLOB_STORAGE:
            return PROPERY_NAME_ALTERNATIVE_FRAGMENTS;
        default:
            return null;
        }
    }

    // SOURCE - protocol fragments
    public static boolean isSourceFragmentLocal(Source source) {
        return source != null && isLocal(source.getFragment());
    }

    public static boolean isSourceFragmentAzureBlobStorage(Source source) {
        return source != null && isAzureBlobStorage(source.getFragment());
    }

    public static boolean isSourceFragmentFtp(Source source) {
        return source != null && isFtp(source.getFragment());
    }

    public static boolean isSourceFragmentHttp(Source source) {
        return source != null && isHttp(source.getFragment());
    }

    public static boolean isSourceFragmentSftp(Source source) {
        return source != null && isSftp(source.getFragment());
    }

    public static boolean isSourceFragmentSmb(Source source) {
        return source != null && isSmb(source.getFragment());
    }

    public static boolean isSourceFragmentWebdav(Source source) {
        return source != null && isWebdav(source.getFragment());
    }

    // Target - protocol fragments
    public static boolean isTargetFragmentNullOrLocal(Target target) {
        return target == null || isLocal(target.getFragment());
    }

    public static boolean isTargetFragmentAzureBlobStorage(Target target) {
        return target != null && isAzureBlobStorage(target.getFragment());
    }

    public static boolean isTargetFragmentFtp(Target target) {
        return target != null && isFtp(target.getFragment());
    }

    public static boolean isTargetFragmentHttp(Target target) {
        return target != null && isHttp(target.getFragment());
    }

    public static boolean isTargetFragmentSftp(Target target) {
        return target != null && isSftp(target.getFragment());
    }

    public static boolean isTargetFragmentSmb(Target target) {
        return target != null && isSmb(target.getFragment());
    }

    public static boolean isTargetFragmentWebdav(Target target) {
        return target != null && isWebdav(target.getFragment());
    }

    // common methods
    public static boolean isLocal(Fragment f) {
        return f != null && f.getLocal() != null;
    }

    public static boolean isAzureBlobStorage(Fragment f) {
        return f != null && f.getAzureBlobStorage() != null;
    }

    public static boolean isFtp(Fragment f) {
        return f != null && f.getFtp() != null;
    }

    public static boolean isHttp(Fragment f) {
        return f != null && f.getHttp() != null;
    }

    public static boolean isSftp(Fragment f) {
        return f != null && f.getSftp() != null;
    }

    public static boolean isSmb(Fragment f) {
        return f != null && f.getSmb() != null;
    }

    public static boolean isWebdav(Fragment f) {
        return f != null && f.getWebdav() != null;
    }

    /** Returns the protocol fragment types that can reference a jump fragment.<br />
    *
     * @return list of configuration types that may reference a jump fragment */
    public static List<Integer> getFragmentsUsingJump() {
        return Arrays
            .asList(
                ConfigurationType.FT_FRAGMENT_AZURE_BLOB_STORAGE.intValue(),
                ConfigurationType.FT_FRAGMENT_FTP.intValue(),
                ConfigurationType.FT_FRAGMENT_SFTP.intValue(),
                ConfigurationType.FT_FRAGMENT_HTTP.intValue(),
                ConfigurationType.FT_FRAGMENT_WEBDAV.intValue());
    }

    /** Returns the fragment types that can reference a credential store fragment.<br />
     *
     * @return list of configuration types that may reference a credential store fragment */
    public static List<Integer> getFragmentsUsingCredentialStore() {
        return Arrays
            .asList(
                ConfigurationType.FT_FRAGMENT_JUMP.intValue(),
                ConfigurationType.FT_FRAGMENT_AZURE_BLOB_STORAGE.intValue(),
                ConfigurationType.FT_FRAGMENT_FTP.intValue(),
                ConfigurationType.FT_FRAGMENT_SFTP.intValue(),
                ConfigurationType.FT_FRAGMENT_SMB.intValue(),
                ConfigurationType.FT_FRAGMENT_HTTP.intValue(),
                ConfigurationType.FT_FRAGMENT_WEBDAV.intValue());
    }

    /** Returns the fragment types that can reference a decryption fragment.<br />
     *
     * @return list of configuration types that may reference a decryption fragment */
    public static List<Integer> getFragmentsUsingDecryption() {
        return getFragmentsUsingCredentialStore();
    }

    /** Returns the fragment types that can reference a HTTP proxy fragment.<br />
     *
     * @return list of configuration types that may reference a HTTP proxy fragment */
    public static List<Integer> getFragmentsUsingHttpProxy() {
        return Arrays
            .asList(
                ConfigurationType.FT_FRAGMENT_JUMP.intValue(),
                ConfigurationType.FT_FRAGMENT_AZURE_BLOB_STORAGE.intValue(),
                ConfigurationType.FT_FRAGMENT_FTP.intValue(),
                ConfigurationType.FT_FRAGMENT_SFTP.intValue(),
                ConfigurationType.FT_FRAGMENT_HTTP.intValue(),
                ConfigurationType.FT_FRAGMENT_WEBDAV.intValue());
    }

    /** Returns the fragment types that can reference a SOCKS proxy fragment.<br />
     *
     * @return list of configuration types that may reference a SOCKS proxy fragment */
    public static List<Integer> getFragmentsUsingSocksProxy() {
        return Arrays
            .asList(
                ConfigurationType.FT_FRAGMENT_JUMP.intValue(),
                ConfigurationType.FT_FRAGMENT_FTP.intValue(),
                ConfigurationType.FT_FRAGMENT_SFTP.intValue());
    }

    // String variableValue = "toFile( '{....}', '*.json' )";
    @SuppressWarnings("unused")
    private static String extractJson(String variableValue) {
        if (!variableValue.contains("toFile(")) {
            return variableValue;
        }
        int start = variableValue.indexOf('{'); // first {
        int quoteEnd = variableValue.lastIndexOf('\''); // last '
        int end = variableValue.lastIndexOf('}', quoteEnd); // last } before '
        if (start == -1 || end == -1 || end <= start) {
            return null;
        }
        String json = variableValue.substring(start, end + 1);
        return json.replace("\\r\\n", "\r\n").replace("\\\"", "\"").trim();
    }

}
