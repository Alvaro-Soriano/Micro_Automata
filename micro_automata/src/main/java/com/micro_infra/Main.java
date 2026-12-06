package com.micro_infra;

import java.util.List;

import com.micro_infra.messages.message;
import com.micro_infra.messages.messageType;
import com.micro_infra.networks.discoverClient;

public class Main {
    public static void main(String[] args) throws Exception{
        System.out.println("Hello world!");
        Automata mata = new Automata("TEST");

        message msg = new message(mata.getName(), mata.getIp(), messageType.STRING, "test");

        System.out.println(msg);


        /*
        discoverClient dClient = new discoverClient(mata.getBroadPort());
        System.out.println("start");
        List<byte[]> data = dClient.hearUDPPackages(10000);
        System.out.println("end");
        System.out.println(data.size());
        System.out.println(mata);
         */



    }
}