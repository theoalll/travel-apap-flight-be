package apap.ti._5.flight_2306165660_be.service;

import java.util.List;

import apap.ti._5.flight_2306165660_be.dto.request.seat.AddSeatDTO;
import apap.ti._5.flight_2306165660_be.dto.request.seat.UpdateSeatDTO;
import apap.ti._5.flight_2306165660_be.dto.response.SeatResponseDTO;

public interface SeatService {
    SeatResponseDTO createSeat(AddSeatDTO addSeatDTO);

    List<SeatResponseDTO> getSeatsAtFlight(String flightId, String isActive);

    SeatResponseDTO getSeat(int id);

    SeatResponseDTO updateSeat(UpdateSeatDTO updateSeatDTO);

    SeatResponseDTO deleteSeat(int id);
}
