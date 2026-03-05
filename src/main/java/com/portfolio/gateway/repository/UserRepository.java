package com.portfolio.gateway.repository;

import com.portfolio.gateway.model.User;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

// ReactiveMongoRepository es la versión reactiva de MongoRepository
// Retorna Mono<T> en lugar de T y Flux<T> en lugar de List<T>
// Mono = 0 o 1 elemento, Flux = 0 o N elementos
// Esto es necesario porque Spring Cloud Gateway es reactivo (WebFlux)
public interface UserRepository extends ReactiveMongoRepository<User, String> {

    // Busca usuario por username - retorna Mono porque puede ser 0 o 1
    Mono<User> findByUsername(String username);

    // Busca usuario por email
    Mono<User> findByEmail(String email);

    // Verifica si existe un usuario con ese username
    // Útil para validar duplicados al registrarse
    Mono<Boolean> existsByUsername(String username);

    // Verifica si existe un usuario con ese email
    Mono<Boolean> existsByEmail(String email);
}