package com.ead.authuser.it.listener;

public enum Queues {

    PAYMENT_EVENT_MS_COURSE_QUEUE("ead.payment.ms.authuser");

    private String queueName;

    private Queues(String queueName){
        this.queueName = queueName;
    }

    public String getQueueName() {
        return queueName;
    }
}
