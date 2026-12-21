package com.sos.yade.engine;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.Ignore;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sos.commons.util.loggers.base.ISOSLogger;
import com.sos.commons.util.loggers.impl.Slf4jLogger;
import com.sos.commons.vfs.commons.file.ProviderFile;
import com.sos.yade.engine.commons.arguments.loaders.AYADEArgumentsLoader;

public class YADEEngineTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(YADEEngineTest.class);

    @Ignore
    @Test
    public void test() {
        resetSystemProperties();
        // System.setProperty("jdk.internal.httpclient.disableHostnameVerification", Boolean.TRUE.toString());

        Path settings = Path.of("src/test/resources/json/settings_sftp.json");
        String profile = "ft_jr_profile";

        String alternativeProfile = "";
        Map<String, String> map = System.getenv();
        boolean settingsReplacerCaseSensitive = true;
        boolean settingsReplacerKeepUnresolved = true;
        int parallelism = 1;
        try {
            ISOSLogger logger = new Slf4jLogger();

            // Load Arguments from settings file
            AYADEArgumentsLoader argsLoader = AYADEArgumentsLoader
                .createInstance(settings, map, settingsReplacerCaseSensitive, settingsReplacerKeepUnresolved)
                .load(logger, profile, alternativeProfile);

            // Set YADE parallelism from the Job Argument
            argsLoader.getArgs().getParallelism().setValue(parallelism);

            // argsLoader.getSourceArgs().applyFileList(Path.of("xyz"));

            // Execute YADE Transfer
            YADEEngine engine = new YADEEngine();
            List<ProviderFile> files = engine.execute(logger, argsLoader, true);
            LOGGER.info("[files]" + files);
        } catch (Exception e) {
            LOGGER.error(e.toString(), e);
        }
    }

    @Ignore
    @Test
    public void testConnectivityFault() {
        resetSystemProperties();
        // System.setProperty("jdk.internal.httpclient.disableHostnameVerification", Boolean.TRUE.toString());

        Path settings = Path.of("xyz");
        String profile = "xyz";

        String alternativeProfile = "";
        Map<String, String> map = System.getenv();
        boolean settingsReplacerCaseSensitive = true;
        boolean settingsReplacerKeepUnresolved = true;
        int parallelism = 1;// calculateParallelism();
        boolean simulateConnectivityFault = true;
        try {
            ISOSLogger logger = new Slf4jLogger();

            // Load Arguments from settings file
            AYADEArgumentsLoader argsLoader = AYADEArgumentsLoader
                .createInstance(settings, map, settingsReplacerCaseSensitive, settingsReplacerKeepUnresolved)
                .load(logger, profile, alternativeProfile);

            argsLoader.getArgs().getParallelism().setValue(parallelism);
            // argsLoader.getArgs().getBufferSize().setValue(128 * 1_024);

            if (simulateConnectivityFault) {
                // argsLoader.getSourceArgs().getSimConnFaults().setValue("5");
                argsLoader.getSourceArgs().getSimConnFaults().setValue("0.5;1;1;1");
                if (argsLoader.getTargetArgs() != null) {
                    // argsLoader.getTargetArgs().getSimConnFaults().setValue("0.600;1;1;1;1");
                    argsLoader.getTargetArgs().getSimConnFaults().setValue("5");
                }
            }

            // Execute YADE Transfer
            YADEEngine engine = new YADEEngine();
            List<ProviderFile> files = engine.execute(logger, argsLoader, true);
            LOGGER.info("[files]" + files);
        } catch (Throwable e) {
            LOGGER.error(e.toString(), e);
        }
    }

    @Ignore
    @Test
    public void testMain() {
        resetSystemProperties();

        // System.setProperty("jdk.tls.client.enableSessionTicketExtension", "false"); // TLSv1.2 only

        // System.setProperty("jdk.tls.allowLegacyResumption", "true");
        // System.setProperty("jdk.tls.useExtendedMasterSecret", "false");
        // System.setProperty("jdk.tls.client.enableSessionTicketExtension", "false");
        // System.setProperty("jdk.tls.client.protocols", "TLSv1.2");

        List<String> args = new ArrayList<>();
        // args.add("--settings=x");
        // 7args.add("--profile=y");
        // args.add("--alternative_profile=z");
        args.add("-h");
        YADEEngineMain.main(args.toArray(new String[0]));
    }

    private static void resetSystemProperties() {
        System.setProperty("javax.net.ssl.keyStore", "");
        System.setProperty("javax.net.ssl.keyStorePassword", "");

        System.setProperty("javax.net.ssl.trustStore", "");
        System.setProperty("javax.net.ssl.trustStorePassword", "");
    }

    @SuppressWarnings("unused")
    private static int calculateParallelism() {
        int cpuCores = Runtime.getRuntime().availableProcessors();
        int parallelism = Math.min(4, Math.max(1, cpuCores / 2));
        LOGGER.info("CpuCores=" + cpuCores + ", Parallelism=" + parallelism);
        return parallelism;
    }

}
