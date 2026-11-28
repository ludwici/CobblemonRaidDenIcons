package com.ludwici.cri.plugins.diorama;

import com.ludwici.cri.ModCompat;
import com.ludwici.cri.client.RaidMarkerLifecycle;
import com.ludwici.cri.client.RaidMarkerTexts;
import com.ludwici.cri.network.RaidBossHolder;
import com.necro.raid.dens.common.blocks.entity.RaidCrystalBlockEntity;
import com.necro.raid.dens.common.client.ClientRaidRegistry;
import com.necro.raid.dens.common.data.raid.RaidType;
import dev.diorama.api.DioramaAddon;
import dev.diorama.api.DioramaApi;
import dev.diorama.api.DioramaEntrypoint;
import dev.diorama.api.LayerContent;
import dev.diorama.api.MapLayer;
import dev.diorama.api.Marker;
import dev.diorama.api.ResourceId;
import dev.diorama.api.World;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import static com.ludwici.cri.CobblemonRaidDenIcons.LOGGER;

@DioramaEntrypoint
public final class CriDioramaAddon implements DioramaAddon, DioramaMarkerManager.AddonBackend {
    private final Map<BlockPos, RaidBossHolder> markers = new LinkedHashMap<>();
    private DioramaApi api;
    private MapLayer layer;
    private ClientLevel readyLevel;
    private World world;
    private boolean dirty;
    private boolean warnedLimit;

    @Override
    public void onReady(DioramaApi api) {
        this.api = api;
        layer = api.openLayer("raid_dens");
        DioramaMarkerManager.installAddonBackend(this);
        LOGGER.info("CRDI is using the Diorama Addon API {}", api.apiVersion());
    }

    @Override
    public boolean isReady() {
        return readyLevel != null && readyLevel == Minecraft.getInstance().level && layer.isOpen();
    }

    @Override
    public boolean isRegistered(BlockPos pos) {
        return markers.containsKey(pos);
    }

    @Override
    public boolean registerMarker(RaidCrystalBlockEntity blockEntity, Level level, RaidBossHolder holder) {
        if (!isReady() || blockEntity == null || level != readyLevel || ClientRaidRegistry.getRaidBoss(holder.bossId()) == null) {
            return false;
        }
        RaidBossHolder previous = markers.put(blockEntity.getBlockPos().immutable(), holder);
        if (!holder.equals(previous)) {
            dirty = true;
        }
        return true;
    }

    @Override
    public void unregisterMarker(BlockPos pos) {
        if (markers.remove(pos) != null) {
            dirty = true;
        }
    }

    @Override
    public void refreshIconStyle() {
        dirty = true;
    }

    @Override
    public void tick() {
        if (!layer.isOpen()) {
            markers.clear();
            readyLevel = null;
            world = null;
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        World current = minecraft.level == null ? null : api.world().orElse(null);
        ClientLevel level = current == null ? null : minecraft.level;
        if (level != null && !current.dimension().toString().equals(level.dimension().location().toString())) {
            level = null;
            current = null;
        }
        boolean changed = readyLevel != level || !Objects.equals(world == null ? null : world.worldId(), current == null ? null : current.worldId());
        if (changed) {
            markers.clear();
            readyLevel = level;
            world = current;
            dirty = true;
            warnedLimit = false;
            layer.replace(LayerContent.EMPTY);
            if (isReady()) {
                RaidMarkerLifecycle.markerApiReady();
            }
        }
        if (isReady() && dirty) {
            publishMarkers();
        }
    }

    private void publishMarkers() {
        LayerContent.Builder content = LayerContent.builder();
        int count = 0;
        for (Map.Entry<BlockPos, RaidBossHolder> entry : markers.entrySet()) {
            if (count == LayerContent.MAX_MARKERS) {
                if (!warnedLimit) {
                    LOGGER.warn("Diorama raid layer reached its {} marker limit", LayerContent.MAX_MARKERS);
                    warnedLimit = true;
                }
                break;
            }
            RaidBossHolder holder = entry.getValue();
            var boss = ClientRaidRegistry.getRaidBoss(holder.bossId());
            if (boss == null) {
                continue;
            }
            BlockPos pos = entry.getKey();
            boolean tera = ("tera".equalsIgnoreCase(boss.getFeature()) || holder.raidType() == RaidType.STELLAR) && ModCompat.MEGA_SHOWDOWN_LOADED;
            String label = RaidMarkerTexts.detailedTitle(boss.getDisplaySpecies().getTranslatedName(), holder.adventure(), holder.raidType(), holder.stars());
            content.add(Marker.builder(world.dimension(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)
                    .icon(ResourceId.of(DioramaMarkerManager.iconId(holder, tera)))
                    .rgb(holder.raidType().getColor() & 0xFFFFFF)
                    .size(Marker.ICON_SIZE)
                    .label(limitLabel(label))
                    .build());
            count++;
        }
        layer.replace(content.build());
        dirty = false;
    }

    private static String limitLabel(String label) {
        String plain = label.replaceAll("§.", "").strip();
        if (plain.length() <= Marker.MAX_LABEL_LENGTH) {
            return plain;
        }
        int end = Marker.MAX_LABEL_LENGTH - 1;
        if (Character.isHighSurrogate(plain.charAt(end - 1))) {
            end--;
        }
        return plain.substring(0, end).stripTrailing() + "…";
    }
}
