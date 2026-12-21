package com.sos.joc.classes.filetransfer.updaters.fragments;

import java.util.List;
import java.util.Set;

import com.sos.commons.hibernate.exception.SOSHibernateException;
import com.sos.commons.util.SOSCollection;
import com.sos.inventory.model.filetransfer.fragments.protocol.AzureBlobStorageFragment;
import com.sos.inventory.model.filetransfer.profile.Source;
import com.sos.inventory.model.filetransfer.profile.Target;
import com.sos.inventory.model.filetransfer.profile.fragments.AzureBlobStorageFragmentRef;
import com.sos.joc.Globals;
import com.sos.joc.classes.filetransfer.FileTransferHelper;
import com.sos.joc.db.inventory.DBItemInventoryConfiguration;
import com.sos.joc.db.inventory.InventoryDBLayer;

public class AzureBlobStorageFragmentRefsUpdater extends
        AProtocolOrProfileFragmentRefsUpdater<AzureBlobStorageFragment, AzureBlobStorageFragmentRef> {

    @Override
    protected String getLogPrefix() {
        return "updateAzureBlobStorageRefs";
    }

    @Override
    protected String getLogObjectName() {
        return "azureBlobStorageFragment";
    }

    @Override
    protected AzureBlobStorageFragment readAlternative(DBItemInventoryConfiguration c) throws Exception {
        return Globals.objectMapper.readValue(c.getContent(), AzureBlobStorageFragment.class);
    }

    @Override
    protected List<String> getAlternativeNames(AzureBlobStorageFragment f) {
        return f.getAlternativeFragmentNames();
    }

    @Override
    protected boolean needsUpdateAlternativeName(AzureBlobStorageFragment f, String oldName) {
        if (SOSCollection.isEmpty(f.getAlternativeFragmentNames())) {
            return false;
        }
        return f.getAlternativeFragmentNames().stream().anyMatch(e -> e.equalsIgnoreCase(oldName));
    }

    @Override
    protected void setAlternativeName(AzureBlobStorageFragment f, String oldName, String newName) {
        if (SOSCollection.isEmpty(f.getAlternativeFragmentNames())) {
            return;
        }
        f.getAlternativeFragmentNames().replaceAll(n -> oldName.equalsIgnoreCase(n) ? newName : n);
    }

    @Override
    protected List<DBItemInventoryConfiguration> getAlternatives(InventoryDBLayer dbLayer, String name) throws SOSHibernateException {
        return dbLayer.getUsedFileTransferAzureBlobStorageFragmentAlternatives(name);
    }

    @Override
    protected void updateOtherTypesAlternatives(InventoryDBLayer dbLayer, DBItemInventoryConfiguration config, String newName,
            List<DBItemInventoryConfiguration> items, Set<String> events) throws Exception {

    }

    @Override
    protected List<DBItemInventoryConfiguration> getReferencedIn(InventoryDBLayer dbLayer, String name) throws SOSHibernateException {
        return dbLayer.getUsedFileTransferProfilesByAzureBlobStorageFragmentName(name);
    }

    @Override
    protected boolean hasSourceFragmentRef(Source source) {
        return FileTransferHelper.isSourceFragmentAzureBlobStorage(source);
    }

    @Override
    protected boolean hasTargetFragmentRef(Target target) {
        return FileTransferHelper.isTargetFragmentAzureBlobStorage(target);
    }

    @Override
    protected AzureBlobStorageFragmentRef getSourceFragmentRef(Source source) {
        return source.getFragment().getAzureBlobStorage();
    }

    @Override
    protected AzureBlobStorageFragmentRef getTargetFragmentRef(Target target) {
        return target.getFragment().getAzureBlobStorage();
    }

    @Override
    protected String getRefName(AzureBlobStorageFragmentRef f) {
        return f.getName();
    }

    @Override
    protected void setRefName(AzureBlobStorageFragmentRef f, String newName) {
        f.setName(newName);
    }
}