package io.github.waldas1981.pvpwarmup.bot;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;

/**
 * A client-less connection for the AI player. The server pushes login, chunk and
 * entity packets at every list-resident player; there is no client to receive
 * them, so every outbound packet is discarded instead of queued. The embedded
 * channel exists only because {@code placeNewPlayer} configures its pipeline,
 * and the no-op disconnect keeps the keep-alive timeout from kicking the bot
 * mid-fight.
 */
final class BotConnection extends Connection {
    private static final InetSocketAddress LOOPBACK = new InetSocketAddress(InetAddress.getLoopbackAddress(), 0);

    BotConnection() {
        super(PacketFlow.SERVERBOUND);
        // Registering this connection as the embedded channel's handler fires
        // channelActive, which attaches the channel required by setupInboundProtocol.
        new EmbeddedChannel(this);
    }

    @Override
    public void send(Packet<?> packet, ChannelFutureListener listener, boolean flush) {
        // Discard: the embedded channel would otherwise buffer an unbounded queue.
    }

    @Override
    public void disconnect(DisconnectionDetails details) {
        // A training bot never times out; lifecycle is owned by BotManager.
    }

    @Override
    public boolean isConnected() {
        return true;
    }

    @Override
    public SocketAddress getRemoteAddress() {
        // EmbeddedChannel reports netty's own address type; report a real socket
        // address so any code that casts it keeps working.
        return LOOPBACK;
    }
}
