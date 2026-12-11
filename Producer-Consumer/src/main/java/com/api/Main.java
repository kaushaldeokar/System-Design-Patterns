package com.api;

import static java.lang.Thread.sleep;

class Producer implements Runnable{

    public final SharedResource sharedResource;

    public Producer(SharedResource sharedResource){
        this.sharedResource=sharedResource;
    }

    @Override
    public void run() {
        try {
            sleep(3000);
            sharedResource.produceItem();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}

class Consumer implements Runnable{

    public final SharedResource sharedResource;

    public Consumer(SharedResource sharedResource){
        this.sharedResource=sharedResource;
    }

    @Override
    public void run() {
        try {
            sleep(3000);
            sharedResource.consumeItem();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}

class SharedResource {

    public boolean itemAvailable ;

    public SharedResource(){
        this.itemAvailable=true;
    }

    public synchronized void produceItem() throws InterruptedException {

        while(itemAvailable){
            System.out.println("Item Available now : no need to produce");
            sleep(1000);
            wait();
        }
        itemAvailable=true;
        System.out.println("Item Produced");
        notifyAll();
    }


    public synchronized void consumeItem() throws InterruptedException {

        while(!itemAvailable){
            System.out.println("Item not Available now : waiting");
            sleep(1000);
            wait();
        }
        itemAvailable=false;
        System.out.println("Item Consumed");
        notifyAll();
    }

}



public class Main {
    public static void main(String[] args) {

        SharedResource sharedResource = new SharedResource();
        Producer producer = new Producer(sharedResource);
        Consumer consumer = new Consumer(sharedResource);

        Thread producerThread = new Thread(producer);
        Thread consumerThread = new Thread(consumer);

        producerThread.start();
        consumerThread.start();



    }
}