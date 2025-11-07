package apap.ti._5.flight_2306165660_be;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.javafaker.Faker;

import apap.ti._5.flight_2306165660_be.dto.request.airline.AddUpdateAirlineDTO;
import apap.ti._5.flight_2306165660_be.dto.request.airplane.AddAirplaneDTO;
import apap.ti._5.flight_2306165660_be.dto.request.classFlight.AddClassFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.request.flight.AddFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.request.passenger.AddPassangerDTO;
import apap.ti._5.flight_2306165660_be.dto.response.AirplaneResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.response.FlightResponseDTO;
import apap.ti._5.flight_2306165660_be.model.Flight;
import apap.ti._5.flight_2306165660_be.repository.FlightRepository;
import apap.ti._5.flight_2306165660_be.service.AirlineService;
import apap.ti._5.flight_2306165660_be.service.AirplaneService;
import apap.ti._5.flight_2306165660_be.service.ClassFlightService;
import apap.ti._5.flight_2306165660_be.service.FlightService;
import apap.ti._5.flight_2306165660_be.service.PassengerService;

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
			System.out.println("===========================");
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
			System.out.println("===========================");
			System.out.println("Generating dummy airplanes...");

			for (int i = 0; i < 10; i++) {
				AddAirplaneDTO dto = AddAirplaneDTO.builder()
					.airlineId(airlineId.get(i%airlineId.size()))
					.model(faker.aviation().aircraft())
					.seatCapacity(random.nextInt(400)+100)
					.manufactureYear(random.nextInt(25)+2000)
					.build();

				AirplaneResponseDTO created = airplaneService.createAirplane(dto);
				airplaneId.add(created.getId());
			}

			System.out.println("Dummy airplanes generation complete.");
		};
	}

	@Bean
	@Order(3)
	public CommandLineRunner createDummyFlight(FlightService flightService) {
		return args -> {
			System.out.println("===========================");
			System.out.println("Generating dummy flights...");

			ObjectMapper mapper = new ObjectMapper();
			Random random = new Random();

			// fetcj data bandara
			URI uri = URI.create("https://api.flightstats.com/flex/airports/docs/v1/lts/samples/Airports_response.json");
			JsonNode root = mapper.readTree(uri.toURL());
			JsonNode airportsNode = root.get("airports");

			// filter hanya airport yang aktif
			List<JsonNode> activeAirports = new ArrayList<>();
			airportsNode.forEach(a -> {
				if (a.get("active").asBoolean()) activeAirports.add(a);
			});

			String[] facilities = {
				"Wi-Fi", "In-flight Entertainment", "Priority Boarding",
				"Extra Legroom", "Lounge Access", "Onboard Meals",
				"USB Charging Port", "Window Seat"
			};

			LocalDateTime time = LocalDateTime.of(
				2025,
				random.nextInt(11) + 1,
				random.nextInt(28) + 1,
				random.nextInt(12),
				random.nextInt(60),
				random.nextInt(60)
			);

			for (int i = 0; i < 15; i++) {
				JsonNode originNode;
				JsonNode destNode;

				String originCode = "", originName = "", originCountry = "", originCity = "";
				String destCode = "", destName = "", destCountry = "", destCity = "";

				while (true) {
					originNode = activeAirports.get(random.nextInt(activeAirports.size()));
					destNode = activeAirports.get(random.nextInt(activeAirports.size()));

					if (!originNode.hasNonNull("iata") || !destNode.hasNonNull("iata")) continue;
					if (originNode.get("iata").asText().equals(destNode.get("iata").asText())) continue;

					// assign origin
					originCode = originNode.get("iata").asText();
					originName = originNode.get("name").asText();
					originCountry = originNode.get("countryName").asText();
					originCity = originNode.get("city").asText();

					// assign destination
					destCode = destNode.get("iata").asText();
					destName = destNode.get("name").asText();
					destCountry = destNode.get("countryName").asText();
					destCity = destNode.get("city").asText();

					break;
				}

				char gate = (char) ('A' + random.nextInt(26));

				AddFlightDTO dto = AddFlightDTO.builder()
					.airlineId(airlineId.get(i % airlineId.size()))
					.airplaneId(airplaneId.get(i % airplaneId.size()))
					.originAirportCode(originCode)
					.originAirportName(originName)
					.originAirportCity(originCity)
					.originAirportCountry(originCountry)
					.destinationAirportCode(destCode)
					.destinationAirportName(destName)
					.destinationAirportCity(destCity)
					.destinationAirportCountry(destCountry)
					.departureTime(time)
					.arrivalTime(time.plusHours(random.nextInt(6) + 1))
					.terminal("Terminal " + (i % 5 + 1) + gate)
					.gate("Gate " + gate + (i % 5 + 1))
					.baggageAllowance(random.nextInt(10) + 1)
					.facilities(facilities[random.nextInt(facilities.length)])
					.status(i % 5 + 1)
					.build();

				flightService.createFlight(dto);
			}

			// buat return flights
			List<FlightResponseDTO> flightDtos = flightService.getAllFlights(null, null, null, null, null, null);
			for (FlightResponseDTO flight: flightDtos) {
				AddFlightDTO dto = AddFlightDTO.builder()
					.airlineId(airlineId.get(random.nextInt(100) % airlineId.size()))
					.airplaneId(airplaneId.get(random.nextInt(100) % airplaneId.size()))
					.originAirportCode(flight.getDestinationAirport().getCode())
					.originAirportName(flight.getDestinationAirport().getName())
					.originAirportCity(flight.getDestinationAirport().getCity())
					.originAirportCountry(flight.getDestinationAirport().getCountry())
					.destinationAirportCode(flight.getOriginAirport().getCode())
					.destinationAirportName(flight.getOriginAirport().getName())
					.destinationAirportCity(flight.getOriginAirport().getCity())
					.destinationAirportCountry(flight.getOriginAirport().getCountry())
					.departureTime(time)
					.arrivalTime(time.plusHours(random.nextInt(6) + 1))
					.terminal("Terminal " + (random.nextInt(6) + 1) + (char) ('A' + random.nextInt(26)))
					.gate("Gate " + (char) ('A' + random.nextInt(26)) + (random.nextInt(6) + 1))
					.baggageAllowance(random.nextInt(10) + 1)
					.facilities(facilities[random.nextInt(facilities.length)])
					.status(1)
					.build();
				flightService.createFlight(dto);
			}

			System.out.println("Dummy flights generation complete.");
		};
	}

		@Bean
	@Order(4)
	public CommandLineRunner createDummyPassengers(PassengerService passengerService) {
		return args -> {
			System.out.println("===========================");
			System.out.println("generating dummy passengers...");

			Random random = new Random();

			for (int i = 0; i < 20; i++) {
				String fullName = "Passenger " + (i + 1);
				Date birthDate = Date.from(LocalDate.now()
						.minusYears(20 + random.nextInt(30))
						.atStartOfDay(ZoneId.systemDefault())
						.toInstant());
				int gender = random.nextInt(3)+1;
				String passportId = "P" + (100000 + random.nextInt(900000));

				AddPassangerDTO passengerDTO = AddPassangerDTO.builder()
						.fullName(fullName)
						.birthDate(birthDate)
						.gender(gender)
						.idPassport(passportId)
						.build();

				passengerService.createPassenger(passengerDTO);
			}

			System.out.println("dummy passengers generation complete.");
		};
	}

	@Bean
	@Order(5)
	public CommandLineRunner createDummyClassFlight(FlightRepository flightRepository, ClassFlightService classFlightService) {
		return args -> {
			System.out.println("===========================");
			System.out.println("Generating dummy class flights...");

			List<Flight> flights = flightRepository.findAll();
			String[] classTypes = {"Economy", "Business", "First"};
			Random random = new Random();

			for (Flight flight : flights) {
				int numClasses = random.nextInt(3) + 1;
				for (int i = 0; i < numClasses; i++) {
					String classType = classTypes[i % classTypes.length];
					int seatCapacity = random.nextInt(20) + 20;
					float price = (i + 1) * ((10+random.nextInt(5)) * 500000);

					AddClassFlightDTO dto = AddClassFlightDTO.builder()
							.flightId(flight.getId())
							.classType(classType)
							.seatCapacity(seatCapacity)
							.price(price)
							.build();

					classFlightService.createClassFlight(dto);
				}
			}

			System.out.println("Dummy class flights generation complete.");
		};
	}

	// @Bean
	// @Order(6)
	// public CommandLineRunner createDummyClassSeat(SeatService seatService, FlightRepository flightRepository, PassengerRepository passengerRepository) {
	// 	return args -> {
	// 		System.out.println("===========================");
	// 		System.out.println("Generating dummy seats...");

	// 		List<Flight> flights = flightRepository.findAll();
	// 		List<Passenger> passengers = passengerRepository.findAll();

	// 		for (Flight flight : flights) {
	// 			for (ClassFlight classFlight: flight.getClasses()) {
	// 				for (int i = 0; i < classFlight.getSeatCapacity(); i++) {
	// 					AddSeatDTO seatDTO = null;
	// 					if (i < classFlight.getAvailableSeats()) {
	// 						// masih available
	// 						seatDTO = AddSeatDTO.builder()
	// 												.classflightId(classFlight.getId())
	// 												.passengerId(null)
	// 												.build();
	// 					} else {
	// 						// tidak available
	// 						seatDTO = AddSeatDTO.builder()
	// 												.classflightId(classFlight.getId())
	// 												.passengerId(passengers.get(random.nextInt(passengers.size())).getId())
	// 												.build();
	// 					}
	// 					seatService.createSeat(seatDTO);
	// 				}
	// 			}
	// 		}

	// 		System.out.println("Dummy seats generation complete.");
	// 	};
	// }



}
