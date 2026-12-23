package com.shobakaBarabaka.infSys3.service;

import com.shobakaBarabaka.infSys3.exception.ConflictException;
import com.shobakaBarabaka.infSys3.exception.FieldErrorException;

final class Versions {
    private Versions() {}

    static void check(Long requested, Long current) {
        if (requested == null) {
            throw FieldErrorException.badRequest("version", "Не указана версия объекта");
        }
        if (!requested.equals(current)) {
            throw new ConflictException(
                    "Объект был изменён или удалён другим пользователем. Обновите данные и повторите");
        }
    }
}