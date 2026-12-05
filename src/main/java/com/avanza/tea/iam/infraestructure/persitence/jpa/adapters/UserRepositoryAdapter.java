package com.avanza.tea.iam.infraestructure.persitence.jpa.adapters;


import com.avanza.tea.iam.domain.model.aggregates.User;
import com.avanza.tea.iam.domain.model.valueobjets.UserName;
import com.avanza.tea.iam.domain.repositories.UserRepository;
import com.avanza.tea.iam.infraestructure.persitence.jpa.mapper.UserMapper;
import com.avanza.tea.iam.infraestructure.persitence.jpa.entities.UserEntity;
import com.avanza.tea.iam.infraestructure.persitence.jpa.repositories.UserJpaRepository;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.PersonEntity;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository jpaRepository;
    private final UserMapper userMapper;
    private final EntityManager entityManager;

    public UserRepositoryAdapter(UserJpaRepository jpaRepository, UserMapper userMapper, EntityManager entityManager) {
        this.jpaRepository = jpaRepository;
        this.userMapper = userMapper;
        this.entityManager = entityManager;
    }

    // Save maneja creción y actualización
    @Override
    public User saveUser(User user) {

        UserEntity userEntity = userMapper.toEntity(user);
        PersonEntity managedPerson = entityManager.getReference(PersonEntity.class, user.getIdPerson());
        userEntity.setPerson(managedPerson);
        UserEntity saved = jpaRepository.save(userEntity);

        return userMapper.toDomian(saved);
    }
    @Override

    public Optional<User> findById(Long id) {
        return jpaRepository.findById(id).map(userMapper::toDomian);
    }

    @Override
    public List<User> findAll() {
        return jpaRepository.findAll().stream()
                .map(userMapper::toDomian).toList();
    }

    @Override
    public Optional<User> findByUserName(UserName userName) {
        return jpaRepository.findByUsername(userName.value()).map(userMapper::toDomian);

    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpaRepository.findByPerson_EmailIgnoreCase(email).map(userMapper::toDomian);
    }

    @Override
    public boolean existsByUsername(UserName userName) {
        return jpaRepository.existsByUsername(userName.value());
    }
}
