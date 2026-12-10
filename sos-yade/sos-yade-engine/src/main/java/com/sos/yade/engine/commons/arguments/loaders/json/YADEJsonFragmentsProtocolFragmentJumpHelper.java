package com.sos.yade.engine.commons.arguments.loaders.json;

import java.util.HashSet;
import java.util.Set;

import com.sos.commons.exception.SOSMissingDataException;
import com.sos.commons.util.SOSCollection;
import com.sos.commons.util.SOSString;
import com.sos.commons.util.loggers.base.ISOSLogger;
import com.sos.commons.vfs.ssh.commons.SSHProviderArguments;
import com.sos.inventory.model.filetransfer.fragments.protocol.JumpFragment;
import com.sos.inventory.model.filetransfer.fragments.protocol.jump.JumpProcessing;
import com.sos.inventory.model.filetransfer.settings.Settings;
import com.sos.yade.engine.commons.arguments.YADEJumpHostArguments;

public class YADEJsonFragmentsProtocolFragmentJumpHelper {

    private static Set<String> VISITED_ALTERNATIVES = new HashSet<>();

    protected static void parse(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, Settings settings, String name, boolean isSource)
            throws Exception {
        if (SOSString.isEmpty(name)) {
            return;
        }

        if (settings.getJumpFragments() == null || settings.getJumpFragments().getAdditionalProperties() == null) {
            throw new SOSMissingDataException(YADEJsonGeneralHelper.getLogPrefix(isSource)
                    + "[Jump fragments are not configured] Referenced jumpFragmentName=" + name + " not found");
        }
        JumpFragment fragment = settings.getJumpFragments().getAdditionalProperties().get(name);
        if (fragment == null) {
            throw new SOSMissingDataException(YADEJsonGeneralHelper.getLogPrefix(isSource) + " Referenced jumpFragmentName=" + name + " not found");
        }

        argsLoader.initializeJumpHostArgsIfNull();
        argsLoader.getJumpHostArgs().getConfiguredOnSource().setValue(isSource);
        argsLoader.setSourceOrTargetLabel(logger, isSource);

        YADEJsonFragmentsCredentialStoreFragmentHelper
            .parse(logger, argsLoader, argsLoader.getJumpHostArgs().getProvider(), settings, fragment.getCredentialStoreFragmentName(), isSource);
        YADEJsonFragmentsDecryptionFragmentHelper
            .parse(logger, argsLoader, argsLoader.getJumpHostArgs().getProvider(), settings, fragment.getDecryptionFragmentName(), isSource);
        YADEJsonFragmentsProtocolFragmentHelper
            .parseProxy(
                logger,
                argsLoader,
                argsLoader.getJumpHostArgs().getProvider(),
                settings,
                fragment.getHttpProxyFragmentName(),
                fragment.getSocksProxyFragmentName());

        YADEJsonFragmentsProtocolFragmentHelper
            .parseBasicConnection(logger, argsLoader, argsLoader.getJumpHostArgs().getProvider(), fragment.getConnection());
        YADEJsonFragmentsProtocolFragmentHelper
            .parseSFTPSSHAuthentication(logger, argsLoader, argsLoader.getJumpHostArgs().getProvider(), fragment.getAuthentication());

        argsLoader.setStringArgumentValue(argsLoader.getJumpHostArgs().getYADEClientCommand(), fragment.getYadeClientCommand());
        argsLoader.setStringArgumentValue(argsLoader.getJumpHostArgs().getTempDirectoryParent(), fragment.getTempDirectoryParent());
        argsLoader.setStringArgumentValue(argsLoader.getJumpHostArgs().getProvider().getSocketTimeout(), fragment.getSocketTimeout());
        argsLoader
            .setBooleanArgumentValue(argsLoader.getJumpHostArgs().getProvider().getStrictHostkeyChecking(), fragment.getStrictHostkeyChecking());
        YADEJsonFragmentsProtocolFragmentHelper
            .parseConfigurationFiles(logger, argsLoader, argsLoader.getJumpHostArgs().getProvider(), fragment.getConfigurationFile());
        YADEJsonFragmentsProtocolFragmentHelper
            .parseSFTPKeepAlive(logger, argsLoader, argsLoader.getJumpHostArgs().getProvider(), fragment.getKeepAlive());
        parseSFTPProcessing(logger, argsLoader, argsLoader.getJumpHostArgs(), fragment.getJumpProcessing());

        parseAlternativeSFTPFragments(logger, argsLoader, argsLoader.getJumpHostArgs(), settings, fragment, isSource);

    }

    protected static void clear() {
        VISITED_ALTERNATIVES.clear();
    }

    private static void parseSFTPProcessing(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, YADEJumpHostArguments args,
            JumpProcessing jumpProcessing) throws Exception {
        if (jumpProcessing == null) {
            return;
        }

        args.setPlatform(argsLoader.getValue(jumpProcessing.getPlatform()));

        if (jumpProcessing.getProcessing() != null) {
            // Parse before Pre/Post-Processing because this value is used to split commands
            YADEJsonProfileHelper
                .parseProcessingCommandDelimiter(
                    argsLoader,
                    argsLoader.getJumpHostArgs().getCommands().getCommandDelimiter(),
                    jumpProcessing.getProcessing());

            YADEJsonProfileHelper.parsePreProcessing(logger, argsLoader, args.getCommands(), jumpProcessing.getProcessing().getPreProcessing());
            YADEJsonProfileHelper.parsePostProcessing(logger, argsLoader, args.getCommands(), jumpProcessing.getProcessing().getPostProcessing());
        }
    }

    private static void parseAlternativeSFTPFragments(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, YADEJumpHostArguments args,
            Settings settings, JumpFragment fragment, boolean isSource) throws Exception {

        if (SOSCollection.isEmpty(fragment.getAlternativeFragmentNames())) {
            return;
        }

        for (String alternativeName : fragment.getAlternativeFragmentNames()) {
            String key = YADEJsonFragmentsProtocolFragmentHelper.getFragmentKey(fragment, alternativeName);
            if (args.getProvider().keyEquals(key)) {
                if (logger.isDebugEnabled()) {
                    logger
                        .debug(
                            "[jump][parseAlternativeSFTPFragments][" + args.getProvider().getKey().getValue() + "][skip " + key
                                    + "]same fragment/alternative");
                }
                continue;
            }
            if (!VISITED_ALTERNATIVES.add(key)) {
                if (logger.isDebugEnabled()) {
                    logger
                        .debug(
                            "[jump][parseAlternativeSFTPFragments][" + args.getProvider().getKey().getValue() + "][skip " + key + "][already visited]"
                                    + args.getProvider().getAlternativesAsString());
                }
                continue;
            }

            SSHProviderArguments alternative = YADEJsonFragmentsProtocolFragmentHelper
                .parseSFTP(logger, argsLoader, settings, alternativeName, isSource, true, VISITED_ALTERNATIVES);

            if (alternative != null) {
                alternative.getKey().setValue(key);
                args.getProvider().mergeNestedAlternatives(alternative);

                if (logger.isDebugEnabled()) {
                    logger
                        .debug(
                            "[jump][parseAlternativeSFTPFragments][" + args.getProvider().getKey().getValue() + "][merge " + alternative
                                .getKey()
                                .getValue() + "]" + args.getProvider().getAlternativesAsString());
                }
            }

        }
    }

}
