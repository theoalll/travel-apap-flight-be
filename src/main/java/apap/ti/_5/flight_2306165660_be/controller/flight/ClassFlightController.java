package apap.ti._5.flight_2306165660_be.controller.flight;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.flight_2306165660_be.dto.flight.request.classFlight.AddClassFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.request.classFlight.UpdateClassFlightDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.response.ClassFlightResponseDTO;
import apap.ti._5.flight_2306165660_be.service.flight.ClassFlightService;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/class-flight")
public class ClassFlightController {
    private ClassFlightService classFlightService;

    public ClassFlightController(ClassFlightService classFlightService) {
        this.classFlightService = classFlightService;
    }

    @GetMapping("")
    public ResponseEntity<BaseResponseDTO<List<ClassFlightResponseDTO>>> getAllClassFlights() {
        var baseResponseDTO = new BaseResponseDTO<List<ClassFlightResponseDTO>>();

        List<ClassFlightResponseDTO> classFlights = classFlightService.getAllClassFlights();

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(classFlights);
        baseResponseDTO.setMessage("Class flights data retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }
    
    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> createClassFlight(
        @Valid @RequestBody AddClassFlightDTO addClassFlightDTO,
        BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<ClassFlightResponseDTO>();

        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            List<FieldError> errors = bindingResult.getFieldErrors();
            for (FieldError error : errors) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }

            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        ClassFlightResponseDTO classFlight = classFlightService.createClassFlight(addClassFlightDTO);

        if (classFlight.getId() == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(classFlight.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(classFlight);
        baseResponseDTO.setMessage(classFlight.getMessage());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }


    @PutMapping("/update")
    public ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> updateClassFlight(
        @Valid @RequestBody UpdateClassFlightDTO updateClassFlightDTO,
        BindingResult bindingResult) {
        
        var baseResponseDTO = new BaseResponseDTO<ClassFlightResponseDTO>();

        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            List<FieldError> errors = bindingResult.getFieldErrors();
            for (FieldError error : errors) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }

            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        ClassFlightResponseDTO classFlight = classFlightService.updateClassFlight(updateClassFlightDTO);

        if (classFlight.getId() == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(classFlight.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        baseResponseDTO.setStatus(HttpStatus.CREATED.value());
        baseResponseDTO.setData(classFlight);
        baseResponseDTO.setMessage(classFlight.getMessage());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<BaseResponseDTO<ClassFlightResponseDTO>> deleteClassFlight(
        @PathVariable int id) {
        
        var baseResponseDTO = new BaseResponseDTO<ClassFlightResponseDTO>();

        try {
            ClassFlightResponseDTO classFlight = classFlightService.deleteClassFlight(id);

            if (classFlight.getId() == null) {
                baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
                baseResponseDTO.setMessage(classFlight.getMessage());
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
            }

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setData(classFlight);
            baseResponseDTO.setMessage(classFlight.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);

        } catch (Exception ex) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error in server: " + ex.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
