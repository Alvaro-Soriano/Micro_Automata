package com.micro_infra.messages;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class LocalMessage {
  private final String chain;
  private int index = -1;
  private int total = -1;

  private String app = "MICRO_AUTOMATA";
  private Instant time = Instant.now();
  private final String automataName;
  private final String ip;
  private final messageType contentType;
  private String messageContent;
  private byte[] contentByte;

  public LocalMessage(String automataName, String ip, messageType contentType, String messageContent) {
    this.automataName = automataName;
    this.ip = ip;
    this.contentType = contentType;
    this.messageContent = messageContent;

    byte[] array = new byte[25];
    new Random().nextBytes(array);
    this.chain = new SecureRandom().ints(25, 0, 62)
        .mapToObj("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"::charAt)
        .map(String::valueOf)
        .collect(Collectors.joining());
  }

  public LocalMessage(byte[] message) {

    if (message.length < 13 || !new String(message, 0, 13, StandardCharsets.UTF_8).equals("MICRO_FACTORY")) {
      throw new IllegalArgumentException("not a MICRO_FACTORY packet");
    }

    int pos = 13;

    int len = message[pos++] & 0xFF;
    this.chain = new String(message, pos, len, StandardCharsets.UTF_8);
    pos += len;

    this.time = Instant.ofEpochMilli(ByteBuffer.wrap(message, pos, 8).getLong());
    pos += 8;


    len = message[pos++] & 0xFF;
    this.app = new String(message, pos, len, StandardCharsets.UTF_8);
    pos += len;

    len = message[pos++] & 0xFF;
    this.automataName = new String(message, pos, len, StandardCharsets.UTF_8);
    pos += len;

    len = message[pos++] & 0xFF;
    this.ip = new String(message, pos, len, StandardCharsets.UTF_8);
    pos += len;

    len = message[pos++] & 0xFF;
    this.contentType = messageType.valueOf(new String(message, pos, len, StandardCharsets.UTF_8));
    pos += len;

    this.index = ((message[pos] & 0xFF) << 8) | (message[pos + 1] & 0xFF);
    this.total = ((message[pos + 2] & 0xFF) << 8) | (message[pos + 3] & 0xFF);
    pos += 4;

    this.contentByte = Arrays.copyOfRange(message, pos, message.length);
  }

  void addString(ByteArrayOutputStream parent, String msg, Boolean excludeHeader) throws Exception {
    byte[] msgBytes = msg.getBytes("UTF-8");
    if (!excludeHeader) {
      parent.write(msgBytes.length);
    }
    parent.write(msgBytes);
  }

  void addString(ByteArrayOutputStream parent, String msg) throws Exception {
    this.addString(parent, msg, false);
  }

  void addShort(ByteArrayOutputStream parent, int value) {
    parent.write((value >> 8) & 0xFF);
    parent.write(value & 0xFF);
  }

  void addLong(ByteArrayOutputStream parent, long value) {
    for (int i = 7; i >= 0; i--) {
      parent.write((int) (value >>> (i * 8)) & 0xFF);
    }
  }

  private ByteArrayOutputStream generateHeaderBytes(String chain) throws Exception {
    ByteArrayOutputStream header = new ByteArrayOutputStream();
    addString(header, "MICRO_FACTORY", true);
    addString(header, chain);
    addLong(header, this.time.toEpochMilli());
    addString(header, this.app);
    addString(header, this.automataName);
    addString(header, this.ip);
    addString(header, this.contentType.toString());

    return header;
  }

  public List<byte[]> generateFullMessage() throws Exception {
    List<byte[]> messageList = new ArrayList<>();

    ByteArrayOutputStream header = generateHeaderBytes(this.chain);
    byte[] messageContentBytes = this.messageContent.getBytes("UTF-8");

    int headerSize = header.size();
    int messageSize = messageContentBytes.length;
    int maxPayload = 1400 - headerSize - 4;

    if (maxPayload <= 0) {
      throw new IllegalStateException("payload to big");
    }

    int parts = Math.max(1, (messageSize + maxPayload - 1) / maxPayload);

    if (parts > 0xFFFF) { // 65535
      throw new IllegalArgumentException("message to big");
    }

    int chunkSize = (messageContentBytes.length + parts - 1) / parts;

    for (int i = 0; i < parts; i++) {
      ByteArrayOutputStream message = new ByteArrayOutputStream();
      header.writeTo(message);
      this.addShort(message, i + 1);
      this.addShort(message, parts);

      int from = i * chunkSize;
      int to = Math.min(from + chunkSize, messageContentBytes.length);
      byte[] contentsliced = Arrays.copyOfRange(messageContentBytes, from, to);
      message.writeBytes(contentsliced);

      messageList.add(message.toByteArray());

    }

    return messageList;
  }

  public String getChain() {
    return chain;
  }

  public Instant getTime() {
    return time;
  }


  public int getIndex() {
    return index;
  }

  public int getTotal() {
    return total;
  }

  public String getApp() {
    return app;
  }

  public String getAutomataName() {
    return automataName;
  }

  public String getIp() {
    return ip;
  }

  public messageType getByteContentType() {
    return contentType;
  }

  public String getMessageContent() {
    return messageContent;
  }

  protected byte[] getByteContent() {
    return contentByte;
  }

  protected void setIndex(int index){
    this.index = index;
  }

  protected void setTotal(int total){
    this.total = total;
  }

  protected void setContent(String content){
    this.messageContent = content;
    this.contentByte = null;
  }



  @Override
  public String toString() {
    return "LocalMessage [chain=" + chain + " time="+ time +", index=" + index + ", total=" + total + ", app=" + app + ", automataName="
        + automataName + ", ip=" + ip + ", contentType=" + contentType + "]";
  }

  


}
