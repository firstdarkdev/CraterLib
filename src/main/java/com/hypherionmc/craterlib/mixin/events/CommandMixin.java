package com.hypherionmc.craterlib.mixin.events;

import com.google.common.base.Throwables;
import com.hypherionmc.craterlib.api.events.server.CraterCommandEvent;
import com.hypherionmc.craterlib.api.game.text.Text;
import com.hypherionmc.craterlib.api.game.world.entity.player.CraterPlayer;
import com.hypherionmc.craterlib.core.event.CraterEventBus;
import com.hypherionmc.craterlib.impl.api.world.entity.player.BridgedPlayer;
import com.hypherionmc.craterlib.mixin.events.accessors.ParseBoxResultAccessor;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.context.StringRange;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseBox;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public class CommandMixin {

    @Inject(method = "performCommand",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/commands/Commands;finishParsing(Lnet/minecraft/commands/ParseBox$Result;Lnet/minecraft/commands/CommandSourceStack;)Lcom/mojang/brigadier/context/ContextChain;",
                    shift = At.Shift.BEFORE
            ), cancellable = true
    )
    private static void injectCommandEvent(CommandSourceStack executionContext, ParseBox.Result command, String commandString, CallbackInfo ci) {
        try {
            var wrappedResult = ((ParseBoxResultAccessor<ParseContext>) command).parseResults();
            var context = command.unpack();

            CraterCommandEvent commandEvent = CraterCommandEvent.of(commandString, commandString, getPlayer(context), getTarget(wrappedResult), getMessage(context.getTopContext()));
            CraterEventBus.INSTANCE.postEvent(commandEvent);
            if (commandEvent.wasCancelled()) {
                ci.cancel();
                return;
            }

            if (commandEvent.getException() != null) {
                Throwables.throwIfUnchecked(commandEvent.getException());
                ci.cancel();
            }
        } catch (Exception ignored) {}
    }

    @Unique
    @Nullable
    private static CraterPlayer getPlayer(ContextChain<CommandSourceStack> stackParseResults) {
        try {
            Player p = stackParseResults.getTopContext().getSource().getPlayer();

            if (p != null)
                return BridgedPlayer.wrap(p);
        } catch (Exception ignored) {}

        return null;
    }

    @Unique
    private static String getTarget(ParseResults<ParseContext> stackParseResults) {
        try {
            CommandContext<ParseContext> context = stackParseResults.getContext().build(stackParseResults.getReader().getString());
            StringRange selector_range = stackParseResults.getContext().getArguments().get("targets").getRange();
            return context.getInput().substring(selector_range.getStart(), selector_range.getEnd());
        } catch (Exception ignored) {}
        return "";
    }

    @Unique
    private static Text getMessage(CommandContext<CommandSourceStack> stackParseResults) {
        try {
            return Text.fromGame(ComponentArgument.getResolvedComponent(stackParseResults, "message"));
        } catch (Exception ignored) {}
        return Text.empty();
    }

}
