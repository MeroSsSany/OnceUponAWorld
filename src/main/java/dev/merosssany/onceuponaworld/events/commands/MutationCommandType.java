package dev.merosssany.onceuponaworld.events.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.mutations.Mutation;

import java.util.concurrent.CompletableFuture;

public class MutationCommandType implements ArgumentType<Mutation> {
    @Override
    public Mutation parse(StringReader reader) throws CommandSyntaxException {
        String name = reader.readUnquotedString();
        Mutation mutation = UponAWorld.getRegistry().get(name);
        
        if (mutation == null) throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().createWithContext(reader);
        return mutation;
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        for (String name : UponAWorld.getRegistry().keySet()) {
            builder.suggest(name);
        }
        return builder.buildFuture();
    }
}
