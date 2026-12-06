package com.micro_infra.networks;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;

public class discoverClient {
  private BiConsumer<String, Exception> onError = (msg, err) -> System.err.println(msg + ": " + err);
  private int port;

  public discoverClient(int port){
    this.port = port;
  }

  public List<byte[]> hearUDPPackages(long milis) throws Exception{
    List<byte[]> messages = new ArrayList();
    byte[] buffer = new byte[65507];
    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
    InetAddress group = InetAddress.getByName("239.255.0.1");
     long end = System.currentTimeMillis() + milis;

   try (MulticastSocket socket = new MulticastSocket(port)) {
      socket.joinGroup(new InetSocketAddress(group, port), null);
  
      while (System.currentTimeMillis() < end) {
          socket.setSoTimeout((int) Math.max(1, milis - System.currentTimeMillis()));
          try {
            packet.setLength(buffer.length);
            socket.receive(packet);
            messages.add(Arrays.copyOfRange(buffer, packet.getOffset(), packet.getOffset() + packet.getLength()));
          }
          catch (SocketTimeoutException e) {
          }
      }
      socket.close();
      return messages;
    }
    catch(Exception e){
      onError.accept("Algo ha fallado", e);
      throw e;

    }

  }
}
