package dev.merosssany.onceuponaworld.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record LiveMutation(String id, int lvl) {
    public static final Codec<LiveMutation> CODEC = RecordCodecBuilder.create(in ->
            in.group(
                    Codec.STRING.fieldOf("id").forGetter(LiveMutation::id),
                    Codec.INT.fieldOf("level").forGetter(LiveMutation::lvl)
            ).apply(in, LiveMutation::new)
    );
}
