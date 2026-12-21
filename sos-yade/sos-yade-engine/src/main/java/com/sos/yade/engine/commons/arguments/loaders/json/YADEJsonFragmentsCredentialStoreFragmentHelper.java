package com.sos.yade.engine.commons.arguments.loaders.json;

import com.sos.commons.credentialstore.CredentialStoreArguments;
import com.sos.commons.exception.SOSMissingDataException;
import com.sos.commons.util.SOSString;
import com.sos.commons.util.loggers.base.ISOSLogger;
import com.sos.commons.vfs.commons.AProviderArguments;
import com.sos.inventory.model.filetransfer.fragments.cs.CredentialStoreAuthKeyFile;
import com.sos.inventory.model.filetransfer.fragments.cs.CredentialStoreAuthPassword;
import com.sos.inventory.model.filetransfer.fragments.cs.CredentialStoreAuthentication;
import com.sos.inventory.model.filetransfer.fragments.cs.CredentialStoreFragment;
import com.sos.inventory.model.filetransfer.settings.Settings;

public class YADEJsonFragmentsCredentialStoreFragmentHelper {

    protected static void parse(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, AProviderArguments providerArgs, Settings settings,
            String name, boolean isSource) throws Exception {
        if (SOSString.isEmpty(name)) {
            return;
        }

        if (settings.getCredentialStoreFragments() == null || settings.getCredentialStoreFragments().getAdditionalProperties() == null) {
            throw new SOSMissingDataException(YADEJsonGeneralHelper.getLogPrefix(isSource)
                    + "[CredentialStore fragments are not configured] Referenced credentialStoreFragmentName=" + name + " not found");
        }
        CredentialStoreFragment fragment = settings.getCredentialStoreFragments().getAdditionalProperties().get(name);
        if (fragment == null) {
            throw new SOSMissingDataException(YADEJsonGeneralHelper.getLogPrefix(isSource) + " Referenced credentialStoreFragmentName=" + name
                    + " not found");
        }

        handleJumpHostCsFragments(logger, argsLoader, fragment, name);

        CredentialStoreArguments csArgs = new CredentialStoreArguments();
        csArgs.applyDefaultIfNullQuietly();

        argsLoader.setStringArgumentValue(csArgs.getFile(), fragment.getFile());
        parseCSAuthentication(logger, argsLoader, csArgs, fragment.getAuthentication());
        argsLoader.setStringArgumentValue(csArgs.getEntryPath(), fragment.getEntryPath());
        providerArgs.setCredentialStore(csArgs);
    }

    private static void parseCSAuthentication(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, CredentialStoreArguments csArgs,
            CredentialStoreAuthentication auth) {

        parseCSAuthenticationPasswordAuthentication(logger, argsLoader, csArgs, auth.getPassword());
        parseCSAuthenticationKeyFileAuthentication(logger, argsLoader, csArgs, auth.getKeyFile());
    }

    private static void parseCSAuthenticationPasswordAuthentication(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader,
            CredentialStoreArguments csArgs, CredentialStoreAuthPassword pass) {
        if (pass == null) {
            return;
        }

        argsLoader.setStringArgumentValue(csArgs.getPassword(), pass.getPassword());
    }

    private static void parseCSAuthenticationKeyFileAuthentication(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader,
            CredentialStoreArguments csArgs, CredentialStoreAuthKeyFile keyFile) {
        if (keyFile == null) {
            return;
        }

        argsLoader.setStringArgumentValue(csArgs.getKeyFile(), keyFile.getFile());
        argsLoader.setStringArgumentValue(csArgs.getPassword(), keyFile.getPassword());
    }

    private static void handleJumpHostCsFragments(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, CredentialStoreFragment fragment,
            String name) {
        if (argsLoader.getJumpHostArgs() == null) {
            return;
        }
        argsLoader.getJumpHostArgs().addConfiguredCsFragment(fragment, name);
    }
}
