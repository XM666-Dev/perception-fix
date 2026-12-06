package it.hurts.octostudios.perception.common.modules.trail.misc.wrapper.base;

import it.hurts.octostudios.octolib.module.particle.trail.EntityTrailProvider;
import it.hurts.octostudios.perception.common.modules.trail.config.data.TrailConfigData;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class TrailWrapper<T extends Entity> extends EntityTrailProvider<T> {
    @Getter
    @Setter
    private TrailConfigData data;

    public TrailWrapper(T entity, TrailConfigData data) {
        super(entity);

        this.data = data;
    }

    @Override
    public int getTrailMaxLength() {
        return data.getMaxPoints();
    }

    @Override
    public int getTrailUpdateFrequency() {
        return data.getUpdateFrequency();
    }

    @Override
    public double getTrailScale() {
        return data.getSize();
    }

    @Override
    public Vec3 getTrailPosition(float partialTicks) {
        var offset = data.getPositionOffset();

        var entityPosition = (entity.tickCount > 1 ? entity.getPosition(partialTicks) : entity.position()).add(entity.getDeltaMovement().normalize().scale(-data.getMotionShift())).add(offset.x(), offset.y(), offset.z());

        var player = entity.getCommandSenderWorld().getNearestPlayer(entity, getTrailRenderDistance());

        if (player == null)
            return entityPosition;

        var playerPosition = player.getEyePosition(partialTicks);

        entityPosition = entityPosition.add(entityPosition.subtract(playerPosition).normalize().scale(data.getBackwardShift()));

        return entityPosition;
    }

    @Override
    public boolean isTrailGrowing() {
        return entity.getKnownMovement().length() >= data.getMinSpeed();
    }

    @Override
    public boolean isTrailAlive() {
        return entity.isAlive();
    }

    @Override
    public int getTrailFadeInColor() {
        return getTrailColor(data.getFadeInColor());
    }

    @Override
    public int getTrailFadeOutColor() {
        return getTrailColor(data.getFadeOutColor());
    }

    protected int getTrailColor(String configuredColor) {
        var color = (int) Long.parseLong(configuredColor.replace("#", ""), 16);

        if (!data.isUseWeaponItemColor())
            return color;

        var weaponItem = getWeaponItem();

        if (weaponItem.isEmpty())
            return color;

        var displayName = weaponItem.getDisplayName();

        var displayNameColor = getLeadingDisplayNameColor(displayName.getString());

        if (displayNameColor == null) {
            var styleColor = displayName.getStyle().getColor();
            displayNameColor = styleColor == null ? null : styleColor.getValue();
        }

        if (displayNameColor == null)
            return color;

        return color & 0xFF000000 | displayNameColor & 0x00FFFFFF;
    }

    private ItemStack getWeaponItem() {
        var weaponItem = entity.getWeaponItem();

        if (weaponItem != null && !weaponItem.isEmpty())
            return weaponItem;

        // AbstractArrow.firedFromWeapon is not synchronized to the client. The owner is,
        // so use the weapon still held by the shooter when the arrow data is unavailable.
        if (entity instanceof Projectile projectile && projectile.getOwner() != null) {
            var ownerWeaponItem = projectile.getOwner().getWeaponItem();

            if (ownerWeaponItem != null)
                return ownerWeaponItem;
        }

        return ItemStack.EMPTY;
    }

    private Integer getLeadingDisplayNameColor(String displayName) {
        var index = displayName.startsWith("[") ? 1 : 0;

        while (index + 1 < displayName.length() && displayName.charAt(index) == ChatFormatting.PREFIX_CODE) {
            var code = Character.toLowerCase(displayName.charAt(index + 1));

            if (code == 'x' && index + 13 < displayName.length()) {
                var hexColor = new StringBuilder(6);

                for (var hexIndex = 0; hexIndex < 6; hexIndex++) {
                    var prefixIndex = index + 2 + hexIndex * 2;

                    if (displayName.charAt(prefixIndex) != ChatFormatting.PREFIX_CODE)
                        return null;

                    hexColor.append(displayName.charAt(prefixIndex + 1));
                }

                try {
                    return Integer.parseInt(hexColor.toString(), 16);
                } catch (NumberFormatException ignored) {
                    return null;
                }
            }

            var formatting = ChatFormatting.getByCode(code);

            if (formatting != null && formatting.isColor())
                return formatting.getColor();

            index += 2;
        }

        return null;
    }
}
