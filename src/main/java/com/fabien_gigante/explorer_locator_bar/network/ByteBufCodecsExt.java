package com.fabien_gigante.explorer_locator_bar.network;

import java.util.Optional;

import com.fabien_gigante.explorer_locator_bar.ExplorerLocatorBarServer;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public interface ByteBufCodecsExt {
   final static long MAGIC_SAFE_GUARD = 0x5AFE60AD00000000L | (ExplorerLocatorBarServer.MOD_ID.hashCode() & 0xFFFFFFFFL);

   static <B extends ByteBuf, V> StreamCodec<B, Optional<V>> guarded(final StreamCodec<? super B, Optional<V>> original) {
      return new StreamCodec<B, Optional<V>>() {
         public Optional<V> decode(final B input) {
            if (input.readableBytes() < Long.BYTES || input.getLong(input.readerIndex()) != MAGIC_SAFE_GUARD)
                return Optional.empty();
            input.skipBytes(Long.BYTES);
            return original.decode(input);
         }

         public void encode(final B output, final Optional<V> value) {
            output.writeLong(MAGIC_SAFE_GUARD);
            original.encode(output, value);
         }
      };
   }
}
