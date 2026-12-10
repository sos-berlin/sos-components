package com.sos.joc.classes.calendar;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sos.joc.Globals;
import com.sos.joc.bean.DailyPlanSummary;
import com.sos.joc.classes.ProblemHelper;
import com.sos.joc.classes.proxy.Proxies;
import com.sos.joc.classes.proxy.Proxy;
import com.sos.joc.cluster.configuration.globals.ConfigurationGlobalsDailyPlan;
import com.sos.joc.cluster.configuration.globals.common.ConfigurationEntry;
import com.sos.joc.event.EventBus;
import com.sos.joc.event.annotation.Subscribe;
import com.sos.joc.event.bean.dailyplan.DailyPlanCalendarEvent;
import com.sos.joc.exceptions.JocError;

import io.vavr.control.Either;
import js7.data.calendar.CalendarPath;
import js7.data_for_java.calendar.JCalendar;
import js7.data_for_java.controller.JControllerState;
import js7.data_for_java.item.JUpdateItemOperation;
import js7.proxy.javaapi.JControllerApi;
import js7.proxy.javaapi.JControllerProxy;
import reactor.core.publisher.Flux;

public class ControllerSettings {

    public static final String dailyPlanCalendarName = "dailyPlan";
    public static final String calendarNamePrefix = "dayOffset-";
    private static final CalendarPath dailyPlanCalendarPath = CalendarPath.of(dailyPlanCalendarName);
    private static ControllerSettings instance;
    private static final Logger LOGGER = LoggerFactory.getLogger(ControllerSettings.class);
    private boolean initIsCalled = false;
    private long dailyplanOffset = 0;

    private ControllerSettings() {
        EventBus.getInstance().register(this);
    }

    public static synchronized ControllerSettings getInstance() {
        if (instance == null) {
            instance = new ControllerSettings();
        }
        return instance;
    }

    @Subscribe({ DailyPlanCalendarEvent.class })
    public void initDailyPlanCalendar(DailyPlanCalendarEvent evt) {
        if (!initIsCalled) {
            initIsCalled = true;
            JocError jocError = new JocError();
            jocError.setApiCall(evt.getKey());
            updateDailyPlanCalendar(null, null, jocError);
        }
    }

    // this method is called directly in onProxyCoupled so that we don't need longer to listen ProxyCoupled event
    public void updateDailyPlanCalendar(JControllerApi controllerApi, JControllerState currentState, String controller) {
        if (initIsCalled) {
            try {
                JCalendar calendar = getDailyPlanCalendar(Globals.getConfigurationGlobalsDailyPlan());
                Map<CalendarPath, JCalendar> knownCalendars = currentState.pathToCalendar();
                if (!dailyPlanCalendarIsAlreadySubmitted(knownCalendars, calendar)) {
                    controllerApi.updateItems(Flux.just(JUpdateItemOperation.addOrChangeSimple(calendar))).thenAccept(e -> {
                        if (e.isRight()) {
                            LOGGER.info("DailyPlanCalendar submitted to " + controller);
                        } else {
                            LOGGER.error(ProblemHelper.getErrorMessage(e.getLeft()));
                        }
                    });
                } else {
                    LOGGER.info("DailyPlanCalendar already submitted to " + controller);
                }
            } catch (Exception e) {
                LOGGER.error("Error at submitting DailyPlanCalendar to " + controller, e);
            }
        }
    }

    public synchronized void updateDailyPlanCalendar(String controllerId, String accessToken, JocError jocError) {
        try {
            JCalendar calendar = getDailyPlanCalendar(Globals.getConfigurationGlobalsDailyPlan());
            deployDailyPlanCalendar(calendar, controllerId, accessToken, jocError);
        } catch (Exception e) {
            LOGGER.warn(e.toString());
        }
    }

    public synchronized void deleteDailyPlanCalendar(JocError jocError) {
        Flux<JUpdateItemOperation> itemOperation = Flux.just(JUpdateItemOperation.deleteSimple(dailyPlanCalendarPath));
        for (String controllerId : Proxies.getControllerDbInstances().keySet()) {
            try {
                JControllerProxy proxy = Proxy.of(controllerId);
                proxy.api().updateItems(itemOperation).thenAccept(e -> {
                    ProblemHelper.postProblemEventIfExist(e, null, jocError, null);
                    if (e.isRight()) {
                        LOGGER.info("DailyPlanCalendar deleted on " + controllerId);
                    }
                });
            } catch (Exception e) {
                LOGGER.error(e.toString());
            }
        }
    }

    private void deployDailyPlanCalendar(JCalendar calendar, String curControllerId, String accessToken, JocError jocError) {

        Flux<JUpdateItemOperation> itemOperation = Flux.just(JUpdateItemOperation.addOrChangeSimple(calendar));
        for (String controllerId : Proxies.getControllerDbInstances().keySet()) {
//            JOC-2103 version 2.9.3 
//            DailyPlanSummary.getInstance(controllerId).update();
            Map<CalendarPath, JCalendar> knownCalendars = null;
            try {
                // JControllerApi api = ControllerApi.of(controllerId);
                JControllerProxy proxy = Proxy.of(controllerId);
                try {
                    // knownCalendars = api.controllerState().get(2, TimeUnit.SECONDS).map(JControllerState::pathToCalendar).getOrNull();
                    knownCalendars = proxy.currentState().pathToCalendar();
                } catch (Exception e1) {
                }
                if (!dailyPlanCalendarIsAlreadySubmitted(knownCalendars, calendar)) {
                    proxy.api().updateItems(itemOperation).thenAccept(e -> {
                        if (curControllerId != null && controllerId.equals(curControllerId)) {
                            ProblemHelper.postProblemEventIfExist(e, accessToken, jocError, controllerId);
                        } else {
                            ProblemHelper.postProblemEventIfExist(e, null, jocError, null);
                        }
                        if (e.isRight()) {
                            LOGGER.info("DailyPlanCalendar submitted to " + controllerId);
                        }
                    });
                } else {
                    LOGGER.debug("DailyPlanCalendar already submitted to " + controllerId);
                }
            } catch (Exception e) {
                ProblemHelper.postExceptionEventIfExist(Either.left(e), accessToken, jocError, curControllerId);
            }
        }
        ;
    }

    private static boolean dailyPlanCalendarIsAlreadySubmitted(Map<CalendarPath, JCalendar> knownCalendars, JCalendar newCalendar) {
        if (knownCalendars == null) {
            return false;
        }
        JCalendar oldCalendar = knownCalendars.get(dailyPlanCalendarPath);
        if (oldCalendar != null) {
            if (oldCalendar.dateOffset().equals(newCalendar.dateOffset())) {
                return true;
            }
        }
        return false;
    }

    private JCalendar getDailyPlanCalendar(ConfigurationGlobalsDailyPlan conf) {
        dailyplanOffset = convertPeriodBeginToSeconds(getValue(conf.getPeriodBegin()));
        return getDailyPlanCalendar(dailyplanOffset);
    }

    private static JCalendar getDailyPlanCalendar(long dateOffset) {
        return getCalendar(dailyPlanCalendarPath, dateOffset);
    }
    
    public static JCalendar getCalendar(String name, String hhmmss) {
        return getCalendar(name, convertPeriodBeginToSeconds(hhmmss));
    }
    
    private static JCalendar getCalendar(String name, long dateOffset) {
        return getCalendar(CalendarPath.of(name), dateOffset);
    }
    
    private static JCalendar getCalendar(CalendarPath name, long dateOffset) {
        return JCalendar.of(name, Duration.ofSeconds(dateOffset), "#([^#]+)#.*", "yyyy-MM-dd");
    }

    public static long convertPeriodBeginToSeconds(String periodBegin) {
        return convertTimeToSeconds(periodBegin, "period_begin");
    }

    public static long convertTimeToSeconds(String timeField, String fieldname) {

        if (timeField == null) {
            return 0l;
        }
        timeField = (timeField + ":00:00").substring(0, 8);
        if (!timeField.matches("\\d{2}:\\d{2}:\\d{2}")) {
            throw new IllegalArgumentException(fieldname + " (" + timeField + ") must have the format hh:mm:ss");
        }

        try {
            return Instant.parse("1970-01-01T" + timeField + "Z").getEpochSecond();
        } catch (Exception e) {
            throw new IllegalArgumentException(fieldname + " (" + timeField + ") must have the format hh:mm:ss");
        }
    }

    private static String getValue(ConfigurationEntry c) {
        String s = c.getValue();
        if (s == null || s.isEmpty()) {
            return c.getDefault();
        }
        return s;
    }
    
    public long getDailyplanOffset() {
        return dailyplanOffset;
    }

}
