package com.sos.joc.classes.filetransfer.updaters.fragments;

import java.util.List;
import java.util.Set;

import com.sos.commons.hibernate.exception.SOSHibernateException;
import com.sos.commons.util.SOSCollection;
import com.sos.inventory.model.filetransfer.fragments.protocol.SmbFragment;
import com.sos.inventory.model.filetransfer.profile.Source;
import com.sos.inventory.model.filetransfer.profile.Target;
import com.sos.inventory.model.filetransfer.profile.fragments.SmbFragmentRef;
import com.sos.joc.Globals;
import com.sos.joc.classes.filetransfer.FileTransferHelper;
import com.sos.joc.db.inventory.DBItemInventoryConfiguration;
import com.sos.joc.db.inventory.InventoryDBLayer;

public class SmbFragmentRefsUpdater extends AProtocolOrProfileFragmentRefsUpdater<SmbFragment, SmbFragmentRef> {

    @Override
    protected String getLogPrefix() {
        return "updateSmbRefs";
    }

    @Override
    protected String getLogObjectName() {
        return "smbFragment";
    }

    @Override
    protected SmbFragment readAlternative(DBItemInventoryConfiguration c) throws Exception {
        return Globals.objectMapper.readValue(c.getContent(), SmbFragment.class);
    }

    @Override
    protected List<String> getAlternativeNames(SmbFragment f) {
        return f.getAlternativeFragmentNames();
    }

    @Override
    protected boolean needsUpdateAlternativeName(SmbFragment f, String oldName) {
        if (SOSCollection.isEmpty(f.getAlternativeFragmentNames())) {
            return false;
        }
        return f.getAlternativeFragmentNames().stream().anyMatch(e -> e.equalsIgnoreCase(oldName));
    }

    @Override
    protected void setAlternativeName(SmbFragment f, String oldName, String newName) {
        if (SOSCollection.isEmpty(f.getAlternativeFragmentNames())) {
            return;
        }
        f.getAlternativeFragmentNames().replaceAll(n -> oldName.equalsIgnoreCase(n) ? newName : n);
    }

    @Override
    protected List<DBItemInventoryConfiguration> getAlternatives(InventoryDBLayer dbLayer, String name) throws SOSHibernateException {
        return dbLayer.getUsedFileTransferSmbFragmentAlternatives(name);
    }

    @Override
    protected void updateOtherTypesAlternatives(InventoryDBLayer dbLayer, DBItemInventoryConfiguration config, String newName,
            List<DBItemInventoryConfiguration> items, Set<String> events) throws Exception {

    }

    @Override
    protected List<DBItemInventoryConfiguration> getReferencedIn(InventoryDBLayer dbLayer, String name) throws SOSHibernateException {
        return dbLayer.getUsedFileTransferProfilesBySmbFragmentName(name);
    }

    @Override
    protected boolean hasSourceFragmentRef(Source source) {
        return FileTransferHelper.isSourceFragmentSmb(source);
    }

    @Override
    protected boolean hasTargetFragmentRef(Target target) {
        return FileTransferHelper.isTargetFragmentSmb(target);
    }

    @Override
    protected SmbFragmentRef getSourceFragmentRef(Source source) {
        return source.getFragment().getSmb();
    }

    @Override
    protected SmbFragmentRef getTargetFragmentRef(Target target) {
        return target.getFragment().getSmb();
    }

    @Override
    protected String getRefName(SmbFragmentRef f) {
        return f.getName();
    }

    @Override
    protected void setRefName(SmbFragmentRef f, String newName) {
        f.setName(newName);
    }
}