package ru.digitalstudio.artifactmod.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Display.TextDisplay.class)
public interface TextDisplayAccessor {
    @Invoker("setText")
    void artifactmod$setText(Component text);

    @Invoker("setTextOpacity")
    void artifactmod$setTextOpacity(byte opacity);

    @Invoker("setBackgroundColor")
    void artifactmod$setBackgroundColor(int color);

    @Invoker("setLineWidth")
    void artifactmod$setLineWidth(int width);

    @Invoker("setBillboardConstraints")
    void artifactmod$setBillboardConstraints(Display.BillboardConstraints constraints);
}
