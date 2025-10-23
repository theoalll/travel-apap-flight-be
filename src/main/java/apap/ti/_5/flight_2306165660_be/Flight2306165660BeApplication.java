package apap.ti._5.flight_2306165660_be;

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
import apap.ti._5.flight_2306165660_be.service.AirlineService;
import apap.ti._5.flight_2306165660_be.service.AirplaneService;

@SpringBootApplication
public class Flight2306165660BeApplication {

	public static void main(String[] args) {
		SpringApplication.run(Flight2306165660BeApplication.class, args);
	}

	Faker faker = new Faker(Locale.of("id_ID"));
	Random random = new Random();

	private List<String> airlineId = new ArrayList<>();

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

}
