package committee.nova.mods.avaritia_integration.integrations.mekanism.common.util;

import committee.nova.mods.avaritia_integration.AvaritiaIntegration;
import committee.nova.mods.avaritia_integration.integrations.mekanism.common.tier.MekIntegrationTier;
import committee.nova.mods.avaritia_integration.integrations.mekanism.common.tier.MekIntegrationTier.Family;

import net.neoforged.fml.ModList;

import fr.iglee42.evolvedmekanism.tiers.EMFactoryTier;
import mekanism.api.tier.BaseTier;
import mekanism.api.tier.ITier;
import mekanism.common.tier.FactoryTier;
import mekanism.common.util.EnumUtils;
import net.minecraft.network.chat.TextColor;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MekIntegrationUtils {

    private static final MekIntegrationTier[] FACTORY_TIERS = buildFactoryTiers();

    private MekIntegrationUtils() {}

    /**
     * 所有可用的工厂等级：Mek 原生 4 级 + Evolved Mekanism 5 级（若加载）
     * + Mekanism Extras 4 级（若加载）+ EMExtras 4 级（若加载），按升级链顺序排列。
     *
     * <p>Evolved Mekanism 在运行时扩展 {@code FactoryTier} 枚举，
     * {@link EnumUtils#FACTORY_TIERS} 里可能已经包含它的等级；用身份去重，不重复登记。</p>
     */
    public static MekIntegrationTier[] getFactoryTier() {
        return FACTORY_TIERS;
    }

    public static MekIntegrationTier nextFactoryTier(MekIntegrationTier tier) {
        for (int i = 0; i < FACTORY_TIERS.length - 1; i++) {
            if (FACTORY_TIERS[i] == tier) {
                return FACTORY_TIERS[i + 1];
            }
        }
        return null;
    }

    /** 基础工厂等级（Mek BASIC，3 进程），普通单机的升级目标。 */
    public static MekIntegrationTier basicTier() {
        for (MekIntegrationTier tier : FACTORY_TIERS) {
            if (tier.is(FactoryTier.BASIC)) {
                return tier;
            }
        }
        return FACTORY_TIERS.length == 0 ? null : FACTORY_TIERS[0];
    }

    /** 把 {@code AttributeTier} 里的等级（本次注册的都是包装类型）转回 {@link MekIntegrationTier}。 */
    public static MekIntegrationTier tier(ITier tier) {
        if (tier instanceof MekIntegrationTier wrapped) {
            return wrapped;
        }
        for (MekIntegrationTier candidate : FACTORY_TIERS) {
            if (candidate.raw() == tier) {
                return candidate;
            }
        }
        return null;
    }

    /** 注册名前缀：统一用包装后的 name，避免非 Mek 等级没有 BaseTier 时 NPE。 */
    public static String tierName(ITier tier) {
        if (tier instanceof MekIntegrationTier wrapped) {
            return wrapped.name();
        }
        return tier.getBaseTier() == null ? "" : tier.getBaseTier().getLowerName();
    }

    /** 工厂 GUI 宽度：>9 并行进入宽版布局（EM 的 11/13/… 与原公式完全一致）。 */
    public static int factoryGuiWidth(MekIntegrationTier tier) {
        int processes = tier.processes();
        return processes > 9 ? 58 + 19 * (processes - 1) : 176;
    }

    /** 工厂玩家物品栏/GUI 标题的 X 偏移：与 {@link #factoryGuiWidth} 配套。 */
    public static int factoryInventoryXOffset(MekIntegrationTier tier) {
        int processes = tier.processes();
        if (processes > 9) {
            return 44 + Math.round(19.0F * (processes - 11) / 2.0F);
        }
        return tier.is(FactoryTier.ULTIMATE) ? 26 : 8;
    }

    private static MekIntegrationTier[] buildFactoryTiers() {
        List<MekIntegrationTier> list = new ArrayList<>();
        Set<Object> seen = new HashSet<>();
        if (EnumUtils.FACTORY_TIERS != null) {
            for (FactoryTier tier : EnumUtils.FACTORY_TIERS) {
                addMek(list, seen, tier, Family.MEKANISM);
            }
        }
        if (ModList.get().isLoaded("evolvedmekanism")) {
            addMek(list, seen, EMFactoryTier.OVERCLOCKED, Family.EVOLVED_MEKANISM);
            addMek(list, seen, EMFactoryTier.QUANTUM, Family.EVOLVED_MEKANISM);
            addMek(list, seen, EMFactoryTier.DENSE, Family.EVOLVED_MEKANISM);
            addMek(list, seen, EMFactoryTier.MULTIVERSAL, Family.EVOLVED_MEKANISM);
            addMek(list, seen, EMFactoryTier.CREATIVE, Family.EVOLVED_MEKANISM);
        }
        // 反射加载：没有编译依赖，模组没装就静默跳过
        addReflective(list, seen, "com.jerry.mekextras.common.tier.ExtraFactoryTier", Family.MEKANISM_EXTRAS);
        addReflective(list, seen, "io.github.masyumero.emextras.common.tier.EMExtraFactoryTier", Family.EME_EXTRAS);
        MekIntegrationTier[] tiers = list.toArray(MekIntegrationTier[]::new);
        AvaritiaIntegration.LOGGER.info("MekIntegration factory tiers ({}): {}", tiers.length,
                java.util.Arrays.stream(tiers).map(tier -> tier.name() + "x" + tier.processes()).toList());
        return tiers;
    }

    private static void addMek(List<MekIntegrationTier> list, Set<Object> seen, FactoryTier tier, Family family) {
        if (tier == null || !seen.add(tier)) {
            return;
        }
        BaseTier base = tier.getBaseTier();
        String name = base != null ? base.getLowerName() : tier.name().toLowerCase(Locale.ROOT);
        TextColor color = base != null ? base.getColor() : null;
        list.add(new MekIntegrationTier(family, tier, name, tier.processes, base, color));
    }

    /** 反射取 MEKE/EME 等级颜色：ExtraFactoryTier#getAdvanceTier().getColor() / EMExtraFactoryTier#getEMExtraTier().getColor()。 */
    private static TextColor tierColor(Object tier) {
        try {
            Object advanced = null;
            for (String method : new String[]{"getAdvanceTier", "getEMExtraTier"}) {
                try {
                    advanced = tier.getClass().getMethod(method).invoke(tier);
                    break;
                } catch (NoSuchMethodException ignored) {
                }
            }
            if (advanced != null) {
                Object color = advanced.getClass().getMethod("getColor").invoke(advanced);
                if (color instanceof TextColor textColor) {
                    return textColor;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void addReflective(List<MekIntegrationTier> list, Set<Object> seen, String className, Family family) {
        try {
            Class<?> clazz = Class.forName(className);
            Method values = clazz.getMethod("values");
            Field processesField = clazz.getField("processes");
            for (Object value : (Object[]) values.invoke(null)) {
                if (value == null || !seen.add(value)) {
                    continue;
                }
                String name = ((Enum<?>) value).name().toLowerCase(Locale.ROOT);
                list.add(new MekIntegrationTier(family, value, name, processesField.getInt(value), null, tierColor(value)));
            }
        } catch (Throwable ignored) {
            // 对应模组不存在或等级结构不同：跳过
        }
    }
}
