package committee.nova.mods.avaritia_integration.integrations.mekanism.common.item.block.machine;

import committee.nova.mods.avaritia_integration.integrations.mekanism.common.block.attribute.AttributeMekIntegrationFactoryType;
import committee.nova.mods.avaritia_integration.integrations.mekanism.common.block.prefab.BlockMekIntegrationFactoryMachine.BlockMekIntegrationFactory;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import mekanism.api.text.EnumColor;
import mekanism.common.MekanismLang;
import mekanism.common.attachments.component.AttachedEjector;
import mekanism.common.attachments.component.AttachedSideConfig;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.item.block.ItemBlockTooltip;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.tier.FactoryTier;
import mekanism.api.tier.ITier;
import mekanism.common.block.attribute.AttributeTier;
import committee.nova.mods.avaritia_integration.integrations.mekanism.common.tier.MekIntegrationTier;
import committee.nova.mods.avaritia_integration.integrations.mekanism.common.util.MekIntegrationUtils;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ItemBlockMekIntegrationFactory extends ItemBlockTooltip<BlockMekIntegrationFactory<?>> {

    private static AttachedSideConfig getSideConfig(BlockMekIntegrationFactory<?> block) {
        return switch (Attribute.getOrThrow(block.builtInRegistryHolder(), AttributeMekIntegrationFactoryType.class)
                .getMekIntegrationFactoryType()) {
            case NEUTRON_COLLECTING -> AttachedSideConfig.CRYSTALLIZER;
            case SINGULARITY_COMPRESSING -> AttachedSideConfig.ELECTRIC_MACHINE;
        };
    }

    public ItemBlockMekIntegrationFactory(BlockMekIntegrationFactory<?> block, Properties properties) {
        super(block, true, properties
                .component(MekanismDataComponents.SORTING, false)
                .component(MekanismDataComponents.EJECTOR, AttachedEjector.DEFAULT)
                .component(MekanismDataComponents.SIDE_CONFIG, getSideConfig(block)));
    }

    public MekIntegrationTier getTier() {
        return MekIntegrationUtils.tier(Attribute.getTier(getBlock(), ITier.class));
    }

    /**
     * 父类 {@code ItemBlockMekanism#getName} 用 {@code ITier#getBaseTier().getColor()} 给名字染色；
     * MEKE/EME 等级没有 BaseTier（null），会 NPE。这里改用统一的 tier.color()，Mek/EM 结果与原版一致。
     */
    @Override
    public Component getName(@NotNull ItemStack stack) {
        Component name = getBlock().getName();
        MekIntegrationTier tier = getTier();
        TextColor color = tier == null ? null : tier.color();
        return color == null ? name : name.copy().withStyle(style -> style.withColor(color));
    }

    @Override
    protected void addTypeDetails(@NotNull ItemStack stack, @NotNull TooltipContext context,
                                  @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        // Should always be present but validate it just in case
        AttributeMekIntegrationFactoryType factoryType = Attribute.get(getBlock(),
                AttributeMekIntegrationFactoryType.class);
        if (factoryType != null) {
            tooltip.add(MekanismLang.FACTORY_TYPE.translateColored(EnumColor.INDIGO, EnumColor.GRAY,
                    factoryType.getMekIntegrationFactoryType()));
        }
        super.addTypeDetails(stack, context, tooltip, flag);
    }
}
