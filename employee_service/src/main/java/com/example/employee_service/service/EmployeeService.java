package com.example.employee_service.service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.context.annotation.Bean;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.employee_service.entity.Employee;
import com.example.employee_service.feignclient.AddressClient;
import com.example.employee_service.repository.EmployeeRepository;
import com.example.employee_service.response.AddressResponse;
import com.example.employee_service.response.EmployeeResponse;

@Service
public class EmployeeService {

    @Autowired
    EmployeeRepository repo;

    @Autowired
    ModelMapper mmap;

    @Autowired
    RestTemplate restTemplate;

    @Autowired
    LoadBalancerClient loadBalancerClient;

    // @Autowired
    // DiscoveryClient discoveryClient;

    @Autowired
    WebClient webClient;

    @Autowired
    AddressClient addressClient;

    public EmployeeResponse getEmployeeById(int id) {

        Employee employee = repo.findById(id).get();
        EmployeeResponse empres = mmap.map(employee, EmployeeResponse.class);

        // ResponseEntity<AddressResponse> addresEntity =
        // addressClient.getAddressEmployeeById(id);
        ResponseEntity<AddressResponse> addresEntity = addressClient.getAddressEmployeeById(id);
        AddressResponse addres = addresEntity.getBody();

        empres.setAddressResponse(addres);

        return empres;
    }

    private AddressResponse callAddressServiceUsingWebClient(int id) {
        return webClient.get()
                .uri("/address/" + id)
                .retrieve()
                .bodyToMono(AddressResponse.class)
                .block();
    }

    private AddressResponse callAddressServiceUsingRestTemplate(int id) {

        // List<ServiceInstance> instances =
        // discoveryClient.getInstances("address-service");
        // ServiceInstance serviceInstance = instances.get(0);
        // String url = serviceInstance.getUri().toString();

        // ServiceInstance serviceInstances =
        // loadBalancerClient.choose("address-service");
        // String uri = serviceInstances.getUri().toString();

        // System.out.println("URI: >>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>.." +
        // uri);
        return restTemplate.getForObject("localhost://address-service/address-api/api/address/" + id,
                AddressResponse.class);
    }

}
