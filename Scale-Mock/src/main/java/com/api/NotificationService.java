package com.api;


import java.util.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

enum ClientType { EMAIL, SMS, PUSH }

interface NotificationClient {
    void notify(String user);
    ClientType type();
}

class EmailClient implements NotificationClient {
    @Override public void notify(String user) { System.out.println("Sent email to : " + user); }
    @Override public ClientType type() { return ClientType.EMAIL; }
}

class SmsClient implements NotificationClient {
    @Override public void notify(String user) { System.out.println("Sent sms to : " + user); }
    @Override public ClientType type() { return ClientType.SMS; }
}

class PushClient implements NotificationClient {
    @Override public void notify(String user) { System.out.println("Sent push to : " + user); }
    @Override public ClientType type() { return ClientType.PUSH; }
}

class NotificationService {
    private final Map<ClientType, NotificationClient> clients;

    public NotificationService(Map<ClientType, NotificationClient> clients) {
        this.clients = new ConcurrentHashMap<>();
        if (clients != null) {
            clients.forEach((type, client) -> {
                if (type != null && client != null) this.clients.put(type, client);
            });
        }
    }

    public NotificationService() {
        this.clients = new ConcurrentHashMap<>();
    }

    /** Runtime registration — safe for concurrent use; consider moving to a registry. */
    public void register(NotificationClient client) {
        if (client == null) throw new IllegalArgumentException("client must not be null");
        clients.put(client.type(), client);
    }

    public void notifyAllClients(String user) {
        clients.values().forEach(c -> c.notify(user));
    }

    public void notifyViaClient(ClientType type, String user) {
        NotificationClient c = clients.get(type);
        if (c == null) throw new IllegalArgumentException("Unknown client: " + type);
        c.notify(user);
    }
}

 class NotificationClientFactory {
     public NotificationClient create(ClientType type) {
         if (type == null) {
             throw new IllegalArgumentException("type must not be null");
         }
         return switch (type) {
             case EMAIL -> new EmailClient();
             case SMS   -> new SmsClient();
             case PUSH  -> new PushClient();
         };
     }
 }


//public class Main {
//    public static void main(String[] args) {
//        String user = "Kaushal";
//        NotificationService notificationService = new NotificationService();
//        // NotificationClientFactory notificationClientFactory = new NotificationClientFactory();
//        notificationService.register(new EmailClient());
//        notificationService.notifyViaClient(ClientType.EMAIL,user);
//
//
//
//    }
//}