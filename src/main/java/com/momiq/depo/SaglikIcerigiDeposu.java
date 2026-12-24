package com.momiq.depo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.momiq.model.SaglikIcerigi;

/** Asistanın kaynak metinleri. */
public interface SaglikIcerigiDeposu extends JpaRepository<SaglikIcerigi, Long> {
}
