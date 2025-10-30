// File: springboot-backend/src/main/java/net/javaguides/springboot/repository/TicketRepository.java
package net.javaguides.springboot.repository;

import net.javaguides.springboot.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

}
