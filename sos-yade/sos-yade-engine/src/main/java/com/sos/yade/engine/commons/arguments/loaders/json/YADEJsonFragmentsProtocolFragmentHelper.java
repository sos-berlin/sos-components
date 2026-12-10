package com.sos.yade.engine.commons.arguments.loaders.json;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.sos.commons.exception.SOSMissingDataException;
import com.sos.commons.httpclient.azure.commons.auth.blob.AzureBlobStorageClientAuthMethod;
import com.sos.commons.util.SOSCollection;
import com.sos.commons.util.SOSString;
import com.sos.commons.util.arguments.base.SOSArgument;
import com.sos.commons.util.keystore.KeyStoreType;
import com.sos.commons.util.loggers.base.ISOSLogger;
import com.sos.commons.util.proxy.ProxyConfigArguments;
import com.sos.commons.util.ssl.SslArguments;
import com.sos.commons.vfs.azure.commons.AzureBlobStorageProviderArguments;
import com.sos.commons.vfs.commons.AProviderArguments;
import com.sos.commons.vfs.ftp.commons.FTPProviderArguments;
import com.sos.commons.vfs.ftp.commons.FTPProviderArguments.TransferMode;
import com.sos.commons.vfs.ftp.commons.FTPSProviderArguments;
import com.sos.commons.vfs.ftp.commons.FTPSSecurityMode;
import com.sos.commons.vfs.http.commons.HTTPProviderArguments;
import com.sos.commons.vfs.http.commons.HTTPSProviderArguments;
import com.sos.commons.vfs.smb.commons.SMBAuthMethod;
import com.sos.commons.vfs.smb.commons.SMBProviderArguments;
import com.sos.commons.vfs.ssh.commons.SSHAuthMethod;
import com.sos.commons.vfs.ssh.commons.SSHProviderArguments;
import com.sos.commons.vfs.webdav.commons.WebDAVProviderArguments;
import com.sos.commons.vfs.webdav.commons.WebDAVSProviderArguments;
import com.sos.inventory.model.filetransfer.common.HttpHeaders;
import com.sos.inventory.model.filetransfer.fragments.protocol.AProtocolFragment;
import com.sos.inventory.model.filetransfer.fragments.protocol.AzureBlobStorageFragment;
import com.sos.inventory.model.filetransfer.fragments.protocol.FtpFragment;
import com.sos.inventory.model.filetransfer.fragments.protocol.HttpFragment;
import com.sos.inventory.model.filetransfer.fragments.protocol.SftpFragment;
import com.sos.inventory.model.filetransfer.fragments.protocol.SmbFragment;
import com.sos.inventory.model.filetransfer.fragments.protocol.WebdavFragment;
import com.sos.inventory.model.filetransfer.fragments.protocol.azure.AzureBSAuthSasToken;
import com.sos.inventory.model.filetransfer.fragments.protocol.azure.AzureBSAuthSharedKey;
import com.sos.inventory.model.filetransfer.fragments.protocol.azure.AzureBSAuthentication;
import com.sos.inventory.model.filetransfer.fragments.protocol.common.BasicAuthentication;
import com.sos.inventory.model.filetransfer.fragments.protocol.common.BasicConnection;
import com.sos.inventory.model.filetransfer.fragments.protocol.common.UrlConnection;
import com.sos.inventory.model.filetransfer.fragments.protocol.common.ssl.KeyStore;
import com.sos.inventory.model.filetransfer.fragments.protocol.common.ssl.Ssl;
import com.sos.inventory.model.filetransfer.fragments.protocol.common.ssl.Trusted;
import com.sos.inventory.model.filetransfer.fragments.protocol.common.ssl.Untrusted;
import com.sos.inventory.model.filetransfer.fragments.protocol.ftp.FtpKeepAlive;
import com.sos.inventory.model.filetransfer.fragments.protocol.sftp.SftpAuthPassword;
import com.sos.inventory.model.filetransfer.fragments.protocol.sftp.SftpAuthPublicKey;
import com.sos.inventory.model.filetransfer.fragments.protocol.sftp.SftpAuthentication;
import com.sos.inventory.model.filetransfer.fragments.protocol.sftp.SftpKeepAlive;
import com.sos.inventory.model.filetransfer.fragments.protocol.smb.SmbAuthGuest;
import com.sos.inventory.model.filetransfer.fragments.protocol.smb.SmbAuthKerberos;
import com.sos.inventory.model.filetransfer.fragments.protocol.smb.SmbAuthNtlm;
import com.sos.inventory.model.filetransfer.fragments.protocol.smb.SmbAuthSpnego;
import com.sos.inventory.model.filetransfer.fragments.protocol.smb.SmbAuthentication;
import com.sos.inventory.model.filetransfer.fragments.protocol.smb.SmbConnection;
import com.sos.inventory.model.filetransfer.fragments.proxy.AProxyFragment;
import com.sos.inventory.model.filetransfer.fragments.proxy.HttpProxyFragment;
import com.sos.inventory.model.filetransfer.fragments.proxy.SocksProxyFragment;
import com.sos.inventory.model.filetransfer.settings.Settings;
import com.sos.yade.engine.commons.helpers.YADEArgumentsHelper;

public class YADEJsonFragmentsProtocolFragmentHelper {

    // Source/Target?
    private static Set<String> VISITED_ALTERNATIVES = new HashSet<>();

    protected static AzureBlobStorageProviderArguments parseAzureBlobStorage(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Settings settings,
            String name, boolean isSource) throws Exception {
        if (settings.getAzureBlobStorageFragments() == null || settings.getAzureBlobStorageFragments().getAdditionalProperties() == null) {
            throw new SOSMissingDataException("[Azure Blob Storage fragments are not configured] Referenced azureBlobStorage.name=" + name
                    + " not found");
        }
        AzureBlobStorageFragment fragment = settings.getAzureBlobStorageFragments().getAdditionalProperties().get(name);
        if (fragment == null) {
            throw new SOSMissingDataException("Referenced azureBlobStorage.name=" + name + " not found");
        }

        AzureBlobStorageProviderArguments args = new AzureBlobStorageProviderArguments();
        args.applyDefaultIfNullQuietly();
        args.getAuthMethod().setValue(AzureBlobStorageClientAuthMethod.PUBLIC);
        setFragmentKey(args, fragment, name, VISITED_ALTERNATIVES);
        handleJumpHostProtocolFragments(logger, argsLoader, fragment, args);

        YADEJsonFragmentsCredentialStoreFragmentHelper.parse(logger, argsLoader, args, settings, fragment.getCredentialStoreFragmentName(), isSource);
        YADEJsonFragmentsDecryptionFragmentHelper.parse(logger, argsLoader, args, settings, fragment.getDecryptionFragmentName(), isSource);
        YADEJsonFragmentsProtocolFragmentJumpHelper.parse(logger, argsLoader, settings, fragment.getJumpFragmentName(), isSource);
        parseProxy(logger, argsLoader, args, settings, fragment.getHttpProxyFragmentName(), null);

        parseAzureBlobStorageConnection(logger, argsLoader, args, fragment.getConnection());
        parseAzureBlobStorageAuthentication(logger, argsLoader, args, fragment.getAuthentication());
        parseSSL(logger, argsLoader, args.getSsl(), fragment.getSsl());
        parseHTTPHeaders(logger, argsLoader, args.getHttpHeaders(), fragment.getHttpHeaders());

        parseAlternativeFragments(logger, argsLoader, args, settings, fragment, isSource, false, VISITED_ALTERNATIVES);

        return args;
    }

    protected static FTPProviderArguments parseFTP(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Settings settings, String name,
            boolean isSource) throws Exception {
        if (settings.getFtpFragments() == null || settings.getFtpFragments().getAdditionalProperties() == null) {
            throw new SOSMissingDataException("[FTP fragments are not configured] Referenced ftp.name=" + name + " not found");
        }
        FtpFragment fragment = settings.getFtpFragments().getAdditionalProperties().get(name);
        if (fragment == null) {
            throw new SOSMissingDataException("Referenced ftp.name=" + name + " not found");
        }

        FTPProviderArguments args = fragment.getFtp() != null ? new FTPProviderArguments() : new FTPSProviderArguments();
        args.applyDefaultIfNullQuietly();
        setFragmentKey(args, fragment, name, VISITED_ALTERNATIVES);
        handleJumpHostProtocolFragments(logger, argsLoader, fragment, args);

        YADEJsonFragmentsCredentialStoreFragmentHelper.parse(logger, argsLoader, args, settings, fragment.getCredentialStoreFragmentName(), isSource);
        YADEJsonFragmentsDecryptionFragmentHelper.parse(logger, argsLoader, args, settings, fragment.getDecryptionFragmentName(), isSource);
        YADEJsonFragmentsProtocolFragmentJumpHelper.parse(logger, argsLoader, settings, fragment.getJumpFragmentName(), isSource);
        parseProxy(logger, argsLoader, args, settings, fragment.getHttpProxyFragmentName(), fragment.getSocksProxyFragmentName());

        parseBasicConnection(logger, argsLoader, args, fragment.getConnection());
        parseBasicAuthentication(logger, argsLoader, args, fragment.getAuthentication());
        parseFTPKeepAlive(logger, argsLoader, args, fragment.getKeepAlive());

        if (!SOSString.isEmpty(fragment.getTransferMode())) {
            TransferMode transferMode = TransferMode.fromString(argsLoader.getValue(fragment.getTransferMode()));
            if (transferMode != null) {
                args.getTransferMode().setValue(transferMode);
            }
        }

        if (fragment.getFtp() != null) {
            argsLoader.setBooleanArgumentValue(args.getPassiveMode(), fragment.getFtp().getPassiveMode());
        } else if (fragment.getFtps() != null) {
            FTPSSecurityMode securityMode = FTPSSecurityMode.fromString(argsLoader.getValue(fragment.getFtps().getSecurityMode()));
            if (securityMode != null) {
                ((FTPSProviderArguments) args).getSecurityMode().setValue(securityMode);
            }

            parseSSL(logger, argsLoader, ((FTPSProviderArguments) args).getSsl(), fragment.getFtps().getSsl());
        }

        parseAlternativeFragments(logger, argsLoader, args, settings, fragment, isSource, false, VISITED_ALTERNATIVES);

        return args;
    }

    protected static HTTPProviderArguments parseHTTP(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Settings settings, String name,
            boolean isSource) throws Exception {
        if (settings.getHttpFragments() == null || settings.getHttpFragments().getAdditionalProperties() == null) {
            throw new SOSMissingDataException("[HTTP fragments are not configured] Referenced http.name=" + name + " not found");
        }
        HttpFragment fragment = settings.getHttpFragments().getAdditionalProperties().get(name);
        if (fragment == null) {
            throw new SOSMissingDataException("Referenced http.name=" + name + " not found");
        }
        UrlConnection conn = fragment.getConnection();
        if (conn == null || SOSString.isEmpty(conn.getUrl())) {
            throw new SOSMissingDataException("http.connection.url");
        }

        HTTPProviderArguments args = isHttps(argsLoader.getValue(conn.getUrl())) ? new HTTPSProviderArguments() : new HTTPProviderArguments();
        args.applyDefaultIfNullQuietly();
        setFragmentKey(args, fragment, name, VISITED_ALTERNATIVES);
        handleJumpHostProtocolFragments(logger, argsLoader, fragment, args);

        YADEJsonFragmentsCredentialStoreFragmentHelper.parse(logger, argsLoader, args, settings, fragment.getCredentialStoreFragmentName(), isSource);
        YADEJsonFragmentsDecryptionFragmentHelper.parse(logger, argsLoader, args, settings, fragment.getDecryptionFragmentName(), isSource);
        YADEJsonFragmentsProtocolFragmentJumpHelper.parse(logger, argsLoader, settings, fragment.getJumpFragmentName(), isSource);
        parseProxy(logger, argsLoader, args, settings, fragment.getHttpProxyFragmentName(), null);

        parseURLConnection(logger, argsLoader, args, conn);
        parseBasicAuthentication(logger, argsLoader, args, fragment.getAuthentication());
        parseHTTPHeaders(logger, argsLoader, args.getHttpHeaders(), fragment.getHttpHeaders());
        parseSSL(logger, argsLoader, args.getSsl(), fragment.getSsl());

        parseAlternativeFragments(logger, argsLoader, args, settings, fragment, isSource, false, VISITED_ALTERNATIVES);

        return args;
    }

    protected static SSHProviderArguments parseSFTP(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Settings settings, String name,
            boolean isSource) throws Exception {
        return parseSFTP(logger, argsLoader, settings, name, isSource, false, VISITED_ALTERNATIVES);
    }

    protected static SSHProviderArguments parseSFTP(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Settings settings, String name,
            boolean isSource, boolean isJump, Set<String> visitedAlternatives) throws Exception {

        if (settings.getSftpFragments() == null || settings.getSftpFragments().getAdditionalProperties() == null) {
            throw new SOSMissingDataException("[Sftp fragments are not configured] Referenced sftp.name=" + name + " not found");
        }
        SftpFragment fragment = settings.getSftpFragments().getAdditionalProperties().get(name);
        if (fragment == null) {
            throw new SOSMissingDataException("Referenced sftp.name=" + name + " not found");
        }

        SSHProviderArguments args = new SSHProviderArguments();
        args.applyDefaultIfNullQuietly();
        setFragmentKey(args, fragment, name, visitedAlternatives);
        handleJumpHostProtocolFragments(logger, argsLoader, fragment, args);

        YADEJsonFragmentsCredentialStoreFragmentHelper.parse(logger, argsLoader, args, settings, fragment.getCredentialStoreFragmentName(), isSource);
        YADEJsonFragmentsDecryptionFragmentHelper.parse(logger, argsLoader, args, settings, fragment.getDecryptionFragmentName(), isSource);
        YADEJsonFragmentsProtocolFragmentJumpHelper.parse(logger, argsLoader, settings, fragment.getJumpFragmentName(), isSource);
        parseProxy(logger, argsLoader, args, settings, fragment.getHttpProxyFragmentName(), fragment.getSocksProxyFragmentName());

        parseBasicConnection(logger, argsLoader, args, fragment.getConnection());
        parseSFTPSSHAuthentication(logger, argsLoader, args, fragment.getAuthentication());
        parseSFTPKeepAlive(logger, argsLoader, args, fragment.getKeepAlive());
        parseConfigurationFiles(logger, argsLoader, args, fragment.getConfigurationFile());

        argsLoader.setStringArgumentValue(args.getSocketTimeout(), fragment.getSocketTimeout());
        argsLoader.setBooleanArgumentValue(args.getStrictHostkeyChecking(), fragment.getStrictHostkeyChecking());
        argsLoader.setBooleanArgumentValue(args.getDisableAutoDetectShell(), fragment.getDisableAutoDetectShell());

        parseAlternativeFragments(logger, argsLoader, args, settings, fragment, isSource, isJump, visitedAlternatives);

        return args;
    }

    protected static SMBProviderArguments parseSMB(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Settings settings, String name,
            boolean isSource) throws Exception {
        if (settings.getSmbFragments() == null || settings.getSmbFragments().getAdditionalProperties() == null) {
            throw new SOSMissingDataException("[Smb fragments are not configured] Referenced smb.name=" + name + " not found");
        }
        SmbFragment fragment = settings.getSmbFragments().getAdditionalProperties().get(name);
        if (fragment == null) {
            throw new SOSMissingDataException("Referenced smb.name=" + name + " not found");
        }

        SMBProviderArguments args = new SMBProviderArguments();
        args.applyDefaultIfNullQuietly();
        setFragmentKey(args, fragment, name, VISITED_ALTERNATIVES);
        handleJumpHostProtocolFragments(logger, argsLoader, fragment, args);

        YADEJsonFragmentsCredentialStoreFragmentHelper.parse(logger, argsLoader, args, settings, fragment.getCredentialStoreFragmentName(), isSource);
        YADEJsonFragmentsDecryptionFragmentHelper.parse(logger, argsLoader, args, settings, fragment.getDecryptionFragmentName(), isSource);

        parseSMBConnection(logger, argsLoader, args, fragment.getConnection());
        parseSMBAuthentication(logger, argsLoader, args, fragment.getAuthentication());
        parseConfigurationFiles(logger, argsLoader, args, fragment.getConfigurationFile());

        parseAlternativeFragments(logger, argsLoader, args, settings, fragment, isSource, false, VISITED_ALTERNATIVES);

        return args;
    }

    protected static WebDAVProviderArguments parseWebDAV(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Settings settings, String name,
            boolean isSource) throws Exception {
        if (settings.getWebdavFragments() == null || settings.getWebdavFragments().getAdditionalProperties() == null) {
            throw new SOSMissingDataException("[WebDAV fragments are not configured] Referenced webdav.name=" + name + " not found");
        }
        WebdavFragment fragment = settings.getWebdavFragments().getAdditionalProperties().get(name);
        if (fragment == null) {
            throw new SOSMissingDataException("Referenced webdav.name=" + name + " not found");
        }
        UrlConnection conn = fragment.getConnection();
        if (conn == null || SOSString.isEmpty(conn.getUrl())) {
            throw new SOSMissingDataException("webdav.connection.url");
        }

        WebDAVProviderArguments args = isHttps(argsLoader.getValue(conn.getUrl())) ? new WebDAVSProviderArguments() : new WebDAVProviderArguments();
        args.applyDefaultIfNullQuietly();
        setFragmentKey(args, fragment, name, VISITED_ALTERNATIVES);
        handleJumpHostProtocolFragments(logger, argsLoader, fragment, args);

        YADEJsonFragmentsCredentialStoreFragmentHelper.parse(logger, argsLoader, args, settings, fragment.getCredentialStoreFragmentName(), isSource);
        YADEJsonFragmentsDecryptionFragmentHelper.parse(logger, argsLoader, args, settings, fragment.getDecryptionFragmentName(), isSource);
        YADEJsonFragmentsProtocolFragmentJumpHelper.parse(logger, argsLoader, settings, fragment.getJumpFragmentName(), isSource);
        parseProxy(logger, argsLoader, args, settings, fragment.getHttpProxyFragmentName(), null);

        parseURLConnection(logger, argsLoader, args, conn);
        parseBasicAuthentication(logger, argsLoader, args, fragment.getAuthentication());
        parseSSL(logger, argsLoader, args.getSsl(), fragment.getSsl());
        parseHTTPHeaders(logger, argsLoader, args.getHttpHeaders(), fragment.getHttpHeaders());

        parseAlternativeFragments(logger, argsLoader, args, settings, fragment, isSource, false, VISITED_ALTERNATIVES);

        return args;
    }

    protected static void parseHTTPHeaders(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, SOSArgument<List<String>> args, HttpHeaders headers)
            throws Exception {
        if (headers == null || SOSCollection.isEmpty(headers.getAdditionalProperties())) {
            return;
        }

        if (args.getValue() == null) {
            args.setValue(new ArrayList<>());
        }

        headers.getAdditionalProperties().entrySet().forEach(e -> {
            if (!SOSString.isEmpty(e.getKey())) {
                args.getValue().add(argsLoader.getValue(e.getKey().trim() + " " + e.getValue()));
            }
        });
    }

    protected static void parseBasicConnection(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, AProviderArguments args, BasicConnection conn)
            throws Exception {
        if (conn == null) {
            return;
        }

        argsLoader.setStringArgumentValue(args.getHost(), conn.getHostname());
        argsLoader.setIntegerArgumentValue(args.getPort(), conn.getPort());
        argsLoader.setStringArgumentValue(args.getConnectTimeout(), conn.getConnectTimeout());
    }

    protected static void parseConfigurationFiles(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, AProviderArguments args,
            String configurationFile) {

        argsLoader.setListStringArgumentValue(args.getConfigurationFiles(), configurationFile);
    }

    protected static void parseProxy(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, AProviderArguments args, Settings settings, String http,
            String socks) throws Exception {
        if (!SOSString.isEmpty(http)) {
            if (settings.getHttpProxyFragments() == null || settings.getHttpProxyFragments().getAdditionalProperties() == null) {
                throw new SOSMissingDataException("[HTTP proxy fragments are not configured] Referenced httpProxyFragmentName=" + http
                        + " not found");
            }
            HttpProxyFragment fragment = settings.getHttpProxyFragments().getAdditionalProperties().get(http);
            if (fragment == null) {
                throw new SOSMissingDataException("Referenced httpProxyFragmentName=" + http + " not found");
            }

            ProxyConfigArguments proxyArgs = new ProxyConfigArguments();
            proxyArgs.applyDefaultIfNullQuietly();

            proxyArgs.getType().setValue(java.net.Proxy.Type.HTTP);
            parseProxy(logger, argsLoader, proxyArgs, fragment);
            args.setProxy(proxyArgs);
        } else if (!SOSString.isEmpty(socks)) {
            if (settings.getSocksProxyFragments() == null || settings.getSocksProxyFragments().getAdditionalProperties() == null) {
                throw new SOSMissingDataException("[SOCKS proxy fragments are not configured] Referenced socksProxyFragmentName=" + socks
                        + " not found");
            }
            SocksProxyFragment fragment = settings.getSocksProxyFragments().getAdditionalProperties().get(socks);
            if (fragment == null) {
                throw new SOSMissingDataException("Referenced socksProxyFragmentName=" + socks + " not found");
            }

            ProxyConfigArguments proxyArgs = new ProxyConfigArguments();
            proxyArgs.applyDefaultIfNullQuietly();

            proxyArgs.getType().setValue(java.net.Proxy.Type.SOCKS);
            parseProxy(logger, argsLoader, proxyArgs, fragment);

            if (SOSString.isEmpty(fragment.getResolveHostname())) {// not configured
                argsLoader
                    .setBooleanArgumentValueFromEnv(proxyArgs.getSocksResolveHostname(), ProxyConfigArguments.ENV_VAR_PROXY_SOCKS_RESOLVE_HOSTNAME);
            } else {
                argsLoader.setBooleanArgumentValue(proxyArgs.getSocksResolveHostname(), fragment.getResolveHostname());
            }

            args.setProxy(proxyArgs);
        }
    }

    protected static void parseSFTPSSHAuthentication(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, SSHProviderArguments args,
            SftpAuthentication auth) {
        if (auth == null) {
            return;
        }

        argsLoader.setStringArgumentValue(args.getUser(), auth.getAccount());

        SSHAuthMethod authMethod = null;
        if (auth.getPassword() != null) {
            parseSFTPSSHAuthenticationMethodPassword(logger, argsLoader, args, auth.getPassword());
            authMethod = SSHAuthMethod.PASSWORD;
        } else if (auth.getPublicKey() != null) {
            parseSFTPSSHAuthenticationMethodPublickey(logger, argsLoader, args, auth.getPublicKey());
            authMethod = SSHAuthMethod.PUBLICKEY;
        }

        if (!SOSString.isEmpty(auth.getPreferredAuthentications())) {
            args.getPreferredAuthentications().setValue(SSHAuthMethod.fromString(argsLoader.getValue(auth.getPreferredAuthentications())));
        }
        if (!SOSString.isEmpty(auth.getRequiredAuthentications())) {
            args.getRequiredAuthentications().setValue(SSHAuthMethod.fromString(argsLoader.getValue(auth.getRequiredAuthentications())));
        }

        args.getAuthMethod().setValue(authMethod);
    }

    private static void parseAlternativeFragments(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, AProviderArguments args, Settings settings,
            AProtocolFragment fragment, boolean isSource, boolean isJump, Set<String> visitedAlternatives) throws Exception {
        if (SOSCollection.isEmpty(fragment.getAlternativeFragmentNames())) {
            return;
        }

        for (String alternativeName : fragment.getAlternativeFragmentNames()) {
            String key = getFragmentKey(fragment, alternativeName);
            if (args.keyEquals(key)) {
                if (logger.isDebugEnabled()) {
                    logger.debug("[parseAlternativeFragments][" + args.getKey().getValue() + "][skip " + key + "]same fragment/alternative");
                }
                continue;
            }
            if (!visitedAlternatives.add(key)) {
                if (logger.isDebugEnabled()) {
                    logger
                        .debug(
                            "[parseAlternativeFragments][" + args.getKey().getValue() + "][skip " + key + "][already visited]" + args
                                .getAlternativesAsString());
                }
                continue;
            }

            AProviderArguments alternative = null;
            if (fragment instanceof SftpFragment) {
                alternative = parseSFTP(logger, argsLoader, settings, alternativeName, isSource, isJump, visitedAlternatives);
            } else if (fragment instanceof SmbFragment) {
                alternative = parseSMB(logger, argsLoader, settings, alternativeName, isSource);
            } else if (fragment instanceof FtpFragment) {
                alternative = parseFTP(logger, argsLoader, settings, alternativeName, isSource);
            } else if (fragment instanceof WebdavFragment) {
                alternative = parseWebDAV(logger, argsLoader, settings, alternativeName, isSource);
            } else if (fragment instanceof HttpFragment) {
                alternative = parseHTTP(logger, argsLoader, settings, alternativeName, isSource);
            } else if (fragment instanceof AzureBlobStorageFragment) {
                alternative = parseAzureBlobStorage(logger, argsLoader, settings, alternativeName, isSource);
            }

            if (alternative != null) {
                alternative.getKey().setValue(key);
                args.mergeNestedAlternatives(alternative);

                if (logger.isDebugEnabled()) {
                    logger
                        .debug(
                            "[parseAlternativeFragments][" + args.getKey().getValue() + "][merge " + alternative.getKey().getValue() + "]" + args
                                .getAlternativesAsString());
                }
            }
        }
    }

    private static void parseBasicAuthentication(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, AProviderArguments args,
            BasicAuthentication auth) throws Exception {
        if (auth == null) {
            return;
        }

        argsLoader.setStringArgumentValue(args.getUser(), auth.getAccount());
        argsLoader.setStringArgumentValue(args.getPassword(), auth.getPassword());
    }

    private static void parseAzureBlobStorageConnection(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, AzureBlobStorageProviderArguments args,
            UrlConnection conn) throws Exception {
        if (conn == null) {
            return;
        }

        argsLoader.setStringArgumentValue(args.getHost(), conn.getUrl());
        args.getServiceEndpoint().setValue(args.getHost().getValue());

        argsLoader.setStringArgumentValue(args.getConnectTimeout(), conn.getConnectTimeout());
    }

    private static void parseAzureBlobStorageAuthentication(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader,
            AzureBlobStorageProviderArguments args, AzureBSAuthentication auth) throws Exception {
        if (auth == null) {
            return;
        }

        argsLoader.setStringArgumentValue(args.getUser(), auth.getAccountName());
        argsLoader.setStringArgumentValue(args.getContainerName(), auth.getContainerName());
        argsLoader.setStringArgumentValue(args.getApiVersion(), auth.getApiVersion());

        parseAzureSharedKey(logger, argsLoader, args, auth.getSharedKey());
        parseAzureSASToken(logger, argsLoader, args, auth.getSasToken());
    }

    private static void parseAzureSharedKey(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, AzureBlobStorageProviderArguments args,
            AzureBSAuthSharedKey auth) throws Exception {
        if (auth == null) {
            return;
        }

        args.getAuthMethod().setValue(AzureBlobStorageClientAuthMethod.SHARED_KEY);

        argsLoader.setStringArgumentValue(args.getAccountKey(), auth.getAccountKey());
    }

    private static void parseAzureSASToken(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, AzureBlobStorageProviderArguments args,
            AzureBSAuthSasToken auth) throws Exception {
        if (auth == null) {
            return;
        }

        args.getAuthMethod().setValue(AzureBlobStorageClientAuthMethod.SAS_TOKEN);

        argsLoader.setStringArgumentValue(args.getAccountKey(), auth.getAccountKey());
        argsLoader.setStringArgumentValue(args.getSASToken(), auth.getToken());
    }

    private static void parseURLConnection(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, AProviderArguments args, UrlConnection conn)
            throws Exception {
        if (conn == null) {
            return;
        }

        argsLoader.setStringArgumentValue(args.getHost(), conn.getUrl());
        argsLoader.setStringArgumentValue(args.getConnectTimeout(), conn.getConnectTimeout());
    }

    private static void parseSSL(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, SslArguments args, Ssl ssl) throws Exception {
        if (args == null || ssl == null) {
            return;
        }

        parseTrustedSSL(logger, argsLoader, args, ssl.getTrusted());
        parseUntrustedSSL(logger, argsLoader, args, ssl.getUntrusted());
        argsLoader.setStringArgumentValue(args.getEnabledProtocols(), ssl.getEnabledProtocols());
    }

    private static void parseTrustedSSL(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, SslArguments args, Trusted ssl) throws Exception {
        if (ssl == null) {
            return;
        }

        parseTrustedSSLTrustStore(logger, argsLoader, args, ssl.getTrustStore());
        parseTrustedSSLKeyStore(logger, argsLoader, args, ssl.getKeyStore());
    }

    private static void parseTrustedSSLTrustStore(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, SslArguments args, KeyStore store) {
        if (store == null) {
            return;
        }

        if (!SOSString.isEmpty(store.getType())) {
            KeyStoreType keyStoreType = KeyStoreType.fromString(argsLoader.getValue(store.getType()));
            if (keyStoreType != null) {
                args.getTrustedSsl().getTrustStoreType().setValue(keyStoreType);
            }
        }
        args.getTrustedSsl().getTrustStoreFile().setValue(Path.of(argsLoader.getValue(store.getFile())));
        argsLoader.setStringArgumentValue(args.getTrustedSsl().getTrustStorePassword(), store.getPassword());
    }

    // sets KeyStore arguments
    private static void parseTrustedSSLKeyStore(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, SslArguments args, KeyStore store) {
        if (store == null) {
            return;
        }

        if (!SOSString.isEmpty(store.getType())) {
            KeyStoreType keyStoreType = KeyStoreType.fromString(argsLoader.getValue(store.getType()));
            if (keyStoreType != null) {
                args.getTrustedSsl().getKeyStoreType().setValue(keyStoreType);
            }
        }
        args.getTrustedSsl().getKeyStoreFile().setValue(Path.of(argsLoader.getValue(store.getFile())));
        argsLoader.setStringArgumentValue(args.getTrustedSsl().getKeyStorePassword(), store.getPassword());
    }

    private static void parseUntrustedSSL(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, SslArguments args, Untrusted ssl) throws Exception {
        if (ssl == null) {
            return;
        }

        args.getUntrustedSsl().setValue(true);

        argsLoader.setOppositeBooleanArgumentValue(args.getUntrustedSslVerifyCertificateHostname(), ssl.getDisableCertificateHostnameVerification());
    }

    private static void parseProxy(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, ProxyConfigArguments args, AProxyFragment proxy)
            throws Exception {
        if (proxy == null) {
            return;
        }

        parseProxyBasicConnection(logger, argsLoader, args, proxy.getConnection());
        parseProxyBasicAuthentication(logger, argsLoader, args, proxy.getAuthentication());
    }

    private static void parseProxyBasicConnection(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, ProxyConfigArguments args,
            BasicConnection conn) throws Exception {
        if (conn == null) {
            return;
        }

        argsLoader.setStringArgumentValue(args.getHost(), conn.getHostname());
        argsLoader.setIntegerArgumentValue(args.getPort(), conn.getPort());
    }

    private static void parseProxyBasicAuthentication(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, ProxyConfigArguments args,
            BasicAuthentication auth) throws Exception {
        if (auth == null) {
            return;
        }

        argsLoader.setStringArgumentValue(args.getUser(), auth.getAccount());
        argsLoader.setStringArgumentValue(args.getPassword(), auth.getPassword());
    }

    private static void parseFTPKeepAlive(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, FTPProviderArguments args, FtpKeepAlive keepAlive) {
        if (keepAlive == null) {
            return;
        }

        argsLoader.setStringArgumentValue(args.getKeepAliveTimeout(), keepAlive.getTimeout());
    }

    public static void parseSFTPKeepAlive(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, SSHProviderArguments args, SftpKeepAlive keepAlive) {
        if (keepAlive == null) {
            return;
        }

        argsLoader.setStringArgumentValue(args.getServerAliveInterval(), keepAlive.getInterval());
        argsLoader.setIntegerArgumentValue(args.getServerAliveCountMax(), keepAlive.getMaxAliveCount());
    }

    public static void clear() {
        VISITED_ALTERNATIVES.clear();
        YADEJsonFragmentsProtocolFragmentJumpHelper.clear();
    }

    private static void parseSFTPSSHAuthenticationMethodPassword(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, SSHProviderArguments args,
            SftpAuthPassword pass) {
        if (pass == null) {
            return;
        }

        argsLoader.setStringArgumentValue(args.getPassword(), pass.getPassword());
    }

    private static void parseSFTPSSHAuthenticationMethodPublickey(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, SSHProviderArguments args,
            SftpAuthPublicKey publicKey) {
        if (publicKey == null) {
            return;
        }

        argsLoader.setStringArgumentValue(args.getAuthFile(), publicKey.getFile());
        argsLoader.setStringArgumentValue(args.getPassphrase(), publicKey.getPassphrase());
    }

    private static void parseSMBConnection(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, SMBProviderArguments args, SmbConnection conn) {
        if (conn == null) {
            return;
        }

        argsLoader.setStringArgumentValue(args.getHost(), conn.getHostname());
        argsLoader.setIntegerArgumentValue(args.getPort(), conn.getPort());
        argsLoader.setStringArgumentValue(args.getShareName(), conn.getSharename());
    }

    private static void parseSMBAuthentication(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, SMBProviderArguments args,
            SmbAuthentication auth) {
        if (auth == null) {
            return;
        }

        if (auth.getNtlm() != null) {
            parseSMBAuthenticationMethodNTLM(logger, argsLoader, args, auth.getNtlm());
        } else if (auth.getAnonymous() != null) {
            args.getAuthMethod().setValue(SMBAuthMethod.ANONYMOUS);
        } else if (auth.getGuest() != null) {
            parseSMBAuthenticationMethodGuest(logger, argsLoader, args, auth.getGuest());
        } else if (auth.getKerberos() != null) {
            parseSMBAuthenticationMethodKerberos(logger, argsLoader, args, auth.getKerberos());
        } else if (auth.getSpnego() != null) {
            parseSMBAuthenticationMethodSPNEGO(logger, argsLoader, args, auth.getSpnego());
        }
    }

    private static void parseSMBAuthenticationMethodGuest(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, SMBProviderArguments args,
            SmbAuthGuest auth) {
        if (auth == null) {
            return;
        }

        args.getAuthMethod().setValue(SMBAuthMethod.GUEST);

        argsLoader.setStringArgumentValue(args.getUser(), auth.getAccount());
        if (args.getUser().isEmpty()) {
            args.getUser().setValue("guest");
        }
    }

    private static void parseSMBAuthenticationMethodNTLM(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, SMBProviderArguments args,
            SmbAuthNtlm auth) {
        if (auth == null) {
            return;
        }

        args.getAuthMethod().setValue(SMBAuthMethod.NTLM);

        argsLoader.setStringArgumentValue(args.getUser(), auth.getAccount());
        argsLoader.setStringArgumentValue(args.getPassword(), auth.getPassword());
        argsLoader.setStringArgumentValue(args.getDomain(), auth.getDomain());
    }

    private static void parseSMBAuthenticationMethodKerberos(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, SMBProviderArguments args,
            SmbAuthKerberos auth) {
        if (auth == null) {
            return;
        }

        args.getAuthMethod().setValue(SMBAuthMethod.KERBEROS);

        argsLoader.setStringArgumentValue(args.getUser(), auth.getAccount());
        argsLoader.setStringArgumentValue(args.getPassword(), auth.getPassword());
        argsLoader.setStringArgumentValue(args.getDomain(), auth.getDomain());
        argsLoader.setStringArgumentValue(args.getLoginContextName(), auth.getLoginContextName());
    }

    private static void parseSMBAuthenticationMethodSPNEGO(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, SMBProviderArguments args,
            SmbAuthSpnego auth) {
        if (auth == null) {
            return;
        }

        args.getAuthMethod().setValue(SMBAuthMethod.SPNEGO);

        argsLoader.setStringArgumentValue(args.getUser(), auth.getAccount());
        argsLoader.setStringArgumentValue(args.getPassword(), auth.getPassword());
        argsLoader.setStringArgumentValue(args.getDomain(), auth.getDomain());
        argsLoader.setStringArgumentValue(args.getLoginContextName(), auth.getLoginContextName());
    }

    private static void setFragmentKey(AProviderArguments args, AProtocolFragment fragment, String name, Set<String> visitedAlternatives) {
        YADEArgumentsHelper.setFragmentKey(args, fragment.getClass().getSimpleName(), name);
        visitedAlternatives.add(args.getKey().getValue());
    }

    protected static String getFragmentKey(AProtocolFragment fragment, String name) {
        return YADEArgumentsHelper.getFragmentKey(fragment.getClass().getSimpleName(), name);
    }

    private static void handleJumpHostProtocolFragments(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, AProtocolFragment fragment,
            AProviderArguments args) {
        if (argsLoader.getJumpHostArgs() == null) {
            return;
        }
        argsLoader.getJumpHostArgs().addConfiguredProtocolFragment(fragment, args);
    }

    // used by the  HTTP and WebDAV providers
    private static boolean isHttps(String url) {
        String u = url.toLowerCase();
        return u.startsWith("https://") || u.startsWith("webdavs://");
    }

}
