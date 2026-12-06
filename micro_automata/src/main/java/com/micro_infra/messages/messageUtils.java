package com.micro_infra.messages;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class messageUtils {
  private static final class messageGroup{
    final LocalMessage[] parts;
    int count,bytes;
    messageGroup(int total){
      parts = new LocalMessage[total];
    }
  }

  public static List<LocalMessage> asembleMessages(List<LocalMessage> fragments){
    Map<String, messageGroup> groups = new HashMap<>();
    List<LocalMessage> result = new ArrayList<>();
    for(LocalMessage f : fragments){
      int total = f.getTotal();
      int i = f.getIndex() - 1;

      messageGroup g = groups.computeIfAbsent(f.getChain(), k -> new messageGroup(total));
      if(g.parts.length != total || g.parts[i] != null){
        continue;
      }

      g.parts[i] = f;
      g.bytes += f.getContent().length;

      if(++g.count == total){
        byte[] all = new byte[g.bytes];
        int pos = 0;
        for(LocalMessage p : g.parts){
          byte[] c = p.getContent();
          System.arraycopy(c, 0, all, pos, c.length);
          pos += c.length;
        }
        g.parts[0].setIndex(-1);
        g.parts[0].setTotal(-1);
        String messageContent = new String(all);
        g.parts[0].setContent(messageContent);

        result.add(g.parts[0]);
        groups.remove(f.getChain());

      }
    }

    return result;
    
  }
}
