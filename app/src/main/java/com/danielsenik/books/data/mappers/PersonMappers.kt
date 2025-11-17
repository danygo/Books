package com.danielsenik.books.data.mappers

import com.danielsenik.books.data.local.model.PersonEntity
import com.danielsenik.books.data.remote.model.PersonDto
import com.danielsenik.books.domain.model.Person

fun List<PersonDto>.toDomain(): List<Person> = map {
    it.toDomain()
}

fun PersonDto.toDomain() = Person(
    name,
    birthYear,
    deathYear
)

fun List<PersonDto>.toPersonEntities(): List<PersonEntity> = map {
    it.toPersonEntity()
}

fun PersonDto.toPersonEntity() = PersonEntity(
    name = name,
    birthYear = birthYear,
    deathYear = deathYear
)

fun List<PersonEntity>.toPersons() : List<Person> = map {
    it.toPerson()
}

fun PersonEntity.toPerson() = Person(
    name,
    birthYear,
    deathYear
)