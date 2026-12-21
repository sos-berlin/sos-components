package com.sos.yade.engine.commons.arguments.loaders.xml;

import java.nio.file.Path;
import java.time.Instant;

import org.junit.Ignore;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sos.commons.util.SOSDate;
import com.sos.commons.util.loggers.base.ISOSLogger;
import com.sos.commons.util.loggers.impl.Slf4jLogger;
import com.sos.yade.engine.commons.arguments.loaders.AYADEArgumentsLoader;
import com.sos.yade.engine.commons.helpers.YADEArgumentsHelper;

public class YADEXMLArgumentsLoaderTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(YADEXMLArgumentsLoaderTest.class);

    @Ignore
    @Test
    public void test() {

        try {
            String settingsFile = "xyz";
            String profile = "xyz";
            String alternativeProfile = "";

            Instant start = Instant.now();
            AYADEArgumentsLoader argsLoader = AYADEArgumentsLoader.createInstance(Path.of(settingsFile), System.getenv(), true, true);
            argsLoader.load(new Slf4jLogger(), profile, alternativeProfile);
            LOGGER.info("[duration]" + SOSDate.getDuration(start, Instant.now()));

            ISOSLogger logger = new Slf4jLogger();
            LOGGER.info(YADEArgumentsHelper.toString(logger, "[YADE]", argsLoader.getArgs()));
            LOGGER.info(YADEArgumentsHelper.toString(logger, "[CLIENT]", argsLoader.getClientArgs()));
            LOGGER.info(YADEArgumentsHelper.toString(logger, "[SOURCE]", argsLoader.getSourceArgs()));
            LOGGER.info(YADEArgumentsHelper.toString(logger, "[TARGET]", argsLoader.getTargetArgs()));
        } catch (Throwable e) {
            LOGGER.error(e.toString(), e);
        }
    }

}
