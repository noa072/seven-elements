package com.example.elements;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/** 数秒間続く技を毎ティック動かす */
public final class Tasks {
    private static final class Task {
        final ServerPlayer owner;
        final ServerLevel level;
        final int duration;
        final IntConsumer action;
        int age;

        Task(ServerPlayer owner, int duration, IntConsumer action) {
            this.owner = owner;
            this.level = (ServerLevel) owner.level();
            this.duration = duration;
            this.action = action;
        }
    }

    private static final List<Task> TASKS = new ArrayList<>();

    public static void add(ServerPlayer owner, int duration, IntConsumer action) {
        TASKS.add(new Task(owner, duration, action));
    }

    public static void tick() {
        TASKS.removeIf(task -> {
            // 死亡・退出・ディメンション移動で終了
            if (task.owner.isRemoved() || !task.owner.isAlive() || task.owner.level() != task.level) return true;
            task.action.accept(task.age++);
            return task.age >= task.duration;
        });
    }

    public static void clear() {
        TASKS.clear();
    }
}
