package dev.merosssany.onceuponaworld.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.ArrayList;
import java.util.List;

public record PlayerMutations(List<LiveMutation> mutationList) {
    public static final Codec<PlayerMutations> CODEC = RecordCodecBuilder.create(in ->
            in.group(
                    LiveMutation.CODEC.listOf().fieldOf("mutations").forGetter(PlayerMutations::mutationList)
            ).apply(in, PlayerMutations::new)
    );
    
    public static PlayerMutations empty() {
        return new PlayerMutations(new ArrayList<>());
    }
}
