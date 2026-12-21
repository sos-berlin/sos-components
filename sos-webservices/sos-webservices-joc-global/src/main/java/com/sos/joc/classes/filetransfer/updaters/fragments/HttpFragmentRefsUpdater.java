package com.sos.joc.classes.filetransfer.updaters.fragments;

import java.util.List;
import java.util.Set;

import com.sos.commons.hibernate.exception.SOSHibernateException;
import com.sos.commons.util.SOSCollection;
import com.sos.inventory.model.filetransfer.fragments.protocol.HttpFragment;
import com.sos.inventory.model.filetransfer.profile.Source;
import com.sos.inventory.model.filetransfer.profile.Target;
import com.sos.inventory.model.filetransfer.profile.fragments.HttpFragmentRef;
import com.sos.joc.Globals;
import com.sos.joc.classes.filetransfer.FileTransferHelper;
import com.sos.joc.db.inventory.DBItemInventoryConfiguration;
import com.sos.joc.db.inventory.InventoryDBLayer;

public class HttpFragmentRefsUpdater extends AProtocolOrProfileFragmentRefsUpdater<HttpFragment, HttpFragmentRef> {

    @Override
    protected String getLogPrefix() {
        return "updateHttpRefs";
    }

    @Override
    protected String getLogObjectName() {
        return "httpFragment";
    }

    @Override
    protected HttpFragment readAlternative(DBItemInventoryConfiguration c) throws Exception {
        return Globals.objectMapper.readValue(c.getContent(), HttpFragment.class);
    }

    @Override
    protected List<String> getAlternativeNames(HttpFragment f) {
        return f.getAlternativeFragmentNames();
    }

    @Override
    protected boolean needsUpdateAlternativeName(HttpFragment f, String oldName) {
        if (SOSCollection.isEmpty(f.getAlternativeFragmentNames())) {
            return false;
        }
        return f.getAlternativeFragmentNames().stream().anyMatch(e -> e.equalsIgnoreCase(oldName));
    }

    @Override
    protected void setAlternativeName(HttpFragment f, String oldName, String newName) {
        if (SOSCollection.isEmpty(f.getAlternativeFragmentNames())) {
            return;
        }
        f.getAlternativeFragmentNames().replaceAll(n -> oldName.equalsIgnoreCase(n) ? newName : n);
    }

    @Override
    protected List<DBItemInventoryConfiguration> getAlternatives(InventoryDBLayer dbLayer, String name) throws SOSHibernateException {
        return dbLayer.getUsedFileTransferHttpFragmentAlternatives(name);
    }

    @Override
    protected void updateOtherTypesAlternatives(InventoryDBLayer dbLayer, DBItemInventoryConfiguration config, String newName,
            List<DBItemInventoryConfiguration> items, Set<String> events) throws Exception {

    }

    @Override
    protected List<DBItemInventoryConfiguration> getReferencedIn(InventoryDBLayer dbLayer, String name) throws SOSHibernateException {
        return dbLayer.getUsedFileTransferProfilesByHttpFragmentName(name);
    }

    @Override
    protected boolean hasSourceFragmentRef(Source source) {
        return FileTransferHelper.isSourceFragmentHttp(source);
    }

    @Override
    protected boolean hasTargetFragmentRef(Target target) {
        return FileTransferHelper.isTargetFragmentHttp(target);
    }

    @Override
    protected HttpFragmentRef getSourceFragmentRef(Source source) {
        return source.getFragment().getHttp();
    }

    @Override
    protected HttpFragmentRef getTargetFragmentRef(Target target) {
        return target.getFragment().getHttp();
    }

    @Override
    protected String getRefName(HttpFragmentRef f) {
        return f.getName();
    }

    @Override
    protected void setRefName(HttpFragmentRef f, String newName) {
        f.setName(newName);
    }
}