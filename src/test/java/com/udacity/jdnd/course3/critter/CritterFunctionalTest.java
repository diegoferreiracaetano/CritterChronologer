package com.udacity.jdnd.course3.critter;

import com.udacity.jdnd.course3.critter.pet.PetDTO;
import com.udacity.jdnd.course3.critter.pet.PetRepository;
import com.udacity.jdnd.course3.critter.pet.PetType;
import com.udacity.jdnd.course3.critter.schedule.ScheduleDTO;
import com.udacity.jdnd.course3.critter.schedule.ScheduleRepository;
import com.udacity.jdnd.course3.critter.user.CustomerDTO;
import com.udacity.jdnd.course3.critter.user.CustomerRepository;
import com.udacity.jdnd.course3.critter.user.EmployeeDTO;
import com.udacity.jdnd.course3.critter.user.EmployeeRepository;
import com.udacity.jdnd.course3.critter.user.EmployeeRequestDTO;
import com.udacity.jdnd.course3.critter.user.EmployeeSkill;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CritterFunctionalTest {
    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @BeforeEach
    void cleanDatabase() {
        scheduleRepository.deleteAll();
        petRepository.deleteAll();
        employeeRepository.deleteAll();
        customerRepository.deleteAll();
    }

    @Test
    void testCreateCustomer() {
        CustomerDTO customer = createCustomer("Ada");

        assertTrue(customer.getId() > 0);
        assertEquals("Ada", customer.getName());
        assertEquals("555-0100", customer.getPhoneNumber());
    }

    @Test
    void testCreateEmployee() {
        EmployeeDTO employee = createEmployee("Pat", Set.of(EmployeeSkill.FEEDING, EmployeeSkill.WALKING));

        assertTrue(employee.getId() > 0);
        assertEquals("Pat", employee.getName());
        assertTrue(employee.getSkills().contains(EmployeeSkill.FEEDING));
    }

    @Test
    void testAddPetsToCustomer() {
        CustomerDTO customer = createCustomer("Grace");
        PetDTO pet = createPet(customer.getId(), "Pixel");

        CustomerDTO owner = restTemplate.getForObject(url("/user/customer/pet/" + pet.getId()), CustomerDTO.class);

        assertEquals(customer.getId(), owner.getId());
        assertTrue(owner.getPetIds().contains(pet.getId()));
    }

    @Test
    void testFindPetsByOwner() {
        CustomerDTO customer = createCustomer("Linus");
        PetDTO pet = createPet(customer.getId(), "Mochi");

        List<PetDTO> pets = restTemplate.exchange(
                url("/pet/owner/" + customer.getId()),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<PetDTO>>() {}
        ).getBody();

        assertNotNull(pets);
        assertEquals(1, pets.size());
        assertEquals(pet.getId(), pets.get(0).getId());
    }

    @Test
    void testFindOwnerByPet() {
        CustomerDTO customer = createCustomer("Barbara");
        PetDTO pet = createPet(customer.getId(), "Nori");

        CustomerDTO owner = restTemplate.getForObject(url("/user/customer/pet/" + pet.getId()), CustomerDTO.class);

        assertEquals(customer.getId(), owner.getId());
    }

    @Test
    void testChangeEmployeeAvailability() {
        EmployeeDTO employee = createEmployee("Jamie", Set.of(EmployeeSkill.PETTING));
        Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY);

        restTemplate.put(url("/user/employee/" + employee.getId()), days);
        EmployeeDTO updated = restTemplate.getForObject(url("/user/employee/" + employee.getId()), EmployeeDTO.class);

        assertEquals(days, updated.getDaysAvailable());
    }

    @Test
    void testFindEmployeesByServiceAndTime() {
        EmployeeDTO match = createEmployee("Morgan", Set.of(EmployeeSkill.FEEDING, EmployeeSkill.WALKING));
        EmployeeDTO noMatch = createEmployee("Taylor", Set.of(EmployeeSkill.PETTING));
        LocalDate monday = LocalDate.of(2026, 7, 13);

        restTemplate.put(url("/user/employee/" + match.getId()), Set.of(DayOfWeek.MONDAY));
        restTemplate.put(url("/user/employee/" + noMatch.getId()), Set.of(DayOfWeek.MONDAY));

        EmployeeRequestDTO request = new EmployeeRequestDTO();
        request.setDate(monday);
        request.setSkills(Set.of(EmployeeSkill.FEEDING, EmployeeSkill.WALKING));

        List<EmployeeDTO> employees = restTemplate.exchange(
                url("/user/employee/availability"),
                HttpMethod.POST,
                new HttpEntity<>(request),
                new ParameterizedTypeReference<List<EmployeeDTO>>() {}
        ).getBody();

        assertNotNull(employees);
        assertEquals(1, employees.size());
        assertEquals(match.getId(), employees.get(0).getId());
    }

    @Test
    void testSchedulePetsForServiceWithEmployee() {
        ScheduleDTO schedule = createValidSchedule();

        assertTrue(schedule.getId() > 0);
        assertEquals(Set.of(EmployeeSkill.FEEDING), schedule.getActivities());
        assertFalse(schedule.getEmployeeIds().isEmpty());
        assertFalse(schedule.getPetIds().isEmpty());
    }

    @Test
    void testFindScheduleByEntities() {
        ScheduleDTO schedule = createValidSchedule();
        long employeeId = schedule.getEmployeeIds().get(0);
        long petId = schedule.getPetIds().get(0);

        List<ScheduleDTO> byEmployee = getSchedules("/schedule/employee/" + employeeId);
        List<ScheduleDTO> byPet = getSchedules("/schedule/pet/" + petId);
        CustomerDTO owner = restTemplate.getForObject(url("/user/customer/pet/" + petId), CustomerDTO.class);
        List<ScheduleDTO> byCustomer = getSchedules("/schedule/customer/" + owner.getId());

        assertEquals(schedule.getId(), byEmployee.get(0).getId());
        assertEquals(schedule.getId(), byPet.get(0).getId());
        assertEquals(schedule.getId(), byCustomer.get(0).getId());
    }

    private CustomerDTO createCustomer(String name) {
        CustomerDTO customer = new CustomerDTO();
        customer.setName(name);
        customer.setPhoneNumber("555-0100");
        customer.setNotes("Prefers morning appointments");
        return restTemplate.postForObject(url("/user/customer"), customer, CustomerDTO.class);
    }

    private EmployeeDTO createEmployee(String name, Set<EmployeeSkill> skills) {
        EmployeeDTO employee = new EmployeeDTO();
        employee.setName(name);
        employee.setSkills(skills);
        return restTemplate.postForObject(url("/user/employee"), employee, EmployeeDTO.class);
    }

    private PetDTO createPet(long ownerId, String name) {
        PetDTO pet = new PetDTO();
        pet.setName(name);
        pet.setType(PetType.CAT);
        pet.setOwnerId(ownerId);
        pet.setBirthDate(LocalDate.of(2022, 5, 1));
        pet.setNotes("Friendly");
        return restTemplate.postForObject(url("/pet"), pet, PetDTO.class);
    }

    private ScheduleDTO createValidSchedule() {
        CustomerDTO customer = createCustomer("Katherine");
        PetDTO pet = createPet(customer.getId(), "Orbit");
        EmployeeDTO employee = createEmployee("Riley", Set.of(EmployeeSkill.FEEDING));
        LocalDate monday = LocalDate.of(2026, 7, 13);

        restTemplate.put(url("/user/employee/" + employee.getId()), Set.of(DayOfWeek.MONDAY));

        ScheduleDTO schedule = new ScheduleDTO();
        schedule.setDate(monday);
        schedule.setActivities(Set.of(EmployeeSkill.FEEDING));
        schedule.setEmployeeIds(List.of(employee.getId()));
        schedule.setPetIds(List.of(pet.getId()));

        return restTemplate.postForObject(url("/schedule"), schedule, ScheduleDTO.class);
    }

    private List<ScheduleDTO> getSchedules(String path) {
        ResponseEntity<List<ScheduleDTO>> response = restTemplate.exchange(
                url(path),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ScheduleDTO>>() {}
        );
        return response.getBody();
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
