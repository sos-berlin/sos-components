package com.sos.joc.classes.filetransfer.updaters.fragments;

import java.util.List;
import java.util.Set;

import com.sos.commons.hibernate.exception.SOSHibernateException;
import com.sos.inventory.model.filetransfer.fragments.protocol.JumpFragment;
import com.sos.inventory.model.filetransfer.profile.Source;
import com.sos.inventory.model.filetransfer.profile.Target;
import com.sos.joc.Globals;
import com.sos.joc.db.inventory.DBItemInventoryConfiguration;
import com.sos.joc.db.inventory.InventoryDBLayer;

/** JumpFragment alternative names are handled by the SftpFragmentRefsUpdater.updateOtherTypesAlternatives */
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
        return null;
    }

    @Override
    protected boolean needsUpdateAlternativeName(JumpFragment f, String oldName) {
        return false;
    }

    @Override
    protected void setAlternativeName(JumpFragment f, String oldName, String newName) {

    }

    @Override
    protected List<DBItemInventoryConfiguration> getAlternatives(InventoryDBLayer dbLayer, String name) throws SOSHibernateException {
        return null;
    }

    @Override
    protected void updateOtherTypesAlternatives(InventoryDBLayer dbLayer, DBItemInventoryConfiguration config, String newName,
            List<DBItemInventoryConfiguration> items, Set<String> events) throws Exception {

    }

    @Override
    protected List<DBItemInventoryConfiguration> getReferencedIn(InventoryDBLayer dbLayer, String name) throws SOSHibernateException {
        return dbLayer.getUsedFileTransferFragmentsByJumpFragmentName(name);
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