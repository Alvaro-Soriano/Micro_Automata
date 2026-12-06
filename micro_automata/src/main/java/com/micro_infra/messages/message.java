package com.micro_infra.messages;

public class message {
  private final String app = "MICRO_AUTOMATA";
  private final String automataName;
  private final String ip;
  private final messageType contentType;
  private final long   contentSize;
  private final String messageContent;
  public message(String automataName, String ip, messageType contentType, String messageContent) {
    this.automataName = automataName;
    this.ip = ip;
    this.contentType = contentType;
    this.messageContent = messageContent;
    this.contentSize = messageContent.length(); 
  }

  @Override 
  public String toString(){

    StringBuilder builder = new StringBuilder();
    builder.append("==========");
    builder.append("BEGIN [MI_MESSAGES]");
    builder.append("==========");
    builder.append("\n");

    builder.append("[APP]:");
    builder.append(app);
    builder.append("\n");

    builder.append("[NODE]:");
    builder.append(automataName.replace("\n", " "));
    builder.append("\n");

    builder.append("[IP]:");
    builder.append(ip);
    builder.append("\n");


    builder.append("[CONTENT-TYPE]:");
    builder.append(contentType);
    builder.append("\n");

    builder.append("[CONTENT-SIZE]:");
    builder.append(contentSize);
    builder.append("\n");

    builder.append("[BEGIN CONTENT]:");
    builder.append("\n");
    builder.append(messageContent);
    builder.append("\n");
    builder.append("[END CONTENT]");
    builder.append("\n");


    builder.append("==========");
    builder.append("END [MI_MESSAGES]");
    builder.append("==========");


    return builder.toString();

  }




  



}
