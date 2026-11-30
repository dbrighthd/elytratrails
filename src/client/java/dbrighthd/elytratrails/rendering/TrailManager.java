package dbrighthd.elytratrails.rendering;

import dbrighthd.elytratrails.api.ElytraTrailsAPI;
import dbrighthd.elytratrails.api.ResolvedValues;
import dbrighthd.elytratrails.config.ModConfig;
import dbrighthd.elytratrails.config.pack.ResolvedSampleSettings;
import dbrighthd.elytratrails.config.pack.ResolvedTrailSettings;
import dbrighthd.elytratrails.handler.ArrowHandler;
import dbrighthd.elytratrails.network.ClientPlayerConfigStore;
import dbrighthd.elytratrails.util.ElytraTimeUtil;
import dbrighthd.elytratrails.util.FlashBackUtil;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

import static dbrighthd.elytratrails.ElytraTrailsClient.getConfig;
import static dbrighthd.elytratrails.config.pack.TrailPackConfigManager.*;
import static dbrighthd.elytratrails.twirling.TwirlManager.isRolling;
import static dbrighthd.elytratrails.util.ModelTransformationUtil.getUnsignedAOA;
import static java.lang.Math.cos;
import static java.lang.Math.sin;

public class TrailManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(TrailManager.class);

    private final Int2ObjectMap<EntityTrailGroup> activeTrails = new Int2ObjectOpenHashMap<>();
    public final Map<Long, Float> deadPointDistance = new HashMap<>();
    long trailId = 0;
    private final PerlinNoise perlinNoise = new PerlinNoise(RandomSource.create());
    private final List<Trail> trails = new ArrayList<>();
    private float lastSample;
    private final Set<Long> trailsToRemove = new HashSet<>();
    private float now = ElytraTimeUtil.currentMillis();
    private float past = ElytraTimeUtil.currentMillis();
    private float deltaT;
    private final WingTipSampler sampler;
    private ModConfig modConfig;



    public TrailManager(WingTipSampler sampler) {
        this.sampler = sampler;

        ClientTickEvents.END_CLIENT_TICK.register(this::removeDeadPoints);
        LevelExtractionEvents.END_EXTRACTION.register(_ -> {
            modConfig = getConfig();
            now = ElytraTimeUtil.currentMillis();
            deltaT = now - past;
            doWindOffset();
            boolean recordEmitters = true;
            if ((now - lastSample) < (long)(1000f / modConfig.maxSamplePerSecond)) {
                if (modConfig.alwaysSnapTrail) {
                    recordEmitters = false;
                } else {
                    return;
                }
            } else {
                lastSample = ElytraTimeUtil.currentMillis();
            }
            synchronized (activeTrails) {
            if (!modConfig.enableAllTrails) {
                removeAllTrails();
                return;
            }
                gatherPlayerTrails(Minecraft.getInstance(), recordEmitters);
                if (ElytraTrailsAPI.doAPIOverridesExist() || modConfig.extendedEmfSupport && (!entitiesWithTrails.isEmpty() || !entitiesWithTrailOverrides.isEmpty())) {
                    gatherEntityTrails(Minecraft.getInstance(), recordEmitters);
                }
            }
            past = ElytraTimeUtil.currentMillis();
        });
    }
    public void doWindOffset()
    {
        if(modConfig.applyWind)
        {
            for (Trail trail : trails) {
                List<Trail.Point> points = trail.points();
                points.replaceAll(point -> point.addPositionOffset(positionToWindVector(point)));

            }
        }
    }
    //This might not be a good way to make a 3d direction based on position, but its what I could think of
    Vec3 positionToWindVector(Trail.Point point)
    {
        double t = now * (modConfig.windTimeScale * 0.0001);
        Vec3 combined = point.pos().scale(0.02 * modConfig.windScale);
        double outPerlin1 = perlinNoise.get(combined.x, combined.y, combined.z + t);
        double outPerlin2 = perlinNoise.get(combined.x + 100, combined.y + 50, combined.z -100 + t); //arbitrary offset just so the second angle is different
        double angleRad1 = outPerlin1 * 2 * Math.PI;
        double angleRad2 = outPerlin2 * 2 * Math.PI;
        return (new Vec3(sin(angleRad1) * cos(angleRad2), cos(angleRad1), sin(angleRad1) * sin(angleRad2))).scale(0.0005).scale(deltaT * modConfig.windSpeed);
    }
    public long newTrailId() {
        return trailId++;
    }

    public boolean isActiveTrail(Trail trail) {
        return (activeTrails.containsKey(trail.entityId()) && activeTrails.get(trail.entityId()).trails().contains(trail));
    }

    public PlayerSpeedData getPlayerSpeedData(LivingEntity entity, ResolvedTrailSettings trailSettings)
    {
        if(trailSettings.aoaBasedAlpha() || trailSettings.aoaBasedWidth())
        {
            return new PlayerSpeedData(entity.getDeltaMovement().length(), (float)Math.abs(Math.toDegrees(getUnsignedAOA(entity))), true);
        }
        else
        {
            return new PlayerSpeedData(entity.getDeltaMovement().length(), 0, false);
        }
    }

    @SuppressWarnings("unused")
    public boolean entityHasActiveTrails(int eid) {
        return (activeTrails.containsKey(eid));
    }

    private void removeDeadPoints(Minecraft ctx) {
        synchronized (activeTrails) {
            long currentTime = ElytraTimeUtil.currentMillis();
            if (getConfig().logTrails) {
                for (Trail trail : trails) {
                    if (trail.points().isEmpty()) {
                        LOGGER.info("Removed trail from entity {}, no trail points.", trail.entityId());
                        continue;
                    }
                    if (trail.points().stream().allMatch(p -> currentTime - p.epoch() > trail.config().trailLifetime() * 1000)) {
                        LOGGER.info("Removed trail from entity {}, all trail points exceeded lifetime {}", trail.entityId(), trail.config().trailLifetime());
                    }

                }
            }
            trails.removeIf(trail -> trailsToRemove.contains(trail.trailId()));
            trailsToRemove.clear();
            trails.removeIf(t -> (t.points().isEmpty() || t.points().stream().allMatch(p -> currentTime - p.epoch() > t.config().trailLifetime() * 1000)) && removeTrailFromMap(t));
            for (Trail trail : trails) {
                if (trail.colorOverride() != null) {
                    trail.colorOverride().setColor();
                }
                List<Trail.Point> points = trail.points();
                if (points.size() < 2) continue;

                float removedDistance = 0.0f;
                long lifetimeMs = (long) (trail.config().trailLifetime() * 1000.0);

                while (points.size() > 1) {
                    Trail.Point point = points.get(0);

                    if (currentTime - point.epoch() <= lifetimeMs) {
                        break;
                    }

                    removedDistance += (float) point.pos().distanceTo(points.get(1).pos());
                    points.removeFirst();
                }

                if (removedDistance > 0.0f) {
                    deadPointDistance.merge(trail.trailId(), removedDistance, Float::sum);
                }
            }
        }
    }

    public boolean removeTrailFromMap(Trail trail) {
        deadPointDistance.remove(trail.trailId());
        if(isActiveTrail(trail))
        {
            stopTrail(trail.entityId());
        }
        return true;

    }

    public void queueTrailDeletion(long trailId)
    {
        trailsToRemove.add(trailId);
    }


    public void stopTrail(int entityId) {
        if (getConfig().logTrails && activeTrails.containsKey(entityId)) {
            LOGGER.info("Stopped trail for entity {}", entityId);
        }
        activeTrails.remove(entityId);
    }

    private void gatherPlayerTrails(Minecraft ctx, boolean recordEmitter) {
        if (ctx.level == null) return;
        boolean isInFlashback = FlashBackUtil.isInReplay();
        sampler.frameSetup(ctx, modConfig);
        for (Entity entity : ctx.level.entitiesForRendering()) {
            if (!(entity instanceof Avatar player) || ((!ClientPlayerConfigStore.serverTrailsEnabled) && entity.getId() != (Minecraft.getInstance().player != null ? Minecraft.getInstance().player.getId() : 0)) && !isInFlashback) {
                continue;
            }
            int eid = player.getId();
            ResolvedTrailSettings config = getConfigFromPlayerId(eid);
            ResolvedSampleSettings sampleSettings = getDefaultEntitySettings(player);
            boolean valid = TrailManager.isPlayerTrailValid(config, player);

            if (valid) {
                WingTipSampler.PlayerEmitters playerEmitters = sampler.getPlayerTrailEmitterPositions(player, ctx.getDeltaTracker().getGameTimeDeltaPartialTick(false));
                if(!playerEmitters.valid())
                {
                    continue;
                }
                List<Emitter> emitters = new ArrayList<>(playerEmitters.emitters());
                PlayerSpeedData speedData = getPlayerSpeedData(player, config);
                if (emitters.isEmpty()) {
                    if (modConfig.logTrails) {
                        LOGGER.info("Empty Emitters from {}, resetting trails if exist", eid);
                    }
                    activeTrails.remove(eid);
                    continue;
                }
                if(modConfig.emfSupport)
                {
                    WingTipSampler.EntityEmitters modelEmitters = sampler.getEntityTrailEmitterPositions(player, ctx.getDeltaTracker().getGameTimeDeltaPartialTick(false),sampleSettings);
                    if(modelEmitters.changedModelVariant())
                    {
                        activeTrails.remove(eid);
                        continue;
                    }
                    emitters.addAll(modelEmitters.emitters());
                }
                if (!recordEmitter) {
                    continue;
                }
                EntityTrailGroup trailGroup = activeTrails.computeIfAbsent(eid, id -> {
                    List<Trail> emittedTrails = new ArrayList<>();
                    int emitterId = 0;
                    for (Emitter emitter : emitters) {
                        emittedTrails.add(Trail.createTrail(player.getId(), emitter, emitterId, newTrailId(),sampleSettings.useColorOverride() ? ElytraTrailsAPI.getColorOverrideForEntity(entity) : null, null));
                        emitterId++;
                    }

                    trails.addAll(emittedTrails);
                    if (modConfig.logTrails) {
                        LOGGER.info("Created new trail group with {} trails for entity {} (player)", emittedTrails.size(), id);
                    }
                    return new EntityTrailGroup(
                            emittedTrails
                    );
                });
                if (trailGroup.trails().size() != emitters.size()) {
                    activeTrails.remove(eid);
                    continue;
                }
                for (int i = 0; i < trailGroup.trails().size(); i++) {

                    Trail trail = trailGroup.trails().get(i);
                    Emitter emitter = emitters.get(i);
                    trail.points().add(new Trail.Point(emitter.position(), speedData,emitter.visible(),  modConfig.simplifyLighting ? LightCoordsUtil.getLightCoords(ctx.level, BlockPos.containing(emitter.position())) : LightCoordsUtil.FULL_BRIGHT));}
            } else {
                stopTrail(eid);
            }
        }
    }

    public int activeTrailsNumber() {
        return activeTrails.values().stream()
                .mapToInt(group -> group.trails().size())
                .sum();
    }

    public int trailsNumber() {
        return trails.size();
    }

    private void gatherEntityTrails(Minecraft ctx, boolean recordEmitter) {
        if (ctx.level == null) return;
        gatherEntityTrailsInIterable(ctx,recordEmitter,ctx.level.entitiesForRendering(), false);
        ArrowHandler.tickArrows(ctx.getDeltaTracker().getGameTimeDeltaPartialTick(false));
    }

    public void gatherEntityTrailsInIterable(Minecraft ctx, boolean recordEmitter, Iterable<Entity> entities, boolean fake)
    {
        for (Entity entity : entities) {
            if (entity instanceof Avatar) {
                continue;
            }
            boolean hasAPIOverrides = ElytraTrailsAPI.entityHasAnyTrailOverrides(entity);
            if (!hasAPIOverrides && (!doesEntityHaveEmfTrails(entity) && ((!modConfig.tryWithoutEmf) && doesEntityHaveOverrides(entity)) || (!doesEntityHaveOverrides(entity) && !doesEntityHaveEmfTrails(entity)))) {
                continue;
            }
            int eid = entity.getId();
            ResolvedValues resolvedValues;
            if(hasAPIOverrides)
            {
                resolvedValues = ElytraTrailsAPI.getTrailOverrides(entity);
            }
            else
            {
                resolvedValues = null;
            }
            ResolvedSampleSettings config = resolvedValues != null ? resolvedValues.sampleSettings() : getConfigFromEntity(entity);
            boolean valid = TrailManager.isEntityTrailValid(config, entity);

            if (valid) {
                List<Emitter> emitters = sampler.getEntityTrailEmitterPositions(entity, ctx.getDeltaTracker().getGameTimeDeltaPartialTick(false), config).emitters();
                double speed = entity.getDeltaMovement().length();
                if (emitters.isEmpty()) {
                    if (modConfig.logTrails) {
                        LOGGER.info("Empty Emitters from non-player entity {} ({}), resetting trails if exist", eid, entity.getType());
                    }
                    activeTrails.remove(eid);
                    continue;
                }
                if (!recordEmitter) {
                    continue;
                }
                EntityTrailGroup trailGroup = activeTrails.computeIfAbsent(eid, id -> {
                    List<Trail> emittedTrails = new ArrayList<>();
                    int emitterId = 0;
                    for (Emitter emitter : emitters) {
                        emittedTrails.add(Trail.createTrail(entity.getId(), emitter, emitterId, newTrailId(), config.useColorOverride() ? ElytraTrailsAPI.getColorOverrideForEntity(entity) : null, resolvedValues != null ? resolvedValues.resolvedTrailSettings() : null));
                        emitterId++;
                    }

                    trails.addAll(emittedTrails);
                    if (modConfig.logTrails) {
                        LOGGER.info("Created new trail group with {} trails for entity {} ({}})", emittedTrails.size(), id, entity.getType());
                    }
                    return new EntityTrailGroup(
                            emittedTrails
                    );
                });
                if (trailGroup.trails().size() != emitters.size()) {
                    activeTrails.remove(eid);
                    continue;
                }
                for (int i = 0; i < trailGroup.trails().size(); i++) {

                    Trail trail = trailGroup.trails().get(i);
                    Emitter emitter = emitters.get(i);
                    trail.points().add(new Trail.Point(emitter.position(), new PlayerSpeedData(speed, 0, false), emitter.visible(), modConfig.simplifyLighting ? LightCoordsUtil.getLightCoords(ctx.level, BlockPos.containing(emitter.position())) : LightCoordsUtil.FULL_BRIGHT));
                }
            } else {
                if(!(entity instanceof AbstractArrow && modConfig.arrowOvershoot)) {
                    stopTrail(eid);
                }
            }
        }
    }
    public static ResolvedTrailSettings getConfigFromPlayerId(int entityId) {
        return resolveFromPlayerConfig(ClientPlayerConfigStore.getOrDefault(entityId));
    }

    public static ResolvedSampleSettings getConfigFromEntity(Entity entity) {
        return getDefaultEntitySettings(entity);
    }

    public static boolean isPlayerTrailValid(ResolvedTrailSettings config, Entity entity) {
        if (entity instanceof Avatar player) {
            if (!player.isFallFlying()) {
                return false;
            }
        }
        return (isRolling(entity.getId()) && config.alwaysShowTrailDuringTwirl()) || !config.speedDependentTrail() || (entity.getDeltaMovement().lengthSqr() > config.trailMinSpeed() * config.trailMinSpeed());
    }

    public static boolean isEntityTrailValid(ResolvedSampleSettings config, Entity entity) {
        if (entity instanceof Avatar player) {
            if (!player.isFallFlying()) {
                return false;
            }
        }
        return (!config.speedDependentTrail() || (Math.max(entity.getKnownSpeed().lengthSqr(),entity.getDeltaMovement().lengthSqr()) > config.trailMinSpeed() * config.trailMinSpeed()));
    }

    public List<Trail> trails() {
        return trails;
    }

    public void removeAllTrails() {
        if (modConfig != null && modConfig.logTrails) {
            LOGGER.info("Cleared {} trails, of which {} were active.", trails.size(), activeTrails.size());
        }
        activeTrails.clear();
        trails.clear();
    }

    public void stopAllTrails() {
        if (modConfig != null && modConfig.logTrails) {
            LOGGER.info("Stopped {} active trails", activeTrails.size());
        }
        activeTrails.clear();
    }
}
