package com.sos.joc.classes.filetransfer.updaters.fragments;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sos.commons.hibernate.exception.SOSHibernateException;
import com.sos.commons.util.SOSCollection;
import com.sos.commons.util.SOSString;
import com.sos.inventory.model.filetransfer.FileTransferProfile;
import com.sos.inventory.model.filetransfer.profile.Source;
import com.sos.inventory.model.filetransfer.profile.Target;
import com.sos.inventory.model.job.Job;
import com.sos.inventory.model.workflow.Workflow;
import com.sos.joc.Globals;
import com.sos.joc.classes.filetransfer.FileTransferHelper;
import com.sos.joc.classes.inventory.JocInventory;
import com.sos.joc.db.inventory.DBItemInventoryConfiguration;
import com.sos.joc.db.inventory.InventoryDBLayer;

public class ProfileRefsUpdater extends AProtocolOrProfileFragmentRefsUpdater<FileTransferProfile, String> {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProfileRefsUpdater.class);

    @Override
    protected String getLogPrefix() {
        return "updateProfileRefs";
    }

    @Override
    protected String getLogObjectName() {
        return "profile";
    }

    @Override
    public void update(InventoryDBLayer dbLayer, DBItemInventoryConfiguration config, String newName, List<DBItemInventoryConfiguration> items,
            Set<String> events) throws Exception {
        // 1) Alternative profiles etc
        super.update(dbLayer, config, newName, items, events);

        // 2) Workflows
        updateWorkflows(dbLayer, config, newName, items, events);

    }

    @Override
    protected FileTransferProfile readAlternative(DBItemInventoryConfiguration c) throws Exception {
        return FileTransferHelper.toFileTransferProfile(c.getContent());
    }

    @Override
    protected List<String> getAlternativeNames(FileTransferProfile f) {
        if (f.getProfile() == null || SOSString.isEmpty(f.getProfile().getAlternativeProfileName())) {
            return null;
        }
        return Collections.singletonList(f.getProfile().getAlternativeProfileName());
    }

    @Override
    protected boolean needsUpdateAlternativeName(FileTransferProfile f, String oldName) {
        if (f.getProfile() == null || SOSString.isEmpty(f.getProfile().getAlternativeProfileName())) {
            return false;
        }
        return f.getProfile().getAlternativeProfileName().equalsIgnoreCase(oldName);
    }

    @Override
    protected void setAlternativeName(FileTransferProfile f, String oldName, String newName) {
        if (f.getProfile() == null) {
            return;
        }
        f.getProfile().setAlternativeProfileName(newName);
    }

    @Override
    protected List<DBItemInventoryConfiguration> getAlternatives(InventoryDBLayer dbLayer, String name) throws SOSHibernateException {
        return dbLayer.getUsedFileTransferProfileAlternatives(name);
    }

    @Override
    protected void updateOtherTypesAlternatives(InventoryDBLayer dbLayer, DBItemInventoryConfiguration config, String newName,
            List<DBItemInventoryConfiguration> items, Set<String> events) throws Exception {

    }

    private void updateWorkflows(InventoryDBLayer dbLayer, DBItemInventoryConfiguration config, String newName,
            List<DBItemInventoryConfiguration> items, Set<String> events) throws Exception {
        Set<DBItemInventoryConfiguration> workflows = dbLayer.getUsedWorkflowsByFileTransferProfileName(config.getName());
        if (SOSCollection.isEmpty(workflows)) {
            return;
        }

        boolean isDebugEnabled = LOGGER.isDebugEnabled();
        for (DBItemInventoryConfiguration c : workflows) {
            Workflow w = Globals.objectMapper.readValue(c.getContent(), Workflow.class);
            if (w.getJobs() == null || SOSCollection.isEmpty(w.getJobs().getAdditionalProperties())) {
                continue;
            }

            boolean changed = false;
            for (Map.Entry<String, Job> entry : w.getJobs().getAdditionalProperties().entrySet()) {
                Job j = entry.getValue();
                if (j.getFileTransfer() != null && !SOSString.isEmpty(j.getFileTransfer().getProfileName()) && j
                    .getFileTransfer()
                    .getProfileName()
                    .equals(config.getName())) {
                    j.getFileTransfer().setProfileName(newName);
                    changed = true;

                    if (isDebugEnabled) {
                        // @formatter:off
                        LOGGER.debug(String.format(
                            "[%s][%s][workflow=%s][job=%s, fileTransferProfileName=%s]new name=%s",
                            getLogPrefix(),
                            config.getTypeAsEnum(),
                            c.getPath(),
                            entry.getKey(),
                            j.getFileTransfer().getProfileName(),
                            newName));
                        // @formatter:on
                    }

                }
            }
            if (!changed) {
                continue;
            }

            c.setContent(Globals.objectMapper.writeValueAsString(w));
            c.setDeployed(false);
            int i = items.indexOf(c);
            if (i != -1) {
                items.get(i).setContent(c.getContent());
                items.get(i).setDeployed(false);
            } else {
                JocInventory.updateConfiguration(dbLayer, c);
                events.add(c.getFolder());
            }
        }
    }

    @Override
    protected List<DBItemInventoryConfiguration> getReferencedIn(InventoryDBLayer dbLayer, String name) throws SOSHibernateException {
        return null;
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
        return null;
    }

    @Override
    protected void setRefName(String f, String newName) {
    }

}