package com.reddesk.desk_api.repository;

import com.reddesk.desk_api.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, String> {
}
