package com.yanderemod;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(YandereMod.MODID)
public class YandereMod {
    public static final String MODID = "yanderemod";

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

    public static final RegistryObject<Item> DIARY = ITEMS.register("yandere_diary",
            () -> new YandereDiaryItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<EntityType<YandereEntity>> YANDERE = ENTITIES.register(
            "yandere",
            () -> EntityType.Builder.of(YandereEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(10)
                    .build(MODID + ":yandere"));

    public YandereMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ITEMS.register(modBus);
        ENTITIES.register(modBus);

        modBus.addListener(this::onCommonSetup);
        modBus.addListener(this::onAttributes);
        modBus.addListener(this::onCreativeTab);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }

    private void onAttributes(EntityAttributeCreationEvent event) {
        event.put(YANDERE.get(), YandereEntity.createAttributes().build());
    }

    private void onCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(DIARY.get());
        }
    }

    /** Si ya tienes una companera, cambia su personaje. Si no, aparece una nueva. */
    public static void summonOrChange(ServerPlayer player, YandereCharacter character) {
        ServerLevel level = player.serverLevel();

        List<? extends YandereEntity> existing = level.getEntities(
                EntityTypeTest.forClass(YandereEntity.class), e -> e.isOwnedBy(player));

        if (!existing.isEmpty()) {
            YandereEntity companion = existing.get(0);
            companion.setCharacter(character);
            companion.teleportTo(player.getX(), player.getY(), player.getZ());
            player.displayClientMessage(
                    Component.translatable("yandere.message.changed", character.displayName), true);
            return;
        }

        YandereEntity companion = YANDERE.get().create(level);
        if (companion == null) {
            return;
        }
        companion.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0.0F);
        companion.tame(player);
        companion.setCharacter(character);
        level.addFreshEntity(companion);
        player.displayClientMessage(
                Component.translatable("yandere.message.summoned", character.displayName), true);
    }
}
