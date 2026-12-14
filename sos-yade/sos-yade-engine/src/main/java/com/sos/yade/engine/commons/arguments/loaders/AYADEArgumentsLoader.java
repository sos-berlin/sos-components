package com.sos.yade.engine.commons.arguments.loaders;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.sos.commons.util.SOSMapVariableReplacer;
import com.sos.commons.util.SOSPath;
import com.sos.commons.util.SOSString;
import com.sos.commons.util.arguments.base.SOSArgument;
import com.sos.commons.util.arguments.base.SOSArgumentHelper;
import com.sos.commons.util.loggers.base.ISOSLogger;
import com.sos.yade.engine.commons.YADEReturnCode;
import com.sos.yade.engine.commons.arguments.YADEArguments;
import com.sos.yade.engine.commons.arguments.YADEClientArguments;
import com.sos.yade.engine.commons.arguments.YADEJumpHostArguments;
import com.sos.yade.engine.commons.arguments.YADENotificationArguments;
import com.sos.yade.engine.commons.arguments.YADESourceArguments;
import com.sos.yade.engine.commons.arguments.YADESourceTargetArguments;
import com.sos.yade.engine.commons.arguments.YADETargetArguments;
import com.sos.yade.engine.commons.arguments.loaders.json.YADEJsonArgumentsLoader;
import com.sos.yade.engine.commons.arguments.loaders.xml.YADEXMLArgumentsLoader;
import com.sos.yade.engine.exceptions.YADEEngineSettingsLoadException;

public abstract class AYADEArgumentsLoader {

    private final YADEArguments args;
    private final YADEClientArguments clientArgs;

    private YADESourceArguments sourceArgs;
    private YADETargetArguments targetArgs;
    private YADEJumpHostArguments jumpHostArgs;
    private YADENotificationArguments notificationArgs;

    private SOSMapVariableReplacer varReplacer;
    private Set<String> visitedProfiles = new HashSet<>();

    public static AYADEArgumentsLoader createInstance(Path settings, Map<String, String> replacerMap, boolean replaceCaseSensitive,
            boolean replacerKeepUnresolvedVariables) throws YADEEngineSettingsLoadException {
        if (settings == null) {
            throw new YADEEngineSettingsLoadException("missing settings file", YADEReturnCode.MISSING_REQUIRED_ARGUMENT);
        }
        Path s = SOSPath.toAbsoluteNormalizedPath(settings);
        if (!Files.exists(s)) {
            throw new YADEEngineSettingsLoadException("[" + s + "] settings file not found", YADEReturnCode.CONFIGURATION_FILE_NOT_FOUND);
        }

        AYADEArgumentsLoader loader = s.getFileName().toString().toLowerCase().endsWith(".xml") ? new YADEXMLArgumentsLoader()
                : new YADEJsonArgumentsLoader();
        loader.getArgs().getSettings().setValue(settings);
        loader.setVarReplacer(new SOSMapVariableReplacer(replacerMap, replaceCaseSensitive, replacerKeepUnresolvedVariables));
        return loader;
    }

    protected AYADEArgumentsLoader() {
        this.args = new YADEArguments();
        this.clientArgs = new YADEClientArguments();
        this.sourceArgs = new YADESourceArguments();

        this.args.applyDefaultIfNullQuietly();
        this.clientArgs.applyDefaultIfNullQuietly();
        this.sourceArgs.applyDefaultIfNullQuietly();
    }

    // currently only for UnitTests
    protected AYADEArgumentsLoader(YADEArguments args, YADEClientArguments clientArgs, YADESourceArguments sourceArgs, YADETargetArguments targetArgs,
            YADEJumpHostArguments jumpHostArgs) {
        this.args = args;
        this.clientArgs = clientArgs;
        this.sourceArgs = sourceArgs;
        this.targetArgs = targetArgs;
        this.jumpHostArgs = jumpHostArgs;
    }

    public abstract AYADEArgumentsLoader load(ISOSLogger logger, String profile, String alternativeProfile) throws YADEEngineSettingsLoadException;

    public abstract AYADEArgumentsLoader loadAlternativeProfile(ISOSLogger logger, AYADEArgumentsLoader previousArgsLoader)
            throws YADEEngineSettingsLoadException;

    public String getValue(String value) {
        if (value == null) {
            return null;
        }
        return getVarReplacer().replaceAllVars(value.trim());
    }

    public void setStringArgumentValue(SOSArgument<String> arg, String value) {
        if (arg == null || value == null) {
            return;
        }
        arg.setValue(getValue(value));
    }

    public void setIntegerArgumentValue(SOSArgument<Integer> arg, String value) {
        if (arg == null || value == null) {
            return;
        }
        String val = getValue(value);
        arg.setValue(Integer.parseInt(val));
    }

    public void setBooleanArgumentValue(SOSArgument<Boolean> arg, String value) {
        if (arg == null || value == null) {
            return;
        }
        String val = getValue(value);
        arg.setValue(Boolean.parseBoolean(val));
    }

    public void setBooleanArgumentValueFromEnv(SOSArgument<Boolean> arg, String envVar) {
        if (arg == null || envVar == null) {
            return;
        }
        String value = System.getenv(envVar);
        if (!SOSString.isBoolean(value)) {
            return;
        }
        arg.setValue(Boolean.parseBoolean(value));
    }

    public void setOppositeBooleanArgumentValue(SOSArgument<Boolean> arg, String value) {
        if (arg == null || value == null) {
            return;
        }
        String val = getValue(value);
        arg.setValue(!Boolean.parseBoolean(val));
    }

    public void setListStringArgumentValue(SOSArgument<List<String>> arg, String value) {
        if (arg == null || value == null) {
            return;
        }
        SOSArgumentHelper.setListStringArgumentValue(arg, getValue(value));
    }

    public void setListPathArgumentValue(SOSArgument<List<Path>> arg, String value) {
        if (arg == null || value == null) {
            return;
        }
        SOSArgumentHelper.setListPathArgumentValue(arg, getValue(value));
    }

    public void setSourceOrTargetLabel(ISOSLogger logger, boolean isSource) {
        YADESourceTargetArguments args = isSource ? getSourceArgs() : getTargetArgs();
        if (args != null) {
            args.getLabel().setValue(args.getLabel().getValue() + " (via " + YADEJumpHostArguments.LABEL + ")");
        }
    }

    public void setPathArgumentValue(SOSArgument<Path> arg, String value) {
        if (arg == null || value == null) {
            return;
        }
        arg.setValue(Path.of(getValue(value)));
    }

    public YADEArguments getArgs() {
        return args;
    }

    public YADEClientArguments getClientArgs() {
        return clientArgs;
    }

    public YADESourceArguments getSourceArgs() {
        return sourceArgs;
    }

    public void setSourceArgs(YADESourceArguments val) {
        sourceArgs = val;
    }

    public YADETargetArguments getTargetArgs() {
        return targetArgs;
    }

    public void setTargetArgs(YADETargetArguments val) {
        targetArgs = val;
    }

    public YADEJumpHostArguments getJumpHostArgs() {
        return jumpHostArgs;
    }

    public YADENotificationArguments getNotificationArgs() {
        return notificationArgs;
    }

    public void nullifyTargetArgs() {
        targetArgs = null;
    }

    public void initializeTargetArgsIfNull() {
        if (targetArgs == null) {
            targetArgs = new YADETargetArguments();
            targetArgs.applyDefaultIfNullQuietly();
        }
    }

    public void initializeJumpHostArgsIfNull() {
        if (jumpHostArgs == null) {
            jumpHostArgs = new YADEJumpHostArguments();
            jumpHostArgs.applyDefaultIfNullQuietly();
        }
    }

    public void initializeNotificationArgsIfNull() {
        if (notificationArgs == null) {
            notificationArgs = new YADENotificationArguments();
        }
    }

    public SOSMapVariableReplacer getVarReplacer() {
        return varReplacer;
    }

    public void setVarReplacer(SOSMapVariableReplacer val) {
        varReplacer = val;
    }

    public boolean profileEqualsAlternativeProfile(String alternativeProfile) {
        try {
            return getArgs().getProfile().getValue().equals(alternativeProfile);
        } catch (Exception e) {
            // NPE
            return false;
        }
    }

    public boolean profileEqualsAlternativeProfile() {
        return profileEqualsAlternativeProfile(getArgs().getAlternativeProfile().getValue());
    }

    public boolean isNullOrVisitedProfile(String profile) {
        return profile == null ? true : visitedProfiles.contains(profile);
    }

    public void setVisitedProfile(AYADEArgumentsLoader argsLoader, String profile) {
        if (argsLoader != null) {
            visitedProfiles.addAll(argsLoader.visitedProfiles);
        }
        visitedProfiles.add(profile);
    }

    public void setVisitedProfile(String profile) {
        setVisitedProfile(null, profile);
    }

    public void clearVisitedProfiles() {
        visitedProfiles.clear();
    }

}
