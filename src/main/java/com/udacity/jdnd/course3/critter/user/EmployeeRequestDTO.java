package com.udacity.jdnd.course3.critter.user;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class EmployeeRequestDTO {
    private Set<EmployeeSkill> skills = new HashSet<>();
    private LocalDate date;

    public Set<EmployeeSkill> getSkills() { return skills; }
    public void setSkills(Set<EmployeeSkill> skills) { this.skills = skills; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
}
