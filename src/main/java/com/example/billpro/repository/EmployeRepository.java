package com.example.billpro.repository;

import com.example.billpro.model.Employe;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeRepository extends JpaRepository<Employe, String> {
}
