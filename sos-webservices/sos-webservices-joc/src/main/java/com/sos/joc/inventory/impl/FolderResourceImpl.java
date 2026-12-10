package com.sos.joc.inventory.impl;

import java.util.List;
import java.util.Optional;

import com.sos.auth.records.AuthFolders;
import com.sos.joc.Globals;
import com.sos.joc.classes.JOCDefaultResponse;
import com.sos.joc.classes.inventory.JocInventory;
import com.sos.joc.exceptions.JocNotImplementedException;
import com.sos.joc.inventory.impl.common.AReadFolder;
import com.sos.joc.inventory.resource.IFolderResource;
import com.sos.joc.model.audit.CategoryType;
import com.sos.joc.model.inventory.common.ConfigurationType;
import com.sos.joc.model.inventory.common.RequestFolder;
import com.sos.joc.model.inventory.common.ResponseFolder;
import com.sos.schema.JsonValidator;

import jakarta.ws.rs.Path;

@Path(JocInventory.APPLICATION_PATH)
public class FolderResourceImpl extends AReadFolder implements IFolderResource {
    
    // if forInventory == false then only Workflows and Schedules are supported
    private static final List<ConfigurationType> supportedObjectTypes = List.of(ConfigurationType.WORKFLOW, ConfigurationType.SCHEDULE); 

    @Override
    public JOCDefaultResponse readFolder(final String accessToken, byte[] inBytes) {
        try {
            inBytes = initLogging(IMPL_PATH, inBytes, accessToken, CategoryType.INVENTORY);
            JsonValidator.validateFailFast(inBytes, RequestFolder.class);
            RequestFolder in = Globals.objectMapper.readValue(inBytes, RequestFolder.class);
            
            in.setPath(normalizeFolder(in.getPath()));
            JOCDefaultResponse response = null;
            AuthFolders authFolders = new AuthFolders(Optional.empty(), Optional.empty());
            if (!in.getForInventory()) {
                String controllerId = in.getControllerId();
                checkRequiredParameter("controllerId", controllerId);
                List<ConfigurationType> objTypes = in.getObjectTypes();
                if (objTypes == null) {
                    objTypes = supportedObjectTypes;
                } else {
                    objTypes.retainAll(supportedObjectTypes);
                    if (objTypes.isEmpty()) {
                        throw new JocNotImplementedException("Only objectTypes SCHEDULE and WORKFLOW are supported if \"forInventory\":false");
                    }
                }
                in.setObjectTypes(objTypes);
                in.setOnlyValidObjects(false);

                authFolders = getPermittedFoldersByControllerPermissions(controllerId, getControllerPermissionsPredicate()
                    .getWorkflows().getView().or(getControllerPermissionsPredicate().getOrders().getView()));
                response = checkPermissions(in, getBasicJocPermissions().getDailyPlan().getView() || getBasicJocPermissions().getFileTransfer()
                    .getView() || getBasicControllerPermissions(controllerId).getOrders().getView(), authFolders);

            } else {
                authFolders = getPermittedFoldersByJocPermissions(getJocPermissionsPredicate().getInventory().getView());
                response = checkPermissions(in, getBasicJocPermissions().getInventory().getView(), authFolders);
            }
            
            if (response == null) {
                ResponseFolder folder = readFolder(in, IMPL_PATH, authFolders);
                folder.setDeploymentDescriptors(null);
                response = responseStatus200(Globals.objectMapper.writeValueAsBytes(folder));
            }
            return response;
        } catch (Exception e) {
            return responseStatusJSError(e);
        }
    }

    @Override
    public JOCDefaultResponse readTrashFolder(final String accessToken, byte[] inBytes) {
        try {
            inBytes = initLogging(TRASH_IMPL_PATH, inBytes, accessToken, CategoryType.INVENTORY);
            JsonValidator.validateFailFast(inBytes, RequestFolder.class);
            RequestFolder in = Globals.objectMapper.readValue(inBytes, RequestFolder.class);
            
            in.setPath(normalizeFolder(in.getPath()));
            AuthFolders authFolders = getPermittedFoldersByJocPermissions(getJocPermissionsPredicate().getInventory().getView());
            
            JOCDefaultResponse response = checkPermissions(in, getBasicJocPermissions().getInventory().getView(), authFolders);
            if (response == null) {
                ResponseFolder folder = readFolder(in, TRASH_IMPL_PATH, authFolders);
                folder.setDeploymentDescriptors(null);
                response = responseStatus200(Globals.objectMapper.writeValueAsBytes(folder));
            }
            return response;
        } catch (Exception e) {
            return responseStatusJSError(e);
        }
    }

}
