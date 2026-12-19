package com.example.travelassistant;

import com.example.travelassistant.entity.Flight;
import com.example.travelassistant.entity.Hotel;
import com.example.travelassistant.entity.ToolSetting;
import com.example.travelassistant.repository.FlightRepository;
import com.example.travelassistant.repository.HotelRepository;
import com.example.travelassistant.repository.ToolSettingRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.time.LocalDate;

@SpringBootApplication
public class TravelAssistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(TravelAssistantApplication.class, args);
    }

    // Loads demo flights, hotels and the tool definitions the first time the app starts
    @Bean
    CommandLineRunner seedData(FlightRepository flights, HotelRepository hotels, ToolSettingRepository tools) {
        return args -> {
            seedTools(tools);

            if (flights.count() == 0) {
                String[][] routes = {{"HYD", "BLR"}, {"BLR", "HYD"}, {"HYD", "DEL"}, {"DEL", "HYD"}, {"HYD", "BOM"}, {"BOM", "HYD"}};
                String[] times = {"07:00", "18:30"};
                int n = 0;
                for (int day = 1; day <= 5; day++) {
                    for (String[] route : routes) {
                        for (String time : times) {
                            n++;
                            flights.save(new Flight("6E" + (1000 + n), route[0], route[1],
                                    LocalDate.now().plusDays(day), time,
                                    new BigDecimal(3000 + (n % 7) * 350), 30));
                        }
                    }
                }
            }

            if (hotels.count() == 0) {
                hotels.save(new Hotel("Lemon Tree Premier", "Bangalore", new BigDecimal("4500"), 4, 10));
                hotels.save(new Hotel("Ginger Indiranagar", "Bangalore", new BigDecimal("2800"), 3, 15));
                hotels.save(new Hotel("Taj MG Road", "Bangalore", new BigDecimal("9500"), 5, 5));
                hotels.save(new Hotel("The Leela Palace", "Delhi", new BigDecimal("12000"), 5, 6));
                hotels.save(new Hotel("Hotel Aero Inn", "Delhi", new BigDecimal("3200"), 3, 12));
                hotels.save(new Hotel("Trident Nariman Point", "Mumbai", new BigDecimal("11000"), 5, 8));
                hotels.save(new Hotel("Sea Breeze Inn", "Mumbai", new BigDecimal("3600"), 3, 10));
                hotels.save(new Hotel("Novotel Hyderabad", "Hyderabad", new BigDecimal("5200"), 4, 10));
            }
        };
    }

    private void seedTools(ToolSettingRepository tools) {
        String[][] defaults = {
                {"searchFlights", "Search available flights between two cities on a date. Use city codes such as HYD, BLR, DEL, BOM and a date in yyyy-MM-dd format"},
                {"searchHotels", "Search available hotels in a city, optionally with a maximum price per night"},
                {"bookFlight", "Book a flight for the current customer using the flight number returned by searchFlights"},
                {"bookHotel", "Book a hotel for the current customer using the hotel id returned by searchHotels and the number of nights"},
                {"cancelBooking", "Cancel an existing booking of the current customer using the booking reference"},
                {"getMyBookings", "List the bookings of the current customer, optionally filtered by status CONFIRMED or CANCELLED"}
        };
        for (String[] d : defaults) {
            if (tools.findByToolName(d[0]).isEmpty()) {
                tools.save(new ToolSetting(d[0], d[1], true));
            }
        }
    }
}
