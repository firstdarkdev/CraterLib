package com.hypherionmc.craterlib.impl.api.commands;

import net.minecraft.server.permissions.PermissionSetSupplier;

import java.util.function.Predicate;

public record CraterPermissionCommandCheck<T extends PermissionSetSupplier>(Predicate<T> predicate) implements Predicate<T> {

    @Override
    public boolean test(T source) {
        return predicate.test(source);
    }

    @SuppressWarnings("unchecked")
    public <S extends PermissionSetSupplier> CraterPermissionCommandCheck<S> cast() {
        return (CraterPermissionCommandCheck<S>) this;
    }
}
