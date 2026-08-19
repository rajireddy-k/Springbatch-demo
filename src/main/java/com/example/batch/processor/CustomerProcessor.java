package com.example.batch.processor;

import com.example.batch.model.Customer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;

@Slf4j
public class CustomerProcessor implements ItemProcessor<Customer, Customer> {

    @Override
    public Customer process(Customer item) {

        item.setEmail(item.getEmail().toLowerCase());
        item.setAge(calculateAge(item.getBirthDate()));
        log.info("Processing customer: {} {}, Age: {}", item.getFirstName(), item.getLastName(), item.getAge());
        return item;
    }

    private Integer calculateAge(String birthDate) {
        if (birthDate == null) {
            return null;
        }
        java.util.Calendar birthCal = java.util.Calendar.getInstance();
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
            birthCal.setTime(sdf.parse(birthDate));
        } catch (java.text.ParseException e) {
            log.error("Error parsing birth date: {}", birthDate, e);
            return null;
        }
        java.util.Calendar todayCal = java.util.Calendar.getInstance();
        int age = todayCal.get(java.util.Calendar.YEAR) - birthCal.get(java.util.Calendar.YEAR);
        if (todayCal.get(java.util.Calendar.DAY_OF_YEAR) < birthCal.get(java.util.Calendar.DAY_OF_YEAR)) {
            age--;
        }
        log.info("Calculated age: {}", age);
        return age;
    }
}