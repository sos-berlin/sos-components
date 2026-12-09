package com.sos.joc.cluster.configuration.globals;

import com.sos.joc.cluster.configuration.globals.common.AConfigurationSection;
import com.sos.joc.cluster.configuration.globals.common.ConfigurationEntry;
import com.sos.joc.model.configuration.globals.GlobalSettingsSectionValueType;

public class ConfigurationGlobalsCertificate extends AConfigurationSection {

    //name of the role for kiosk mode
    private ConfigurationEntry sslCertExpiration = new ConfigurationEntry("ssl_certificate_expiration", "30",
            GlobalSettingsSectionValueType.NONNEGATIVEINTEGER);
    private ConfigurationEntry signingCertExpiration = new ConfigurationEntry("signing_certificate_expiration", "60",
            GlobalSettingsSectionValueType.NONNEGATIVEINTEGER);

    public ConfigurationGlobalsCertificate() {
        int index = -1;
        sslCertExpiration.setOrdering(++index);
        signingCertExpiration.setOrdering(++index);
    }

    public ConfigurationEntry getSslCertExpiration() {
        return sslCertExpiration;
    }

    public ConfigurationEntry getSigningCertExpiration() {
        return signingCertExpiration;
    }

}
