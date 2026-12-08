package com.sos.joc.classes.filetransfer.updaters.fragments;

import java.util.List;

import com.sos.commons.hibernate.exception.SOSHibernateException;
import com.sos.commons.util.SOSCollection;
import com.sos.inventory.model.filetransfer.fragments.protocol.JumpFragment;
import com.sos.inventory.model.filetransfer.profile.Source;
import com.sos.inventory.model.filetransfer.profile.Target;
import com.sos.joc.Globals;
import com.sos.joc.db.inventory.DBItemInventoryConfiguration;
import com.sos.joc.db.inventory.InventoryDBLayer;

public class JumpFragmentRefsUpdater extends AProtocolOrProfileFragmentRefsUpdater<JumpFragment, String> {

    @Override
    protected String getLogPrefix() {
        return "updateJumpRefs";
    }

    @Override
    protected String getLogObjectName() {
        return "jumpFragment";
    }

    @Override
    protected JumpFragment readAlternative(DBItemInventoryConfiguration c) throws Exception {
        return Globals.objectMapper.readValue(c.getContent(), JumpFragment.class);
    }

    @Override
    protected List<String> getAlternativeNames(JumpFragment f) {
        return f.getAlternativeFragmentNames();
    }

    @Override
    protected boolean needsUpdateAlternativeName(JumpFragment f, String newName) {
        if (SOSCollection.isEmpty(f.getAlternativeFragmentNames())) {
            return false;
        }
        return f.getAlternativeFragmentNames().stream().noneMatch(e -> e.equalsIgnoreCase(newName));
    }

    @Override
    protected void setAlternativeName(JumpFragment f, String oldName, String newName) {
        if (SOSCollection.isEmpty(f.getAlternativeFragmentNames())) {
            return;
        }
        f.getAlternativeFragmentNames().replaceAll(n -> oldName.equalsIgnoreCase(n) ? newName : n);
    }

    @Override
    protected List<DBItemInventoryConfiguration> getAlternatives(InventoryDBLayer dbLayer, String name) throws SOSHibernateException {
        return dbLayer.getUsedFileTransferJumpFragmentAlternatives(name);
    }

    @Override
    protected List<DBItemInventoryConfiguration> getReferencedIn(InventoryDBLayer dbLayer, String name) throws SOSHibernateException {
        return dbLayer.getUsedFileTransferFragmentsByJumpFragmentNameExcludingSelf(name);
    }

    @Override
    /** @return <code>true</code> */
    public boolean isJump() {
        return true;
    }

    @Override
    protected boolean hasSourceFragmentRef(Source source) {
        return false;
    }

    @Override
    protected boolean hasTargetFragmentRef(Target target) {
        return false;
    }

    @Override
    protected String getSourceFragmentRef(Source source) {
        return null;
    }

    @Override
    protected String getTargetFragmentRef(Target target) {
        return null;
    }

    @Override
    protected String getRefName(String f) {
        return f;
    }

    @Override
    protected void setRefName(String f, String newName) {

    }
}