package com.sos.yade.engine.commons.arguments.loaders.json;

import com.sos.commons.encryption.arguments.EncryptionDecryptArguments;
import com.sos.commons.exception.SOSMissingDataException;
import com.sos.commons.util.SOSString;
import com.sos.commons.util.loggers.base.ISOSLogger;
import com.sos.commons.vfs.commons.AProviderArguments;
import com.sos.inventory.model.filetransfer.fragments.decryption.DecryptionFragment;
import com.sos.inventory.model.filetransfer.settings.Settings;

public class YADEJsonFragmentsDecryptionFragmentHelper {

    protected static void parse(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, AProviderArguments providerArgs, Settings settings,
            String name, boolean isSource) throws Exception {
        if (SOSString.isEmpty(name)) {
            return;
        }

        if (settings.getDecryptionFragments() == null || settings.getDecryptionFragments().getAdditionalProperties() == null) {
            throw new SOSMissingDataException(YADEJsonGeneralHelper.getLogPrefix(isSource)
                    + "[Decryption fragments are not configured] Referenced decryptionFragmentName=" + name + " not found");
        }
        DecryptionFragment fragment = settings.getDecryptionFragments().getAdditionalProperties().get(name);
        if (fragment == null) {
            throw new SOSMissingDataException(YADEJsonGeneralHelper.getLogPrefix(isSource) + " Referenced decryptionFragmentName=" + name
                    + " not found");
        }

        handleJumpHostDecryptionFragments(logger, argsLoader, fragment, name);

        EncryptionDecryptArguments args = new EncryptionDecryptArguments();
        args.applyDefaultIfNullQuietly();

        argsLoader.setStringArgumentValue(args.getPrivateKeyPath(), fragment.getEnciphermentPrivateKey());
        providerArgs.setEncryptionDecrypt(args);
    }

    private static void handleJumpHostDecryptionFragments(ISOSLogger logger, YADEJsonArgumentsLoader argsLoader, DecryptionFragment fragment,
            String name) {
        if (argsLoader.getJumpHostArgs() == null) {
            return;
        }
        argsLoader.getJumpHostArgs().addConfiguredDecryptionFragment(fragment, name);
    }

}
