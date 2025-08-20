package client.util;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.SocketChannel;

/**
 * Utility to open a non-blocking SocketChannel to the server.
 */
public class NetworkUtil {
    public static SocketChannel open(String host, int port) throws IOException {
        SocketChannel channel = SocketChannel.open();
        channel.configureBlocking(false);
        channel.connect(new InetSocketAddress(host, port));
        while (!channel.finishConnect()) {
            // wait until connected
        }
        return channel;
    }
}