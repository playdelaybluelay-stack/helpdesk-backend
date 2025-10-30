// File: springboot-backend/src/main/java/net/javaguides/springboot/controller/TicketController.java
package net.javaguides.springboot.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.javaguides.springboot.exception.ResourceNotFoundException;
import net.javaguides.springboot.model.Ticket;
import net.javaguides.springboot.repository.TicketRepository;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1/")
public class TicketController {

        @Autowired
        private TicketRepository ticketRepository;

        @GetMapping("/tickets")
        public List<Ticket> getAllTickets(){
                return ticketRepository.findAll();
        }

        @PostMapping("/tickets")
        public Ticket createTicket(@RequestBody Ticket ticket) {
                return ticketRepository.save(ticket);
        }

        @GetMapping("/tickets/{id}")
        public ResponseEntity<Ticket> getTicketById(@PathVariable Long id) {
                Optional<Ticket> ticketOptional = ticketRepository.findById(id);
		Ticket ticket = ticketOptional.orElseThrow(() -> 
			new ResourceNotFoundException("Ticket not exist with id :" + id));
                return ResponseEntity.ok(ticket);
        }

        @PutMapping("/tickets/{id}")
        public ResponseEntity<Ticket> updateTicket(@PathVariable Long id, @RequestBody Ticket ticketDetails){
                Ticket ticket = ticketRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Ticket not exist with id :" + id));
                ticket.setTitle(ticketDetails.getTitle());
                ticket.setDescription(ticketDetails.getDescription());
                ticket.setStatus(ticketDetails.getStatus());
                ticket.setRequesterEmail(ticketDetails.getRequesterEmail());

                Ticket updatedTicket = ticketRepository.save(ticket);
                return ResponseEntity.ok(updatedTicket);
        }

        @DeleteMapping("/tickets/{id}")
        public ResponseEntity<Map<String, Boolean>> deleteTicket(@PathVariable Long id){
                Ticket ticket = ticketRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Ticket not exist with id :" + id));

                ticketRepository.delete(ticket);
                Map<String, Boolean> response = new HashMap<>();
                response.put("deleted", Boolean.TRUE);
                return ResponseEntity.ok(response);
        }
}
