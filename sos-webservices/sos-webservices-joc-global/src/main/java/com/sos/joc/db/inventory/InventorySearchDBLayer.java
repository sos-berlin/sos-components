package com.sos.joc.db.inventory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sos.commons.hibernate.SOSHibernateSession;
import com.sos.commons.hibernate.exception.SOSHibernateException;
import com.sos.commons.hibernate.function.json.SOSHibernateJsonExists;
import com.sos.commons.hibernate.function.json.SOSHibernateJsonExists.JsonCaseSensitivity;
import com.sos.commons.hibernate.function.json.SOSHibernateJsonExists.JsonOperator;
import com.sos.commons.hibernate.function.json.SOSHibernateJsonExists.JsonPathType;
import com.sos.commons.hibernate.function.json.SOSHibernateJsonValue;
import com.sos.commons.hibernate.function.json.SOSHibernateJsonValue.ReturnType;
import com.sos.commons.hibernate.function.like.SOSHibernateLikePatterns;
import com.sos.commons.hibernate.function.like.SOSHibernateLikePatterns.CaseMode;
import com.sos.commons.util.SOSString;
import com.sos.inventory.model.job.JobCriticality;
import com.sos.inventory.model.schedule.Schedule;
import com.sos.inventory.model.workflow.Workflow;
import com.sos.joc.Globals;
import com.sos.joc.classes.inventory.JocInventory;
import com.sos.joc.classes.inventory.search.WorkflowSearcher;
import com.sos.joc.classes.inventory.search.WorkflowSearcher.WorkflowJob;
import com.sos.joc.db.DBLayer;
import com.sos.joc.db.inventory.items.InventoryQuickSearchItem;
import com.sos.joc.db.inventory.items.InventorySearchItem;
import com.sos.joc.model.inventory.common.ConfigurationType;
import com.sos.joc.model.inventory.search.RequestSearchAdvancedItem;
import com.sos.joc.model.inventory.search.RequestSearchReturnType;

public class InventorySearchDBLayer extends DBLayer {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = LoggerFactory.getLogger(InventorySearchDBLayer.class);

    private static final String FIND_ALL = "*";

    public InventorySearchDBLayer(SOSHibernateSession session) {
        super(session);
    }

    public List<InventoryQuickSearchItem> getQuickSearchInventoryConfigurations(Collection<RequestSearchReturnType> types, String search)
            throws SOSHibernateException {
        return getQuickSearchInventoryConfigurations(
            requestSearchReturnTypesToConfigurationTypeIntValues(types),
            search,
            DBLayer.DBITEM_INV_CONFIGURATIONS);
    }

    public List<InventoryQuickSearchItem> getQuickSearchReleasedConfigurations(Collection<RequestSearchReturnType> types, String search)
            throws SOSHibernateException {
        return getQuickSearchInventoryConfigurations(
            requestSearchReturnTypesToConfigurationTypeIntValues(types),
            search,
            DBLayer.DBITEM_INV_RELEASED_CONFIGURATIONS);
    }

    private static List<Integer> requestSearchReturnTypesToConfigurationTypeIntValues(Collection<RequestSearchReturnType> types) {
        if (types == null) {
            return Collections.emptyList();
        }
        // NOTE: CALENDAR — JOC-2172 added legacy/tolerate support for WORKINGDAYSCALENDAR and NONWORKINGDAYSCALENDAR
        boolean hasCalendar = types.contains(RequestSearchReturnType.CALENDAR);
        Stream<RequestSearchReturnType> typesStream = types.stream().distinct();
        if (hasCalendar) {
            typesStream = typesStream.filter(r -> !r.equals(RequestSearchReturnType.CALENDAR));
        }
        List<Integer> intTypes = typesStream
            .map(RequestSearchReturnType::value)
            .map(ConfigurationType::fromValue)
            .map(ConfigurationType::intValue)
            .collect(Collectors.toList());
        if (hasCalendar) {
            intTypes.addAll(JocInventory.getCalendarTypes());
        }
        return intTypes;
    }

    private List<InventoryQuickSearchItem> getQuickSearchInventoryConfigurations(List<Integer> types, String search, String table)
            throws SOSHibernateException {
        StringBuilder hql = new StringBuilder("select path as path, type as type, folder as folder, name as name from ").append(table);
        List<String> whereClause = new ArrayList<>();
        if (types != null && !types.isEmpty()) {
            if (types.size() > 1) {
                whereClause.add("type in (:types)");
            } else {
                whereClause.add("type=:type");
            }
        } else {
            whereClause.add("type not in (:excludeTypes)");
        }
        if (SOSString.isEmpty(search) || search.equals(FIND_ALL)) {
            search = null;
        } else {
            whereClause.add("sos_like(lower(name), :search)");
        }
        if (!whereClause.isEmpty()) {
            hql.append(whereClause.stream().collect(Collectors.joining(" and ", " where ", "")));
        }

        Query<InventoryQuickSearchItem> query = getSession().createQuery(hql.toString(), InventoryQuickSearchItem.class);
        if (types != null && !types.isEmpty()) {
            if (types.size() > 1) {
                query.setParameterList("types", types);
            } else {
                query.setParameter("type", types.iterator().next());
            }
        } else {
            // @formatter:off
            query.setParameterList("excludeTypes", Arrays
                        .asList(
                            ConfigurationType.DEPLOYMENTDESCRIPTOR.intValue(),
                            ConfigurationType.DESCRIPTORFOLDER.intValue(),
                            ConfigurationType.FOLDER.intValue()));
            // @formatter:on
        }
        if (search != null) {
            // (only) on the right hand side always %
            query.setParameter("search", SOSHibernateLikePatterns.globToSqlLikeEndsWith(search, CaseMode.LOWER) + '%');
        }
        return getSession().getResultList(query);
    }

    public Stream<InventoryQuickSearchItem> getQuickSearchReleasedSchedulesWithDeployedWorkflows(String controllerId, String search,
            Collection<String> workflowNames) throws SOSHibernateException {
        StringBuilder hql = new StringBuilder("from ").append(DBLayer.DBITEM_INV_RELEASED_CONFIGURATIONS);
        hql.append(" where type=:type");
        if (!SOSString.isEmpty(search) && !search.equals(FIND_ALL)) {
            hql.append(" and sos_like(lower(name), :search) ");
        }
        Query<DBItemInventoryReleasedConfiguration> query = getSession().createQuery(hql.toString());
        query.setParameter("type", ConfigurationType.SCHEDULE.intValue());
        if (!SOSString.isEmpty(search) && !search.equals(FIND_ALL)) {
            // (only) on the right hand side always %
            query.setParameter("search", SOSHibernateLikePatterns.globToSqlLikeEndsWith(search, CaseMode.LOWER) + '%');
        }
        List<DBItemInventoryReleasedConfiguration> result = getSession().getResultList(query);
        if (result == null) {
            return Stream.empty();
        }
        Predicate<DBItemInventoryReleasedConfiguration> hasDeployedWorkflows = i -> {
            try {
                Schedule schedule = (Schedule) JocInventory.content2IJSObject(i.getContent(), ConfigurationType.SCHEDULE);
                return schedule.getWorkflowNames().stream().anyMatch(w -> workflowNames.contains(w));
            } catch (Exception e) {
                return false;
            }
        };
        Function<DBItemInventoryReleasedConfiguration, InventoryQuickSearchItem> mapper = i -> {
            InventoryQuickSearchItem searchItem = new InventoryQuickSearchItem();
            searchItem.setFolder(i.getFolder());
            searchItem.setName(i.getName());
            searchItem.setPath(i.getPath());
            return searchItem;
        };
        return result.stream().filter(hasDeployedWorkflows).map(mapper);
    }

    public List<InventorySearchItem> getBasicSearchInventoryConfigurations(RequestSearchReturnType type, String search, List<String> folders,
            List<String> tags, Boolean unDeployedUnReleaseObjects, Boolean valid) throws SOSHibernateException {

        boolean isReleasable = isReleasable(type);
        boolean searchInFolders = searchInFolders(folders);
        boolean searchInTags = tags != null && !tags.isEmpty();
        boolean onlyUnDeployedUnReleaseObjects = unDeployedUnReleaseObjects == Boolean.TRUE;

        StringBuilder hql = new StringBuilder("select mt.id as id ");
        hql.append(",mt.path as path ");
        hql.append(",mt.type as type ");
        hql.append(",mt.folder as folder ");
        hql.append(",mt.name as name ");
        hql.append(",mt.title as title ");
        hql.append(",mt.valid as valid ");
        hql.append(",mt.deleted as deleted ");
        hql.append(",mt.deployed as deployed ");
        hql.append(",mt.released as released ");
        if (isReleasable) {
            hql.append(",count(irc.id) as countReleased ");
            hql.append(",0 as countDeployed ");
            hql.append("from ").append(DBLayer.DBITEM_INV_CONFIGURATIONS).append(" mt ");
            hql.append("left join ").append(DBLayer.DBITEM_INV_RELEASED_CONFIGURATIONS).append(" irc ");
            hql.append("on mt.id=irc.cid ");
        } else {
            hql.append(",0 as countReleased ");
            hql.append(",count(dh.id) as countDeployed ");
            hql.append("from ").append(DBLayer.DBITEM_INV_CONFIGURATIONS).append(" mt ");
            hql.append("left join ").append(DBLayer.DBITEM_DEP_HISTORY).append(" dh ");
            hql.append("on mt.id=dh.inventoryConfigurationId ");
        }
        if (searchInTags) {
            hql.append("left join ").append(DBLayer.DBITEM_INV_TAGGINGS).append(" tg on tg.cid=mt.id ");
            hql.append("left join ").append(DBLayer.DBITEM_INV_TAGS).append(" t on t.id=tg.tagId ");
        }
        if (RequestSearchReturnType.CALENDAR.equals(type)) {
            hql.append("where mt.type in (:types) ");
        } else {
            hql.append("where mt.type=:type ");
        }
        if (SOSString.isEmpty(search) || search.equals(FIND_ALL)) {
            search = null;
        } else {
            hql.append("and (sos_like(lower(mt.name), :search) or sos_like(lower(mt.title), :search)) ");
        }
        if (onlyUnDeployedUnReleaseObjects) {
            if (isReleasable) {
                hql.append("and mt.released = 0 ");
            } else {
                hql.append("and mt.deployed = 0 ");
            }
            if (valid != null) {
                hql.append("and mt.valid = ").append(valid ? 1 : 0).append(" ");
            }
        }
        if (searchInFolders) {
            hql.append("and (").append(foldersHql(folders)).append(") ");
        }
        if (searchInTags) {
            if (tags.size() == 1) {
                hql.append("and t.name=:tag ");
            } else {
                hql.append("and t.name in (:tags) ");
            }
        }
        hql.append("group by mt.id,mt.path,mt.type,mt.folder,mt.name,mt.title,mt.valid,mt.deleted,mt.deployed,mt.released ");

        Query<InventorySearchItem> query = getSession().createQuery(hql.toString(), InventorySearchItem.class);
        if (RequestSearchReturnType.CALENDAR.equals(type)) {
            query.setParameterList("types", JocInventory.getCalendarTypes());
        } else {
            query.setParameter("type", ConfigurationType.valueOf(type.value()).intValue());
        }
        if (search != null) {
            query.setParameter("search", '%' + SOSHibernateLikePatterns.globToSqlLikeContains(search, CaseMode.LOWER) + '%');
        }
        if (searchInFolders) {
            foldersQueryParameters(query, folders);
        }
        if (searchInTags) {
            if (tags.size() == 1) {
                query.setParameter("tag", tags.iterator().next());
            } else {
                query.setParameterList("tags", tags);
            }
        }
        return getSession().getResultList(query);
    }

    public List<InventorySearchItem> getBasicSearchDeployedOrReleasedConfigurations(RequestSearchReturnType type, String search, List<String> folders,
            List<String> tags, String controllerId) throws SOSHibernateException {

        boolean isReleasable = isReleasable(type);
        boolean searchInFolders = searchInFolders(folders);
        boolean searchInTags = tags != null && !tags.isEmpty();

        StringBuilder hql = new StringBuilder("select ");
        if (isReleasable) {
            hql.append("mt.cid as id");
            hql.append(",mt.path as path");
            hql.append(",mt.type as type");
            hql.append(",mt.folder as folder ");
            hql.append(",mt.name as name");
            hql.append(",mt.title as title ");
            hql.append(",true as valid ");
            hql.append(",false as deleted ");
            hql.append(",false as deployed ");
            hql.append(",true as released ");
            hql.append(",1 as countReleased ");
            hql.append(",0 as countDeployed ");
            hql.append("from ").append(DBLayer.DBITEM_INV_RELEASED_CONFIGURATIONS).append(" mt ");
            if (searchInTags) {
                hql.append("left join ").append(DBLayer.DBITEM_INV_TAGGINGS).append(" tg on tg.cid=mt.cid ");
                hql.append("left join ").append(DBLayer.DBITEM_INV_TAGS).append(" t on t.id=tg.tagId ");
            }
        } else {
            hql.append("mt.inventoryConfigurationId as id");
            hql.append(",mt.path as path");
            hql.append(",mt.type as type");
            hql.append(",mt.folder as folder ");
            hql.append(",mt.name as name");
            hql.append(",mt.title as title ");
            hql.append(",mt.controllerId as controllerId ");
            hql.append(",true as valid ");
            hql.append(",false as deleted ");
            hql.append(",true as deployed ");
            hql.append(",false as released ");
            hql.append(",0 as countReleased ");
            hql.append(",1 as countDeployed ");
            hql.append("from ").append(DBLayer.DBITEM_DEP_CONFIGURATIONS).append(" mt ");
            if (searchInTags) {
                hql.append("left join ").append(DBLayer.DBITEM_INV_TAGGINGS).append(" tg on tg.cid=mt.inventoryConfigurationId ");
                hql.append("left join ").append(DBLayer.DBITEM_INV_TAGS).append(" t on t.id=tg.tagId ");
            }
        }
        if (RequestSearchReturnType.CALENDAR.equals(type)) {
            hql.append("where mt.type in (:types) ");
        } else {
            hql.append("where mt.type=:type ");
        }
        if (SOSString.isEmpty(search) || search.equals(FIND_ALL)) {
            search = null;
        } else {
            hql.append("and (sos_like(lower(mt.name), :search) or sos_like(lower(mt.title), :search)) ");
        }
        if (searchInFolders) {
            hql.append("and (").append(foldersHql(folders)).append(") ");
        }
        if (!isReleasable && !SOSString.isEmpty(controllerId)) {
            hql.append("and mt.controllerId=:controllerId ");
        } else {
            controllerId = null;
        }
        if (searchInTags) {
            if (tags.size() == 1) {
                hql.append("and t.name=:tag ");
            } else {
                hql.append("and t.name in (:tags) ");
            }
            if (isReleasable) {
                hql.append("group by mt.cid,mt.path,mt.type,mt.folder,mt.name,mt.title");
            } else {
                hql.append("group by mt.inventoryConfigurationId,mt.path,mt.type,mt.folder,mt.name,mt.title,mt.controllerId");
            }
        }

        Query<InventorySearchItem> query = getSession().createQuery(hql.toString(), InventorySearchItem.class);
        if (RequestSearchReturnType.CALENDAR.equals(type)) {
            query.setParameterList("types", JocInventory.getCalendarTypes());
        } else {
            query.setParameter("type", ConfigurationType.valueOf(type.value()).intValue());
        }
        if (search != null) {
            query.setParameter("search", '%' + SOSHibernateLikePatterns.globToSqlLikeContains(search, CaseMode.LOWER) + '%');
        }
        if (searchInFolders) {
            foldersQueryParameters(query, folders);
        }
        if (controllerId != null) {
            query.setParameter("controllerId", controllerId);
        }
        if (searchInTags) {
            if (tags.size() == 1) {
                query.setParameter("tag", tags.iterator().next());
            } else {
                query.setParameterList("tags", tags);
            }
        }
        return getSession().getResultList(query);
    }

    public String getInventoryConfigurationsContent(Long id) throws SOSHibernateException {
        StringBuilder hql = new StringBuilder("select content from ").append(DBLayer.DBITEM_INV_CONFIGURATIONS).append(" ");
        hql.append("where id=:id");

        Query<String> query = getSession().createQuery(hql.toString());
        query.setParameter("id", id);
        return query.getSingleResult();
    }

    public String getDeployedConfigurationsContent(Long id, String controllerId) throws SOSHibernateException {
        StringBuilder hql = new StringBuilder("select content from ").append(DBLayer.DBITEM_DEP_CONFIGURATIONS).append(" ");
        hql.append("where inventoryConfigurationId=:id ");
        if (controllerId != null) {
            hql.append("and controllerId=:controllerId ");
        }

        Query<String> query = getSession().createQuery(hql.toString());
        query.setParameter("id", id);
        if (controllerId != null) {
            query.setParameter("controllerId", controllerId);
        }
        List<String> l = getSession().getResultList(query);
        return l == null || l.size() == 0 ? null : l.get(0);
    }

    public List<InventorySearchItem> getAdvancedSearchInventoryConfigurations(RequestSearchReturnType type, String search,
            RequestSearchAdvancedItem advanced) throws SOSHibernateException {
        return getAdvancedSearchInventoryConfigurations(type, search, null, null, null, null, advanced);
    }

    // TODO merge all functions ...
    public List<InventorySearchItem> getAdvancedSearchInventoryConfigurations(RequestSearchReturnType type, String search, List<String> folders,
            List<String> tags, Boolean unDeployedUnReleaseObjects, Boolean valid, RequestSearchAdvancedItem advanced) throws SOSHibernateException {

        boolean isReleasable = isReleasable(type);
        boolean searchInFolders = searchInFolders(folders);
        boolean onlyUnDeployedUnReleaseObjects = unDeployedUnReleaseObjects == Boolean.TRUE;
        boolean searchInTags = tags != null && !tags.isEmpty();
        WorkflowSearchOracle oracle = createInstance(getSession());

        if (LOGGER.isDebugEnabled()) {
            // @formatter:off
            LOGGER.debug(String.format(
                            "[getAdvancedSearchInventoryConfigurations][isReleasable=%s][onlyUnDeployedUnReleaseObjects=%s]advanced=%s",
                            isReleasable,
                            onlyUnDeployedUnReleaseObjects,
                            SOSString.toString(advanced, true)));
            // @formatter:on
        }

        StringBuilder hql = new StringBuilder("select mt.id as id ");
        hql.append(",mt.path as path ");
        hql.append(",mt.type as type ");
        hql.append(",mt.folder as folder ");
        hql.append(",mt.name as name ");
        hql.append(",mt.title as title ");
        hql.append(",mt.valid as valid ");
        hql.append(",mt.deleted as deleted ");
        hql.append(",mt.deployed as deployed ");
        hql.append(",mt.released as released ");
        if (isReleasable) {
            hql.append(",count(irc.id) as countReleased ");
            hql.append(",0 as countDeployed ");
            hql.append("from ").append(DBLayer.DBITEM_INV_CONFIGURATIONS).append(" mt ");
            hql.append("left join ").append(DBLayer.DBITEM_INV_RELEASED_CONFIGURATIONS).append(" irc ");
            hql.append("on mt.id=irc.cid ");
        } else {
            hql.append(",0 as countReleased ");
            hql.append(",count(dh.id) as countDeployed ");
            hql.append("from ").append(DBLayer.DBITEM_INV_CONFIGURATIONS).append(" mt ");
            hql.append("left join ").append(DBLayer.DBITEM_DEP_HISTORY).append(" dh ");
            hql.append("on mt.id=dh.inventoryConfigurationId ");
        }
        if (searchInTags) {
            hql.append("left join ").append(DBLayer.DBITEM_INV_TAGGINGS).append(" tg on tg.cid=mt.cid ");
            hql.append("left join ").append(DBLayer.DBITEM_INV_TAGS).append(" t on t.id=tg.tagId ");
        }

        StringBuilder hqlWhere = new StringBuilder();
        if (RequestSearchReturnType.CALENDAR.equals(type)) {
            hqlWhere.append("where mt.type in (:types) ");
        } else {
            hqlWhere.append("where mt.type=:type ");
        }
        if (SOSString.isEmpty(search) || search.equals(FIND_ALL)) {
            search = null;
        } else {
            hqlWhere.append("and (sos_like(lower(mt.name), :search) or sos_like(lower(mt.title), :search)) ");
        }
        if (onlyUnDeployedUnReleaseObjects) {
            if (isReleasable) {
                hqlWhere.append("and mt.released = 0 ");
            } else {
                hqlWhere.append("and mt.deployed = 0 ");
            }
            if (valid != null) {
                hqlWhere.append("and mt.valid = ").append(valid ? 1 : 0).append(" ");
            }
        }
        if (searchInFolders) {
            hqlWhere.append("and (").append(foldersHql(folders)).append(") ");
        }
        if (searchInTags) {
            if (tags.size() == 1) {
                hqlWhere.append("and t.name=:tag ");
            } else {
                hqlWhere.append("and t.name in (:tags) ");
            }
        }

        /*------------------------*/
        String fileOrderSource = null;
        String schedule = null;
        String calendar = null;
        String workflow = null;
        Integer jobCountFrom = null;
        Integer jobCountTo = null;
        WorkflowSearchParamResult jobCriticality = null;
        WorkflowSearchParamResult agentName = null;
        WorkflowSearchParamResult jobName = null;
        boolean jobNameExactMatch = advanced.getJobNameExactMatch() != null && advanced.getJobNameExactMatch();
        String jobNameForExactMatch = SOSString.isEmpty(advanced.getJobName()) ? "" : advanced.getJobName();
        WorkflowSearchParamResult jobResource = null;
        WorkflowSearchParamResult jobTemplate = null;
        WorkflowSearchParamResult jobScript = null;
        WorkflowSearchParamResult includeScript = null;
        WorkflowSearchParamResult noticeBoard = null;
        WorkflowSearchParamResult lock = null;
        WorkflowSearchParamResult argumentName = null;
        WorkflowSearchParamResult argumentValue = null;
        WorkflowSearchParamResult envName = null;
        WorkflowSearchParamResult envValue = null;

        boolean selectSchedule = !SOSString.isEmpty(advanced.getSchedule());
        boolean selectCalendar = !SOSString.isEmpty(advanced.getCalendar());
        Integer selectCalendarOfSpecificType = getAdvancedSearchSpecificCalendarTypeValue(type, selectCalendar);
        boolean selectFileOrderSource = !SOSString.isEmpty(advanced.getFileOrderSource());
        boolean needsSearchWorkflows = needsSearchWorkflows(advanced);

        String advancedAgentName = null;
        if (!SOSString.isEmpty(advanced.getAgentName()) && !advanced.getAgentName().equals(FIND_ALL)) {
            advancedAgentName = advanced.getAgentName();
        }

        switch (type) {
        case WORKFLOW:
            hql.append("left join ").append(DBLayer.DBITEM_SEARCH_WORKFLOWS).append(" sw ");
            hql.append("on mt.id=sw.inventoryConfigurationId and mt.deployed=sw.deployed ");

            if (selectSchedule || selectCalendar) {
                hql.append("left join ").append(DBLayer.DBITEM_INV_SCHEDULE2WORKFLOWS).append(" subS2W on mt.name=subS2W.workflowName ");

                if (selectSchedule && !advanced.getSchedule().equals(FIND_ALL)) {
                    schedule = advanced.getSchedule();
                    hqlWhere.append("and sos_like(lower(subS2W.scheduleName), :schedule) ");
                } else {
                    hqlWhere.append("and subS2W.scheduleName is not null ");
                }

                if (selectCalendar) {
                    hql.append("left join ").append(DBLayer.DBITEM_INV_SCHEDULE2CALENDARS);
                    hql.append(" subS2C on subS2W.scheduleName=subS2C.scheduleName ");
                    if (!advanced.getCalendar().equals(FIND_ALL)) {
                        calendar = advanced.getCalendar();
                        hqlWhere.append("and sos_like(lower(subS2C.calendarName), :calendar) ");
                    } else {
                        hqlWhere.append("and subS2C.scheduleName is not null ");
                    }

                    if (selectCalendarOfSpecificType != null) {
                        hql.append("left join ").append(DBLayer.DBITEM_INV_CONFIGURATIONS).append(" subC ");
                        hql.append("on subC.type=").append(selectCalendarOfSpecificType).append(" ");
                        hql.append("and subC.name=subS2C.calendarName ");
                    }

                }
            }

            if (selectFileOrderSource) {
                hql.append("left join ").append(DBLayer.DBITEM_INV_CONFIGURATIONS).append(" subFos on ");
                hql.append("subFos.type=").append(ConfigurationType.FILEORDERSOURCE.intValue()).append(" ");
                hql.append("and mt.name = ");
                hql.append(SOSHibernateJsonValue.getFunction(ReturnType.SCALAR, "subFos.jsonContent", "$.workflowName")).append(" ");

                if (!advanced.getFileOrderSource().equals(FIND_ALL)) {
                    fileOrderSource = advanced.getFileOrderSource();
                    hqlWhere.append("and sos_like(lower(subFos.name), :fileOrderSource) ");
                } else {
                    hqlWhere.append("and subFos.id is not null ");
                }

                if (advancedAgentName != null) {
                    // @formatter:off
                    //agentName = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "agentName", advancedAgentName, "subFos.jsonContent", "$.agentName");
                    // @formatter:on
                    //advanced.setAgentName(null);
                }
            }
            break;
        case FILEORDERSOURCE:
        case SCHEDULE:
        case CALENDAR:
        case WORKINGDAYSCALENDAR:
        case NONWORKINGDAYSCALENDAR:
            if (!SOSString.isEmpty(advanced.getWorkflow()) && !advanced.getWorkflow().equals(FIND_ALL)) {
                workflow = advanced.getWorkflow();
            }

            switch (type) {
            case FILEORDERSOURCE:
                if (workflow != null) {
                    hqlWhere.append("and sos_like(lower(");
                    hqlWhere.append(SOSHibernateJsonValue.getFunction(ReturnType.SCALAR, "mt.jsonContent", "$.workflowName"));
                    hqlWhere.append("), :workflow) ");
                }
                if (advancedAgentName != null) {
                    // @formatter:off
                    agentName = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "agentName", advancedAgentName, "mt.jsonContent", "$.agentName");
                    // @formatter:on
                    advanced.setAgentName(null);
                }

                hql.append("left join ").append(DBLayer.DBITEM_INV_CONFIGURATIONS).append(" subW on subW.name=");
                hql.append(SOSHibernateJsonValue.getFunction(ReturnType.SCALAR, "mt.jsonContent", "$.workflowName"));
                hql.append("and subW.type=").append(ConfigurationType.WORKFLOW.intValue()).append(" ");
                hqlWhere.append("and subW.id is not null ");

                if (selectSchedule || selectCalendar) {
                    hql.append("left join ").append(DBLayer.DBITEM_INV_SCHEDULE2WORKFLOWS).append(" subS2W on subW.name=subS2W.workflowName ");

                    if (selectSchedule && !advanced.getSchedule().equals(FIND_ALL)) {
                        schedule = advanced.getSchedule();
                        hqlWhere.append("and sos_like(lower(subS2W.scheduleName), :schedule) ");
                    } else {
                        hqlWhere.append("and subS2W.scheduleName is not null ");
                    }

                    if (selectCalendar) {
                        hql.append("left join ").append(DBLayer.DBITEM_INV_SCHEDULE2CALENDARS);
                        hql.append(" subS2C on subS2W.scheduleName=subS2C.scheduleName ");
                        if (!advanced.getCalendar().equals(FIND_ALL)) {
                            calendar = advanced.getCalendar();
                            hqlWhere.append("and sos_like(lower(subS2C.calendarName), :calendar) ");
                        } else {
                            hqlWhere.append("and subS2C.scheduleName is not null ");
                        }

                        if (selectCalendarOfSpecificType != null) {
                            hql.append("left join ").append(DBLayer.DBITEM_INV_CONFIGURATIONS).append(" subC ");
                            hql.append("on subC.type=").append(selectCalendarOfSpecificType).append(" ");
                            hql.append("and subC.name=subS2C.calendarName ");
                        }
                    }
                }
                break;
            case SCHEDULE:
                if (workflow != null || selectCalendar || selectFileOrderSource || needsSearchWorkflows) {
                    hql.append("left join ").append(DBLayer.DBITEM_INV_SCHEDULE2WORKFLOWS).append(" subS2W on mt.name=subS2W.scheduleName ");
                    if (workflow != null) {
                        hqlWhere.append("and sos_like(lower(subS2W.workflowName), :workflow) ");
                    } else {
                        hqlWhere.append("and subS2W.scheduleName is not null ");
                    }

                    hql.append("left join ").append(DBLayer.DBITEM_INV_CONFIGURATIONS).append(" subW on subW.name=subS2W.workflowName ");
                    hql.append("and subW.type=").append(ConfigurationType.WORKFLOW.intValue()).append(" ");
                    hqlWhere.append("and subW.id is not null ");

                    if (selectCalendar) {
                        hql.append("left join ").append(DBLayer.DBITEM_INV_SCHEDULE2CALENDARS).append(" subS2C on mt.name=subS2C.scheduleName ");
                        if (!advanced.getCalendar().equals(FIND_ALL)) {
                            calendar = advanced.getCalendar();
                            hqlWhere.append("and sos_like(lower(subS2C.calendarName), :calendar) ");
                        } else {
                            hqlWhere.append("and subS2C.scheduleName is not null ");
                        }

                        if (selectCalendarOfSpecificType != null) {
                            hql.append("left join ").append(DBLayer.DBITEM_INV_CONFIGURATIONS).append(" subC ");
                            hql.append("on subC.type=").append(selectCalendarOfSpecificType).append(" ");
                            hql.append("and subC.name=subS2C.calendarName ");
                        }
                    }

                    if (selectFileOrderSource) {
                        hql.append("left join ").append(DBLayer.DBITEM_INV_CONFIGURATIONS).append(" subFos on ");
                        hql.append("subFos.type=").append(ConfigurationType.FILEORDERSOURCE.intValue()).append(" ");
                        hql.append("and subW.name = ");
                        hql.append(SOSHibernateJsonValue.getFunction(ReturnType.SCALAR, "subFos.jsonContent", "$.workflowName")).append(" ");

                        if (!advanced.getFileOrderSource().equals(FIND_ALL)) {
                            fileOrderSource = advanced.getFileOrderSource();
                            hqlWhere.append("and sos_like(lower(subFos.name), :fileOrderSource) ");
                        } else {
                            hqlWhere.append("and subFos.id is not null ");
                        }

                        if (advancedAgentName != null) {
                            // @formatter:off
                            agentName = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "agentName", advancedAgentName, "subFos.jsonContent", "$.agentName");
                            // @formatter:on
                            advanced.setAgentName(null);
                        }
                    }
                }
                break;
            case CALENDAR:
            case WORKINGDAYSCALENDAR:
            case NONWORKINGDAYSCALENDAR:
                if (workflow != null || selectSchedule || selectFileOrderSource || needsSearchWorkflows) {
                    hql.append("left join ").append(DBLayer.DBITEM_INV_SCHEDULE2CALENDARS).append(" subS2C on mt.name=subS2C.calendarName ");
                    hqlWhere.append("and subS2C.calendarName is not null ");

                    hql.append("left join ").append(DBLayer.DBITEM_INV_SCHEDULE2WORKFLOWS);
                    hql.append(" subS2W on subS2C.scheduleName=subS2W.scheduleName ");
                    if (workflow != null) {
                        hqlWhere.append("and sos_like(lower(subS2W.workflowName), :workflow) ");
                    } else {
                        // see selectScheduler
                        // hqlWhere.append("and subS2W.scheduleName is not null ");
                    }

                    hql.append("left join ").append(DBLayer.DBITEM_INV_CONFIGURATIONS).append(" subW on subW.name=subS2W.workflowName ");
                    hql.append("and subW.type=").append(ConfigurationType.WORKFLOW.intValue()).append(" ");
                    hqlWhere.append("and subW.id is not null ");

                    if (selectSchedule && !advanced.getSchedule().equals(FIND_ALL)) {
                        schedule = advanced.getSchedule();
                        hqlWhere.append("and sos_like(lower(subS2W.scheduleName), :schedule) ");
                    } else {
                        hqlWhere.append("and subS2W.scheduleName is not null ");
                    }

                    if (selectFileOrderSource) {
                        hql.append("left join ").append(DBLayer.DBITEM_INV_CONFIGURATIONS).append(" subFos on ");
                        hql.append("subFos.type=").append(ConfigurationType.FILEORDERSOURCE.intValue()).append(" ");
                        hql.append("and subW.name = ");
                        hql.append(SOSHibernateJsonValue.getFunction(ReturnType.SCALAR, "subFos.jsonContent", "$.workflowName")).append(" ");

                        if (!advanced.getFileOrderSource().equals(FIND_ALL)) {
                            fileOrderSource = advanced.getFileOrderSource();
                            hqlWhere.append("and sos_like(lower(subFos.name), :fileOrderSource) ");
                        }

                        if (advancedAgentName != null) {
                            // @formatter:off
                            agentName = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "agentName", advancedAgentName, "subFos.jsonContent", "$.agentName");
                            // @formatter:on
                            advanced.setAgentName(null);
                        }
                        hqlWhere.append("and subFos.id is not null ");
                    }
                }
                break;
            default:
                break;
            }

            if (needsSearchWorkflows) {
                hql.append("left join ").append(DBLayer.DBITEM_SEARCH_WORKFLOWS).append(" sw ");
                hql.append("on subW.id=sw.inventoryConfigurationId and subW.deployed=sw.deployed ");
            }
            break;
        case JOBRESOURCE:
        case NOTICEBOARD:
        case LOCK:
        case REPORT:
        default:
            // TODO
            needsSearchWorkflows = false;
            break;
        }

        if (needsSearchWorkflows) {
            // @formatter:off
            if (advanced.getJobCountFrom() != null) {
                jobCountFrom = advanced.getJobCountFrom();
                hqlWhere.append("and sw.jobsCount >= :jobCountFrom ");
            }
            if (advanced.getJobCountTo() != null) {
                jobCountTo = advanced.getJobCountTo();
                hqlWhere.append("and sw.jobsCount <= :jobCountTo ");
            }
            
            jobCriticality = setHQLAndGetParameterValue(oracle, hqlWhere, advanced.getJobCriticality());
            if (agentName == null) {
                agentName = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "agentName", advanced.getAgentName(), "sw.jobs", "$.agentIds");
            }
            if (jobNameExactMatch) {
                jobName = setHQLAndGetParameterValueExactMatch(oracle, hqlWhere, "and", "jobName", jobNameForExactMatch, "sw.jobs", "$.names");
            } else {
                jobName = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "jobName", advanced.getJobName(), "sw.jobs", "$.names");
            }
            jobResource = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "jobResources", advanced.getJobResource(), "sw.jobs", "$.jobResources");
            jobScript = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "jobScript", advanced.getJobScript(), "sw.jobsScripts", "$.scripts");
            includeScript = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "includeScript", advanced.getIncludeScript(), "sw.jobsScripts", "$.scripts");
            jobTemplate = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "jobTemplate", advanced.getJobTemplate(), "sw.jobs", "$.jobTemplates");
            noticeBoard = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "noticeBoards", advanced.getNoticeBoard(), "sw.instructions", "$.noticeBoardNames");
            lock = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "lock", advanced.getLock(), "sw.instructions", "$.lockIds");
            envName = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "envName", advanced.getEnvName(), "sw.args", "$.jobEnvNames");
            envValue = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "envValue", advanced.getEnvValue(), "sw.args", "$.jobEnvValues");
            argumentName = setHQLAndGetArgNames(oracle, hqlWhere, advanced.getArgumentName());
            argumentValue = setHQLAndGetArgValues(oracle, hqlWhere, advanced.getArgumentValue());
            // @formatter:on
        }

        hql.append(hqlWhere);
        hql.append(" group by mt.id,mt.path,mt.type,mt.folder,mt.name,mt.title,mt.valid,mt.deleted,mt.deployed,mt.released ");

        Query<InventorySearchItem> query = getSession().createQuery(hql.toString(), InventorySearchItem.class);
        if (RequestSearchReturnType.CALENDAR.equals(type)) {
            query.setParameterList("types", JocInventory.getCalendarTypes());
        } else {
            query.setParameter("type", ConfigurationType.valueOf(type.value()).intValue());
        }
        if (search != null) {
            query.setParameter("search", '%' + SOSHibernateLikePatterns.globToSqlLikeContains(search, CaseMode.LOWER) + '%');
        }
        if (searchInFolders) {
            foldersQueryParameters(query, folders);
        }
        if (searchInTags) {
            if (tags.size() == 1) {
                query.setParameter("tag", tags.iterator().next());
            } else {
                query.setParameterList("tags", tags);
            }
        }
        /*------------------------*/
        if (fileOrderSource != null) {
            query.setParameter("fileOrderSource", '%' + SOSHibernateLikePatterns.globToSqlLikeContains(fileOrderSource, CaseMode.LOWER) + '%');
        }
        if (schedule != null) {
            query.setParameter("schedule", '%' + SOSHibernateLikePatterns.globToSqlLikeContains(schedule, CaseMode.LOWER) + '%');
        }
        if (calendar != null) {
            query.setParameter("calendar", '%' + SOSHibernateLikePatterns.globToSqlLikeContains(calendar, CaseMode.LOWER) + '%');
        }
        if (workflow != null) {
            query.setParameter("workflow", '%' + SOSHibernateLikePatterns.globToSqlLikeContains(workflow, CaseMode.LOWER) + '%');
        }
        if (jobCountFrom != null) {
            query.setParameter("jobCountFrom", jobCountFrom);
        }
        if (jobCountTo != null) {
            query.setParameter("jobCountTo", jobCountTo);
        }
        if (agentName != null) {
            query.setParameter("agentName", agentName.getParamValueForLike());
        }
        if (jobName != null) {
            if (jobNameExactMatch) {
                if (oracle == null) {
                    query.setParameter("jobName", jobName.getParamValueForLike(true));
                } else {
                    query.setParameter("jobName", jobName.value);
                }
            } else {
                query.setParameter("jobName", jobName.getParamValueForLike());
            }
        }
        if (jobCriticality != null) {
            query.setParameter("jobCriticality", jobCriticality.getParamValueForLike());
        }
        if (jobResource != null) {
            query.setParameter("jobResources", jobResource.getParamValueForLike());
        }
        if (jobScript != null) {
            query.setParameter("jobScript", jobScript.getParamValueForLike());
        }
        if (includeScript != null) {
            query.setParameter("includeScript", includeScript.getParamValueForLike());
        }
        if (noticeBoard != null) {
            query.setParameter("noticeBoards", noticeBoard.getParamValueForLike());
        }
        if (jobTemplate != null) {
            query.setParameter("jobTemplate", jobTemplate.getParamValueForLike());
        }
        if (lock != null) {
            query.setParameter("lock", lock.getParamValueForLike());
        }
        if (envName != null) {
            query.setParameter("envName", envName.getParamValueForLike());
        }
        if (envValue != null) {
            query.setParameter("envValue", envValue.getParamValueForLike());
        }
        if (argumentName != null) {
            query.setParameter("argumentName", argumentName.getParamValueForLike());
        }
        if (argumentValue != null) {
            query.setParameter("argumentValue", argumentValue.getParamValueForLike());
        }
        if (oracle == null && jobNameExactMatch && !SOSString.isEmpty(jobNameForExactMatch)) {
            return checkJobNameExactMatch(getSession().getResultList(query), false, jobNameForExactMatch);
        } else {
            return getSession().getResultList(query);
        }
    }

    // extra check because possible database case insensitivity
    private List<InventorySearchItem> checkJobNameExactMatch(List<InventorySearchItem> workflows, boolean deployedOrReleased, String jobName)
            throws SOSHibernateException {
        if (workflows == null || workflows.size() == 0) {
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("[checkJobNameExactMatch][skip]no workflows found");
            }
            return workflows;
        }
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("[checkJobNameExactMatch][deployedOrReleased=" + deployedOrReleased + "]jobName=" + jobName);
        }
        if (FIND_ALL.equals(jobName)) {
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("[checkJobNameExactMatch][skip]jobName=" + jobName);
            }
            return workflows;
        }
        List<InventorySearchItem> result = new ArrayList<>();
        for (InventorySearchItem item : workflows) {
            String content = null;
            if (deployedOrReleased) {
                content = getDeployedConfigurationsContent(item.getId(), item.getControllerId());
            } else {
                content = getInventoryConfigurationsContent(item.getId());
            }
            if (!SOSString.isEmpty(content)) {
                Workflow w;
                try {
                    w = (Workflow) Globals.objectMapper.readValue(content, Workflow.class);
                    WorkflowSearcher ws = new WorkflowSearcher(w);
                    WorkflowJob job = ws.getJob(jobName);
                    if (job != null) {
                        result.add(item);
                    }
                } catch (Throwable e) {
                    LOGGER.error(String.format("[workflow][id=%s]%s", item.getId(), e.toString()), e);
                }
            }
        }
        return result;
    }

    public List<InventorySearchItem> getAdvancedSearchDeployedOrReleasedConfigurations(RequestSearchReturnType type, String search,
            List<String> folders, List<String> tags, RequestSearchAdvancedItem advanced, String controllerId) throws SOSHibernateException {

        boolean isReleasable = isReleasable(type);
        boolean searchInFolders = searchInFolders(folders);
        boolean searchInTags = tags != null && !tags.isEmpty();
        WorkflowSearchOracle oracle = createInstance(getSession());

        if (LOGGER.isDebugEnabled()) {
            // @formatter:off
            LOGGER.debug(String.format(
                            "[getAdvancedSearchDeployedOrReleasedConfigurations][isReleasable=%s]advanced=%s",
                            isReleasable,
                            SOSString.toString(advanced, true)));
            // @formatter:on
        }

        StringBuilder hql = new StringBuilder("select ");
        if (isReleasable) {
            hql.append("mt.cid as id");
            hql.append(",mt.path as path");
            hql.append(",mt.type as type");
            hql.append(",mt.folder as folder ");
            hql.append(",mt.name as name");
            hql.append(",mt.title as title ");
            hql.append(",true as valid ");
            hql.append(",false as deleted ");
            hql.append(",false as deployed ");
            hql.append(",true as released ");
            hql.append(",1 as countReleased ");
            hql.append(",0 as countDeployed ");
            hql.append("from ").append(DBLayer.DBITEM_INV_RELEASED_CONFIGURATIONS).append(" mt ");
            if (searchInTags) {
                hql.append("left join ").append(DBLayer.DBITEM_INV_TAGGINGS).append(" tg on tg.cid=mt.cid ");
                hql.append("left join ").append(DBLayer.DBITEM_INV_TAGS).append(" t on t.id=tg.tagId ");
            }
        } else {
            hql.append("mt.inventoryConfigurationId as id");
            hql.append(",mt.path as path");
            hql.append(",mt.type as type");
            hql.append(",mt.folder as folder ");
            hql.append(",mt.name as name");
            hql.append(",mt.title as title ");
            hql.append(",mt.controllerId as controllerId ");
            hql.append(",true as valid ");
            hql.append(",false as deleted ");
            hql.append(",true as deployed ");
            hql.append(",false as released ");
            hql.append(",0 as countReleased ");
            hql.append(",1 as countDeployed ");
            hql.append("from ").append(DBLayer.DBITEM_DEP_CONFIGURATIONS).append(" mt ");
            if (type.equals(RequestSearchReturnType.WORKFLOW)) {
                // hql.append("left join ").append(DBLayer.DBITEM_SEARCH_WORKFLOWS).append(" sw ");
                // hql.append("on mt.inventoryConfigurationId=sw.inventoryConfigurationId and sw.deployed=1 ");
                hql.append("left join ").append(DBLayer.DBITEM_SEARCH_WORKFLOWS).append(" sw ");
                hql.append("on mt.inventoryConfigurationId=sw.inventoryConfigurationId and sw.deployed=1 ");
                hql.append("left join ").append(DBLayer.DBITEM_SEARCH_WORKFLOWS_DEPLOYMENT_HISTORY).append(" swdh ");
                hql.append("on swdh.deploymentHistoryId=mt.id and swdh.searchWorkflowId=sw.id ");
                if (searchInTags) {
                    hql.append("left join ").append(DBLayer.DBITEM_INV_TAGGINGS).append(" tg on tg.cid=mt.inventoryConfigurationId ");
                    hql.append("left join ").append(DBLayer.DBITEM_INV_TAGS).append(" t on t.id=tg.tagId ");
                }
            }
        }

        StringBuilder hqlWhere = new StringBuilder();
        if (RequestSearchReturnType.CALENDAR.equals(type)) {
            hqlWhere.append("where mt.type in (:types) ");
        } else {
            hqlWhere.append("where mt.type=:type ");
        }
        if (SOSString.isEmpty(search) || search.equals(FIND_ALL)) {
            search = null;
        } else {
            hqlWhere.append("and (sos_like(lower(mt.name), :search) or sos_like(lower(mt.title), :search)) ");
        }
        if (searchInFolders) {
            hqlWhere.append("and (").append(foldersHql(folders)).append(") ");
        }

        if (searchInTags) {
            if (tags.size() == 1) {
                hqlWhere.append("and t.name=:tag ");
            } else {
                hqlWhere.append("and t.name in (:tags) ");
            }
        }

        /*------------------------*/
        String searchControllerId = null;
        String fileOrderSource = null;
        String schedule = null;
        String calendar = null;
        String workflow = null;
        Integer jobCountFrom = null;
        Integer jobCountTo = null;
        WorkflowSearchParamResult jobCriticality = null;
        WorkflowSearchParamResult agentName = null;
        WorkflowSearchParamResult jobName = null;
        boolean jobNameExactMatch = advanced.getJobNameExactMatch() != null && advanced.getJobNameExactMatch();
        String jobNameForExactMatch = SOSString.isEmpty(advanced.getJobName()) ? "" : advanced.getJobName();
        WorkflowSearchParamResult jobResource = null;
        WorkflowSearchParamResult jobTemplate = null;
        WorkflowSearchParamResult jobScript = null;
        WorkflowSearchParamResult includeScript = null;
        WorkflowSearchParamResult noticeBoard = null;
        WorkflowSearchParamResult lock = null;
        WorkflowSearchParamResult envName = null;
        WorkflowSearchParamResult envValue = null;
        WorkflowSearchParamResult argumentName = null;
        WorkflowSearchParamResult argumentValue = null;

        boolean selectSchedule = !SOSString.isEmpty(advanced.getSchedule());
        boolean selectCalendar = !SOSString.isEmpty(advanced.getCalendar());
        Integer selectCalendarOfSpecificType = getAdvancedSearchSpecificCalendarTypeValue(type, selectCalendar);
        boolean selectFileOrderSource = !SOSString.isEmpty(advanced.getFileOrderSource());
        boolean needsSearchWorkflows = needsSearchWorkflows(advanced);

        String advancedAgentName = null;
        if (!SOSString.isEmpty(advanced.getAgentName()) && !advanced.getAgentName().equals(FIND_ALL)) {
            advancedAgentName = advanced.getAgentName();
        }

        switch (type) {
        case WORKFLOW:
            if (!SOSString.isEmpty(controllerId)) {
                searchControllerId = controllerId;
                hqlWhere.append("and mt.controllerId=:controllerId ");
            }

            if (selectSchedule || selectCalendar) {
                hql.append("left join ").append(DBLayer.DBITEM_INV_RELEASED_SCHEDULE2WORKFLOWS).append(" subS2W on mt.name=subS2W.workflowName ");

                if (selectSchedule && !advanced.getSchedule().equals(FIND_ALL)) {
                    schedule = advanced.getSchedule();
                    hqlWhere.append("and sos_like(lower(subS2W.scheduleName), :schedule) ");
                } else {
                    hqlWhere.append("and subS2W.scheduleName is not null ");
                }

                if (selectCalendar) {
                    hql.append("left join ").append(DBLayer.DBITEM_INV_RELEASED_SCHEDULE2CALENDARS);
                    hql.append(" subS2C on subS2W.scheduleName=subS2C.scheduleName ");
                    if (!advanced.getCalendar().equals(FIND_ALL)) {
                        calendar = advanced.getCalendar();
                        hqlWhere.append("and sos_like(lower(subS2C.calendarName), :calendar) ");
                    } else {
                        hqlWhere.append("and subS2C.scheduleName is not null ");
                    }

                    if (selectCalendarOfSpecificType != null) {
                        hql.append("left join ").append(DBLayer.DBITEM_INV_CONFIGURATIONS).append(" subC ");
                        hql.append("on subC.type=").append(selectCalendarOfSpecificType).append(" ");
                        hql.append("and subC.name=subS2C.calendarName ");
                    }
                }
            }

            if (selectFileOrderSource) {
                hql.append("left join ").append(DBLayer.DBITEM_DEP_CONFIGURATIONS).append(" subFos on ");
                hql.append("subFos.type=").append(ConfigurationType.FILEORDERSOURCE.intValue()).append(" ");
                hql.append("and subFos.controllerId = mt.controllerId ");
                hql.append("and mt.name = ");
                hql.append(SOSHibernateJsonValue.getFunction(ReturnType.SCALAR, "subFos.content", "$.workflowName")).append(" ");

                if (!advanced.getFileOrderSource().equals(FIND_ALL)) {
                    fileOrderSource = advanced.getFileOrderSource();
                    hqlWhere.append("and sos_like(lower(subFos.name), :fileOrderSource) ");
                } else {
                    hqlWhere.append("and subFos.id is not null ");
                }

                if (advancedAgentName != null) {
                    // @formatter:off
                    //agentName = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "agentName", advancedAgentName, "subFos.content", "$.agentName");
                    // @formatter:on
                    //advanced.setAgentName(null);
                }
            }
            break;
        case FILEORDERSOURCE:
        case SCHEDULE:
        case CALENDAR:
        case NONWORKINGDAYSCALENDAR:
        case WORKINGDAYSCALENDAR:
            if (!SOSString.isEmpty(advanced.getWorkflow()) && !advanced.getWorkflow().equals(FIND_ALL)) {
                workflow = advanced.getWorkflow();
            }

            switch (type) {
            case FILEORDERSOURCE:
                if (!SOSString.isEmpty(controllerId)) {
                    searchControllerId = controllerId;
                    hqlWhere.append("and mt.controllerId=:controllerId ");
                }

                if (workflow != null) {
                    hqlWhere.append("and sos_like(lower(");
                    hqlWhere.append(SOSHibernateJsonValue.getFunction(ReturnType.SCALAR, "mt.content", "$.workflowName"));
                    hqlWhere.append("), :workflow) ");
                }
                if (advancedAgentName != null) {
                    // @formatter:off
                    agentName = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "agentName", advancedAgentName, "mt.content", "$.agentName");
                    // @formatter:on
                    advanced.setAgentName(null);
                }

                hql.append("left join ").append(DBLayer.DBITEM_DEP_CONFIGURATIONS).append(" subW on subW.name=");
                hql.append(SOSHibernateJsonValue.getFunction(ReturnType.SCALAR, "mt.content", "$.workflowName"));
                hql.append("and subW.type=").append(ConfigurationType.WORKFLOW.intValue()).append(" ");
                hql.append("and subW.controllerId=mt.controllerId ");
                hqlWhere.append("and subW.id is not null ");

                if (selectSchedule || selectCalendar) {
                    hql.append("left join ").append(DBLayer.DBITEM_INV_RELEASED_SCHEDULE2WORKFLOWS).append(" subS2W ");
                    hql.append("on subW.name=subS2W.workflowName ");

                    if (selectSchedule && !advanced.getSchedule().equals(FIND_ALL)) {
                        schedule = advanced.getSchedule();
                        hqlWhere.append("and sos_like(lower(subS2W.scheduleName), :schedule) ");
                    } else {
                        hqlWhere.append("and subS2W.scheduleName is not null ");
                    }

                    if (selectCalendar) {
                        hql.append("left join ").append(DBLayer.DBITEM_INV_RELEASED_SCHEDULE2CALENDARS);
                        hql.append(" subS2C on subS2W.scheduleName=subS2C.scheduleName ");
                        if (!advanced.getCalendar().equals(FIND_ALL)) {
                            calendar = advanced.getCalendar();
                            hqlWhere.append("and sos_like(lower(subS2C.calendarName), :calendar) ");
                        } else {
                            hqlWhere.append("and subS2C.scheduleName is not null ");
                        }

                        if (selectCalendarOfSpecificType != null) {
                            hql.append("left join ").append(DBLayer.DBITEM_INV_CONFIGURATIONS).append(" subC ");
                            hql.append("on subC.type=").append(selectCalendarOfSpecificType).append(" ");
                            hql.append("and subC.name=subS2C.calendarName ");
                        }
                    }
                }
                break;
            case SCHEDULE:
                if (workflow != null || selectCalendar || selectFileOrderSource || needsSearchWorkflows) {
                    hql.append("left join ").append(DBLayer.DBITEM_INV_RELEASED_SCHEDULE2WORKFLOWS).append(" subS2W on mt.name=subS2W.scheduleName ");
                    if (workflow != null) {
                        hqlWhere.append("and sos_like(lower(subS2W.workflowName), :workflow) ");
                    } else {
                        hqlWhere.append("and subS2W.scheduleName is not null ");
                    }

                    hql.append("left join ").append(DBLayer.DBITEM_DEP_CONFIGURATIONS).append(" subW on subW.name=subS2W.workflowName ");
                    hql.append("and subW.type=").append(ConfigurationType.WORKFLOW.intValue()).append(" ");
                    if (!SOSString.isEmpty(controllerId)) {
                        searchControllerId = controllerId;
                        hqlWhere.append("and subW.controllerId=:controllerId ");
                    }
                    hqlWhere.append("and subW.id is not null ");

                    if (selectCalendar) {
                        hql.append("left join ").append(DBLayer.DBITEM_INV_RELEASED_SCHEDULE2CALENDARS);
                        hql.append(" subS2C on mt.name=subS2C.scheduleName ");
                        if (!advanced.getCalendar().equals(FIND_ALL)) {
                            calendar = advanced.getCalendar();
                            hqlWhere.append("and sos_like(lower(subS2C.calendarName), :calendar) ");
                        } else {
                            hqlWhere.append("and subS2C.scheduleName is not null ");
                        }

                        if (selectCalendarOfSpecificType != null) {
                            hql.append("left join ").append(DBLayer.DBITEM_INV_CONFIGURATIONS).append(" subC ");
                            hql.append("on subC.type=").append(selectCalendarOfSpecificType).append(" ");
                            hql.append("and subC.name=subS2C.calendarName ");
                        }
                    }

                    if (selectFileOrderSource) {
                        hql.append("left join ").append(DBLayer.DBITEM_DEP_CONFIGURATIONS).append(" subFos on ");
                        hql.append("subFos.type=").append(ConfigurationType.FILEORDERSOURCE.intValue()).append(" ");
                        hql.append("and subFos.controllerId=subW.controllerId ");
                        hql.append("and subW.name = ");
                        hql.append(SOSHibernateJsonValue.getFunction(ReturnType.SCALAR, "subFos.content", "$.workflowName")).append(" ");

                        if (!advanced.getFileOrderSource().equals(FIND_ALL)) {
                            fileOrderSource = advanced.getFileOrderSource();
                            hqlWhere.append("and sos_like(lower(subFos.name), :fileOrderSource) ");
                        } else {
                            hqlWhere.append("and subFos.id is not null ");
                        }

                        if (advancedAgentName != null) {
                            // @formatter:off
                            agentName = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "agentName", advancedAgentName, "subFos.content", "$.agentName");
                            // @formatter:on
                            advanced.setAgentName(null);
                        }
                    }
                }
                break;
            case CALENDAR:
            case WORKINGDAYSCALENDAR:
            case NONWORKINGDAYSCALENDAR:
                if (workflow != null || selectSchedule || selectFileOrderSource || needsSearchWorkflows) {
                    hql.append("left join ").append(DBLayer.DBITEM_INV_RELEASED_SCHEDULE2CALENDARS).append(" subS2C on mt.name=subS2C.calendarName ");
                    hqlWhere.append("and subS2C.calendarName is not null ");

                    hql.append("left join ").append(DBLayer.DBITEM_INV_RELEASED_SCHEDULE2WORKFLOWS);
                    hql.append(" subS2W on subS2C.scheduleName=subS2W.scheduleName ");
                    if (workflow != null) {
                        hqlWhere.append("and sos_like(lower(subS2W.workflowName), :workflow) ");
                    } else {
                        // see selectScheduler
                        // hqlWhere.append("and subS2W.scheduleName is not null ");
                    }

                    hql.append("left join ").append(DBLayer.DBITEM_DEP_CONFIGURATIONS).append(" subW on subW.name=subS2W.workflowName ");
                    hql.append("and subW.type=").append(ConfigurationType.WORKFLOW.intValue()).append(" ");
                    if (!SOSString.isEmpty(controllerId)) {
                        searchControllerId = controllerId;
                        hqlWhere.append("and subW.controllerId=:controllerId ");
                    }
                    hqlWhere.append("and subW.id is not null ");

                    if (selectSchedule && !advanced.getSchedule().equals(FIND_ALL)) {
                        schedule = advanced.getSchedule();
                        hqlWhere.append("and sos_like(lower(subS2W.scheduleName), :schedule) ");
                    } else {
                        hqlWhere.append("and subS2W.scheduleName is not null ");
                    }

                    if (selectFileOrderSource) {
                        hql.append("left join ").append(DBLayer.DBITEM_DEP_CONFIGURATIONS).append(" subFos on ");
                        hql.append("subFos.type=").append(ConfigurationType.FILEORDERSOURCE.intValue()).append(" ");
                        hql.append("and subFos.controllerId=subW.controllerId ");
                        hql.append("and subW.name = ");
                        hql.append(SOSHibernateJsonValue.getFunction(ReturnType.SCALAR, "subFos.content", "$.workflowName")).append(" ");

                        if (!advanced.getFileOrderSource().equals(FIND_ALL)) {
                            fileOrderSource = advanced.getFileOrderSource();
                            hqlWhere.append("and sos_like(lower(subFos.name), :fileOrderSource) ");
                        }

                        if (advancedAgentName != null) {
                            // @formatter:off
                            agentName = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "agentName", advancedAgentName, "subFos.content", "$.agentName");
                            // @formatter:on
                            advanced.setAgentName(null);
                        }
                        hqlWhere.append("and subFos.id is not null ");
                    }
                }
                break;

            default:
                break;
            }

            if (needsSearchWorkflows) {
                hql.append("left join ").append(DBLayer.DBITEM_SEARCH_WORKFLOWS).append(" sw ");
                hql.append("on subW.inventoryConfigurationId=sw.inventoryConfigurationId and sw.deployed=true ");
            }

            break;
        case JOBRESOURCE:
        case NOTICEBOARD:
        case LOCK:
            if (!SOSString.isEmpty(controllerId)) {
                searchControllerId = controllerId;
                hqlWhere.append("and mt.controllerId=:controllerId ");
            }
        case REPORT:
        default:
            // TODO
            needsSearchWorkflows = false;
            break;
        }

        if (needsSearchWorkflows) {
            // @formatter:off
            if (advanced.getJobCountFrom() != null) {
                jobCountFrom = advanced.getJobCountFrom();
                hqlWhere.append("and sw.jobsCount >= :jobCountFrom ");
            }
            if (advanced.getJobCountTo() != null) {
                jobCountTo = advanced.getJobCountTo();
                hqlWhere.append("and sw.jobsCount <= :jobCountTo ");
            }
            
            jobCriticality = setHQLAndGetParameterValue(oracle, hqlWhere, advanced.getJobCriticality());
            if (agentName == null) {
                agentName = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "agentName", advanced.getAgentName(), "sw.jobs", "$.agentIds");
            }
            if (jobNameExactMatch) {
                jobName = setHQLAndGetParameterValueExactMatch(oracle, hqlWhere, "and", "jobName", jobNameForExactMatch, "sw.jobs", "$.names");
            } else {
                jobName = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "jobName", advanced.getJobName(), "sw.jobs", "$.names");
            }
            jobResource = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "jobResources", advanced.getJobResource(), "sw.jobs", "$.jobResources");
            jobScript = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "jobScript", advanced.getJobScript(), "sw.jobsScripts", "$.scripts");
            includeScript = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "includeScript", advanced.getIncludeScript(), "sw.jobsScripts", "$.scripts");
            jobTemplate = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "jobTemplate", advanced.getJobTemplate(), "sw.jobs", "$.jobTemplates");
            noticeBoard = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "noticeBoards", advanced.getNoticeBoard(), "sw.instructions", "$.noticeBoardNames");
            lock = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "lock", advanced.getLock(), "sw.instructions", "$.lockIds");
            envName = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "envName", advanced.getEnvName(), "sw.args", "$.jobEnvNames");
            envValue = setHQLAndGetParameterValue(oracle, hqlWhere, "and", "envValue", advanced.getEnvValue(), "sw.args", "$.jobEnvValues");
            argumentName = setHQLAndGetArgNames(oracle, hqlWhere, advanced.getArgumentName());
            argumentValue = setHQLAndGetArgValues(oracle, hqlWhere, advanced.getArgumentValue());
            // @formatter:on
        }

        hql.append(hqlWhere);
        if (searchInTags) {
            if (isReleasable) {
                hql.append(" group by mt.cid,mt.path,mt.type,mt.folder,mt.name,mt.title ");
            } else {
                hql.append(" group by mt.inventoryConfigurationId,mt.path,mt.type,mt.folder,mt.name,mt.title,mt.controllerId ");
            }
        }
        Query<InventorySearchItem> query = getSession().createQuery(hql.toString(), InventorySearchItem.class);
        if (RequestSearchReturnType.CALENDAR.equals(type)) {
            query.setParameterList("types", JocInventory.getCalendarTypes());
        } else {
            query.setParameter("type", ConfigurationType.valueOf(type.value()).intValue());
        }
        if (search != null) {
            query.setParameter("search", '%' + SOSHibernateLikePatterns.globToSqlLikeContains(search, CaseMode.LOWER) + '%');
        }
        if (searchInFolders) {
            foldersQueryParameters(query, folders);
        }
        if (searchControllerId != null) {
            query.setParameter("controllerId", searchControllerId);
        }
        if (searchInTags) {
            if (tags.size() == 1) {
                query.setParameter("tag", tags.iterator().next());
            } else {
                query.setParameterList("tags", tags);
            }
        }
        /*------------------------*/
        if (fileOrderSource != null) {
            query.setParameter("fileOrderSource", '%' + SOSHibernateLikePatterns.globToSqlLikeContains(fileOrderSource, CaseMode.LOWER) + '%');
        }
        if (schedule != null) {
            query.setParameter("schedule", '%' + SOSHibernateLikePatterns.globToSqlLikeContains(schedule, CaseMode.LOWER) + '%');
        }
        if (calendar != null) {
            query.setParameter("calendar", '%' + SOSHibernateLikePatterns.globToSqlLikeContains(calendar, CaseMode.LOWER) + '%');
        }
        if (workflow != null) {
            query.setParameter("workflow", '%' + SOSHibernateLikePatterns.globToSqlLikeContains(workflow, CaseMode.LOWER) + '%');
        }
        if (jobCountFrom != null) {
            query.setParameter("jobCountFrom", jobCountFrom);
        }
        if (jobCountTo != null) {
            query.setParameter("jobCountTo", jobCountTo);
        }
        if (agentName != null) {
            query.setParameter("agentName", agentName.getParamValueForLike());
        }
        if (jobName != null) {
            if (jobNameExactMatch) {
                if (oracle == null) {
                    query.setParameter("jobName", jobName.getParamValueForLike(true));
                } else {
                    query.setParameter("jobName", jobName.value);
                }
            } else {
                query.setParameter("jobName", jobName.getParamValueForLike());
            }
        }
        if (jobCriticality != null) {
            query.setParameter("jobCriticality", jobCriticality.getParamValueForLike());
        }
        if (jobResource != null) {
            query.setParameter("jobResources", jobResource.getParamValueForLike());
        }
        if (jobTemplate != null) {
            query.setParameter("jobTemplate", jobTemplate.getParamValueForLike());
        }
        if (jobScript != null) {
            query.setParameter("jobScript", jobScript.getParamValueForLike());
        }
        if (includeScript != null) {
            query.setParameter("includeScript", includeScript.getParamValueForLike());
        }
        if (noticeBoard != null) {
            query.setParameter("noticeBoards", noticeBoard.getParamValueForLike());
        }
        if (lock != null) {
            query.setParameter("lock", lock.getParamValueForLike());
        }
        if (envName != null) {
            query.setParameter("envName", envName.getParamValueForLike());
        }
        if (envValue != null) {
            query.setParameter("envValue", envValue.getParamValueForLike());
        }
        if (argumentName != null) {
            query.setParameter("argumentName", argumentName.getParamValueForLike());
        }
        if (argumentValue != null) {
            query.setParameter("argumentValue", argumentValue.getParamValueForLike());
        }
        if (oracle == null && jobNameExactMatch && !SOSString.isEmpty(jobNameForExactMatch)) {
            return checkJobNameExactMatch(getSession().getResultList(query), true, jobNameForExactMatch);
        } else {
            return getSession().getResultList(query);
        }
    }

    /** Support for calendar scope (working / non-working) is implemented at the advanced search query level but is currently disabled because it is not
     * supported by the GUI.
     *
     * <p>
     * TODO:
     * <ol>
     * <li>Extend the views {@code INV_SCHEDULE2CALENDARS} and {@code INV_REL_SCHEDULE2CALENDARS} to expose {@code CALENDAR_TYPE} directly. Currently, the
     * calendar type is resolved via joins with {@code INV_CONFIGURATION} and related tables.
     * <p>
     * Proposed approach:
     * <ul>
     * <li>Introduce a helper view based on the existing view definition.</li>
     * <li>Create a new view joining {@code INV_CONFIGURATION -> INV_SCHEDULE2CALENDARS} and explicitly selecting {@code INV_CONFIGURATION.TYPE} as
     * {@code CALENDAR_TYPE}.</li>
     * </ul>
     * </li>
     * <li>Extend RAML and GUI to support calendar scope filtering (working / non-working), e.g. by introducing a new filter parameter(see above - someNewFilter
     * in code).</li>
     * </ol>
     */
    private static Integer getAdvancedSearchSpecificCalendarTypeValue(RequestSearchReturnType type, boolean selectCalendar) {
        if (!selectCalendar) {
            return null;
        }
        switch (type) {
        case CALENDAR:
            return null;
        case WORKINGDAYSCALENDAR:
            return ConfigurationType.WORKINGDAYSCALENDAR.intValue();
        case NONWORKINGDAYSCALENDAR:
            return ConfigurationType.NONWORKINGDAYSCALENDAR.intValue();
        default:
            // TODO
            // if(someNewFilter) {

            // }
            return null;
        }
    }

    // sos_like and glob patterns are not used because jobCriticality must be one of the fully qualified valid values
    private WorkflowSearchParamResult setHQLAndGetParameterValue(WorkflowSearchOracle oracle, StringBuilder hql, JobCriticality criticality) {
        WorkflowSearchParamResult result = new WorkflowSearchParamResult();
        if (criticality != null) {
            boolean isNormalCriticality = JobCriticality.NORMAL.equals(criticality);
            result.value = criticality.value();
            hql.append("and ");
            if (oracle == null) {
                String jsonFunc = SOSHibernateJsonValue.getFunction(ReturnType.JSON, "sw.jobs", "$.criticalities");
                if (isNormalCriticality) {
                    hql.append("(lower(").append(jsonFunc).append(") is null or ");
                }
                hql.append("lower(").append(jsonFunc).append(") like :jobCriticality");
                if (isNormalCriticality) {
                    hql.append(")");
                }
            } else {
                if (isNormalCriticality) {
                    // NOT JSON_EXISTS...
                    hql.append("(not ").append(SOSHibernateJsonExists.getFunction("sw.jobs", "$.criticalities", JsonPathType.ARRAY)).append(" or ");
                }
                if (oracle.jsonFallbackToRegex) {
                    result.value = SOSHibernateJsonExists.getOracleRegExLikeSearch("$.criticalities", result.value);
                    result.usePercentsForLike = false;
                }
                // @formatter:off
                hql.append(SOSHibernateJsonExists.getFunction(
                                "sw.jobs",
                                "$.criticalities",
                                JsonPathType.ARRAY,
                                JsonOperator.LIKE,
                                ":jobCriticality",
                                JsonCaseSensitivity.INSENSITIVE));
                // @formatter:on
                if (isNormalCriticality) {
                    hql.append(")");
                }
            }
            hql.append(" ");
        }
        return getReturn(result);
    }

    private WorkflowSearchParamResult setHQLAndGetArgNames(WorkflowSearchOracle oracle, StringBuilder hql, String paramValue) {
        WorkflowSearchParamResult result = new WorkflowSearchParamResult();
        if (!SOSString.isEmpty(paramValue)) {
            hql.append("and (");
            result = setHQLAndGetParameterValue(oracle, hql, null, "argumentName", paramValue, "sw.args", "$.orderPreparationParamNames");
            setHQLAndGetParameterValue(oracle, hql, "or", "argumentName", paramValue, "sw.args", "$.jobArgNames");
            setHQLAndGetParameterValue(oracle, hql, "or", "argumentName", paramValue, "sw.instructionsArgs", "$.jobArgNames");
            hql.append(")");
        }
        return getReturn(result);
    }

    private WorkflowSearchParamResult setHQLAndGetArgValues(WorkflowSearchOracle oracle, StringBuilder hql, String paramValue) {
        WorkflowSearchParamResult result = new WorkflowSearchParamResult();
        if (!SOSString.isEmpty(paramValue)) {
            hql.append("and (");
            result = setHQLAndGetParameterValue(oracle, hql, null, "argumentValue", paramValue, "sw.args", "$.orderPreparationParamValues");
            setHQLAndGetParameterValue(oracle, hql, "or", "argumentValue", paramValue, "sw.args", "$.jobArgValues");
            setHQLAndGetParameterValue(oracle, hql, "or", "argumentValue", paramValue, "sw.instructionsArgs", "$.jobArgValues");
            hql.append(")");
        }
        return getReturn(result);
    }

    private WorkflowSearchParamResult setHQLAndGetParameterValueExactMatch(WorkflowSearchOracle oracle, StringBuilder hql, String operator,
            String paramName, String paramValue, String columnName, String jsonAttribute) {
        WorkflowSearchParamResult result = new WorkflowSearchParamResult();
        if (!SOSString.isEmpty(paramValue)) {
            if (!SOSString.isEmpty(operator)) {
                hql.append(operator).append(" ");// and,or ..
            }
            boolean findAll = FIND_ALL.equals(paramValue);
            if (!findAll) {
                if (oracle != null) {
                    result.value = SOSString.trim(paramValue, "%");
                } else {
                    result.value = "\"" + paramValue + "\"";
                }
            }

            if (oracle == null) {
                String jsonFunc = SOSHibernateJsonValue.getFunction(ReturnType.JSON, columnName, jsonAttribute);
                if (findAll) {
                    hql.append(jsonFunc).append(" ");
                    hql.append("is not null ");
                } else {
                    hql.append("sos_like(").append(jsonFunc).append(", :").append(paramName).append(") ");
                }
            } else {
                if (findAll) {
                    hql.append(SOSHibernateJsonExists.getFunction(columnName, jsonAttribute, JsonPathType.ARRAY)).append(" ");
                } else {
                    // @formatter:off
                    if (oracle.jsonFallbackToRegex) {
                        result.value = SOSHibernateJsonExists.getOracleRegExExactSearch(jsonAttribute, paramValue);
                        result.usePercentsForLike = false;
                        hql.append(SOSHibernateJsonExists.getFunction(
                                        columnName,
                                        jsonAttribute,
                                        JsonPathType.ARRAY,
                                        JsonOperator.EQUALS,
                                        ":" + paramName,
                                        JsonCaseSensitivity.SENSITIVE));
                    } else {
                        hql.append(SOSHibernateJsonExists.getFunction(
                                        columnName,
                                        jsonAttribute,
                                        JsonPathType.ARRAY,
                                        JsonOperator.EQUALS,
                                        ":" + paramName,
                                        JsonCaseSensitivity.SENSITIVE));
                    }
                    // @formatter:on
                }
            }
        }
        return getReturn(result);
    }

    private WorkflowSearchParamResult setHQLAndGetParameterValue(WorkflowSearchOracle oracle, StringBuilder hql, String operator, String paramName,
            String paramValue, String columnName, String jsonAttribute) {
        WorkflowSearchParamResult result = new WorkflowSearchParamResult();
        if (!SOSString.isEmpty(paramValue)) {
            if (!SOSString.isEmpty(operator)) {
                hql.append(operator).append(" ");// and,or ..
            }
            boolean findAll = FIND_ALL.equals(paramValue);
            if (findAll) {
                if (paramName.equals("includeScript")) {
                    findAll = false;
                    result.value = "!include ";
                }
            } else {
                result.value = paramValue;
                if (paramName.equals("includeScript")) {
                    result.value = "!include " + result.value;
                }
            }
            if (oracle == null) {
                String jsonFunc = SOSHibernateJsonValue.getFunction(ReturnType.JSON, columnName, jsonAttribute);
                if (findAll) {
                    hql.append("lower(").append(jsonFunc).append(") ");
                    hql.append("is not null ");
                } else {
                    hql.append("sos_like(lower(").append(jsonFunc).append("), :" + paramName + ")");
                }
            } else {
                if (findAll) {
                    hql.append(SOSHibernateJsonExists.getFunction(columnName, jsonAttribute, JsonPathType.ARRAY)).append(" ");
                } else {
                    if (oracle.jsonFallbackToRegex) {
                        result.value = SOSHibernateJsonExists.getOracleRegExLikeSearch(jsonAttribute, result.value);
                        result.usePercentsForLike = false;
                    }
                    // @formatter:off
                    hql.append(SOSHibernateJsonExists.getFunction(
                                    columnName,
                                    jsonAttribute,
                                    JsonPathType.ARRAY,
                                    JsonOperator.LIKE,
                                    ":" + paramName,
                                    JsonCaseSensitivity.INSENSITIVE));
                    // @formatter:on
                }
            }
        }
        return getReturn(result);
    }

    private WorkflowSearchParamResult getReturn(WorkflowSearchParamResult r) {
        return r == null || r.value == null ? null : r;
    }

    private boolean isReleasable(RequestSearchReturnType type) {
        switch (type) {
        case SCHEDULE:
        case INCLUDESCRIPT:
        case CALENDAR:
        case WORKINGDAYSCALENDAR:
        case NONWORKINGDAYSCALENDAR:
        case REPORT:
        case JOBTEMPLATE:
            return true;
        default:
            return false;
        }
    }

    private boolean searchInFolders(List<String> folders) {
        return folders != null && folders.size() > 0 && !folders.contains("/");
    }

    private String foldersHql(List<String> folders) {
        List<String> f = new ArrayList<>();
        for (int i = 0; i < folders.size(); i++) {
            f.add("sos_like(lower(mt.folder), :folder" + i + ") ");
        }
        return String.join(" or ", f);
    }

    private void foldersQueryParameters(Query<InventorySearchItem> query, List<String> folders) {
        for (int i = 0; i < folders.size(); i++) {
            query.setParameter("folder" + i, SOSHibernateLikePatterns.globToSqlLikeEndsWith(folders.get(i), CaseMode.LOWER) + '%');
        }
    }

    private WorkflowSearchOracle createInstance(SOSHibernateSession session) {
        if (session.getFactory().dbmsIsOracle()) {
            return new WorkflowSearchOracle(session.getFactory().getDatabaseMetaData().getOracle().getJson().fallbackToRegex());
        }
        return null;
    }

    private boolean needsSearchWorkflows(RequestSearchAdvancedItem advanced) {
        return advanced.getWorkflow() != null || advanced.getAgentName() != null || advanced.getJobCountFrom() != null || advanced
            .getJobCountTo() != null || advanced.getJobCriticality() != null || advanced.getJobName() != null || advanced.getJobResource() != null
                || advanced.getJobScript() != null || advanced.getIncludeScript() != null || advanced.getJobTemplate() != null || advanced
                    .getNoticeBoard() != null || advanced.getLock() != null || advanced.getEnvName() != null || advanced.getEnvValue() != null
                || advanced.getArgumentName() != null || advanced.getArgumentValue() != null;
    }

    private class WorkflowSearchOracle {

        private final boolean jsonFallbackToRegex;

        private WorkflowSearchOracle(boolean jsonFallbackToRegex) {
            this.jsonFallbackToRegex = jsonFallbackToRegex;
        }
    }

    private class WorkflowSearchParamResult {

        private String value;
        private boolean usePercentsForLike = true;

        private String getParamValueForLike() {
            return getParamValueForLike(false);
        }

        private String getParamValueForLike(boolean exactMatch) {
            String val = exactMatch ? value : value.toLowerCase();
            // CaseMode.NONE because case normalization is already applied earlier
            return usePercentsForLike ? "%" + SOSHibernateLikePatterns.globToSqlLikeContains(val, CaseMode.NONE) + "%" : val;
        }
    }
}
