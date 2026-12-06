package ebbench.server;

import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;

import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Counts the traffic of one player connection on the server, as it crosses the wire (after compression, with the
 * length prefix): bytes and packets in both directions, client-to-server packets by type with their wire size, and
 * server-to-client packets by type (count only). All handlers run on the connection's event loop.
 */
public final class NetCounter {
    long bytesIn, bytesOut, packetsIn, packetsOut;
    final Map<String, long[]> inByType = new TreeMap<>();
    final Map<String, long[]> outByType = new TreeMap<>();
    private final ArrayDeque<Integer> frames = new ArrayDeque<>();

    public static NetCounter install(Channel channel) {
        NetCounter counter = new NetCounter();
        channel.eventLoop().execute(() -> {
            channel.pipeline().addFirst("ebbench_bytes", counter.new Wire());
            if (channel.pipeline().get("splitter") != null) channel.pipeline().addAfter("splitter", "ebbench_frames", counter.new Frames());
            channel.pipeline().addBefore("packet_handler", "ebbench_packets", counter.new Packets());
        });
        return counter;
    }

    public synchronized void reset() {
        bytesIn = bytesOut = packetsIn = packetsOut = 0;
        inByType.clear();
        outByType.clear();
    }

    public synchronized Map<String, Object> snapshot() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("c2sBytes", bytesIn);
        m.put("c2sPackets", packetsIn);
        m.put("s2cBytes", bytesOut);
        m.put("s2cPackets", packetsOut);
        Map<String, Object> in = new LinkedHashMap<>();
        inByType.forEach((k, v) -> in.put(k, Map.of("count", v[0], "bytes", v[1])));
        m.put("c2sByType", in);
        Map<String, Object> out = new LinkedHashMap<>();
        outByType.forEach((k, v) -> out.put(k, v[0]));
        m.put("s2cByType", out);
        return m;
    }

    static String typeOf(Object packet) {
        if (packet instanceof ServerboundCustomPayloadPacket p) return "custom:" + p.payload().type().id();
        if (packet instanceof ClientboundCustomPayloadPacket p) return "custom:" + p.payload().type().id();
        if (packet instanceof Packet<?> p) return p.type().id().toString();
        return packet.getClass().getSimpleName();
    }

    private final class Wire extends ChannelDuplexHandler {
        @Override
        public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
            if (msg instanceof ByteBuf buf) synchronized (NetCounter.this) { bytesIn += buf.readableBytes(); }
            super.channelRead(ctx, msg);
        }

        @Override
        public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
            if (msg instanceof ByteBuf buf) synchronized (NetCounter.this) { bytesOut += buf.readableBytes(); }
            super.write(ctx, msg, promise);
        }
    }

    /** One inbound frame (one packet, compressed) after the splitter; its size is paired with the decoded packet. */
    private final class Frames extends ChannelDuplexHandler {
        @Override
        public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
            if (msg instanceof ByteBuf buf) synchronized (NetCounter.this) { frames.addLast(buf.readableBytes()); }
            super.channelRead(ctx, msg);
        }
    }

    private final class Packets extends ChannelDuplexHandler {
        @Override
        public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
            synchronized (NetCounter.this) {
                packetsIn++;
                Integer size = frames.pollFirst();
                long[] e = inByType.computeIfAbsent(typeOf(msg), k -> new long[2]);
                e[0]++;
                e[1] += size == null ? 0 : size;
            }
            super.channelRead(ctx, msg);
        }

        @Override
        public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
            synchronized (NetCounter.this) {
                packetsOut++;
                outByType.computeIfAbsent(typeOf(msg), k -> new long[1])[0]++;
            }
            super.write(ctx, msg, promise);
        }
    }
}
