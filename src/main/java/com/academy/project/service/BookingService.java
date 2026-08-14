package com.academy.project.service;

import com.academy.project.dto.BookingForm;
import com.academy.project.model.entity.Ticket;

public interface BookingService {
    Ticket bookTicket(String userEmail, Long flightId, BookingForm form);
}
