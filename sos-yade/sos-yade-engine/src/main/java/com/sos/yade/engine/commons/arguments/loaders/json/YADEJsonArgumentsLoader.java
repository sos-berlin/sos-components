package com.sos.yade.engine.commons.arguments.loaders.json;

import java.io.FileNotFoundException;
import java.nio.file.NoSuchFileException;
import java.time.Instant;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.sos.commons.util.SOSDate;
import com.sos.commons.util.SOSString;
import com.sos.commons.util.loggers.base.ISOSLogger;
import com.sos.inventory.model.filetransfer.FileTransferProfile;
import com.sos.inventory.model.filetransfer.profile.Profile;
import com.sos.inventory.model.filetransfer.settings.AlternativeProfiles;
import com.sos.yade.engine.commons.YADEReturnCode;
import com.sos.yade.engine.commons.arguments.YADEArguments;
import com.sos.yade.engine.commons.arguments.loaders.AYADEArgumentsLoader;
import com.sos.yade.engine.exceptions.YADEEngineSettingsLoadException;

public class YADEJsonArgumentsLoader extends AYADEArgumentsLoader {

    public static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        .configure(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY, true)
        .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
        .configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);

    // optional internal attribute to set a logging label on Source/Target when used as a Jump Host
    // e.g. LocalSource label="Jump"
    public static final String INTERNAL_ATTRIBUTE_LABEL = "label";

    public YADEJsonArgumentsLoader() {
        super();
    }

    @Override
    public YADEJsonArgumentsLoader load(ISOSLogger logger, String profile, String alternativeProfile) throws YADEEngineSettingsLoadException {
        try {
            FileTransferProfile ftP = OBJECT_MAPPER.readValue(getArgs().getSettings().getValue().toFile(), FileTransferProfile.class);
            if (ftP.getSettings() == null) {
                throw new YADEEngineSettingsLoadException("missing settings section", YADEReturnCode.MISSING_REQUIRED_ARGUMENT);
            }
            if (ftP.getProfile() == null) {
                throw new YADEEngineSettingsLoadException("missing profile section", YADEReturnCode.MISSING_REQUIRED_ARGUMENT);
            }
            if (SOSString.isEmpty(ftP.getSettings().getProfileName())) {
                throw new YADEEngineSettingsLoadException("missing settings.profileName", YADEReturnCode.MISSING_REQUIRED_ARGUMENT);
            }

            getArgs().programStart();

            getArgs().getProfile().setValue(ftP.getSettings().getProfileName());
            setVisitedProfile(getArgs().getProfile().getValue());

            YADEJsonGeneralHelper.parse(logger, this, ftP);
            YADEJsonProfileHelper.parse(logger, this, ftP, ftP.getProfile());

            // overrides the xml alternative profile if enables
            if (!SOSString.isEmpty(alternativeProfile)) {
                if (logger.isDebugEnabled()) {
                    logger
                        .debug(
                            "[%s][load][alternative profile][configured=%s]use from argument=%s",
                            YADEJsonArgumentsLoader.class.getSimpleName(),
                            getArgs().getAlternativeProfile().getValue(),
                            alternativeProfile);
                }
                getArgs().getAlternativeProfile().setValue(alternativeProfile);
            }

            if (logger.isDebugEnabled()) {
                logger
                    .debug(
                        "[%s][load][duration]%s",
                        YADEJsonArgumentsLoader.class.getSimpleName(),
                        SOSDate.getDuration(getArgs().getProgramStart(), Instant.now()));
            }
        } catch (YADEEngineSettingsLoadException e) {
            throw e;
        } catch (NoSuchFileException | FileNotFoundException e) {
            throw new YADEEngineSettingsLoadException(e.toString(), e, YADEReturnCode.CONFIGURATION_FILE_NOT_FOUND);
        } catch (Exception e) {
            throw new YADEEngineSettingsLoadException(e.toString(), e, YADEReturnCode.CONFIGURATION_ERROR);
        } finally {
            clear();
        }
        return this;
    }

    /** Re-parses the XML configuration to load alternative profile. <br />
     * Reasons:
     * <ul>
     * <li>The DOM tree is released after the initial parsing to minimize memory usage.</li>
     * <li>Alternative profile(s) is only required if a connection error occurs for the current source or target profile.</li>
     * <li>Re-parsing is inexpensive because the XML file is local and remains small (even with around 1.000 profiles it is approximately 1 MB).</li>
     * <li>This avoids keeping the complete DOM tree in memory during normal execution.</li>
     * </ul>
     */
    @Override
    public AYADEArgumentsLoader loadAlternativeProfile(ISOSLogger logger, AYADEArgumentsLoader previousArgsLoader)
            throws YADEEngineSettingsLoadException {
        if (previousArgsLoader.getArgs().getAlternativeProfile().isEmpty()) {
            throw new YADEEngineSettingsLoadException("Missing " + YADEArguments.STARTUP_ARG_ALTERNATIVE_PROFILE,
                    YADEReturnCode.MISSING_REQUIRED_ARGUMENT);
        }
        if (previousArgsLoader.profileEqualsAlternativeProfile()) {
            previousArgsLoader.getArgs().getAlternativeProfile().setValue(null);
            throw new YADEEngineSettingsLoadException("The profile and the alternative profile are identical - " + previousArgsLoader
                .getArgs()
                .getProfile()
                .getValue(), YADEReturnCode.CONFIGURATION_ERROR);
        }

        YADEJsonArgumentsLoader argsLoader = new YADEJsonArgumentsLoader();

        argsLoader.getArgs().getSettings().setValue(previousArgsLoader.getArgs().getSettings().getValue());
        argsLoader.getArgs().getProfile().setValue(previousArgsLoader.getArgs().getAlternativeProfile().getValue());
        argsLoader.getArgs().getAlternativeProfile().setValue(null);
        argsLoader.setVisitedProfile(previousArgsLoader, argsLoader.getArgs().getProfile().getValue());

        try {
            argsLoader.getArgs().programStart();

            FileTransferProfile ftP = OBJECT_MAPPER.readValue(argsLoader.getArgs().getSettings().getValue().toFile(), FileTransferProfile.class);
            AlternativeProfiles alternativeProfiles = ftP.getSettings().getAlternativeProfiles();
            if (alternativeProfiles == null) {
                throw new YADEEngineSettingsLoadException("[" + argsLoader.getArgs().getSettings().getValue() + "][alternative profile=" + argsLoader
                    .getArgs()
                    .getProfile()
                    .getValue() + "]not found", YADEReturnCode.PROFILE_NOT_FOUND);
            }
            Profile p = alternativeProfiles.getAdditionalProperties().get(argsLoader.getArgs().getProfile().getValue());
            if (p == null) {
                throw new YADEEngineSettingsLoadException("[" + argsLoader.getArgs().getSettings().getValue() + "][alternative profile=" + argsLoader
                    .getArgs()
                    .getProfile()
                    .getValue() + "]not found", YADEReturnCode.PROFILE_NOT_FOUND);
            }

            argsLoader.setVarReplacer(previousArgsLoader.getVarReplacer());
            YADEJsonGeneralHelper.parse(logger, argsLoader, ftP);
            YADEJsonProfileHelper.parse(logger, argsLoader, ftP, p);

            if (logger.isDebugEnabled()) {
                logger
                    .debug(
                        "[%s][load][duration]%s",
                        YADEJsonArgumentsLoader.class.getSimpleName(),
                        SOSDate.getDuration(argsLoader.getArgs().getProgramStart(), Instant.now()));
            }

        } catch (YADEEngineSettingsLoadException e) {
            throw e;
        } catch (FileNotFoundException e) {
            throw new YADEEngineSettingsLoadException(e.toString(), e, YADEReturnCode.CONFIGURATION_FILE_NOT_FOUND);
        } catch (Exception e) {
            throw new YADEEngineSettingsLoadException(e.toString(), e, YADEReturnCode.CONFIGURATION_ERROR);
        } finally {
            argsLoader.clear();
        }
        return argsLoader;
    }

    private void clear() {
        if (getArgs().getAlternativeProfile().isEmpty()) {
            setVarReplacer(null);
            clearVisitedProfiles();
        }
    }

}
