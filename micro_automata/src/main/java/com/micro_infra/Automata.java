package com.micro_infra;

import java.net.InetAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;

public class Automata {
  private String name;
  private String ip;
  private int broadPort = 50001;
  private int socketPort = 50002;

  public Automata(String name) throws Exception{
    this.name = name;
    this.refeshNetworkSettings();
  }
  
  public Automata(String name, int broadPort, int socketPort) throws Exception{
    this(name);
    this.broadPort = broadPort;
    this.socketPort = socketPort;
    this.refeshNetworkSettings();
  }

  public void refeshNetworkSettings() throws Exception{
    InetAddress local = InetAddress.getLocalHost();
    NetworkInterface nic = NetworkInterface.getByInetAddress(local);
    if(nic == null){
      throw new Exception("NIC unvailable");
    }

    for(InterfaceAddress ia : nic.getInterfaceAddresses()){
      if (!ia.getAddress().equals(local)) continue;
      this.setIp(ia.getAddress().getHostAddress());
    }
    
  }
  
  public String getName() {
    return name;
  }
  public String getIp() {
    return ip;
  }
  public int getBroadPort() {
    return broadPort;
  }
  public int getSocketPort() {
    return socketPort;
  }

  public void setName(String name) {
    this.name = name;
  }


  private void setIp(String ip) {
    this.ip = ip;
  }


  public void setBroadPort(int broadPort) {
    this.broadPort = broadPort;
  }


  public void setSocketPort(int socketPort) {
    this.socketPort = socketPort;
  }

  @Override
  public String toString() {
    return "Automata [name=" + name + ", ip=" + ip + ", broadPort=" + broadPort + ", socketPort=" + socketPort + "]";
  }
  

}
