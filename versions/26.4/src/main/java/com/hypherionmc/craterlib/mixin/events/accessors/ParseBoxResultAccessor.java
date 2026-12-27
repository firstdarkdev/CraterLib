package com.hypherionmc.craterlib.mixin.events.accessors;

import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.ParseBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ParseBox.Result.class)
public interface ParseBoxResultAccessor<S> {

    @Accessor("parseResults")
    ParseResults<S> parseResults();

}
