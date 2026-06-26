package com.udacity.jdnd.course3.critter.schedule;

import com.udacity.jdnd.course3.critter.common.ResourceNotFoundException;
import com.udacity.jdnd.course3.critter.pet.Pet;
import com.udacity.jdnd.course3.critter.pet.PetRepository;
import com.udacity.jdnd.course3.critter.user.Employee;
import com.udacity.jdnd.course3.critter.user.EmployeeRepository;
import com.udacity.jdnd.course3.critter.user.EmployeeSkill;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class ScheduleService {
    private final ScheduleRepository scheduleRepository;
    private final EmployeeRepository employeeRepository;
    private final PetRepository petRepository;

    public ScheduleService(ScheduleRepository scheduleRepository, EmployeeRepository employeeRepository, PetRepository petRepository) {
        this.scheduleRepository = scheduleRepository;
        this.employeeRepository = employeeRepository;
        this.petRepository = petRepository;
    }

    public Schedule createSchedule(List<Long> employeeIds, List<Long> petIds, LocalDate date, Set<EmployeeSkill> activities) {
        Set<Employee> employees = new HashSet<>(employeeRepository.findAllById(employeeIds));
        Set<Pet> pets = new HashSet<>(petRepository.findAllById(petIds));

        if (employees.size() != new HashSet<>(employeeIds).size()) {
            throw new ResourceNotFoundException("One or more employees were not found");
        }
        if (pets.size() != new HashSet<>(petIds).size()) {
            throw new ResourceNotFoundException("One or more pets were not found");
        }

        employees.forEach(employee -> validateEmployeeCanServe(employee, date, activities));

        Schedule schedule = new Schedule();
        schedule.setEmployees(employees);
        schedule.setPets(pets);
        schedule.setDate(date);
        schedule.setActivities(activities);
        return scheduleRepository.save(schedule);
    }

    @Transactional(readOnly = true)
    public List<Schedule> getAllSchedules() {
        return scheduleRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Schedule> getSchedulesForPet(long petId) {
        return scheduleRepository.findByPetsId(petId);
    }

    @Transactional(readOnly = true)
    public List<Schedule> getSchedulesForEmployee(long employeeId) {
        return scheduleRepository.findByEmployeesId(employeeId);
    }

    @Transactional(readOnly = true)
    public List<Schedule> getSchedulesForCustomer(long customerId) {
        return scheduleRepository.findByPetsCustomerId(customerId);
    }

    private void validateEmployeeCanServe(Employee employee, LocalDate date, Set<EmployeeSkill> activities) {
        if (!employee.getDaysAvailable().contains(date.getDayOfWeek())) {
            throw new IllegalArgumentException("Employee " + employee.getId() + " is not available on " + date);
        }
        if (!employee.getSkills().containsAll(activities)) {
            throw new IllegalArgumentException("Employee " + employee.getId() + " does not have all required skills");
        }
    }
}
