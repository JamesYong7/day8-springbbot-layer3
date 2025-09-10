package com.example.demo.Service;

import com.example.demo.Entity.Company;
import com.example.demo.Repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CompanyService {
    private final CompanyRepository companyRepository;

    @Autowired
    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    public List<Company> getCompanies(@RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return companyRepository.getCompanies(page, size);
    }

    public Company createCompany(@RequestBody Company company) {
        return companyRepository.createCompany(company);
    }

    public Company updateCompany(@PathVariable int id, @RequestBody Company updatedCompany) {
        Company found = companyRepository.getCompanyById(id);
        if (found == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Company not found with id: " + id);
        }
        return companyRepository.updateCompany(id, updatedCompany);
    }

    public Company getCompanyById(@PathVariable int id) {
        Company found = companyRepository.getCompanyById(id);
        if (found == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Company not found with id: " + id);
        }
        return found;
    }

    public void deleteCompany(@PathVariable int id) {
        Company found = companyRepository.getCompanyById(id);
        if (found == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Company not found with id: " + id);
        }
        companyRepository.deleteCompany(id);
    }

    public void clear(){
        companyRepository.empty();
    }

}
