package com.udacity.jdnd.course3.critter.schedule;

import com.udacity.jdnd.course3.critter.pet.Pet;
import com.udacity.jdnd.course3.critter.user.Employee;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ScheduleController {
    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @PostMapping("/schedule")
    public ScheduleDTO createSchedule(@RequestBody ScheduleDTO scheduleDTO) {
        return toScheduleDTO(scheduleService.createSchedule(
                scheduleDTO.getEmployeeIds(),
                scheduleDTO.getPetIds(),
                scheduleDTO.getDate(),
                scheduleDTO.getActivities()
        ));
    }

    @GetMapping("/schedule")
    public List<ScheduleDTO> getAllSchedules() {
        return scheduleService.getAllSchedules().stream().map(this::toScheduleDTO).toList();
    }

    @GetMapping("/schedule/pet/{petId}")
    public List<ScheduleDTO> getScheduleForPet(@PathVariable long petId) {
        return scheduleService.getSchedulesForPet(petId).stream().map(this::toScheduleDTO).toList();
    }

    @GetMapping("/schedule/employee/{employeeId}")
    public List<ScheduleDTO> getScheduleForEmployee(@PathVariable long employeeId) {
        return scheduleService.getSchedulesForEmployee(employeeId).stream().map(this::toScheduleDTO).toList();
    }

    @GetMapping("/schedule/customer/{customerId}")
    public List<ScheduleDTO> getScheduleForCustomer(@PathVariable long customerId) {
        return scheduleService.getSchedulesForCustomer(customerId).stream().map(this::toScheduleDTO).toList();
    }

    private ScheduleDTO toScheduleDTO(Schedule schedule) {
        ScheduleDTO scheduleDTO = new ScheduleDTO();
        scheduleDTO.setId(schedule.getId());
        scheduleDTO.setDate(schedule.getDate());
        scheduleDTO.setActivities(schedule.getActivities());
        scheduleDTO.setEmployeeIds(schedule.getEmployees().stream().map(Employee::getId).toList());
        scheduleDTO.setPetIds(schedule.getPets().stream().map(Pet::getId).toList());
        return scheduleDTO;
    }
}
