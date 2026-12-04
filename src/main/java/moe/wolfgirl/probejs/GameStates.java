package moe.wolfgirl.probejs;

import dev.latvian.mods.kubejs.util.Lazy;
import moe.wolfgirl.probejs.misc.gui.DumpScreen;
import moe.wolfgirl.probejs.utils.GameUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModInfo;

import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class GameStates {
    public static final Set<String> MIXIN_LANG_KEYS = new HashSet<>();
    public static final Set<String> RECIPE_IDS = new HashSet<>();
    public static DumpScreen DUMP_SCREEN = null;
    // It is better to call DUMP_STATE directly rather than checking if dump screen is null, because dump state ensures
    // null-check when inside the dumping lifecycle. If used outside of dumping, use DUMP_SCREEN with null-check instead.
    public static DumpState DUMP_STATE = null;

    public static final Supplier<Set<String>> LANG_KEYS = () ->
            Language.getInstance() instanceof ClientLanguage clientLanguage ?
                    clientLanguage.storage.keySet()
                            .stream()
                            .filter(s -> s.toLowerCase().equals(s) && !s.startsWith("_"))
                            .collect(Collectors.toSet()) :
                    Set.of();

    public static final Supplier<Set<String>> TEXTURES = () ->
            Minecraft.getInstance()
                    .getAtlasManager()
                    .getAtlasOrThrow(TextureAtlas.LOCATION_BLOCKS)
                    .texturesByName
                    .keySet()
                    .stream().map(Identifier::toString)
                    .collect(Collectors.toSet());

    public static final Supplier<Set<String>> MODS = () ->
            ModList.get()
                    .getMods()
                    .stream()
                    .map(IModInfo::getModId)
                    .collect(Collectors.toSet());

    public static final Supplier<Set<String>> LOOT_TABLES = () -> {
        MinecraftServer server = GameUtils.getCurrentServer();
        if (server == null) return Set.of();
        return server.reloadableRegistries()
                .lookup()
                .lookup(Registries.LOOT_TABLE)
                .map(lookup -> lookup.listElementIds()
                        .map(ResourceKey::identifier)
                        .map(Identifier::toString)
                        .collect(Collectors.toSet()))
                .orElse(Set.of());
    };

    // For probing stuffs
    public static BlockPos LAST_RIGHTCLICKED = null;
    public static Entity LAST_ENTITY = null;

    public static final Lazy<ClientLanguage> DEFAULT_LANGUAGE = Lazy.of(() -> {
        ResourceManager manager = Minecraft.getInstance().getResourceManager();
        return ClientLanguage.loadFrom(manager, List.of(Language.DEFAULT), false);
    });
}
