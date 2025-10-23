package apap.ti._5.flight_2306165660_be;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;

import com.github.javafaker.*;

import apap.ti._5.flight_2306165660_be.dto.request.airline.AddUpdateAirlineDTO;
import apap.ti._5.flight_2306165660_be.dto.request.airplane.AddUpdateAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.request.flight.AddUpdateFlightDTO;
import apap.ti._5.flight_2306165660_be.service.AirlineService;
import apap.ti._5.flight_2306165660_be.service.AirplaneService;
import apap.ti._5.flight_2306165660_be.service.FlightService;

@SpringBootApplication
public class Flight2306165660BeApplication {

	public static void main(String[] args) {
		SpringApplication.run(Flight2306165660BeApplication.class, args);
	}

	Faker faker = new Faker(Locale.of("id_ID"));
	Random random = new Random();

	private List<String> airlineId = new ArrayList<>();
	private List<String> airplaneId = new ArrayList<>();

	@Bean
	@Order(1)
	public CommandLineRunner createDummyAirline(AirlineService airlineService) {
		return args -> {
			System.out.println("Generating dummy airlines...");

			for (int i = 0; i < 5; i++) {
				int idLength = random.nextInt(2) + 2; // 2 atau 3 huruf
				StringBuilder idBuilder = new StringBuilder();

				for (int j = 0; j < idLength; j++) {
					char randomChar = (char) ('A' + random.nextInt(26));
					idBuilder.append(randomChar);
				}

				String id = idBuilder.toString();
				airlineId.add(id);

				AddUpdateAirlineDTO dto = AddUpdateAirlineDTO.builder()
					.id(id)
					.name(faker.company().name() + " Airlines")
					.country(faker.country().name())
					.build();

				airlineService.createAirline(dto);
			}

			System.out.println("Dummy airlines generation complete.");
		};
	}

	@Bean
	@Order(2)
	public CommandLineRunner createDummyAirplane(AirplaneService airplaneService) {
		return args -> {
			System.out.println("Generating dummy airplanes...");

			for (int i = 0; i < 10; i++) {
				StringBuilder idBuilder = new StringBuilder();

				for (int j = 0; j < 3; j++) {
					char randomChar = (char) ('A' + random.nextInt(26));
					idBuilder.append(randomChar);
				}

				String id = airlineId.get(i%airlineId.size()) + "-" + idBuilder.toString();
				airplaneId.add(id);

				AddUpdateAirplaneDTO dto = AddUpdateAirplaneDTO.builder()
					.id(id)
					.airlineId(airlineId.get(i%airlineId.size()))
					.model(faker.aviation().aircraft())
					.seatCapacity(random.nextInt(400)+100)
					.manufactureYear(random.nextInt(25)+2000)
					.build();

				airplaneService.createAirplane(dto);
			}

			System.out.println("Dummy airplanes generation complete.");
		};
	}

	@Bean
	@Order(3)
	public CommandLineRunner createDummyFlight(FlightService flightService) {
		return args -> {
			System.out.println("Generating dummy flights...");

			String[] facilities = {
				"Wi-Fi", "In-flight Entertainment", "Priority Boarding",
				"Extra Legroom", "Lounge Access", "Onboard Meals",
				"USB Charging Port", "Window Seat"
			};


			for (int i = 0; i < 15; i++) {
				StringBuilder originAirport = new StringBuilder();
				StringBuilder destinationAirport = new StringBuilder();
				LocalDateTime time = LocalDateTime.of(2025, random.nextInt(11)+1, random.nextInt(29)+1, random.nextInt(11)+1, random.nextInt(60), random.nextInt(60));
				char gate = (char) ('A' + random.nextInt(26));

				for (int j = 0; j < 3; j++) {
					char randomChar = (char) ('A' + random.nextInt(26));
					originAirport.append(randomChar);
				}

				for (int j = 0; j < 3; j++) {
					char randomChar = (char) ('A' + random.nextInt(26));
					destinationAirport.append(randomChar);
				}

				String id = airplaneId.get(i%airlineId.size()) + "-00" + Integer.toString(i%9+1);

				AddUpdateFlightDTO dto = AddUpdateFlightDTO.builder()
					.id(id)
					.airlineId(airlineId.get(i%airlineId.size()))
					.airplaneId(airplaneId.get(i%airlineId.size()))
					.originAirportCode(originAirport.toString())
					.destinationAirportCode(destinationAirport.toString())
					.departureTime(time)
					.arrivalTime(time.plusHours(i+1))
					.terminal("Terminal "+Integer.toString(i%5+1) + Character.toString(gate))
					.gate("Gate "+Character.toString(gate)+Integer.toString(i%5+1))
					.baggageAllowance(random.nextInt(9)+1)
					.facilities(facilities[faker.number().numberBetween(0, facilities.length)])
					.status(i%5+1)
					.build();
				flightService.createFlight(dto);
			}

			System.out.println("Dummy flights generation complete.");
		};
	}

}
