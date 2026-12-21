package com.sos.yade.engine.commons.helpers;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.sos.commons.credentialstore.CredentialStoreArguments;
import com.sos.commons.encryption.arguments.EncryptionDecryptArguments;
import com.sos.commons.util.SOSCollection;
import com.sos.commons.util.SOSDate;
import com.sos.commons.util.SOSShell;
import com.sos.commons.util.SOSString;
import com.sos.commons.util.SOSVersionInfo;
import com.sos.commons.util.arguments.base.ASOSArguments;
import com.sos.commons.util.loggers.base.ISOSLogger;
import com.sos.commons.util.proxy.ProxyConfigArguments;
import com.sos.commons.vfs.commons.AProviderArguments;
import com.sos.commons.vfs.commons.ProviderCredentialStoreResolver;
import com.sos.commons.vfs.commons.file.ProviderFile;
import com.sos.commons.vfs.exceptions.ProviderInitializationException;
import com.sos.yade.commons.Yade.TransferEntryState;
import com.sos.yade.commons.Yade.TransferOperation;
import com.sos.yade.engine.addons.YADEEngineJumpHostAddon;
import com.sos.yade.engine.commons.YADEProviderFile;
import com.sos.yade.engine.commons.arguments.YADEArguments;
import com.sos.yade.engine.commons.arguments.YADEClientArguments;
import com.sos.yade.engine.commons.arguments.YADEJumpHostArguments;
import com.sos.yade.engine.commons.arguments.YADENotificationArguments;
import com.sos.yade.engine.commons.arguments.YADESourceArguments;
import com.sos.yade.engine.commons.arguments.YADESourceArguments.ZeroByteTransfer;
import com.sos.yade.engine.commons.arguments.YADESourceTargetArguments;
import com.sos.yade.engine.commons.arguments.YADETargetArguments;
import com.sos.yade.engine.commons.arguments.loaders.AYADEArgumentsLoader;
import com.sos.yade.engine.commons.arguments.loaders.xml.YADEXMLProfileHelper;
import com.sos.yade.engine.commons.delegators.YADESourceProviderDelegator;
import com.sos.yade.engine.commons.delegators.YADETargetProviderDelegator;
import com.sos.yade.engine.exceptions.YADEEngineConnectionException;

public class YADEClientBannerWriter {

    public static final String SEPARATOR_LINE = "****************************************************************************************";
    public static final String SEPARATOR_LINE_DETAILS = "----------------------------------------------------------------------------------------";

    private static final String NEW_LINE = "\n";
    private static final boolean STATE_TO_LOWERCASE = true;

    public static String formatState(TransferEntryState state) {
        if (state == null) {
            return "";
        }
        return formatState(state.name());
    }

    public static void writeHeader(ISOSLogger logger, AYADEArgumentsLoader argsLoader, boolean writeYADEBanner) {
        if (writeYADEBanner) {
            logger.info(SEPARATOR_LINE);
            logger.info(String.format("*    YADE    - %-72s%s", "Managed File Transfer (www.sos-berlin.com)", "*"));
            logger.info(String.format("*    Version - %-72s%s", SOSVersionInfo.VERSION_BUILD_DATE_AND_NUMBER, "*"));
            logger.info(SEPARATOR_LINE);
        }
        writeTransferHeader(logger, argsLoader.getArgs());
        writeNotificationHeader(logger, argsLoader.getNotificationArgs());
        writeClientHeader(logger, argsLoader.getClientArgs());
        writeSourceHeader(logger, argsLoader.getSourceArgs());
        writeJumpHostHeader(logger, argsLoader.getJumpHostArgs());
        writeTargetHeader(logger, argsLoader.getTargetArgs());

        logger.info(SEPARATOR_LINE);
    }

    public static void writeExecuteAlternativeProfile(ISOSLogger logger, AYADEArgumentsLoader argsLoader) {
        logger.info(SEPARATOR_LINE);
        logger.info("* Execute alternative profile - " + argsLoader.getArgs().getAlternativeProfile().getValue());
        logger.info(SEPARATOR_LINE);
    }

    public static void writeSummary(ISOSLogger logger, YADEArguments args, Duration operationDuration, YADESourceProviderDelegator sourceDelegator,
            YADETargetProviderDelegator targetDelegator, YADEEngineJumpHostAddon jumpHostAddon, List<ProviderFile> files, Throwable error) {

        int totalFiles = files == null ? 0 : files.size();

        // Start Calculation
        String summaryLineFilesSummary = null;
        StringBuilder detailsLines = new StringBuilder();
        if (totalFiles > 0 && !TransferOperation.GETLIST.equals(args.getOperation().getValue())) {
            List<String> l = new ArrayList<>();
            if (logger.isDebugEnabled()) {
                for (ProviderFile f : files) {
                    logger.debug("[Source][" + f.getIndex() + "]" + f.info());
                }
            }

            Map<String, List<YADEProviderFile>> groupedByState = FileStateUtils.getGroupedByState(targetDelegator, files, getDefaultState(args));
            boolean needsDetails = groupedByState
                .keySet()
                .stream()
                .anyMatch(k -> k.contains(formatState(TransferEntryState.ROLLED_BACK)) || k.contains(formatState(TransferEntryState.FAILED)));

            groupedByState.forEach((state, fileList) -> {
                l.add(formatState(state) + "=" + fileList.size());

                if (needsDetails) {
                    detailsLines.append(formatState(state) + ":").append(NEW_LINE);
                    for (YADEProviderFile file : fileList) {
                        detailsLines.append(formatFile(sourceDelegator, targetDelegator, file)).append(NEW_LINE);
                    }
                }

            });
            int size = l.size();
            if (size > 0) {
                // TODO e.g. detect if cumulative file...
                if (size == 1 && l.get(0).startsWith(formatState(getDefaultState(args)))) {
                    summaryLineFilesSummary = "(" + formatState(TransferEntryState.SELECTED) + ")";
                } else {
                    summaryLineFilesSummary = "(" + String.join(",", l) + ")";
                }
            }
        }

        StringBuilder summaryLine = new StringBuilder();
        summaryLine.append("Files=").append(totalFiles);
        if (summaryLineFilesSummary != null) {
            summaryLine.append(summaryLineFilesSummary);
        }
        summaryLine.append(", Duration=").append(SOSDate.getDuration(args.getExecutionStart(), args.getExecutionEnd()));
        if (operationDuration != null) {
            summaryLine.append("(Operation=").append(SOSDate.getDuration(operationDuration)).append(")");
        }

        // Start Log Output
        logger.info(SEPARATOR_LINE);
        logger.info("[Summary]" + summaryLine);
        if (detailsLines.length() > 0) {
            logger.info("[Details]" + detailsLines.toString().trim());
        }
        // Error
        if (error != null) {
            if (error instanceof YADEEngineConnectionException && ((YADEEngineConnectionException) error).needsAlternativeProfile()) {
                if (jumpHostAddon == null) { // jump host error already written to stderr
                    logger.info("[Error]" + error.toString());
                }
            } else {
                logger.error("[Error]" + error.toString());
            }
        }
    }

    private static void writeTransferHeader(ISOSLogger logger, YADEArguments args) {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(YADEArguments.LABEL).append("]");
        sb.append(YADEArgumentsHelper.toString(args.getOperation()));
        sb.append(", ").append(YADEArgumentsHelper.toString(args.getTransactional()));
        if (!args.getProfile().isEmpty()) {
            sb.append(", ").append(YADEArgumentsHelper.toString("Profile", args.getProfile()));
        }
        if (!args.getAlternativeProfile().isEmpty()) {
            sb.append(" (").append("alternative=").append(args.getAlternativeProfile().getValue()).append(")");
        }
        if (!args.getSettings().isEmpty()) {
            sb.append(", ").append(YADEArgumentsHelper.toString("Settings", args.getSettings()));
        }
        if (args.isParallelismEnabled()) {
            sb.append(", ").append(YADEArgumentsHelper.toStringWithCapitalizedName(args.getParallelism()));
        }
        if (args.getBufferSize().isDirty()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(args.getBufferSize()));
        }
        if (args.getRetryOnConnectionError().isEnabled()) {
            sb.append(", ").append(args.getRetryOnConnectionError());
        }

        logger.info(sb);
        if (logger.isDebugEnabled()) {
            logger.debug(YADEArgumentsHelper.toString(logger, YADEArguments.LABEL, args));
        }
    }

    private static void writeNotificationHeader(ISOSLogger logger, YADENotificationArguments args) {
        if (args == null) {
            return;
        }

        if (!args.isEnabled()) {
            if (args.isTriggerEnabled()) {
                StringBuilder sb = new StringBuilder();
                sb.append("[").append(YADENotificationArguments.LABEL).append("]");
                sb.append("[ignored due to MailServer not defined");
                logger.info(sb);
            }
            if (logger.isDebugEnabled()) {
                logger.debug("[%s]%s", YADENotificationArguments.LABEL, SOSString.toString(args));
            }
            return;
        }

        List<String> triggers = new ArrayList<>();
        if (args.getMailOnSuccess() != null) {
            triggers.add(YADENotificationArguments.LABEL_ON_SUCCESS);
        }
        if (args.getMailOnError() != null) {
            triggers.add(YADENotificationArguments.LABEL_ON_ERROR);
        }
        if (args.getMailOnEmptyFiles() != null) {
            triggers.add(YADENotificationArguments.LABEL_ON_EMPTY_FILES);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("[").append(YADENotificationArguments.LABEL).append("]");

        sb.append(YADEXMLProfileHelper.ELEMENT_NAME_NOTIFICATION_TRIGGERS);
        sb.append("=").append(String.join(", ", triggers));

        logger.info(sb);
        if (logger.isDebugEnabled()) {
            logger.debug("[%s]%s", YADENotificationArguments.LABEL, SOSString.toString(args));
        }
    }

    private static void writeClientHeader(ISOSLogger logger, YADEClientArguments clientArgs) {
        if (clientArgs == null) {
            if (logger.isDebugEnabled()) {
                logger.debug(getLocalHostInfo());
            }
            return;
        }
        List<String> l = new ArrayList<>();
        // ResultSet
        if (!clientArgs.getResultSetFile().isEmpty()) {
            l.add(YADEArgumentsHelper.toString(clientArgs.getResultSetFile()));
        }
        if (!clientArgs.getRaiseErrorIfResultSetIs().isEmpty()) {
            l.add(YADEArgumentsHelper.comparisonOperatorToString(clientArgs.getRaiseErrorIfResultSetIs()));
        }
        if (!clientArgs.getExpectedResultSetCount().isEmpty()) {
            l.add(YADEArgumentsHelper.toString(clientArgs.getExpectedResultSetCount()));
        }
        if (!clientArgs.getSystemPropertyFiles().isEmpty()) {
            l.add(clientArgs.getSystemPropertyFiles().getName());
        }
        if (l.size() > 0) {
            logger.info("[" + YADEClientArguments.LABEL + "]" + String.join(", ", l));
        }
        if (logger.isDebugEnabled()) {
            logger.debug(getLocalHostInfo());
            logger.debug(YADEArgumentsHelper.toString(logger, YADEClientArguments.LABEL, clientArgs));
        }
    }

    private static void writeSourceHeader(ISOSLogger logger, YADESourceArguments sourceArgs) {
        // 'Source' or 'Source (via Jump)'
        String label = sourceArgs.getLabel().isEmpty() ? YADESourceArguments.LABEL : sourceArgs.getLabel().getValue();

        StringBuilder sb = new StringBuilder();
        sb.append(getProtocolInfo(logger, label, sourceArgs));

        if (!SOSCollection.isEmpty(sourceArgs.getProvider().getAlternatives())) {
            sb.append(" alternatives(").append(sourceArgs.getProvider().getAlternativesAsString()).append(")");
        }
        if (sourceArgs.getDirectory().getValue() != null) {
            sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getDirectory()));
        }
        sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getRecursive()));
        // File selection
        if (sourceArgs.isSingleFilesSelection()) {
            if (sourceArgs.isFileListEnabled()) {
                sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getFileList()));
            } else if (sourceArgs.isFilePathEnabled()) {
                sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getFilePath().getName(), sourceArgs.getFilePathAsString()));
            }
        } else {
            sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getFileSpec()));
        }
        // Others
        if (!sourceArgs.getExcludedDirectories().isEmpty()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getExcludedDirectories()));
        }
        if (sourceArgs.getErrorOnNoFilesFound().isDirty()) {
            sb.append(", ").append(YADEArgumentsHelper.toStringAsOppositeValue(sourceArgs.getErrorOnNoFilesFound()));
        }
        if (!ZeroByteTransfer.TRUE.equals(sourceArgs.getZeroByteTransfer().getValue())) {
            sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getZeroByteTransfer()));
        }
        if (!sourceArgs.getMaxFiles().isEmpty()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getMaxFiles()));
        }
        if (!sourceArgs.getMinFileAge().isEmpty()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getMinFileAge()));
        }
        if (!sourceArgs.getMaxFileAge().isEmpty()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getMaxFileAge()));
        }
        if (!sourceArgs.getMinFileSize().isEmpty()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getMinFileSize()));
        }
        if (!sourceArgs.getMaxFileSize().isEmpty()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getMaxFileSize()));
        }
        if (sourceArgs.getPolling() != null) {
            if (sourceArgs.getPolling().getPollingServer().isTrue()) {
                sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getPolling().getPollingServer()));
            }
            if (!sourceArgs.getPolling().getPollingServerDuration().isEmpty()) {
                sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getPolling().getPollingServerDuration()));
            }
            if (sourceArgs.getPolling().getPollingServerPollForever().isTrue()) {
                sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getPolling().getPollingServerPollForever()));
            }
            if (sourceArgs.getPolling().getWaitForSourceFolder().isTrue()) {
                sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getPolling().getWaitForSourceFolder()));
            }
            if (!SOSString.isEmpty(sourceArgs.getPolling().getPollTimeoutValue())) {
                sb.append(", ").append("PollTimeout=").append(sourceArgs.getPolling().getPollTimeoutValue());
            }
            if (!sourceArgs.getPolling().getPollInterval().isEmpty()) {
                sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getPolling().getPollInterval()));
            }
            if (!sourceArgs.getPolling().getPollMinFiles().isEmpty()) {
                sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getPolling().getPollMinFiles()));
            }
        }
        if (sourceArgs.isCheckSteadyStateEnabled()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getCheckSteadyStateInterval()));
            sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getCheckSteadyCount()));
        }

        // Replacement
        if (sourceArgs.isReplacementEnabled()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getReplacing()));
            sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getReplacement()));
        }

        // Integrity Hash
        if (sourceArgs.getCheckIntegrityHash().isTrue()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(sourceArgs.getCheckIntegrityHash()));
        }

        logger.info(sb);
        if (logger.isDebugEnabled()) {
            // Source Arguments
            logger
                .debug(
                    YADEArgumentsHelper
                        .toString(logger, label, sourceArgs, Collections.singleton(sourceArgs.getProvider().getClass().getSimpleName())));
            debugProviderDetails(logger, "", "", label, sourceArgs.getProvider(), false);
        }
    }

    private static void writeJumpHostHeader(ISOSLogger logger, YADEJumpHostArguments jumpHostArgs) {
        if (jumpHostArgs == null) {
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(getProtocolInfo(logger, jumpHostArgs));
        if (!SOSCollection.isEmpty(jumpHostArgs.getProvider().getAlternatives())) {
            sb.append(" SFTP alternatives(").append(jumpHostArgs.getProvider().getAlternativesAsString()).append(")");
        }

        if (jumpHostArgs.getTempDirectoryParent().getValue() != null) {
            sb.append(", ").append(YADEArgumentsHelper.toString(jumpHostArgs.getTempDirectoryParent()));
        }
        sb.append(", ").append(YADEArgumentsHelper.toString(jumpHostArgs.getYADEClientCommand()));
        logger.info(sb);
        if (logger.isDebugEnabled()) {
            debugJumpHostDetails(logger, "", "", jumpHostArgs, false);
        }
    }

    public static String getProtocolInfo(ISOSLogger logger, String label, YADESourceTargetArguments args) {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(label).append("]");
        if (args == null) {
            sb.append("Missing arguments");
            return sb.toString();
        }
        if (args.getProvider() == null) {
            sb.append("Missing provider arguments");
            return sb.toString();
        }

        sb.append(YADEArgumentsHelper.toString("Protocol", args.getProvider().getProtocol()));
        try {
            sb.append("(");
            sb.append(args.getProvider().getAccessInfo());
            if (!SOSString.isEmpty(args.getProvider().getAdvancedAccessInfo())) {
                sb.append(", ").append(args.getProvider().getAdvancedAccessInfo());
            }
            sb.append(")");
        } catch (ProviderInitializationException e) {
            sb.append("[getAccessInfo]" + e);
            logger.error("[getAccessInfo]" + e, e);
        }
        return sb.toString();
    }

    public static String getProtocolInfo(ISOSLogger logger, YADEJumpHostArguments jumpHostArgs) {
        StringBuilder sb = new StringBuilder();
        sb.append("[ ").append(YADEJumpHostArguments.LABEL).append(" ]");
        sb.append(YADEArgumentsHelper.toString("Protocol", jumpHostArgs.getProvider().getProtocol()));
        try {
            sb.append("(");
            sb.append(jumpHostArgs.getAccessInfo());
            if (!SOSString.isEmpty(jumpHostArgs.getAdvancedAccessInfo())) {
                sb.append(", ").append(jumpHostArgs.getAdvancedAccessInfo());
            }
            sb.append(")");
        } catch (ProviderInitializationException e) {
            sb.append("[getAccessInfo]" + e);
            logger.error("[getAccessInfo]" + e, e);
        }
        return sb.toString();
    }

    private static void writeTargetHeader(ISOSLogger logger, YADETargetArguments targetArgs) {
        if (targetArgs == null) {
            return;
        }

        // 'Target' or 'Target (via Jump)'
        String label = targetArgs.getLabel().isEmpty() ? YADETargetArguments.LABEL : targetArgs.getLabel().getValue();

        StringBuilder sb = new StringBuilder();
        sb.append(getProtocolInfo(logger, label, targetArgs));
        if (!SOSCollection.isEmpty(targetArgs.getProvider().getAlternatives())) {
            sb.append(" alternatives(").append(targetArgs.getProvider().getAlternativesAsString()).append(")");
        }
        if (targetArgs.getDirectory().getValue() != null) {
            sb.append(", ").append(YADEArgumentsHelper.toString(targetArgs.getDirectory()));
        }
        if (targetArgs.getCreateDirectories().isDirty()) {
            sb.append(", ").append(YADEArgumentsHelper.toStringAsOppositeValue(targetArgs.getCreateDirectories()));
        }
        if (targetArgs.getCheckSize().isDirty()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(targetArgs.getCheckSize()));
        }
        if (targetArgs.getOverwriteFiles().isDirty()) {
            sb.append(", ").append(YADEArgumentsHelper.toStringAsOppositeValue(targetArgs.getOverwriteFiles()));
        }
        if (targetArgs.getAppendFiles().isTrue()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(targetArgs.getAppendFiles()));
        }
        if (targetArgs.isCompressFilesEnabled()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(targetArgs.getCompressedFileExtension()));
        }
        if (targetArgs.getResumeFiles().isTrue()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(targetArgs.getResumeFiles()));
        }
        if (!targetArgs.getAtomicPrefix().isEmpty()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(targetArgs.getAtomicPrefix()));
        }
        if (!targetArgs.getAtomicSuffix().isEmpty()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(targetArgs.getAtomicSuffix()));
        }
        if (targetArgs.isReplacementEnabled()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(targetArgs.getReplacing()));
            sb.append(", ").append(YADEArgumentsHelper.toString(targetArgs.getReplacement()));
        }
        if (targetArgs.getKeepModificationDate().isTrue()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(targetArgs.getKeepModificationDate()));
        }
        if (targetArgs.getCreateIntegrityHashFile().isTrue()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(targetArgs.getCreateIntegrityHashFile()));
        }
        if (!targetArgs.getCumulativeFileName().isEmpty()) {
            sb.append(", ").append(YADEArgumentsHelper.toString(targetArgs.getCumulativeFileName()));
            if (targetArgs.getCumulativeFileSeparator().isEmpty()) { // see targetArgs.isCumulateFilesEnabled()
                sb.append(" (ignored because " + targetArgs.getCumulativeFileSeparator().getName() + " is empty)");
            }
            sb.append(", ").append(YADEArgumentsHelper.toString(targetArgs.getCumulativeFileDelete()));
            sb.append(", ").append(YADEArgumentsHelper.toString(targetArgs.getCumulativeFileSeparator()));
        }

        logger.info(sb);
        if (logger.isDebugEnabled()) {
            // Target Arguments
            logger
                .debug(
                    YADEArgumentsHelper
                        .toString(logger, label, targetArgs, Collections.singleton(targetArgs.getProvider().getClass().getSimpleName())));
            debugProviderDetails(logger, "", "", label, targetArgs.getProvider(), false);
        }
    }

    private static Set<String> getExcludedArgumentNamesForProvider() {
        Set<String> set = new HashSet<>();
        set.add(EncryptionDecryptArguments.class.getSimpleName());
        set.add(CredentialStoreArguments.class.getSimpleName());
        set.add(ProxyConfigArguments.class.getSimpleName());
        return set;
    }

    private static void debugProviderDetails(ISOSLogger logger, String indent, String prefix, String label, AProviderArguments args,
            boolean isAlternatives) {
        indent = "    " + indent;
        // Host Info
        logger.debug(indent + prefix + getHostInfo(logger, label, args));
        if (isAlternatives) {
            indent = "    " + indent;
        }
        // Provider Arguments
        logger.debug(indent + YADEArgumentsHelper.toString(logger, label, args, getExcludedArgumentNamesForProvider()));

        if (args.getProxy() != null) {
            debugProviderDetail(logger, indent, prefix, label, args, args.getProxy());
        }
        if (args.isCredentialStoreEnabled()) {
            debugProviderDetail(logger, indent, label, prefix, args, args.getCredentialStore());
        }
        if (args.isEncryptionDecryptEnabled()) {
            debugProviderDetail(logger, indent, label, prefix, args, args.getEncryptionDecrypt());
        }
        if (!SOSCollection.isEmpty(args.getAlternatives())) {
            logger.debug("%s[%s][%s]alternatives=%s", indent, label, args.getClass().getSimpleName(), args.getAlternatives().size());
            int i = 0;
            for (AProviderArguments aargs : args.getAlternatives()) {
                i++;
                debugProviderDetails(logger, indent + "    ", "[alternative][" + i + "][" + aargs.getKey().getValue() + "]", label, aargs, true);
            }
        }
    }

    private static void debugJumpHostDetails(ISOSLogger logger, String indent, String prefix, YADEJumpHostArguments args, boolean isAlternatives) {
        indent = "    " + indent;

        // JumpHost Arguments
        logger
            .debug(
                indent + prefix + YADEArgumentsHelper
                    .toString(logger, YADEJumpHostArguments.LABEL, args, Collections.singleton(args.getProvider().getClass().getSimpleName())));

        debugProviderDetails(logger, indent, prefix, YADEJumpHostArguments.LABEL, args.getProvider(), isAlternatives);
    }

    private static void debugProviderDetail(ISOSLogger logger, String indent, String prefix, String label, AProviderArguments args,
            ASOSArguments detailArgs) {
        logger.debug("%s%s[%s][%s]%s", indent, prefix, label, args.getClass().getSimpleName(), YADEArgumentsHelper.toString(logger, detailArgs));
    }

    private static String getLocalHostInfo() {
        String localhost = SOSShell.getLocalHostNameOptional().orElse("unknown");
        return getHostInfo(YADEClientArguments.LABEL, localhost, SOSShell.getHostAddressQuietly(localhost));
    }

    private static String getHostInfo(ISOSLogger logger, String label, AProviderArguments args) {
        String host = args.getHost().getValue();
        String hostTitle = host;
        if (args.isCredentialStoreEnabled() && host != null) {
            try {
                String tmp = ProviderCredentialStoreResolver.resoveHostNameQuietly(logger, args);
                if (tmp != null && !tmp.equals(host)) {
                    if (tmp.contains(":")) {// host:port
                        tmp = tmp.split(":")[0];
                    }
                    hostTitle = "[" + host + "]" + tmp;
                    host = tmp;
                }
            } catch (Exception e) {
                logger.debug("[" + label + "][getHostInfo]" + e);
            }
        }
        return getHostInfo(label, hostTitle, SOSShell.getHostAddressQuietly(host));
    }

    private static String getHostInfo(String label, String host, String ip) {
        return "[" + label + "][Host]" + host + ", IP=" + ip;
    }

    private static String formatState(String state) {
        return STATE_TO_LOWERCASE ? state.toLowerCase() : state;
    }

    private static String formatFile(YADESourceProviderDelegator sourceDelegator, YADETargetProviderDelegator targetDelegator,
            YADEProviderFile file) {
        StringBuilder sb = new StringBuilder();
        sb.append(" [").append(sourceDelegator.getLabel()).append("]");
        sb.append(formatFile(file));
        if (file.getTarget() != null) {
            sb.append(" [").append(targetDelegator.getLabel()).append("]");
            sb.append(formatFile(file.getTarget()));
        }
        return sb.toString();
    }

    private static String formatFile(YADEProviderFile file) {
        StringBuilder sb = new StringBuilder();
        if (file.getState() != null) {
            sb.append(formatState(file.getState()));
            if (file.getSubState() != null) {
                sb.append("(").append(formatState(file.getSubState())).append(")");
            }
            sb.append(", ");
        }
        // sb.append(file.getFinalFullPath());
        sb.append(file.getCurrentFullPath());
        return sb.toString();
    }

    private static TransferEntryState getDefaultState(YADEArguments args) {
        return TransferEntryState.UNKNOWN;
    }

    private class FileStateUtils {

        private static Map<String, List<YADEProviderFile>> getGroupedByState(YADETargetProviderDelegator targetDelegator, List<ProviderFile> files,
                TransferEntryState defaultState) {
            return files.stream().map(f -> (YADEProviderFile) f).collect(Collectors.groupingBy(f -> getState(f, defaultState)));
        }

        private static String getState(YADEProviderFile f, TransferEntryState defaultState) {
            // Source file only (GetList, Remove)
            if (f.getTarget() == null) {
                String state = getFileState(f, defaultState);
                String subState = getFileSubState(f, false);
                return SOSString.isEmpty(subState) ? state : state + "(" + subState + ")";
            }

            // Copy, Move - use Target file state as main state
            String targetState = getFileState(f.getTarget(), defaultState);
            String sourceSubState = getFileSubState(f, false);
            // Target file - skipping the RENAMED sub-state if the renaming was due to an atomic transfer and not due to a defined replacement
            String targetSubState = getFileSubState(f.getTarget(), !f.getTarget().isNameReplaced());

            boolean sourceSubStateEmpty = SOSString.isEmpty(sourceSubState);
            boolean targetSubStateEmpty = SOSString.isEmpty(targetSubState);

            // Check 1: both sub-states empty - return main state
            if (sourceSubStateEmpty && targetSubStateEmpty) {
                return targetState;
            }
            // Check 2: Target sub-state empty(Source sub-state is not empty due to Check 1)
            if (targetSubStateEmpty) {
                return targetState + "(source " + sourceSubState + ")";
            }
            // Check 3: Source and Target sub-states are equal(not empty due to Check 2)
            if (targetSubState.equals(sourceSubState)) {
                return targetState + "(source/target " + targetSubState + ")";
            }
            // Check 4: Source sub-state empty(Target sub-state is not empty due to Check 2)
            if (sourceSubStateEmpty) {
                return targetState + "(" + targetSubState + ")";
            }
            // Source and Target sub-states are not empty and not equal
            return targetState + "(source " + sourceSubState + ", target " + targetSubState + ")";
        }

        private static String getFileState(YADEProviderFile f, TransferEntryState defaultState) {
            return f.getState() == null ? formatState(defaultState) : formatState(f.getState());
        }

        private static String getFileSubState(YADEProviderFile f, boolean skipRenameSubState) {
            if (f.getSubState() == null || (skipRenameSubState && TransferEntryState.RENAMED.equals(f.getSubState()))) {
                return "";
            }
            return formatState(f.getSubState());
        }
    }
}
