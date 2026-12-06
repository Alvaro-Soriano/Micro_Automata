package com.micro_infra.messages;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class messageUtils {



  public static void addStringByteStrean(ByteArrayOutputStream parent, String msg, Boolean excludeHeader) throws Exception {
    byte[] msgBytes = msg.getBytes("UTF-8");
    if (!excludeHeader) {
      parent.write(msgBytes.length);
    }
    parent.write(msgBytes);
  }

  public static void addStringByteStrean(ByteArrayOutputStream parent, String msg) throws Exception {
    messageUtils.addStringByteStrean(parent, msg, false);
  }

  public static void addShortByteStrean(ByteArrayOutputStream parent, int value) {
    parent.write((value >> 8) & 0xFF);
    parent.write(value & 0xFF);
  }

  public static void addLongByteStrean(ByteArrayOutputStream parent, long value) {
    for (int i = 7; i >= 0; i--) {
      parent.write((int) (value >>> (i * 8)) & 0xFF);
    }
  }



  private static final class messageGroup{
    final LocalMessage[] parts;
    int count,bytes;
    messageGroup(int total){
      parts = new LocalMessage[total];
    }
  }

  public static List<LocalMessage> asembleMessages(List<LocalMessage> fragments) {
    Map<String, messageGroup> groups = new HashMap<>();
    List<LocalMessage> result = new ArrayList<>();

    for (LocalMessage f : fragments) {
      int total = f.getTotal();
      int i = f.getIndex() - 1;
      byte[] content = f.getByteContent();

      if (total <= 0 || i < 0 || i >= total || content == null) {
        continue;
      }

      messageGroup g = groups.computeIfAbsent(f.getChain(), k -> new messageGroup(total));
      if (g.parts.length != total || g.parts[i] != null) {
        continue;
      }

      g.parts[i] = f;
      g.bytes += content.length;

      if (++g.count == total) {
        byte[] all = new byte[g.bytes];
        int pos = 0;
        for (LocalMessage p : g.parts) {
          byte[] c = p.getByteContent();
          System.arraycopy(c, 0, all, pos, c.length);
          pos += c.length;
        }
        g.parts[0].setIndex(-1);
        g.parts[0].setTotal(-1);
        g.parts[0].setContent(new String(all, StandardCharsets.UTF_8));
        result.add(g.parts[0]);
        groups.remove(f.getChain());
      }
    }

    // groups ahora contiene los chains incompletos: loguéalos o devuélvelos
    return result;
  }
}
