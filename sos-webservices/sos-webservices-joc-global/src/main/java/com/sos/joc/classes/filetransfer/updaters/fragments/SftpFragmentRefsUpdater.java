package com.sos.joc.classes.filetransfer.updaters.fragments;

import java.util.List;

import com.sos.commons.hibernate.exception.SOSHibernateException;
import com.sos.commons.util.SOSCollection;
import com.sos.inventory.model.filetransfer.fragments.protocol.SftpFragment;
import com.sos.inventory.model.filetransfer.profile.Source;
import com.sos.inventory.model.filetransfer.profile.Target;
import com.sos.inventory.model.filetransfer.profile.fragments.SftpFragmentRef;
import com.sos.joc.Globals;
import com.sos.joc.classes.filetransfer.FileTransferHelper;
import com.sos.joc.db.inventory.DBItemInventoryConfiguration;
import com.sos.joc.db.inventory.InventoryDBLayer;

public class SftpFragmentRefsUpdater extends AProtocolOrProfileFragmentRefsUpdater<SftpFragment, SftpFragmentRef> {

    @Override
    protected String getLogPrefix() {
        return "updateSftpRefs";
    }

    @Override
    protected String getLogObjectName() {
        return "sftpFragment";
    }

    @Override
    protected SftpFragment readAlternative(DBItemInventoryConfiguration c) throws Exception {
        return Globals.objectMapper.readValue(c.getContent(), SftpFragment.class);
    }

    @Override
    protected List<String> getAlternativeNames(SftpFragment f) {
        return f.getAlternativeFragmentNames();
    }

    @Override
    protected boolean needsUpdateAlternativeName(SftpFragment f, String newName) {
        if (SOSCollection.isEmpty(f.getAlternativeFragmentNames())) {
            return false;
        }
        return f.getAlternativeFragmentNames().stream().noneMatch(e -> e.equalsIgnoreCase(newName));
    }

    @Override
    protected void setAlternativeName(SftpFragment f, String oldName, String newName) {
        if (SOSCollection.isEmpty(f.getAlternativeFragmentNames())) {
            return;
        }
        f.getAlternativeFragmentNames().replaceAll(n -> oldName.equalsIgnoreCase(n) ? newName : n);
    }

    @Override
    protected List<DBItemInventoryConfiguration> getAlternatives(InventoryDBLayer dbLayer, String name) throws SOSHibernateException {
        return dbLayer.getUsedFileTransferSftpFragmentAlternatives(name);
    }

    @Override
    protected List<DBItemInventoryConfiguration> getReferencedIn(InventoryDBLayer dbLayer, String name) throws SOSHibernateException {
        return dbLayer.getUsedFileTransferProfilesBySftpFragmentName(name);
    }

    @Override
    protected boolean hasSourceFragmentRef(Source source) {
        return FileTransferHelper.isSourceFragmentSftp(source);
    }

    @Override
    protected boolean hasTargetFragmentRef(Target target) {
        return FileTransferHelper.isTargetFragmentSftp(target);
    }

    @Override
    protected SftpFragmentRef getSourceFragmentRef(Source source) {
        return source.getFragment().getSftp();
    }

    @Override
    protected SftpFragmentRef getTargetFragmentRef(Target target) {
        return target.getFragment().getSftp();
    }

    @Override
    protected String getRefName(SftpFragmentRef f) {
        return f.getName();
    }

    @Override
    protected void setRefName(SftpFragmentRef f, String newName) {
        f.setName(newName);
    }
}