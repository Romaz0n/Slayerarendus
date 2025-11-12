package org.osbot.maestro.script;

import org.osbot.maestro.framework.Broadcast;
import org.osbot.maestro.framework.NodeScript;
import org.osbot.maestro.script.data.Cache;
import org.osbot.maestro.script.data.Config;
import org.osbot.maestro.script.data.RuntimeVariables;
import org.osbot.maestro.script.nodetasks.*;
import org.osbot.maestro.script.slayer.SlayerMaster;
import org.osbot.maestro.script.slayer.utils.Combat;
import org.osbot.maestro.script.slayer.utils.CombatStyle;
import org.osbot.maestro.script.ui.MainFrame;
import org.osbot.rs07.api.model.NPC;
import org.osbot.rs07.api.ui.Skill;
import org.osbot.rs07.api.util.ExperienceTracker;
import org.osbot.rs07.script.ScriptManifest;

import java.awt.*;

@ScriptManifest(author = "El Maestro", info = "Slays monsters.", name = "MaestroSlayer", version = 1.0, logo = "")
public class MaestroSlayer extends NodeScript {

    private final Color color1 = new Color(204, 204, 204);
    private final Color color2 = new Color(0, 0, 0);
    private final Font font1 = new Font("Arial", 0, 12);
    private final Font font2 = new Font("Arial", 1, 18);
    private final Font font3 = new Font("Arial", 0, 10);
    private final long startTime;
    private MainFrame mainFrame;
    private NPC targetToPaint;

    public MaestroSlayer() {
        super();
        this.startTime = System.currentTimeMillis();
        addTask(new BankHandler());
        addTask(new EquipmentHandler());
        addTask(new CombatHandler());
        addTask(new TaskValidator());
        addTask(new TargetFinder());
        addTask(new MonsterMechanicHandler());
        addTask(new TaskGetter());
    }

    @Override
    public void onStart() throws InterruptedException {
        log("MaestroSlayer initializing...");
        RuntimeVariables.cache = new Cache(getDirectoryData() + "MaestroSlayer");
        RuntimeVariables.settings = RuntimeVariables.cache.getSettings();

        // Load slayer data - don't stop if data is missing
        boolean dataLoaded = true;
        if (RuntimeVariables.slayerContainer == null) {
            log("Warning: Failed to load slayer data container.");
            dataLoaded = false;
        } else if (RuntimeVariables.slayerContainer.getMasters().isEmpty()) {
            log("Warning: No slayer masters found in data file.");
            dataLoaded = false;
        }

        // ALWAYS SHOW GUI if data is not loaded properly
        if (!dataLoaded || Config.USE_GUI) {
            log("Opening configuration GUI...");
            this.mainFrame = new MainFrame(RuntimeVariables.settings);
            this.mainFrame.setVisible(true);

            // Wait for GUI to close
            int waitCount = 0;
            while (mainFrame.isVisible() && waitCount < 600) { // Max 60 seconds wait
                sleep(100);
                waitCount++;
            }

            if (waitCount >= 600) {
                log("GUI timeout - continuing with default settings");
            }
        }

        // Try to find a slayer master if data is available
        boolean masterFound = false;
        if (RuntimeVariables.slayerContainer != null && !RuntimeVariables.slayerContainer.getMasters().isEmpty()) {
            for (SlayerMaster master : RuntimeVariables.slayerContainer.getMasters()) {
                if (master != null && "Vannaka".equalsIgnoreCase(master.getName())) {
                    log("Slayer master set to: " + master.getName());
                    RuntimeVariables.currentMaster = master;
                    masterFound = true;
                    break;
                }
            }

            if (!masterFound && !RuntimeVariables.slayerContainer.getMasters().isEmpty()) {
                RuntimeVariables.currentMaster = RuntimeVariables.slayerContainer.getMasters().get(0);
                log("Using fallback master: " + RuntimeVariables.currentMaster.getName());
                masterFound = true;
            }
        }

        if (!masterFound) {
            log("No slayer master configured. Please set up slayer master in GUI on next start.");
        }

        // Initialize trackers and tasks
        log("Initializing trackers...");
        RuntimeVariables.experienceTracker = new ExperienceTracker();
        RuntimeVariables.experienceTracker.exchangeContext(getBot());
        RuntimeVariables.experienceTracker.start(Skill.SLAYER);
        RuntimeVariables.experienceTracker.start(Skill.ATTACK);
        RuntimeVariables.experienceTracker.start(Skill.STRENGTH);
        RuntimeVariables.experienceTracker.start(Skill.HITPOINTS);
        RuntimeVariables.experienceTracker.start(Skill.RANGED);
        RuntimeVariables.experienceTracker.start(Skill.MAGIC);
        RuntimeVariables.experienceTracker.start(Skill.DEFENCE);

        // Add support tasks
        if (!RuntimeVariables.settings.getPotions().isEmpty()) {
            log("Adding potion support");
            addTask(new PotionHandler(RuntimeVariables.settings.getPotions()));
        }
        if (RuntimeVariables.settings.isUseCannon()) {
            log("Adding cannon support");
            addTask(new CannonHandler());
        }
        log("Adding eating support");
        addTask(new FoodHandler(RuntimeVariables.settings.getFood()));
        log("Configuring Antiban");
        addTask(new AntibanHandler(RuntimeVariables.settings.getAntibanFrequency()));

        RuntimeVariables.combatStyle = CombatStyle.getCurrentCombatStyle(this);
        log("Combat style set to: " + RuntimeVariables.combatStyle.getName());

        // Check requirements if master is set
        if (RuntimeVariables.currentMaster != null && !RuntimeVariables.currentMaster.hasRequirements(this)) {
            log("Warning: You don't meet the requirements for " + RuntimeVariables.currentMaster.getName());
        }

        log("MaestroSlayer started successfully!");
        log("Please configure slayer settings in GUI if needed.");
        super.onStart();
    }

    @Override
    public void onExit() throws InterruptedException {
        log("MaestroSlayer stopped.");
        log("Enjoy the gains!");
    }

    @Override
    public void onPaint(Graphics2D g) {
        g.setColor(Color.RED);
        int mouseX = getMouse().getPosition().x;
        int mouseY = getMouse().getPosition().y;
        g.fillOval(mouseX, mouseY, 6, 6);
        g.drawLine(mouseX - 7, mouseY, mouseX + 7, mouseY);

        g.setColor(color1);
        g.fillRoundRect(7, 10, 178, 113, 16, 16);
        g.setFont(font1);
        g.setColor(color2);
        g.drawString("Time: " + getRuntimeFormat(System.currentTimeMillis() - startTime), 12, 54);
        g.setFont(font2);
        g.drawString("MaestroSlayer", 12, 26);
        g.setFont(font3);
        g.drawString("Version: " + getVersion(), 12, 36);
        g.setFont(font1);
        g.drawString("Kills left: " + formatNumber(RuntimeVariables.currentTask != null ? RuntimeVariables.currentTask.getKillsLeft() : 0), 12, 86);
        g.drawString("Slayer Exp: " + formatNumber(RuntimeVariables.experienceTracker.getGainedXP(Skill.SLAYER)) + "(" + formatNumber
                        (RuntimeVariables.experienceTracker.getGainedXPPerHour(Skill.SLAYER)) + ")", 12,
                102);
        g.drawString("Current Task: " + ((RuntimeVariables.currentTask == null || RuntimeVariables.currentTask.isFinished())
                ? "None" : RuntimeVariables.currentTask.getName()), 12, 118);
        g.drawString("Tasks: " + RuntimeVariables.tasksFinished, 12, 70);
        if (targetToPaint != null && targetToPaint.exists()) {
            if (Combat.isAttacking(myPlayer(), targetToPaint)) {
                g.setColor(Color.GREEN);
            } else {
                g.setColor(Color.RED);
            }
            g.drawPolygon(targetToPaint.getPosition().getPolygon(getBot()));
        }
    }

    @Override
    public void receivedBroadcast(Broadcast broadcast) {
        switch (broadcast.getKey()) {
            case "new-target":
                targetToPaint = (NPC) broadcast.getMessage();
                break;
        }
    }
}