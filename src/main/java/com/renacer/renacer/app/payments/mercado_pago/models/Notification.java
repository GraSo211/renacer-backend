package com.renacer.renacer.app.payments.mercado_pago.models;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class Notification {

    private long id;

    private boolean liveMode;
    private String type;

    private String dateCreated;

    private long userId;

    private String apiVersion;
    private String action;
    private Data data;

    public static class Data {
        private long id;

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

    }
}