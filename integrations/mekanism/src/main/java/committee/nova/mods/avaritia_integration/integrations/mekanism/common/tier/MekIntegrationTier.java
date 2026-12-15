package committee.nova.mods.avaritia_integration.integrations.mekanism.common.tier;

import mekanism.api.tier.BaseTier;
import mekanism.api.tier.ITier;
import net.minecraft.network.chat.TextColor;

/**
 * 统一的工厂等级包装，把四种来源的等级收敛成一个类型：
 * <ul>
 *   <li>Mekanism 原生等级（{@code mekanism.common.tier.FactoryTier}）</li>
 *   <li>Evolved Mekanism 在运行时注入 {@code FactoryTier} 的等级（OVERCLOCKED..CREATIVE）</li>
 *   <li>Mekanism Extras 的 {@code ExtraFactoryTier}（ABSOLUTE..INFINITE）</li>
 *   <li>EMExtras 的 {@code EMExtraFactoryTier}（ABSOLUTE_OVERCLOCKED..INFINITE_MULTIVERSAL）</li>
 * </ul>
 * 后两者的等级枚举与本模组没有编译依赖，通过反射加载；未安装时对应等级不会出现。
 *
 * <p>注意：{@link #getBaseTier()} 只对 Mek/EM 等级非空——MEKE/EME 的等级没有 Mek 的
 * {@link BaseTier}，注册名一律使用 {@link #name()}。</p>
 */
public final class MekIntegrationTier implements ITier {

    public enum Family {
        MEKANISM,
        EVOLVED_MEKANISM,
        MEKANISM_EXTRAS,
        EME_EXTRAS
    }

    private final Family family;
    private final Object raw;
    private final String name;
    private final int processes;
    private final BaseTier baseTier;
    private final TextColor color;

    public MekIntegrationTier(Family family, Object raw, String name, int processes, BaseTier baseTier, TextColor color) {
        this.family = family;
        this.raw = raw;
        this.name = name;
        this.processes = processes;
        this.baseTier = baseTier;
        this.color = color;
    }

    public Family family() {
        return family;
    }

    /** 原始等级对象（FactoryTier / ExtraFactoryTier / EMExtraFactoryTier）。 */
    public Object raw() {
        return raw;
    }

    /** 小写注册名，如 basic / overclocked / absolute / absolute_overclocked。 */
    public String name() {
        return name;
    }

    /** 并行进程数（等级决定）。 */
    public int processes() {
        return processes;
    }

    @Override
    public BaseTier getBaseTier() {
        return baseTier;
    }

    /** 名字染色用颜色（Mek/EM 来自 BaseTier，MEKE/EME 反射取各自 AdvancedTier/EMExtraTier 的 getColor）。 */
    public TextColor color() {
        return color;
    }

    /** 是否就是某个 Mek FactoryTier（BASIC/ADVANCED/ELITE/ULTIMATE 或 EM 注入的等级）。 */
    public boolean is(Object rawTier) {
        return raw == rawTier;
    }
}
