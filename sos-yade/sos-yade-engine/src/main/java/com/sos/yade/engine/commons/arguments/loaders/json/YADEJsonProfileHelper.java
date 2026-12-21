package com.sos.yade.engine.commons.arguments.loaders.json;

import org.w3c.dom.Node;

import com.sos.commons.exception.SOSMissingDataException;
import com.sos.commons.util.SOSComparisonOperator;
import com.sos.commons.util.SOSString;
import com.sos.commons.util.arguments.base.SOSArgument;
import com.sos.commons.util.loggers.base.ISOSLogger;
import com.sos.commons.vfs.azure.commons.AzureBlobStorageProviderArguments;
import com.sos.commons.vfs.commons.AProviderArguments;
import com.sos.commons.vfs.ftp.commons.FTPProviderArguments;
import com.sos.commons.vfs.http.commons.HTTPProviderArguments;
import com.sos.commons.vfs.local.commons.LocalProviderArguments;
import com.sos.commons.vfs.smb.commons.SMBProviderArguments;
import com.sos.commons.vfs.ssh.commons.SSHProviderArguments;
import com.sos.commons.vfs.webdav.commons.WebDAVProviderArguments;
import com.sos.commons.xml.SOSXML;
import com.sos.inventory.model.filetransfer.FileTransferProfile;
import com.sos.inventory.model.filetransfer.common.PostProcessing;
import com.sos.inventory.model.filetransfer.common.PreProcessing;
import com.sos.inventory.model.filetransfer.common.Processing;
import com.sos.inventory.model.filetransfer.fragments.mail.MailFragment;
import com.sos.inventory.model.filetransfer.fragments.mail.MailFragmentHeader;
import com.sos.inventory.model.filetransfer.profile.NotificationTriggers;
import com.sos.inventory.model.filetransfer.profile.Profile;
import com.sos.inventory.model.filetransfer.profile.TransferOptions;
import com.sos.inventory.model.filetransfer.profile.common.Rename;
import com.sos.inventory.model.filetransfer.profile.fragments.AzureBlobStorageFragmentRef;
import com.sos.inventory.model.filetransfer.profile.fragments.Fragment;
import com.sos.inventory.model.filetransfer.profile.fragments.FtpFragmentRef;
import com.sos.inventory.model.filetransfer.profile.fragments.HttpFragmentRef;
import com.sos.inventory.model.filetransfer.profile.fragments.Local;
import com.sos.inventory.model.filetransfer.profile.fragments.SftpFragmentRef;
import com.sos.inventory.model.filetransfer.profile.fragments.SmbFragmentRef;
import com.sos.inventory.model.filetransfer.profile.fragments.WebdavFragmentRef;
import com.sos.inventory.model.filetransfer.profile.fragments.WebdavFragmentRefPostProcessing;
import com.sos.inventory.model.filetransfer.profile.source.CheckResultSetCount;
import com.sos.inventory.model.filetransfer.profile.source.CheckSteadyState;
import com.sos.inventory.model.filetransfer.profile.source.FileListSelection;
import com.sos.inventory.model.filetransfer.profile.source.FilePathSelection;
import com.sos.inventory.model.filetransfer.profile.source.FileSpecSelection;
import com.sos.inventory.model.filetransfer.profile.source.Polling;
import com.sos.inventory.model.filetransfer.profile.source.ResultSet;
import com.sos.inventory.model.filetransfer.profile.source.Selection;
import com.sos.inventory.model.filetransfer.profile.source.SourceOptions;
import com.sos.inventory.model.filetransfer.profile.target.Atomicity;
import com.sos.inventory.model.filetransfer.profile.target.CompressFiles;
import com.sos.inventory.model.filetransfer.profile.target.CumulateFiles;
import com.sos.inventory.model.filetransfer.profile.target.TargetOptions;
import com.sos.inventory.model.filetransfer.settings.Settings;
import com.sos.yade.commons.Yade.TransferOperation;
import com.sos.yade.engine.commons.arguments.YADENotificationMailArguments;
import com.sos.yade.engine.commons.arguments.YADEProviderCommandArguments;
import com.sos.yade.engine.commons.arguments.YADESourcePollingArguments;
import com.sos.yade.engine.commons.arguments.YADESourceTargetArguments;

public class YADEJsonProfileHelper {

    public static final String ELEMENT_NAME_NOTIFICATION_TRIGGERS = "NotificationTriggers";
    public static final String ATTR_NAME_USE_JUMP_INITIAL_SOURCE_TARGET_CONNECTION_ERROR_CODE =
            "use_jump_initial_source_target_connection_error_code";

    protected static void parse(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, FileTransferProfile ftProfile, Profile profile)
            throws Exception {
        String alternativeProfile = profile.getAlternativeProfileName();
        if (!SOSString.isEmpty(alternativeProfile)) {
            if (argsLoader.profileEqualsAlternativeProfile(alternativeProfile)) {
                if (logger.isDebugEnabled()) {
                    // @formatter:off
                    logger.debug(
                            String.format("[parse][profile=%s][skip alternative profile=%s]same profile_id/alternative_profile"),
                            argsLoader.getArgs().getProfile().getValue(),
                            alternativeProfile);
                    // @formatter:on
                }
            } else {
                argsLoader.getArgs().getAlternativeProfile().setValue(alternativeProfile);
                if (logger.isDebugEnabled()) {
                    // @formatter:off
                    logger.debug(
                            String.format("[parse][profile=%s][added]alternative_profile=%s"),
                            argsLoader.getArgs().getProfile().getValue(),
                            alternativeProfile);
                    // @formatter:on
                }
            }
        }

        Boolean useJumpRelated = ftProfile.getSettings().getUseJumpInitialSourceTargetConnectionErrorCode();
        if (useJumpRelated != null && useJumpRelated) {
            argsLoader.getArgs().useJumpInitialSourceTargetConnectionErrorCode(true);
        }

        parseOperation(logger, argsLoader, ftProfile.getSettings(), profile);
        parseNotificationTriggers(logger, argsLoader, ftProfile.getSettings(), profile.getNotificationTriggers());

        YADEJsonGeneralHelper.parseSystemPropertyFiles(logger, argsLoader, profile.getSystemPropertyFile());
    }

    private static void parseOperation(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Settings settings, Profile profile) throws Exception {
        if (profile.getOperation() == null) {
            throw new SOSMissingDataException("profile.operation");
        }

        switch (profile.getOperation()) {
        case COPY:
            argsLoader.getArgs().getOperation().setValue(TransferOperation.COPY);

            parseOperationOnSourceTarget(logger, argsLoader, settings, profile);
            break;
        case MOVE:
            argsLoader.getArgs().getOperation().setValue(TransferOperation.MOVE);

            parseOperationOnSourceTarget(logger, argsLoader, settings, profile);
            break;
        case GETLIST:
            argsLoader.getArgs().getOperation().setValue(TransferOperation.GETLIST);
            argsLoader.nullifyTargetArgs();

            parseOperationOnSource(logger, argsLoader, settings, profile);
            break;

        case REMOVE:
            argsLoader.getArgs().getOperation().setValue(TransferOperation.REMOVE);
            argsLoader.nullifyTargetArgs();

            parseOperationOnSource(logger, argsLoader, settings, profile);
            break;
        default:
            throw new Exception("[" + profile.getOperation() + "] Unknown Operation");
        }
    }

    private static void parseNotificationTriggers(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Settings settings,
            NotificationTriggers triggers) throws Exception {
        if (triggers == null) {
            return;
        }

        argsLoader.initializeNotificationArgsIfNull();

        if (triggers.getOnError() != null) {
            argsLoader
                .getNotificationArgs()
                .setMailOnError(parseNotificationTrigger(logger, argsLoader, settings, triggers.getOnError().getMailFragmentName()));
        }
        if (triggers.getOnSuccess() != null) {
            argsLoader
                .getNotificationArgs()
                .setMailOnSuccess(parseNotificationTrigger(logger, argsLoader, settings, triggers.getOnSuccess().getMailFragmentName()));
        }
        if (triggers.getOnEmptyFiles() != null) {
            argsLoader
                .getNotificationArgs()
                .setMailOnEmptyFiles(parseNotificationTrigger(logger, argsLoader, settings, triggers.getOnEmptyFiles().getMailFragmentName()));
        }
    }

    private static YADENotificationMailArguments parseNotificationTrigger(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Settings settings,
            String name) throws Exception {
        if (SOSString.isEmpty(name)) {
            return null;
        }

        if (settings.getMailFragments() == null || settings.getMailFragments().getAdditionalProperties() == null) {
            throw new SOSMissingDataException("[Mail fragments are not configured] Referenced mail.fragmentName=" + name + " not found");
        }

        MailFragment fragment = settings.getMailFragments().getAdditionalProperties().get(name);
        if (fragment == null) {
            throw new SOSMissingDataException("Referenced mail.fragmentName=" + name + " not found");
        }

        YADENotificationMailArguments mailArgs = new YADENotificationMailArguments();
        mailArgs.applyDefaultIfNullQuietly();

        parseMailFragmentHeader(logger, argsLoader, mailArgs, fragment.getHeader());

        argsLoader.setListPathArgumentValue(mailArgs.getAttachment(), fragment.getAttachment());
        argsLoader.setStringArgumentValue(mailArgs.getBody(), fragment.getBody());
        argsLoader.setStringArgumentValue(mailArgs.getContentType(), fragment.getContentType());
        argsLoader.setStringArgumentValue(mailArgs.getEncoding(), fragment.getEncoding());

        return mailArgs;
    }

    private static void parseMailFragmentHeader(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, YADENotificationMailArguments mailArgs,
            MailFragmentHeader header) {
        if (header == null) {
            return;
        }

        argsLoader.setListStringArgumentValue(mailArgs.getHeaderTo(), header.getTo());
        argsLoader.setListStringArgumentValue(mailArgs.getHeaderCC(), header.getCc());
        argsLoader.setListStringArgumentValue(mailArgs.getHeaderBCC(), header.getBcc());
        argsLoader.setStringArgumentValue(mailArgs.getHeaderFrom(), header.getFrom());
        argsLoader.setStringArgumentValue(mailArgs.getHeaderSubject(), header.getSubject());
    }

    private static void parseOperationOnSourceTarget(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Settings settings, Profile profile)
            throws Exception {
        argsLoader.initializeTargetArgsIfNull();

        parseSource(logger, argsLoader, settings, profile);
        parseTarget(logger, argsLoader, settings, profile);
        parseTransferOptions(logger, argsLoader, profile.getTransferOptions());
    }

    private static void parseOperationOnSource(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Settings settings, Profile profile)
            throws Exception {
        parseSource(logger, argsLoader, settings, profile);
    }

    private static void parseSource(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Settings settings, Profile profile) throws Exception {
        if (profile.getSource() == null) {
            throw new SOSMissingDataException("Source");
        }

        parseFragmentRef(logger, argsLoader, settings, profile.getSource().getFragment(), true);
        parseSourceSelection(logger, argsLoader, profile.getSource().getSelection());
        parseSourceOptions(logger, argsLoader, profile.getSource().getOptions());
    }

    private static void parseTarget(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Settings settings, Profile profile) throws Exception {
        if (profile.getTarget() == null) {
            return;
        }

        parseFragmentRef(logger, argsLoader, settings, profile.getTarget().getFragment(), false);
        parseTargetOptions(logger, argsLoader, profile.getTarget().getOptions());

        argsLoader.setStringArgumentValue(argsLoader.getTargetArgs().getDirectory(), profile.getTarget().getDirectory());
    }

    private static void parseTransferOptions(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, TransferOptions options) throws Exception {
        if (options == null) {
            return;
        }

        argsLoader.setIntegerArgumentValue(argsLoader.getArgs().getBufferSize(), options.getBufferSize());
        argsLoader.setBooleanArgumentValue(argsLoader.getArgs().getTransactional(), options.getTransactional());

        YADEJsonGeneralHelper.parseRetryOnConnectionError(logger, argsLoader, options.getRetryOnConnectionError());
    }

    private static void parseFragmentRef(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Settings settings, Fragment fragmentRef,
            boolean isSource) throws Exception {
        YADEJsonFragmentsProtocolFragmentHelper.clear();
        try {
            if (fragmentRef == null) {
                throw new SOSMissingDataException("[" + (isSource ? "Source" : "Target") + "] fragment");
            }

            YADESourceTargetArguments sourceTargetArgs;
            if (isSource) {
                sourceTargetArgs = argsLoader.getSourceArgs();
            } else {
                sourceTargetArgs = argsLoader.getTargetArgs();
            }

            // TODO
            // e.g. ref=CopySourceFragmentRef, refRef SFTPFragmentRef
            Node refRef = null;//argsLoader.getXPath().selectNode(ref, "*[1]"); // first child
            if (refRef == null) {
                // throw new SOSMissingDataException("Profiles/Profile profile_id=" + argsLoader.getArgs().getProfile().getValue() + "/../" + ref
                //     .getNodeName() + "/<Child Node>");
            }

            parseInternalLabel(logger, argsLoader, refRef, isSource, sourceTargetArgs);

            AProviderArguments providerArgs = null;
            if (fragmentRef.getLocal() != null) {
                providerArgs = parseFragmentRefLocal(logger, argsLoader, sourceTargetArgs, fragmentRef.getLocal(), isSource);
            } else if (fragmentRef.getSftp() != null) {
                providerArgs = parseFragmentRefSFTP(logger, argsLoader, sourceTargetArgs, settings, fragmentRef.getSftp(), isSource);
            } else if (fragmentRef.getSmb() != null) {
                providerArgs = parseFragmentRefSMB(logger, argsLoader, sourceTargetArgs, settings, fragmentRef.getSmb(), isSource);
            } else if (fragmentRef.getFtp() != null) {
                providerArgs = parseFragmentRefFTP(logger, argsLoader, sourceTargetArgs, settings, fragmentRef.getFtp(), isSource);
            } else if (fragmentRef.getWebdav() != null) {
                providerArgs = parseFragmentRefWebDAV(logger, argsLoader, sourceTargetArgs, settings, fragmentRef.getWebdav(), isSource);
            } else if (fragmentRef.getHttp() != null) {
                providerArgs = parseFragmentRefHTTP(logger, argsLoader, sourceTargetArgs, settings, fragmentRef.getHttp(), isSource);
            } else if (fragmentRef.getAzureBlobStorage() != null) {
                providerArgs = parseFragmentRefAzureBlobStorage(
                    logger,
                    argsLoader,
                    sourceTargetArgs,
                    settings,
                    fragmentRef.getAzureBlobStorage(),
                    isSource);
            }

            if (isSource) {
                argsLoader.getSourceArgs().setProvider(providerArgs);
            } else {
                argsLoader.getTargetArgs().setProvider(providerArgs);
            }
        } finally {
            YADEJsonFragmentsProtocolFragmentHelper.clear();
        }
    }

    private static void parseInternalLabel(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Node ref, boolean isSource,
            YADESourceTargetArguments sourceTargetArgs) {
        // Label example:
        // – A label has been set internally for a JumpHost YADE execution - see YADEXMLJumpHostSettingsWriter
        // – If set, the JumpHost YADE Client uses this label (e.g., Jump) for the Provider logging instead of Source/Target
        // TODO
        String label = SOSXML.getAttributeValue(ref, YADEJsonArgumentsLoader.INTERNAL_ATTRIBUTE_LABEL);
        if (!SOSString.isEmpty(label)) {
            if (isSource) {
                argsLoader.getSourceArgs().getLabel().setValue(label);
            } else {
                argsLoader.getTargetArgs().getLabel().setValue(label);
            }
        }
    }

    private static LocalProviderArguments parseFragmentRefLocal(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader,
            YADESourceTargetArguments sourceTargetArgs, Local ref, boolean isSource) throws Exception {
        LocalProviderArguments args = new LocalProviderArguments();
        args.applyDefaultIfNullQuietly();
        args.getKey().setValue("Local");

        if (ref.getProcessing() != null) {
            // Parse before Pre/Post-Processing because this value is used to split commands
            parseProcessingCommandDelimiter(argsLoader, sourceTargetArgs.getCommands().getCommandDelimiter(), ref.getProcessing());

            parsePreProcessing(logger, argsLoader, sourceTargetArgs.getCommands(), ref.getProcessing().getPreProcessing());
            parsePostProcessing(logger, argsLoader, sourceTargetArgs.getCommands(), ref.getProcessing().getPostProcessing());
        }

        parseFragmentRefRename(logger, argsLoader, sourceTargetArgs, ref.getRename());

        return args;
    }

    private static AzureBlobStorageProviderArguments parseFragmentRefAzureBlobStorage(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader,
            YADESourceTargetArguments sourceTargetArgs, Settings settings, AzureBlobStorageFragmentRef ref, boolean isSource) throws Exception {
        AzureBlobStorageProviderArguments args = YADEJsonFragmentsProtocolFragmentHelper
            .parseAzureBlobStorage(logger, argsLoader, settings, ref.getName(), isSource);

        parseFragmentRefRename(logger, argsLoader, sourceTargetArgs, ref.getRename());

        YADEJsonFragmentsProtocolFragmentHelper.parseHTTPHeaders(logger, argsLoader, args.getHttpHeaders(), ref.getHttpHeaders());

        return args;
    }

    private static FTPProviderArguments parseFragmentRefFTP(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader,
            YADESourceTargetArguments sourceTargetArgs, Settings settings, FtpFragmentRef ref, boolean isSource) throws Exception {
        FTPProviderArguments args = YADEJsonFragmentsProtocolFragmentHelper.parseFTP(logger, argsLoader, settings, ref.getName(), isSource);

        if (ref.getProcessing() != null) {
            // Parse before Pre/Post-Processing because this value is used to split commands
            parseProcessingCommandDelimiter(argsLoader, sourceTargetArgs.getCommands().getCommandDelimiter(), ref.getProcessing());

            parsePreProcessing(logger, argsLoader, sourceTargetArgs.getCommands(), ref.getProcessing().getPreProcessing());
            parsePostProcessing(logger, argsLoader, sourceTargetArgs.getCommands(), ref.getProcessing().getPostProcessing());
        }

        parseFragmentRefRename(logger, argsLoader, sourceTargetArgs, ref.getRename());

        return args;
    }

    private static HTTPProviderArguments parseFragmentRefHTTP(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader,
            YADESourceTargetArguments sourceTargetArgs, Settings settings, HttpFragmentRef ref, boolean isSource) throws Exception {
        HTTPProviderArguments args = YADEJsonFragmentsProtocolFragmentHelper.parseHTTP(logger, argsLoader, settings, ref.getName(), isSource);

        parseFragmentRefRename(logger, argsLoader, sourceTargetArgs, ref.getRename());

        YADEJsonFragmentsProtocolFragmentHelper.parseHTTPHeaders(logger, argsLoader, args.getHttpHeaders(), ref.getHttpHeaders());

        return args;
    }

    private static SSHProviderArguments parseFragmentRefSFTP(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader,
            YADESourceTargetArguments sourceTargetArgs, Settings settings, SftpFragmentRef ref, boolean isSource) throws Exception {
        SSHProviderArguments args = YADEJsonFragmentsProtocolFragmentHelper.parseSFTP(logger, argsLoader, settings, ref.getName(), isSource);

        if (ref.getProcessing() != null) {
            // Parse before Pre/Post-Processing because this value is used to split commands
            parseProcessingCommandDelimiter(argsLoader, sourceTargetArgs.getCommands().getCommandDelimiter(), ref.getProcessing());

            parsePreProcessing(logger, argsLoader, sourceTargetArgs.getCommands(), ref.getProcessing().getPreProcessing());
            parsePostProcessing(logger, argsLoader, sourceTargetArgs.getCommands(), ref.getProcessing().getPostProcessing());
        }

        parseFragmentRefRename(logger, argsLoader, sourceTargetArgs, ref.getRename());

        argsLoader.setBooleanArgumentValue(args.getUseZlibCompression(), ref.getUseZlibCompression());
        return args;
    }

    private static SMBProviderArguments parseFragmentRefSMB(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader,
            YADESourceTargetArguments sourceTargetArgs, Settings settings, SmbFragmentRef ref, boolean isSource) throws Exception {
        SMBProviderArguments args = YADEJsonFragmentsProtocolFragmentHelper.parseSMB(logger, argsLoader, settings, ref.getName(), isSource);

        if (ref.getProcessing() != null) {
            // Parse before Pre/Post-Processing because this value is used to split commands
            parseProcessingCommandDelimiter(argsLoader, sourceTargetArgs.getCommands().getCommandDelimiter(), ref.getProcessing());

            parsePreProcessing(logger, argsLoader, sourceTargetArgs.getCommands(), ref.getProcessing().getPreProcessing());
            parsePostProcessing(logger, argsLoader, sourceTargetArgs.getCommands(), ref.getProcessing().getPostProcessing());
        }

        parseFragmentRefRename(logger, argsLoader, sourceTargetArgs, ref.getRename());

        return args;
    }

    private static WebDAVProviderArguments parseFragmentRefWebDAV(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader,
            YADESourceTargetArguments sourceTargetArgs, Settings settings, WebdavFragmentRef ref, boolean isSource) throws Exception {
        WebDAVProviderArguments args = YADEJsonFragmentsProtocolFragmentHelper.parseWebDAV(logger, argsLoader, settings, ref.getName(), isSource);

        if (ref.getProcessing() != null) {
            parseWebDAVPostProcessing(logger, argsLoader, sourceTargetArgs.getCommands(), ref.getProcessing().getPostProcessing());
        }

        parseFragmentRefRename(logger, argsLoader, sourceTargetArgs, ref.getRename());

        YADEJsonFragmentsProtocolFragmentHelper.parseHTTPHeaders(logger, argsLoader, args.getHttpHeaders(), ref.getHttpHeaders());

        return args;
    }

    private static void parseSourceOptions(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, SourceOptions options) throws Exception {
        if (options == null) {
            return;
        }

        parseSourceOptionCheckSteadyState(logger, argsLoader, options.getCheckSteadyState());
        parseSourceOptionPolling(logger, argsLoader, options.getPolling());
        parseSourceOptionResultSet(logger, argsLoader, options.getResultSet());

        argsLoader.setOppositeBooleanArgumentValue(argsLoader.getSourceArgs().getErrorOnNoFilesFound(), options.getDisableErrorOnNoFilesFound());
        argsLoader.getSourceArgs().setZeroByteTransfer(argsLoader.getValue(options.getTransferZeroByteFiles()));

        argsLoader.setStringArgumentValue(argsLoader.getSourceArgs().getMinFileAge(), options.getMinFileAge());
        argsLoader.setStringArgumentValue(argsLoader.getSourceArgs().getMaxFileAge(), options.getMaxFileAge());
        argsLoader.setStringArgumentValue(argsLoader.getSourceArgs().getMinFileSize(), options.getMinFileSize());
        argsLoader.setStringArgumentValue(argsLoader.getSourceArgs().getMaxFileSize(), options.getMaxFileSize());
        argsLoader.setIntegerArgumentValue(argsLoader.getSourceArgs().getMaxFiles(), options.getMaxFiles());
        argsLoader.setBooleanArgumentValue(argsLoader.getSourceArgs().getCheckIntegrityHash(), options.getCheckIntegrityHash());
    }

    private static void parseSourceSelection(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Selection selection) throws Exception {
        if (selection == null) {
            return;
        }

        if (selection.getFileSpec() != null) {
            parseSourceSelectionFileSpec(logger, argsLoader, selection.getFileSpec());
        } else if (selection.getFilePath() != null) {
            parseSourceSelectionFilePath(logger, argsLoader, selection.getFilePath());
        } else if (selection.getFileList() != null) {
            parseSourceSelectionFileList(logger, argsLoader, selection.getFileList());
        }
    }

    private static void parseSourceSelectionFileSpec(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, FileSpecSelection selection)
            throws Exception {
        if (selection == null) {
            return;
        }

        argsLoader.setStringArgumentValue(argsLoader.getSourceArgs().getFileSpec(), selection.getFileSpec());
        argsLoader.setStringArgumentValue(argsLoader.getSourceArgs().getDirectory(), selection.getDirectory());
        argsLoader.setStringArgumentValue(argsLoader.getSourceArgs().getExcludedDirectories(), selection.getExcludedDirectories());
        argsLoader.setBooleanArgumentValue(argsLoader.getSourceArgs().getRecursive(), selection.getRecursive());
    }

    private static void parseSourceSelectionFilePath(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, FilePathSelection selection)
            throws Exception {
        if (selection == null) {
            return;
        }

        argsLoader.getSourceArgs().setFilePath(argsLoader.getValue(selection.getFilePath()));
        argsLoader.setStringArgumentValue(argsLoader.getSourceArgs().getDirectory(), selection.getDirectory());
        argsLoader.setBooleanArgumentValue(argsLoader.getSourceArgs().getRecursive(), selection.getRecursive());
    }

    private static void parseSourceSelectionFileList(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, FileListSelection selection)
            throws Exception {
        if (selection == null) {
            return;
        }

        argsLoader.setPathArgumentValue(argsLoader.getSourceArgs().getFileList(), selection.getFileList());
        argsLoader.setStringArgumentValue(argsLoader.getSourceArgs().getDirectory(), selection.getDirectory());
        argsLoader.setBooleanArgumentValue(argsLoader.getSourceArgs().getRecursive(), selection.getRecursive());
    }

    private static void parseSourceOptionCheckSteadyState(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, CheckSteadyState check)
            throws Exception {
        if (check == null) {
            return;
        }

        argsLoader.setStringArgumentValue(argsLoader.getSourceArgs().getCheckSteadyStateInterval(), check.getInterval());
        argsLoader.setIntegerArgumentValue(argsLoader.getSourceArgs().getCheckSteadyCount(), check.getCount());
    }

    private static void parseSourceOptionPolling(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Polling polling) throws Exception {
        if (polling == null) {
            return;
        }

        YADESourcePollingArguments pollingArgs = new YADESourcePollingArguments();
        pollingArgs.applyDefaultIfNullQuietly();

        pollingArgs.setPollTimeoutValue(argsLoader.getValue(polling.getTimeout()));
        argsLoader.setStringArgumentValue(pollingArgs.getPollInterval(), polling.getInterval());
        argsLoader.setStringArgumentValue(pollingArgs.getPollingServerDuration(), polling.getServerDuration());
        argsLoader.setIntegerArgumentValue(pollingArgs.getPollMinFiles(), polling.getMinFiles());
        argsLoader.setBooleanArgumentValue(pollingArgs.getWaitForSourceFolder(), polling.getWaitForSourceFolder());
        argsLoader.setBooleanArgumentValue(pollingArgs.getPollingServer(), polling.getServer());
        argsLoader.setBooleanArgumentValue(pollingArgs.getPollingServerPollForever(), polling.getForever());

        argsLoader.getSourceArgs().setPolling(pollingArgs);
    }

    private static void parseSourceOptionResultSet(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, ResultSet rs) throws Exception {
        if (rs == null) {
            return;
        }

        argsLoader.setStringArgumentValue(argsLoader.getClientArgs().getResultSetFile(), rs.getFile());

        parseSourceOptionResultSetCheckCount(logger, argsLoader, rs.getCountCheck());
    }

    private static void parseSourceOptionResultSetCheckCount(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, CheckResultSetCount check)
            throws Exception {
        if (check == null) {
            return;
        }

        argsLoader.setIntegerArgumentValue(argsLoader.getClientArgs().getExpectedResultSetCount(), check.getExpectedCount());

        if (!SOSString.isEmpty(check.getRaiseErrorIf())) {
            SOSComparisonOperator comparisonOperator = SOSComparisonOperator.fromString(argsLoader.getValue(check.getRaiseErrorIf()));
            if (comparisonOperator != null) {
                argsLoader.getClientArgs().getRaiseErrorIfResultSetIs().setValue(comparisonOperator);
            }
        }
    }

    private static void parseTargetOptions(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, TargetOptions options) throws Exception {
        if (options == null) {
            return;
        }

        parseTargetOptionAtomicity(logger, argsLoader, options.getAtomicity());
        parseTargetOptionCumulateFiles(logger, argsLoader, options.getCumulateFiles());
        parseTargetOptionCompressFiles(logger, argsLoader, options.getCompressFiles());

        argsLoader.setBooleanArgumentValue(argsLoader.getTargetArgs().getAppendFiles(), options.getAppendFiles());
        argsLoader.setBooleanArgumentValue(argsLoader.getTargetArgs().getCheckSize(), options.getCheckSize());
        argsLoader.setBooleanArgumentValue(argsLoader.getTargetArgs().getCreateIntegrityHashFile(), options.getCreateIntegrityHashFile());
        argsLoader.setBooleanArgumentValue(argsLoader.getTargetArgs().getKeepModificationDate(), options.getKeepModificationDate());
        argsLoader.setBooleanArgumentValue(argsLoader.getTargetArgs().getResumeFiles(), options.getResumeFiles());
        argsLoader.setOppositeBooleanArgumentValue(argsLoader.getTargetArgs().getCreateDirectories(), options.getDisableMakeDirectories());
        argsLoader.setOppositeBooleanArgumentValue(argsLoader.getTargetArgs().getOverwriteFiles(), options.getDisableOverwriteFiles());
    }

    private static void parseTargetOptionAtomicity(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Atomicity atomicity) throws Exception {
        if (atomicity == null) {
            return;
        }

        argsLoader.setStringArgumentValue(argsLoader.getTargetArgs().getAtomicPrefix(), atomicity.getAtomicPrefix());
        argsLoader.setStringArgumentValue(argsLoader.getTargetArgs().getAtomicSuffix(), atomicity.getAtomicSuffix());
    }

    private static void parseTargetOptionCumulateFiles(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, CumulateFiles cumulate)
            throws Exception {
        if (cumulate == null) {
            return;
        }

        argsLoader.setStringArgumentValue(argsLoader.getTargetArgs().getCumulativeFileSeparator(), cumulate.getSeparator());
        argsLoader.setStringArgumentValue(argsLoader.getTargetArgs().getCumulativeFileName(), cumulate.getFilename());
        argsLoader.setBooleanArgumentValue(argsLoader.getTargetArgs().getCumulativeFileDelete(), cumulate.getDelete());
    }

    private static void parseTargetOptionCompressFiles(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, CompressFiles compress)
            throws Exception {
        if (compress == null) {
            return;
        }

        argsLoader.setStringArgumentValue(argsLoader.getTargetArgs().getCompressedFileExtension(), compress.getExtension());
    }

    private static void parseFragmentRefRename(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, YADESourceTargetArguments sourceTargetArgs,
            Rename rename) throws Exception {
        if (rename == null) {
            return;
        }

        argsLoader.setStringArgumentValue(sourceTargetArgs.getReplacing(), rename.getSearch());
        argsLoader.setStringArgumentValue(sourceTargetArgs.getReplacement(), rename.getReplace());
    }

    public static void parsePreProcessing(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, YADEProviderCommandArguments args,
            PreProcessing preProcessing) throws Exception {
        if (preProcessing == null) {
            return;
        }

        if (preProcessing.getCommandBeforeFile() != null) {
            argsLoader
                .setBooleanArgumentValue(
                    args.getCommandsBeforeFileEnableForSkipped(),
                    preProcessing.getCommandBeforeFile().getEnableForSkippedTransfer());

            args.setCommandsBeforeFile(argsLoader.getValue(preProcessing.getCommandBeforeFile().getCommand()));
        }

        args.setCommandsBeforeOperation(argsLoader.getValue(preProcessing.getCommandBeforeOperation()));
    }

    private static void parseWebDAVPostProcessing(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, YADEProviderCommandArguments args,
            WebdavFragmentRefPostProcessing postProcessing) throws Exception {
        if (postProcessing == null) {
            return;
        }

        args.setCommandsAfterOperationOnSuccess(argsLoader.getValue(postProcessing.getCommandAfterOperationOnSuccess()));
        args.setCommandsAfterOperationOnError(argsLoader.getValue(postProcessing.getCommandAfterOperationOnError()));
        args.setCommandsAfterOperationFinal(argsLoader.getValue(postProcessing.getCommandAfterOperationFinal()));
    }

    public static void parsePostProcessing(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, YADEProviderCommandArguments args,
            PostProcessing postProcessing) throws Exception {
        if (postProcessing == null) {
            return;
        }

        if (postProcessing.getCommandAfterFile() != null) {
            argsLoader
                .setBooleanArgumentValue(
                    args.getCommandsAfterFileDisableForSkipped(),
                    postProcessing.getCommandAfterFile().getDisableForSkippedTransfer());

            args.setCommandsAfterFile(argsLoader.getValue(postProcessing.getCommandAfterFile().getCommand()));
        }

        args.setCommandsAfterOperationOnSuccess(argsLoader.getValue(postProcessing.getCommandAfterOperationOnSuccess()));
        args.setCommandsAfterOperationOnError(argsLoader.getValue(postProcessing.getCommandAfterOperationOnError()));
        args.setCommandsAfterOperationFinal(argsLoader.getValue(postProcessing.getCommandAfterOperationFinal()));
        args.setCommandsBeforeRename(argsLoader.getValue(postProcessing.getCommandBeforeRename()));
    }

    public static void parseProcessingCommandDelimiter(YADEJsonArgumentsLoader argsLoader, SOSArgument<String> commandDelimiterArg,
            Processing processing) throws Exception {
        if (commandDelimiterArg == null) {
            return;
        }
        argsLoader.setStringArgumentValue(commandDelimiterArg, processing.getCommandDelimiter());
    }

}
