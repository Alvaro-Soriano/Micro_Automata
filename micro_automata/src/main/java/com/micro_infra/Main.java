package com.micro_infra;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.micro_infra.messages.LocalMessage;
import com.micro_infra.messages.messageType;
import com.micro_infra.messages.messageUtils;
import com.micro_infra.networks.discoverClient;

public class Main {
  public static void main(String[] args) throws Exception {
    System.out.println("Hello world!");
    Automata mata = new Automata("TEST2");

    String cadena = "A".repeat(100);
    String cadena2 = "B".repeat(100);

    LocalMessage msg = new LocalMessage(mata.getName(), mata.getIp(), messageType.STRING, cadena);
    LocalMessage msg2 = new LocalMessage(mata.getName(), mata.getIp(), messageType.ERROR, cadena2);

    List<byte[]> bytes1 = msg.generateFullMessage();
    List<byte[]> bytes2 = msg2.generateFullMessage();

    List<byte[]> bytes = new ArrayList<>(bytes1);
    bytes.addAll(bytes2);
    Collections.shuffle(bytes);
    List<LocalMessage> LMList = new ArrayList<>();


    for (byte[] content : bytes) {
      if (content.length <= 13) {
        continue;
      }

      String magic = new String(content, 0, 13, StandardCharsets.UTF_8);
      if (!magic.equals("MICRO_FACTORY")) {
        return;
      }
      LocalMessage decodedMsg = new LocalMessage(content);
      LMList.add(decodedMsg);
    }

    LMList = messageUtils.asembleMessages(LMList);
    for(LocalMessage lm : LMList){
      System.out.println(lm.getMessageContent());
      System.out.println("");
    }

    System.out.println("MICRO_FACTORY".getBytes("UTF-8").length);

    /*
     * discoverClient dClient = new discoverClient(mata.getBroadPort());
     * System.out.println("start");
     * List<byte[]> data = dClient.hearUDPPackages(10000);
     * System.out.println("end");
     * System.out.println(data.size());
     * System.out.println(mata);
     */

  }
}