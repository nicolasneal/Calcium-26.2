package net.nicolas.calcium.mixin.screens.guis;

import net.nicolas.calcium.screen.SignLineAccess;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen$SignLineEditBox")
public abstract class SignLineEditBoxMixin implements SignLineAccess {}