package apap.ti._5.flight_2306165660_be;

import java.util.Locale;
import java.util.Random;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.github.javafaker.*;

import apap.ti._5.flight_2306165660_be.dto.request.airline.AddUpdateAirlineDTO;
import apap.ti._5.flight_2306165660_be.service.AirlineService;

@SpringBootApplication
public class Flight2306165660BeApplication {

	public static void main(String[] args) {
		SpringApplication.run(Flight2306165660BeApplication.class, args);
	}

	@Bean
	public CommandLineRunner createDummyAirline(AirlineService airlineService) {
		return args -> {
			System.out.println("Generating dummy airlines...");
			Faker faker = new Faker(Locale.of("id_ID"));
			Random random = new Random();

			for (int i = 0; i < 5; i++) {
				int idLength = random.nextInt(2) + 2; // 2 atau 3 huruf
				StringBuilder idBuilder = new StringBuilder();

				for (int j = 0; j < idLength; j++) {
					char randomChar = (char) ('A' + random.nextInt(26));
					idBuilder.append(randomChar);
				}

				String id = idBuilder.toString();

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

}
