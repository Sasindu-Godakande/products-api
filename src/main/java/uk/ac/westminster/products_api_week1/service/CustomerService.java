package uk.ac.westminster.products_api_week1.service;

import org.springframework.stereotype.Service;
import uk.ac.westminster.products_api_week1.Model.Address;
import uk.ac.westminster.products_api_week1.Model.Customer;

@Service
public class CustomerService {

    public Customer getCustomerById(Long id) {
        Address address = new Address("115 New Cavendish Street", "London", "W1W 6UW");
        return new Customer(id, "Ada Lovelace", "ada@example.com", address);
    }
}
