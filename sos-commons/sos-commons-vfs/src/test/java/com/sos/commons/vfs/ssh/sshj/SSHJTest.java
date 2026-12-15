package com.sos.commons.vfs.ssh.sshj;

import org.junit.Ignore;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sos.commons.util.proxy.ProxyConfig;
import com.sos.commons.util.proxy.ProxyConfigArguments;
import com.sos.commons.util.proxy.socket.ProxySocketFactory;

import net.schmizz.sshj.Config;
import net.schmizz.sshj.DefaultConfig;
import net.schmizz.sshj.SSHClient;
import net.schmizz.sshj.connection.channel.direct.Session;
import net.schmizz.sshj.transport.verification.PromiscuousVerifier;

public class SSHJTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(SSHJTest.class);

    private static final int DEFAULT_CONNECT_TIMEOUT = 0;
    private int connectTimeout = DEFAULT_CONNECT_TIMEOUT;
    private int timeout = 0;

    @Ignore
    @Test
    public void test() throws Exception {

        Config config = new DefaultConfig();
        SSHClient client = new SSHClient(config);
        Session session = null;

        String host = "localhost";
        String user = "user";
        String authKey = "C://id_rsa.ppk";

        ProxyConfigArguments proxyArgs = new ProxyConfigArguments();
        proxyArgs.getType().setValue(java.net.Proxy.Type.HTTP);
        proxyArgs.getHost().setValue("proxy_host");
        proxyArgs.getPort().setValue(3128);
        proxyArgs.getUser().setValue("proxy_user");
        proxyArgs.getPassword().setValue("12345");
        boolean useProxy = false;

        try {
            client.addHostKeyVerifier(new PromiscuousVerifier());

            client.loadKnownHosts();
            client.useCompression();

            client.setTimeout(timeout); // socket.setSoTimeout
            client.setConnectTimeout(connectTimeout);// socket.connect

            if (useProxy) {
                client.setSocketFactory(new ProxySocketFactory(ProxyConfig.createInstance(proxyArgs)));
            }

            client.connect(host);

            client.authPublickey(user, authKey);
            session = client.startSession();
        } catch (Exception e) {
            LOGGER.error(e.toString(), e);
            throw e;
        } finally {
            if (session != null) {
                session.close();
            }
            client.close();
        }
    }

    @Ignore
    @Test
    public void testRename() throws Exception {

        Config config = new DefaultConfig();
        SSHClient client = new SSHClient(config);
        Session session = null;

        String host = "127.0.0.1";
        int port = 2222;
        String user = "test";
        String password = "test123";

        try {
            client.addHostKeyVerifier(new PromiscuousVerifier());

            client.loadKnownHosts();
            client.useCompression();

            client.setTimeout(timeout); // socket.setSoTimeout
            client.setConnectTimeout(connectTimeout);// socket.connect

            client.connect(host, port);

            client.authPassword(user, password);
            session = client.startSession();

            SSHJProviderUtils.rename(client.newSFTPClient(), "1.txt", "2.txt");

        } catch (Exception e) {
            LOGGER.error(e.toString(), e);
            throw e;
        } finally {
            if (session != null) {
                session.close();
            }
            client.close();
        }
    }
}
