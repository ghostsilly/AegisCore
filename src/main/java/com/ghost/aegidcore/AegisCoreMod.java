package com.ghost.aegidcore;

import com.ghost.aegidcore.item.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

// 这里的值应该与 META-INF/mods.toml 文件中的条目相匹配
@Mod(AegisCoreMod.MOD_ID)
public class AegisCoreMod {
    // 在一个通用的地方定义模组ID，方便所有内容引用
    public static final String MOD_ID = "aegis_core_mod";
    // 直接引用slf4j日志机
    private static final Logger LOGGER = LogUtils.getLogger();


    public AegisCoreMod(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        // 注册 commonSetup 方法进行 modloading
        modEventBus.addListener(this::commonSetup);

        // 注册物品
        ModItems.register(modEventBus);

        // 注册参加我们感兴趣的服务器及其他游戏活动
        MinecraftForge.EVENT_BUS.register(this);

        // 将该物品注册到创意标签页
        modEventBus.addListener(this::addCreative);

        // 注册我们模组的ForgeConfigSpec，这样Forge就能帮我们创建并加载配置文件
        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // 一些常见的设置代码
        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.logDirtBlock) {
            LOGGER.info("DIRT BLOCK >> {}", ForgeRegistries.BLOCKS.getKey(Blocks.DIRT));
        }

        LOGGER.info(Config.magicNumberIntroduction + Config.magicNumber);

        Config.items.forEach((item) -> LOGGER.info("ITEM >> {}", item.toString()));
    }

    // 将示例块项添加到构建块标签页中
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.ICE_ETHER);
            event.accept(ModItems.RAW_ICE_ETHER);
            event.accept(ModItems.CARDBOARD);
        }
    }

    // 你可以使用 SubscribeEvent，让事件总线发现调用的方法
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // 服务器开始时做点什么
        LOGGER.info("HELLO from server starting");
    }

    // 你可以使用 EventBusSubscriber 自动注册所有标注为 @SubscribeEvent 的类中的所有静态方法。
    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            // 一些客户端设置代码
            LOGGER.info("HELLO FROM CLIENT SETUP");
            LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
        }
    }
}
