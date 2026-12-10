package com.sos.yade.engine.commons.arguments.loaders.cli;

import com.sos.commons.util.loggers.base.ISOSLogger;
import com.sos.yade.engine.commons.arguments.loaders.AYADEArgumentsLoader;
import com.sos.yade.engine.exceptions.YADEEngineSettingsLoadException;

public class YADECLIArgumentsLoader extends AYADEArgumentsLoader {

    @Override
    public YADECLIArgumentsLoader load(ISOSLogger logger, String profile, String alternativeProfile) throws YADEEngineSettingsLoadException {

        // String[] cliArgs = (String[]) params[0];

        return this;
    }

    @Override
    public AYADEArgumentsLoader loadAlternativeProfile(ISOSLogger logger, AYADEArgumentsLoader previousArgsLoader)
            throws YADEEngineSettingsLoadException {
        return null;
    }

}
