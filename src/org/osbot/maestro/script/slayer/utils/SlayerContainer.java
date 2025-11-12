package org.osbot.maestro.script.slayer.utils;

import org.osbot.maestro.script.data.Config;
import org.osbot.maestro.script.slayer.SlayerMaster;
import org.osbot.maestro.script.slayer.task.SlayerTask;
import org.osbot.maestro.script.slayer.utils.templates.SlayerMasterTemplate;
import org.osbot.maestro.script.slayer.utils.templates.SlayerTaskTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SlayerContainer {

    private List<SlayerMaster> masters;
    private List<SlayerTask> tasks;

    public SlayerContainer() {
        this.masters = new ArrayList<>();
        this.tasks = new ArrayList<>();
    }

    @SuppressWarnings("unchecked")
    public static SlayerContainer wrap(Map<String, Object> data) {
        SlayerContainer container = new SlayerContainer();

        if (data == null) {
            return container;
        }

        // Masters
        Object mastersObj = data.get(Config.MASTERS);
        if (mastersObj instanceof List) {
            List<Map<String, Object>> mastersData = (List<Map<String, Object>>) mastersObj;
            for (Map<String, Object> masterData : mastersData) {
                SlayerMasterTemplate template = SlayerMasterTemplate.wrap(masterData);
                if (template != null) {
                    container.addMaster(template);
                }
            }
        }

        // Tasks
        Object tasksObj = data.get(Config.TASKS);
        if (tasksObj instanceof List) {
            List<Map<String, Object>> tasksData = (List<Map<String, Object>>) tasksObj;
            for (Map<String, Object> taskData : tasksData) {
                SlayerTaskTemplate template = SlayerTaskTemplate.wrap(taskData);
                if (template != null) {
                    container.addTask(template);
                }
            }
        }

        return container;
    }

    public List<SlayerMaster> getMasters() {
        return masters;
    }

    public List<SlayerTask> getTasks() {
        return tasks;
    }

    private void addMaster(SlayerMasterTemplate template) {
        if (template != null) {
            this.masters.add(SlayerMaster.wrap(template));
        }
    }

    private void addTask(SlayerTaskTemplate template) {
        if (template != null) {
            this.tasks.add(SlayerTask.wrap(template));
        }
    }
}