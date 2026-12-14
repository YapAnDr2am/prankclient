package com.prankclient.module;

/** Сама логика в миксине ClientPlayNetworkHandlerMixin: пакеты отдачи от ударов игнорируются. */
public class Velocity extends Module {
    public Velocity() {
        super("AntiKnockback", "Не отлетаешь от ударов (без отдачи)", Category.FIGHT);
    }
}
